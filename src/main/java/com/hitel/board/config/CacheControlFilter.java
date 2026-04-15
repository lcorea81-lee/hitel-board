package com.hitel.board.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 모든 HTML 응답에 Cache-Control 헤더 추가
 * 브라우저가 항상 서버에서 최신 내용을 가져오도록 강제
 */
@Component
public class CacheControlFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String uri = request.getRequestURI();

        // 정적 리소스(css, js, 이미지)는 캐시 허용 (성능)
        if (uri.startsWith("/css/") || uri.startsWith("/js/")
                || uri.startsWith("/images/") || uri.endsWith(".ico")) {
            response.setHeader("Cache-Control", "public, max-age=3600");
        } else {
            // HTML 페이지는 캐시 완전 비활성화
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
        }

        filterChain.doFilter(request, response);
    }
}
