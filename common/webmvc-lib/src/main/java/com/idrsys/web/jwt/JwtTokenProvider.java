package com.idrsys.web.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.Key;
import java.util.Date;
import java.util.function.Supplier;

public class JwtTokenProvider implements JwtProvider {
    private final Logger log = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final String jwtSecretKey;

    protected final Key secretKey;

    protected final long accessTokenValidTime;

    protected final long refreshTokenValidTime;

    public JwtTokenProvider(String jwtSecretKey) {
        this(jwtSecretKey, 60L * 5L, 60L * 30L);
    }

    public JwtTokenProvider(String jwtSecretKey, long accessTokenValidTime, long refreshTokenValidTime) {
        this.jwtSecretKey = jwtSecretKey;
        byte[] keyBytes = Decoders.BASE64.decode(this.jwtSecretKey);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);

        this.accessTokenValidTime = accessTokenValidTime;
        this.refreshTokenValidTime = refreshTokenValidTime;
    }

    @Override
    public long getAccessTokenValidTime() {
        return accessTokenValidTime;
    }

    @Override
    public long getRefreshTokenValidTime() {
        return refreshTokenValidTime;
    }

    @Override
    public boolean validateToken(String token) {
        if (token != null && !token.trim().equals("")) {
            try {
                return !Jwts.parserBuilder()
                        .setSigningKey(secretKey)
                        .build()
                        .parseClaimsJws(token)
                        .getBody()
                        .getExpiration().before(new Date());
            } catch (Exception ex) {
                log.trace("Invalid JWT token trace.", ex);
//                throw new IllegalStateException("인증 Token이 유효하지 않습니다. 재 로그인하시기 바랍니다.");
                // accessToken 이 유효하지 않으면 refresh token으로 access token을 재발급 받아야하므로 예외처리하지 않고, 실패처리 함.
                return false;
            }
        } else {
            // Token이 없는 것은 오류가 아님. 로그인 전에는 토큰이 없을 수 있음
            return false;
        }
    }

    @Override
    public Claims getClaim(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                // 만료시간 1초 허용. validation 체크 후 getClaim을 호출하는데, 두 요청 간 시간 차이 때문에 getClaim 단계에서 시간 만료가 될 수 있으므로 만료시간에 대한 허용 시간을 2초로 설정
                // 실제 테스트 중 "JWT expired at 2024-09-04T00:00:25Z. Current time: 2024-09-04T00:00:25Z, a difference of 1 milliseconds. Allowed clock skew: 0 milliseconds." 오류 발생함. 0.001초 차이때문에 실패한 case
                .setAllowedClockSkewSeconds(2)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    @Override
    public Date getExpiration(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                // 만료시간 1초 허용. validation 체크 후 getClaim을 호출하는데, 두 요청 간 시간 차이 때문에 getClaim 단계에서 시간 만료가 될 수 있으므로 만료시간에 대한 허용 시간을 2초로 설정
                // 실제 테스트 중 "JWT expired at 2024-09-04T00:00:25Z. Current time: 2024-09-04T00:00:25Z, a difference of 1 milliseconds. Allowed clock skew: 0 milliseconds." 오류 발생함. 0.001초 차이때문에 실패한 case
                .setAllowedClockSkewSeconds(2)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
    }

    @Override
    public JwtProvider.Tokens createToken(Supplier<Claims> claimsSupplier) {
        Claims claims = claimsSupplier.get();
        Date currentTime = new Date();

        String accessToken = Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(currentTime)
                .setExpiration(new Date(currentTime.getTime() + this.accessTokenValidTime * 1000L))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        String refreshToekn = Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(currentTime)
                .setExpiration(new Date(currentTime.getTime() + this.refreshTokenValidTime * 1000L))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        return new JwtProvider.Tokens(accessToken, refreshToekn);
    }

    @Override
    public String createAuthCode(Long authCodeValidSeconds, Supplier<Claims> claimsSupplier) {
        Claims claims = claimsSupplier.get();
        Date currentTime = new Date();

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(currentTime)
                .setExpiration(new Date(currentTime.getTime() + authCodeValidSeconds * 1000L))
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public Tokens updateToken(JwtProvider.Tokens orgTokens, Supplier<Claims> claimsSupplier) {
        Date orgExpiration = getExpiration(orgTokens.getRefreshToken());

        Claims claims = claimsSupplier.get();
        Date currentTime = new Date();
        Date nwAccessTokenValidTime = new Date(currentTime.getTime() + this.accessTokenValidTime * 1000L);

        String accessToken = Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(currentTime)
                .setExpiration(nwAccessTokenValidTime.before(orgExpiration) ? nwAccessTokenValidTime : orgExpiration)
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();

        return new JwtProvider.Tokens(accessToken, orgTokens.getRefreshToken());
    }
}
