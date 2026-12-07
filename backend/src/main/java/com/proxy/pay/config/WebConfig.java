package com.proxy.pay.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    // In Spring Framework 6.0, trailing slash matching is enabled by default
    // No additional configuration needed for trailing slash support
}
