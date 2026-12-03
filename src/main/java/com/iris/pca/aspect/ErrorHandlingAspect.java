package com.iris.pca.aspect;

import org.apache.commons.math3.linear.RealMatrix;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.StringJoiner;

@Aspect
@Component
@Order(2)
public class ErrorHandlingAspect {
    private static final Logger log = LoggerFactory.getLogger(ErrorHandlingAspect.class);

    @AfterThrowing(pointcut = "execution(* com.iris.pca.service..*(..))", throwing = "ex")
    public void handleServiceException(JoinPoint joinPoint, Throwable ex) {
        String methodName = joinPoint.getSignature().getDeclaringType().getSimpleName()
                + "." + joinPoint.getSignature().getName();

        log.error("========================================================================");
        log.error("[AOP-ERROR] HATA YAKALANDI!");
        log.error("[AOP-ERROR] Metot      : {}", methodName);
        log.error("[AOP-ERROR] Hata Tipi  : {}", ex.getClass().getSimpleName());
        log.error("[AOP-ERROR] Mesaj      : {}", ex.getMessage());
        log.error("[AOP-ERROR] Argumanlar : {}", summarizeArgs(joinPoint.getArgs()));
        log.error("========================================================================");
    }

    private String summarizeArgs(Object[] args) {
        StringJoiner sj = new StringJoiner(", ", "[", "]");
        for (Object arg : args) {
            if (arg == null) {
                sj.add("null");
            } else if (arg instanceof RealMatrix m) {
                sj.add("RealMatrix(" + m.getRowDimension() + "x" + m.getColumnDimension() + ")");
            } else if (arg instanceof List<?> list) {
                sj.add("List(size=" + list.size() + ")");
            } else if (arg instanceof String || arg instanceof Number || arg instanceof Boolean) {
                sj.add(String.valueOf(arg));
            } else {
                sj.add(arg.getClass().getSimpleName());
            }
        }
        return sj.toString();
    }
}
