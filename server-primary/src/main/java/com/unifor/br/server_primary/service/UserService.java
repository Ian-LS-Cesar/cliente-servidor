package com.unifor.br.server_primary.service;

import com.unifor.br.server_primary.config.ServerConfig;
import com.unifor.br.server_primary.model.User;
import com.unifor.br.server_primary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;
    private final ServerConfig serverConfig;
    private final RestTemplate restTemplate = new RestTemplate();


    public User save(User user) throws IOException {

        repository.save(user);
        log.info("Usuário {} salvo no servidor primário", user.getId());
        // Envia para replica
        for (String replicaUrl : serverConfig.getReplicaUrls()){
            try {
                restTemplate.postForObject(replicaUrl + "/replica/users", user, User.class);
                log.info("Usuário {} enviado para réplica {}", user.getId(), replicaUrl);
            } catch (Exception e) {
                log.warn("Falha ao replicar para {}: Erro: {}", replicaUrl, e.getMessage());
            }
        }
        return user;
    }

    public List<User> findAll() throws IOException {
        return repository.findAll();
    }
}
