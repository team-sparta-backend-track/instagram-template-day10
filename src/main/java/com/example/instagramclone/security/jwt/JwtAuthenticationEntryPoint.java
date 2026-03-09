package com.example.instagramclone.security.jwt;

import com.example.instagramclone.domain.common.dto.ApiResponse;
import com.example.instagramclone.exception.ErrorResponse;
import com.example.instagramclone.exception.MemberErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
            throws IOException {

        // 1. 아까 JwtAuthenticationFilter 에서 몰래 넣어둔 예외 정보를 주머니(request)에서 꺼내옵니다.
        Object exception = request.getAttribute("exception");

        // 2. 예외의 종류에 따라 프론트엔드에게 알려줄 에러 코드를 세밀하게 분기합니다.
        if (exception instanceof ExpiredJwtException) {
            setResponse(request, response, MemberErrorCode.EXPIRED_TOKEN);
            return;
        }

        if (exception != null) {
            setResponse(request, response, MemberErrorCode.INVALID_TOKEN);
            return;
        }

        // 토큰 자체가 아예 없이 온 경우
        setResponse(request, response, MemberErrorCode.UNAUTHORIZED_ACCESS);
    }

    /**
     * ApiResponse 포맷에 맞춰 JSON 응답을 직접 생성하는 메서드
     */
    private void setResponse(HttpServletRequest request, HttpServletResponse response, MemberErrorCode errorCode) throws IOException {
        log.warn("[인증 에러] 코드: {}, 메시지: {}, 경로: {}", errorCode.getCode(), errorCode.getMessage(), request.getRequestURI());

        // @RestControllerAdvice가 없으므로 우리가 직접 HTTP 응답 헤더와 바디를 빚어냅니다.
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.setStatus(errorCode.getStatus().value());

        ApiResponse<Void> apiResponse = ApiResponse.fail(ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(errorCode.getStatus().value())
                .error(errorCode.getStatus().name())
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .path(request.getRequestURI())
                .build()
        );

        // ObjectMapper를 이용해 자바 객체를 JSON 문자열로 변환 후 출력!
        response.getWriter().write(objectMapper.writeValueAsString(apiResponse));
    }
}