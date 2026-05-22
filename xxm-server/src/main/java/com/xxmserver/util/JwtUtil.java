package com.xxmserver.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
@Component
public class JwtUtil {

    @Value("${jwt.key}")
    private  String key;

    @Value("${jwt.expire-time}")
    private  long expireTime;

    @Value("${jwt.claim-key}")
    private  String claimKey;

    // 用于静态访问的变量
    private static JwtUtil jwtUtil;

    @PostConstruct
    public void init() {
        jwtUtil = this;
    }

//    private static final String KEY = "xxmWallpaper";
	
	//接收业务数据,生成token并返回
    public static String genToken(Map<String, Object> claims) {
        return JWT.create()
                .withClaim(jwtUtil.claimKey, claims)
                .withExpiresAt(new Date(System.currentTimeMillis() + jwtUtil.expireTime))
                .sign(Algorithm.HMAC256(jwtUtil.key));
    }

	//接收token,验证token,并返回业务数据
    public static Map<String, Object> parseToken(String token) {
        return JWT.require(Algorithm.HMAC256(jwtUtil.key))
                .build()
                .verify(token)
                .getClaim(jwtUtil.claimKey)
                .asMap();
    }

}
