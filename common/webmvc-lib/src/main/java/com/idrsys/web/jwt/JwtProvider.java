package com.idrsys.web.jwt;

import io.jsonwebtoken.Claims;

import java.util.Date;
import java.util.function.Supplier;

public interface JwtProvider {
    static String accessTokenKey = "accessToken";

    static String refreshTokenKey = "refreshToken";

    static String foAccessTokenKey = "fo_accessToken";

    static String foRefreshTokenKey = "fo_refreshToken";

    long getAccessTokenValidTime();

    long getRefreshTokenValidTime();

    boolean validateToken(String token);

    Claims getClaim(String token);

    Date getExpiration(String token);

    JwtProvider.Tokens createToken(Supplier<Claims> claimsSupplier);

    String createAuthCode(Long authCodeValidSeconds, Supplier<Claims> claimsSupplier);

    JwtProvider.Tokens updateToken(JwtProvider.Tokens orgToken, Supplier<Claims> claimsSupplier);

    class Tokens {
        private String accessToken;
        private String refreshToken;

        public Tokens(String accessToken, String refreshToken) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }
    }
}
