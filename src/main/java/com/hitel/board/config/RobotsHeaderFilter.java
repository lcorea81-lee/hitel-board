package com.hitel.board.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 모든 응답에 X-Robots-Tag 헤더 추가
 * 검색 봇의 색인 및 크롤링을 HTTP 헤더 레벨에서 차단
 */
@Component
public class RobotsHeaderFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        response.setHeader("X-Robots-Tag",
                "noindex, nofollow, noarchive, nosnippet, noimageindex");

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // robots.txt 자체는 헤더 없이 제공 (봇이 읽어야 함)
        return "/robots.txt".equals(request.getRequestURI());
    }
}
