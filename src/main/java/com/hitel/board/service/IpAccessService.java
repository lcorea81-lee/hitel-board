package com.hitel.board.service;

import com.hitel.board.dto.AllowedIpDto;
import com.hitel.board.mapper.AllowedIpMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class IpAccessService {

    private static final Logger log = LoggerFactory.getLogger(IpAccessService.class);

    private final AllowedIpMapper allowedIpMapper;
    private volatile List<String> cachedAllowedIps = new CopyOnWriteArrayList<>();

    public IpAccessService(AllowedIpMapper allowedIpMapper) {
        this.allowedIpMapper = allowedIpMapper;
        // 생성자에서 DB 조회 제거 → @Scheduled initialDelay로 지연 처리
    }

    public boolean isAllowed(String clientIp) {
        List<String> allowed = cachedAllowedIps;
        // 캐시가 비어있으면 즉시 갱신 시도
        if (allowed.isEmpty()) {
            refreshCache();
            allowed = cachedAllowedIps;
        }
        // 캐시가 여전히 비어있으면 (DB 미준비) 허용 처리 (서버 내부 접근 가정)
        if (allowed.isEmpty()) return true;
        return allowed.stream()
                .anyMatch(ip -> ip.equals(clientIp) || clientIp.startsWith(ip));
    }

    /** 30초 후 첫 실행, 이후 1분마다 갱신 */
    @Scheduled(fixedDelay = 60_000, initialDelay = 30_000)
    public void refreshCache() {
        try {
            List<AllowedIpDto> list = allowedIpMapper.selectEnabled();
            List<String> ips = list.stream()
                    .map(AllowedIpDto::getIpAddress)
                    .map(String::trim)
                    .toList();
            cachedAllowedIps = new CopyOnWriteArrayList<>(ips);
            log.debug("IP 허용 목록 갱신: {}건", ips.size());
        } catch (Exception e) {
            log.warn("IP 캐시 갱신 실패 (DB 미준비일 수 있음): {}", e.getMessage());
        }
    }

    public List<AllowedIpDto> getAll() { return allowedIpMapper.selectAll(); }
    public AllowedIpDto getById(Long id) { return allowedIpMapper.selectById(id); }
    public void add(AllowedIpDto dto) { allowedIpMapper.insert(dto); refreshCache(); }
    public void update(AllowedIpDto dto) { allowedIpMapper.update(dto); refreshCache(); }
    public void toggleEnabled(Long id, boolean enabled) { allowedIpMapper.updateEnabled(id, enabled); refreshCache(); }
    public void delete(Long id) { allowedIpMapper.delete(id); refreshCache(); }
}
