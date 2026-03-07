package com.unifor.br.server_replica_3.service;

import com.unifor.br.server_replica_3.config.ServerConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class HeartbeatService {

    private final ServerConfig serverConfig;
    private final ElectionService electionService;
    private final RestTemplate restTemplate = new RestTemplate();

    private int falhasConsecutivas = 0;
    private static final int LIMITE_FALHAS = 3;

    @Scheduled(fixedDelay = 5000)
    public void verificarPrimario(){
        if (serverConfig.isPrimary()){
            log.debug("Servidor primário, pulando verificação de heartbeat");
            return;
        }

        String primaryUrl = serverConfig.getPrimaryUrl();

        try {
            String resposta = restTemplate.getForObject(
                    primaryUrl + "/election/ping", String.class);

            if ("Servidor primário ativo".equals(resposta)){
                falhasConsecutivas = 0;
                log.debug("Primário em {} está respondendo.", primaryUrl);
            }
        } catch (Exception e){
            falhasConsecutivas++;
            log.warn("Primário em {} não respondeu. Falha {}/{}",
                    primaryUrl, falhasConsecutivas, LIMITE_FALHAS);

            if (falhasConsecutivas >= LIMITE_FALHAS){
                log.error("Primário considerado OFFLINE após {} falhas consecutivas. Iniciando eleição...",
                        LIMITE_FALHAS);
                falhasConsecutivas = 0;
                electionService.startElection();
            }
        }

    }
}
