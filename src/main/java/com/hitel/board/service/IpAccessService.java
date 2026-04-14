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

    // 캐시: DB 조회 부하 방지 (1분마다 갱신)
    private volatile List<String> cachedAllowedIps = new CopyOnWriteArrayList<>();

    public IpAccessService(AllowedIpMapper allowedIpMapper) {
        this.allowedIpMapper = allowedIpMapper;
        refreshCache();
    }

    /** 접근 허용 여부 확인 */
    public boolean isAllowed(String clientIp) {
        List<String> allowed = cachedAllowedIps;
        if (allowed.isEmpty()) return false;
        return allowed.stream()
                .anyMatch(ip -> ip.equals(clientIp) || clientIp.startsWith(ip));
    }

    /** 1분마다 캐시 자동 갱신 */
    @Scheduled(fixedDelay = 60_000)
    public void refreshCache() {
        try {
            List<AllowedIpDto> list = allowedIpMapper.selectEnabled();
            List<String> ips = list.stream()
                    .map(AllowedIpDto::getIpAddress)
                    .map(String::trim)
                    .toList();
            cachedAllowedIps = new CopyOnWriteArrayList<>(ips);
            log.debug("IP 허용 목록 캐시 갱신: {}건", ips.size());
        } catch (Exception e) {
            log.error("IP 캐시 갱신 실패", e);
        }
    }

    /** CRUD 후 즉시 캐시 반영 */
    public List<AllowedIpDto> getAll() {
        return allowedIpMapper.selectAll();
    }

    public AllowedIpDto getById(Long id) {
        return allowedIpMapper.selectById(id);
    }

    public void add(AllowedIpDto dto) {
        allowedIpMapper.insert(dto);
        refreshCache();
    }

    public void update(AllowedIpDto dto) {
        allowedIpMapper.update(dto);
        refreshCache();
    }

    public void toggleEnabled(Long id, boolean enabled) {
        allowedIpMapper.updateEnabled(id, enabled);
        refreshCache();
    }

    public void delete(Long id) {
        allowedIpMapper.delete(id);
        refreshCache();
    }
}
