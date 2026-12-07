// package com.proxy.pay.swagger;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import springfox.documentation.builders.ApiInfoBuilder;
// import springfox.documentation.builders.RequestHandlerSelectors;
// import springfox.documentation.service.ApiInfo;
// import springfox.documentation.service.Contact;
// import springfox.documentation.spi.DocumentationType;
// import springfox.documentation.spring.web.plugins.Docket;

// @Configuration
// //@EnableSwagger2
// public class SwaggerConfiguration {

                                 
//     // @Bean
//     // public Docket api() { 
//     //     return new Docket(DocumentationType.SWAGGER_2)  
//     //       .select()                                  
//     //       .apis(RequestHandlerSelectors.any())              
//     //       .paths(PathSelectors.any())                          
//     //       .build();                                           
//     // }


//     @Bean
//     public Docket cloneApi() {
//         return new Docket(DocumentationType.SWAGGER_2)
//                 .select()
//                 .apis(RequestHandlerSelectors.any())
//                 .build()
//                 .apiInfo(getInfoApi());

//     }

//     private ApiInfo getInfoApi() {
//         return new ApiInfoBuilder()
//                 .title("Api Products")
//                 .version("version: 0.0.1")
//                 .description("offre une information sur le microservice ms-inscription")
//                 .contact(new Contact("Zied Ben ROMDHANE", "", "noreply@example.com"))
//                 .license("licence: 0.0.1")
//                 .build();
//     }
// }

