package com.xxmserver.aop;


import com.xxmserver.common.api.Result;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class TimeAspect {

    @Around("execution(* com.xxmserver.controller.*.*(..))")
    public Object recordTime(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = proceedingJoinPoint.proceed();
        long end = System.currentTimeMillis();
        long timeCost = end - start;

        if (result instanceof Result) {
            Result<?> resultObj = (Result<?>) result;
            resultObj.setTimeCost(timeCost); // ✅ 现在是 Long 类型
        }

//        System.out.println("耗时：" + timeCost + "ms");
        return result;
    }
}
