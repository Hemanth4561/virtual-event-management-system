package com.ve.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerVeApplication {

	public static void main(String[] args) {
		SpringApplication.run(EurekaServerVeApplication.class, args);
	}

}
