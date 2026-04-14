package com.hitel.board.service;

import com.hitel.board.dto.AllowedIpDto;
import com.hitel.board.mapper.AllowedIpMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.List;

/**
 * DB의 allowed_ips 테이블을 읽어 nginx.conf를 재생성하고
 * nginx reload (무중단) 실행
 */
@Service
public class NginxReloadService {

    private static final Logger log = LoggerFactory.getLogger(NginxReloadService.class);

    private final AllowedIpMapper allowedIpMapper;

    // Docker 환경에서 nginx.conf 경로 (볼륨 마운트 경로)
    @Value("${nginx.conf-path:/etc/nginx-sync/nginx.conf}")
    private String nginxConfPath;

    // nginx reload 명령 (컨테이너 이름)
    @Value("${nginx.container-name:hitel-nginx}")
    private String nginxContainerName;

    // nginx reload 활성화 여부 (로컬 개발 시 false)
    @Value("${nginx.reload-enabled:false}")
    private boolean reloadEnabled;

    public NginxReloadService(AllowedIpMapper allowedIpMapper) {
        this.allowedIpMapper = allowedIpMapper;
    }

    /** 앱 시작 시 + 1분마다 자동 갱신 */
    @Scheduled(fixedDelay = 60_000, initialDelay = 5_000)
    public void syncNginxConf() {
        if (!reloadEnabled) return;

        try {
            List<AllowedIpDto> ipList = allowedIpMapper.selectEnabled();
            String newConf = buildNginxConf(ipList);

            Path confPath = Paths.get(nginxConfPath);
            String existing = "";
            if (Files.exists(confPath)) {
                existing = Files.readString(confPath);
            }

            // 변경된 경우에만 파일 갱신 + reload
            if (!newConf.equals(existing)) {
                Files.createDirectories(confPath.getParent());
                Files.writeString(confPath, newConf);
                log.info("nginx.conf 갱신 완료 (허용 IP {}개)", ipList.size());
                reloadNginx();
            }
        } catch (Exception e) {
            log.error("nginx.conf 동기화 실패", e);
        }
    }

    /** 외부에서 즉시 반영 요청 시 호출 */
    public void syncNow() {
        if (!reloadEnabled) {
            log.info("nginx reload 비활성화 상태 (nginx.reload-enabled=false)");
            return;
        }
        syncNginxConf();
    }

    private String buildNginxConf(List<AllowedIpDto> ipList) {
        StringBuilder geo = new StringBuilder();
        geo.append("    default          0;\n");
        geo.append("    127.0.0.1        1;  # 로컬호스트 IPv4\n");
        geo.append("    ::1              1;  # 로컬호스트 IPv6\n");

        for (AllowedIpDto ip : ipList) {
            String addr = ip.getIpAddress().trim();
            String desc = ip.getDescription() != null ? ip.getDescription() : "";
            // prefix 형식 (예: 192.168.1.) → CIDR 변환
            if (addr.endsWith(".")) {
                addr = addr + "0/24";
            }
            geo.append(String.format("    %-20s 1;  # %s%n", addr, desc));
        }

        return """
events {
    worker_connections 1024;
}

http {
    geo $allowed {
%s    }

    log_format main '$remote_addr [$time_local] "$request" $status allowed=$allowed';
    access_log /var/log/nginx/access.log main;
    error_log  /var/log/nginx/error.log warn;

    server {
        listen 80;
        server_name _;

        if ($allowed = 0) { return 403; }

        if ($http_user_agent ~* "(Googlebot|Bingbot|Yeti|NaverBot|DaumCrawler|GPTBot|ClaudeBot|CCBot|ChatGPT|anthropic-ai)") {
            return 403;
        }

        location / {
            proxy_pass         http://hitel-board:8080;
            proxy_set_header   Host              $host;
            proxy_set_header   X-Real-IP         $remote_addr;
            proxy_set_header   X-Forwarded-For   $proxy_add_x_forwarded_for;
            proxy_read_timeout 60s;
        }
    }
}
""".formatted(geo.toString());
    }

    private void reloadNginx() {
        try {
            // Docker 소켓을 통해 nginx 컨테이너에 reload 신호
            ProcessBuilder pb = new ProcessBuilder(
                "docker", "exec", nginxContainerName, "nginx", "-s", "reload"
            );
            pb.redirectErrorStream(true);
            Process p = pb.start();
            int exit = p.waitFor();
            if (exit == 0) {
                log.info("nginx reload 성공");
            } else {
                String out = new String(p.getInputStream().readAllBytes());
                log.warn("nginx reload 실패 (exit={}): {}", exit, out);
            }
        } catch (Exception e) {
            log.error("nginx reload 실행 오류", e);
        }
    }
}
