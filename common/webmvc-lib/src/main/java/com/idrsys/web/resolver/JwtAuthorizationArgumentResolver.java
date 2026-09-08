package com.idrsys.web.resolver;

import com.idrsys.web.annotation.JwtAuthorization;
import com.idrsys.web.jwt.JwtProvider;
import com.idrsys.web.resolver.dto.JwtAuthenticationUser;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Arrays;

public class JwtAuthorizationArgumentResolver implements HandlerMethodArgumentResolver {
    private final Logger log = LoggerFactory.getLogger(JwtAuthorizationArgumentResolver.class);

    private final JwtProvider jwtProvider;

    public JwtAuthorizationArgumentResolver(JwtProvider jwtProvider) {
        this.jwtProvider = jwtProvider;
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(JwtAuthorization.class);
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws Exception {
        log.debug("JwtAuthorizationArgumentResolver 동작!!");

        Class<?> requiredType = parameter.getParameterType();
        if (!JwtAuthenticationUser.class.isAssignableFrom(requiredType)) {
            throw new IllegalArgumentException("");
        }

        Constructor<?> constructor = requiredType.getDeclaredConstructor();
        constructor.setAccessible(true);

        Object instance = constructor.newInstance();
        Method method = requiredType.getMethod("jwtAuthenticationUserByJwtClaims", Claims.class);

        return method.invoke(instance, jwtProvider.getClaim(getToken(webRequest)));
//            return AuthenticationUserExtractor.getAuthenticationUser(webRequest, token -> tokenToAuthenticationUser.getAuthenticationUser(token));
    }

    public static String getToken(NativeWebRequest webRequest) {
        HttpServletRequest httpServletRequest = webRequest.getNativeRequest(HttpServletRequest.class);
        if (httpServletRequest == null) {
            throw new IllegalArgumentException("정상적인 요청이 아닙니다. 잠시 후 다시 시도하십시오.");
        }

        // 2024.08.31 - accessToken이 만료되어 refreshToken으로 재 발급된 경우, request에 재발급된 token을 Gateway 서비스에서 reissue-token 헤더에 담아줌.
        // reissue-token 헤더 있는지 확인 후 있으면 token validation 체크 및 AuthenticationUser를 reissue-token 헤더로 재처리한다.
        // reissue-token이 있으면 인증 토큰이 재발급된 경우이므로 accessToken보다 먼저 확인한다.
        // 2025.03.21 - reissue-token 헤더 제거. 새로 발급받은 accessToken, refreshToken을 request header에 cookie로 넣어주는 방식으로 변경
        // 쿠키 값 체크
        Cookie[] cookies = httpServletRequest.getCookies();
        if (cookies == null) {
            throw new IllegalStateException("인증 Token이 유효하지 않습니다. 재 로그인하시기 바랍니다.");
        }

        return Arrays.stream(cookies)
                .filter(cookie -> JwtProvider.accessTokenKey.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("인증 Token이 유효하지 않습니다. 재 로그인하시기 바랍니다."));
    }
}
