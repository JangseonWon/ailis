package com.idrsys.web.resolver.dto;

import io.jsonwebtoken.Claims;

public interface JwtAuthenticationUser {
    JwtAuthenticationUser jwtAuthenticationUserByJwtClaims(Claims claims);
}
