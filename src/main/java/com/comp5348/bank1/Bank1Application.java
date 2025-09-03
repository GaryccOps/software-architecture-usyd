package com.comp5348.bank1;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@PropertySource("classpath:application-bank1.properties")
@SpringBootApplication(scanBasePackages = "com.comp5348.bank")
@EnableJpaRepositories(basePackages = "com.comp5348.bank")
@EntityScan("com.comp5348.bank")
public class Bank1Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Bank1Application.class)
                .web(WebApplicationType.NONE)
                .run(args);
    }

}
