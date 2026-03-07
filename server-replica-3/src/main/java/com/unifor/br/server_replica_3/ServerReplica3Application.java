package com.unifor.br.server_replica_3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ServerReplica3Application {

	public static void main(String[] args) {
		SpringApplication.run(ServerReplica3Application.class, args);
	}

}
