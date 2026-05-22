package com.xxmserver.aop;

import com.alibaba.fastjson2.JSONObject;
import com.xxmserver.domain.pojo.OperateLog;
import com.xxmserver.mapper.OperateLogMapper;
import com.xxmserver.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Map;

@Component
@Aspect
public class LogAspect {

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private OperateLogMapper operateLogMapper;

    @Around("@annotation(com.xxmserver.anno.Log)")
    public Object recordLog(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {


        //获取操作人ID
        String header = request.getHeader("Authorization");
        Map<String, Object> claims = JwtUtil.parseToken(header);
        String adminID = (String) claims.get("id");

        //获取操作类名
        String className = proceedingJoinPoint.getTarget().getClass().getName();

        //获取操作时间
        LocalDateTime now = LocalDateTime.now();

        //获取操作方法名
        String methodName = proceedingJoinPoint.getSignature().getName();

        //获取方法参数
        Object[] args = proceedingJoinPoint.getArgs();
        String methodParams = Arrays.toString(args);

        //获取操作耗时
        long operatBeginTime = System.currentTimeMillis();
        Object result = proceedingJoinPoint.proceed();
        long operatEndTime = System.currentTimeMillis();
        long costTime = operatEndTime - operatBeginTime;

        //获取操作方法返回值
        String returnValue = JSONObject.toJSONString(result);

        OperateLog operateLog = new OperateLog(null, adminID, now, className, methodName, methodParams, returnValue, costTime);
        operateLogMapper.insert(operateLog);
        return result;
    }
}
