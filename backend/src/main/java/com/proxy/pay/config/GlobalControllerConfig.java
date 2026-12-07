// package com.proxy.pay.config;

// import java.util.Map;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.method.HandlerTypePredicate;
// import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

// @Configuration
// public class GlobalControllerConfig {

//     @Bean
//     public RequestMappingHandlerMapping requestMappingHandlerMapping() {
//         RequestMappingHandlerMapping handlerMapping = new RequestMappingHandlerMapping();

//          handlerMapping.setPathPrefixes(
//             Map.of(
//                 "/api", HandlerTypePredicate.forAnyHandlerType() // All controllers
//             )
//         );
//         return handlerMapping;
//     }
// }
