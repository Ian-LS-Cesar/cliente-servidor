package com.unifor.br.server_replica_2.service;

import com.unifor.br.server_replica_2.config.ServerConfig;
import com.unifor.br.server_replica_2.model.User;
import com.unifor.br.server_replica_2.repository.UserRepositoryReplica;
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

    private final UserRepositoryReplica repository;
    private final ServerConfig serverConfig;
    private final RestTemplate restTemplate = new RestTemplate();

    public User save(User user) throws IOException {
        repository.save(user);
        log.info("Usuário {} salvo localmente", user.getId());

        if (serverConfig.isPrimary()){
            for (String replicaUrl : serverConfig.getReplicaUrls()){

                if (replicaUrl.equals(serverConfig.getSelfUrl())) continue;

                try {
                    restTemplate.postForObject(
                            replicaUrl + "/replica/users", user, User.class
                    );
                    log.info("Usuário {} replicado para {}", user.getId(), replicaUrl);
                } catch (Exception e) {
                    log.warn("Falha ao replicar usuário para {}: {}", replicaUrl, e.getMessage());
                }
            }
        }
        return user;
    }

    public List<User> findAll() throws IOException {
        return repository.findAll();
    }

}
