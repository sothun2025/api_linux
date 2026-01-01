package com.setec.config;

import java.io.File;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class MyConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadDir = new File("myApp/static").getAbsolutePath() + File.separator;

        registry.addResourceHandler("/static/**")
                .addResourceLocations("file:" + uploadDir);
    }
}
