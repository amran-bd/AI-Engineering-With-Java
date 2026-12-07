package com.amran.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SpringAiRagLangchain4jServiceDemo {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiRagLangchain4jServiceDemo.class, args);
    }

}
