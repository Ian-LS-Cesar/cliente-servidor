package com.unifor.br.server_primary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ServerPrimaryApplication {

	public static void main(String[] args) {
		SpringApplication.run(ServerPrimaryApplication.class, args);
	}

}
