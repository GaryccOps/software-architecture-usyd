package com.comp5348.bank2;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.PropertySource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@PropertySource("classpath:application-bank2.properties")
@SpringBootApplication(scanBasePackages = "com.comp5348.bank")
@EnableJpaRepositories(basePackages = "com.comp5348.bank")
@EntityScan("com.comp5348.bank")
public class Bank2Application {

	public static void main(String[] args) {
		new SpringApplicationBuilder(Bank2Application.class)
				.web(WebApplicationType.NONE)
				.run(args);
	}

}
