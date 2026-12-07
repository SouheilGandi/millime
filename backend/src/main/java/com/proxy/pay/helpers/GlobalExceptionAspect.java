// package com.proxy.pay.helpers;

// import org.aspectj.lang.ProceedingJoinPoint;
// import org.aspectj.lang.annotation.Around;
// import org.aspectj.lang.annotation.Aspect;
// import org.springframework.stereotype.Component;
// import lombok.extern.slf4j.Slf4j;

// @Aspect
// @Component
// @Slf4j
// public class GlobalExceptionAspect {

//     // Adjust the pointcut expression to match the packages you want to intercept
//     @Around("execution(* com.proxy.pay..*(..))")
//     public Object handleException(ProceedingJoinPoint joinPoint) throws Throwable {
//         try {
//             // Proceed with the original method call
//             return joinPoint.proceed();
//         } catch (Exception ex) {
//             // Log the exception
//           //  log.error("Exception in method: {} with message: {}", joinPoint.getSignature(), ex.getMessage(), ex);
            
//             // Return a default fallback response or null, depending on the method’s return type
//             return getFallbackResponse(joinPoint);
//         }
//     }

//     private Object getFallbackResponse(ProceedingJoinPoint joinPoint) {
//         // Determine the return type of the intercepted method
//         Class<?> returnType = ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature()).getReturnType();

//         // Example fallback handling for common return types (adjust as needed):
//         if (returnType == String.class) {
//             return "An error occurred. Please try again later.";
//         } else if (returnType == Void.TYPE) {
//             return null;
//         } else if (Number.class.isAssignableFrom(returnType)) {
//             return 0;  // Example fallback for numerical return types
//         }
        
//         // Default fallback (returns null for any non-void method)
//         return null;
//     }
// }
