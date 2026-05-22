package com.xxmserver.interceptors;

import com.xxmserver.util.JwtUtil;
import com.xxmserver.util.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
public class LoginInterceptor implements HandlerInterceptor {
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        //获取令牌
        String token = request.getHeader("Authorization");

        //解析令牌
        try {
            //从redis中获取相同的token
            ValueOperations<String, String> operations = redisTemplate.opsForValue();
            String redisToken = operations.get(token);
            if (redisToken==null){
                throw new RuntimeException();
            }

            //放入ThreadLocal中
            Map<String, Object> claim = JwtUtil.parseToken(token);
            ThreadLocalUtil.set(claim);
            return true;
        } catch (Exception e) {
//            response.setStatus(401);
            // 设置状态码
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); //401

            // 构建错误响应体
            String errorMessage = "{\"code\": 401, \"message\": \"登录过期，请重新登录\"}";

            // 设置响应内容类型和字符编码
            response.setContentType("application/json;charset=UTF-8");

            // 返回错误信息
            response.getWriter().write(errorMessage);
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        ThreadLocalUtil.remove();
    }
}
