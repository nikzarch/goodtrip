package ru.goodtrip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GoodtripApplication {

    public static void main(String[] args) {
        SpringApplication.run(GoodtripApplication.class, args);
    }
}
