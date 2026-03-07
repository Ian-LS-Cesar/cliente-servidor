package com.unifor.br.server_replica_2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ServerReplica2Application {

	public static void main(String[] args) {
		SpringApplication.run(ServerReplica2Application.class, args);
	}

}
