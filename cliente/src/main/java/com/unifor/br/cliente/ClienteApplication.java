package com.unifor.br.cliente;

import com.unifor.br.cliente.model.User;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.Scanner;

@SpringBootApplication
public class ClienteApplication {

	private static final String[] SERVIDORES = {
			"http://localhost:8080",
			"http://localhost:8081",
			"http://localhost:8082",
			"http://localhost:8083"
	};

	private static final int TENTATIVAS_ESPERA = 15;
	private static final int INTERVALO_ESPERA_MS = 3000;

	public static void main(String[] args) {
		SpringApplication.run(ClienteApplication.class, args);

		RestTemplate restTemplate = new RestTemplate();
		Scanner scanner = new Scanner(System.in);

		String primarioUrl = aguardarServidorDisponivel(restTemplate);

		if (primarioUrl == null) {
			System.out.println("Nenhum servidor disponível no momento. Tente novamente mais tarde.");
			scanner.close();
			return;
		}

		System.out.println("Conectado ao servidor com sucesso!");

		boolean rodando = true;
		while (rodando) {
			System.out.println("\n=== Menu ===");
			System.out.println("1 - Cadastrar usuário");
			System.out.println("2 - Listar usuários");
			System.out.println("0 - Sair");
			System.out.print("Escolha: ");

			String opcao = scanner.nextLine().trim();

			switch (opcao) {
				case "1":
					primarioUrl = garantirServidorDisponivel(restTemplate, primarioUrl);
					if (primarioUrl != null) {
						cadastrarUsuario(restTemplate, scanner, primarioUrl);
					} else {
						System.out.println("Servidor indisponível. Tente novamente mais tarde.");
					}
					break;
				case "2":
					primarioUrl = garantirServidorDisponivel(restTemplate, primarioUrl);
					if (primarioUrl != null) {
						listarUsuarios(restTemplate, primarioUrl);
					} else {
						System.out.println("Servidor indisponível. Tente novamente mais tarde.");
					}
					break;
				case "0":
					rodando = false;
					System.out.println("Encerrando...");
					break;
				default:
					System.out.println("Opção inválida.");
			}
		}

		scanner.close();
	}

	/**
	 * Garante que há um servidor disponível antes de executar uma ação.
	 * Caso o servidor atual esteja offline, aguarda em segundo plano até outro ficar disponível.
	 */
	private static String garantirServidorDisponivel(RestTemplate restTemplate, String servidorAtual) {
		if (isServidorAtivo(restTemplate, servidorAtual)) {
			return servidorAtual;
		}

		System.out.println("Servidor temporariamente indisponível. Aguardando...");

		for (int i = 1; i <= TENTATIVAS_ESPERA; i++) {
			try {
				Thread.sleep(INTERVALO_ESPERA_MS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}

			System.out.print(".");
			String novoServidor = descobrirPrimario(restTemplate);
			if (novoServidor != null) {
				System.out.println("\nServidor disponível. Continuando...");
				return novoServidor;
			}
		}

		System.out.println("\nServidor continua indisponível.");
		return null;
	}

	/**
	 * Aguarda um servidor estar disponível na inicialização.
	 */
	private static String aguardarServidorDisponivel(RestTemplate restTemplate) {
		System.out.println("Conectando ao servidor...");
		String url = descobrirPrimario(restTemplate);
		if (url != null) return url;

		System.out.println("Servidor temporariamente indisponível. Aguardando...");
		for (int i = 1; i <= TENTATIVAS_ESPERA; i++) {
			try {
				Thread.sleep(INTERVALO_ESPERA_MS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			System.out.print(".");
			url = descobrirPrimario(restTemplate);
			if (url != null) {
				System.out.println();
				return url;
			}
		}
		System.out.println();
		return null;
	}

	private static boolean isServidorAtivo(RestTemplate restTemplate, String url) {
		try {
			restTemplate.getForObject(url + "/election/ping", String.class);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	private static void cadastrarUsuario(RestTemplate restTemplate, Scanner scanner, String primarioUrl) {
		System.out.print("Nome: ");
		String nome = scanner.nextLine().trim();
		System.out.print("Email: ");
		String email = scanner.nextLine().trim();

		long id = gerarProximoId(restTemplate, primarioUrl);
		User user = new User(id, nome, email);

		try {
			User criado = restTemplate.postForObject(primarioUrl + "/users", user, User.class);
			System.out.println("Usuário cadastrado com sucesso! ID: " + (criado != null ? criado.getId() : id));
		} catch (Exception e) {
			System.out.println("Erro ao cadastrar usuário. Tente novamente.");
		}
	}

	private static long gerarProximoId(RestTemplate restTemplate, String primarioUrl) {
		try {
			User[] usuarios = restTemplate.getForObject(primarioUrl + "/users", User[].class);
			if (usuarios == null || usuarios.length == 0) return 1L;
			return Arrays.stream(usuarios)
					.mapToLong(User::getId)
					.max()
					.orElse(0L) + 1;
		} catch (Exception e) {
			return System.currentTimeMillis();
		}
	}

	private static void listarUsuarios(RestTemplate restTemplate, String primarioUrl) {
		try {
			User[] usuarios = restTemplate.getForObject(primarioUrl + "/users", User[].class);
			if (usuarios == null || usuarios.length == 0) {
				System.out.println("Nenhum usuário cadastrado.");
				return;
			}
			System.out.println("\n=== Usuários ===");
			for (User u : usuarios) {
				System.out.println("ID: " + u.getId() + " | Nome: " + u.getName() + " | Email: " + u.getEmail());
			}
		} catch (Exception e) {
			System.out.println("Erro ao listar usuários.");
		}
	}

	private static String descobrirPrimario(RestTemplate restTemplate) {
		for (String url : SERVIDORES) {
			try {
				String status = restTemplate.getForObject(url + "/election/status", String.class);
				if (status != null && !status.isBlank()) {
					String ping = restTemplate.getForObject(status + "/election/ping", String.class);
					if ("Servidor primário ativo".equals(ping)) {
						return status;
					}
				}
			} catch (Exception ignored) {}
		}
		return null;
	}
}
