package com.makumar.iep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class IepApplication {

    public static void main(String[] args) {
        SpringApplication.run(IepApplication.class, args);
    }
}
