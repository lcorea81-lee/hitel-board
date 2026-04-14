package com.hitel.board.config;

import com.hitel.board.service.IpAccessService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class IpAccessInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(IpAccessInterceptor.class);
    private final IpAccessService ipAccessService;

    public IpAccessInterceptor(IpAccessService ipAccessService) {
        this.ipAccessService = ipAccessService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        String clientIp = getClientIp(request);

        if (!ipAccessService.isAllowed(clientIp)) {
            log.warn("접근 차단 - IP: {} URI: {}", clientIp, request.getRequestURI());
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "접근이 허용되지 않은 IP: " + clientIp);
            return false;
        }

        return true;
    }

    private String getClientIp(HttpServletRequest request) {
        String[] headers = {
            "X-Forwarded-For", "Proxy-Client-IP",
            "WL-Proxy-Client-IP", "HTTP_X_FORWARDED_FOR", "HTTP_CLIENT_IP"
        };
        for (String header : headers) {
            String ip = request.getHeader(header);
            if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}
