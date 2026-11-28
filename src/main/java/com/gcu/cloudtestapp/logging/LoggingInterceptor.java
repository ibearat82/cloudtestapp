package com.gcu.cloudtestapp.logging;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Logging interceptor (interceptor design pattern, built with Spring AOP).
 *
 * Instead of writing "entering" and "exiting" log lines by hand in every method,
 * this one class wraps every public method in the controller and service packages and logs:
 *   - INFO  on method entry, with the arguments
 *   - INFO  on method exit, with how long the method took
 *   - ERROR on any exception, with the full stack trace (the exception is then re-thrown)
 *
 * Each line is written with the logger of the class being called, so the log shows
 * the real class name, and the message shows Class.method(). The date/time stamp and
 * log level come from the pattern in log4j2-spring.xml.
 */
@Aspect
@Component
public class LoggingInterceptor {

    @Pointcut("within(com.gcu.cloudtestapp.controller..*) || within(com.gcu.cloudtestapp.service..*)")
    public void applicationMethods() {
    }

    @Around("applicationMethods()")
    public Object logMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        Class<?> targetClass = joinPoint.getSignature().getDeclaringType();
        Logger logger = LoggerFactory.getLogger(targetClass);
        String method = targetClass.getSimpleName() + "." + joinPoint.getSignature().getName() + "()";

        logger.info("ENTER {} args={}", method, describeArgs(joinPoint.getArgs()));
        long start = System.currentTimeMillis();
        try {
            Object result = joinPoint.proceed();
            logger.info("EXIT  {} time={}ms", method, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable ex) {
            logger.error("ERROR {} exception={} message={}", method,
                    ex.getClass().getSimpleName(), ex.getMessage(), ex);
            throw ex;
        }
    }

    /**
     * Turns the method arguments into short text. Spring framework objects such as
     * Model, BindingResult and RedirectAttributes are shown by type only, so the log
     * does not fill up with whole pages of data.
     */
    private String describeArgs(Object[] args) {
        return Arrays.stream(args)
                .map(arg -> {
                    if (arg == null) {
                        return "null";
                    }
                    if (arg.getClass().getName().startsWith("org.springframework.")) {
                        return arg.getClass().getSimpleName();
                    }
                    return String.valueOf(arg);
                })
                .collect(Collectors.joining(", ", "[", "]"));
    }
}
