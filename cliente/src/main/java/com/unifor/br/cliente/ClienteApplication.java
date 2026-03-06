package com.unifor.br.cliente;

import com.unifor.br.cliente.model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;


@SpringBootApplication
public class ClienteApplication {

	public static void main(String[] args) {

		SpringApplication.run(ClienteApplication.class, args);

		String url = "http://localhost:8080/users";

		RestTemplate restTemplate = new RestTemplate();
		/*
		String json = """
				"{
				"id": 1,
				"name": "Ian",
				"email": "ian@gmail.com"
				}""";
		*/
		User usuario = new User(1L, "Ian", "ian@gmail.com");
		restTemplate.postForObject(url, usuario, String.class);
		System.out.println("Usuário enviado com sucesso...");
	}
}
