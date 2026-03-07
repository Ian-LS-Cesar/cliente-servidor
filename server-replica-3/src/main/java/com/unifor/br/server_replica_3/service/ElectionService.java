package com.unifor.br.server_replica_3.service;

import com.unifor.br.server_replica_3.config.ServerConfig;
import com.unifor.br.server_replica_3.model.ElectionMessage;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@RequiredArgsConstructor
public class ElectionService {

    private final ServerConfig serverConfig;

    private final RestTemplate restTemplate = new RestTemplate();

    private final AtomicBoolean electionInProgress = new AtomicBoolean(false);

    private List<String> allServerUrls;

    @PostConstruct
    public void init() {
        this.allServerUrls = serverConfig.getReplicaUrls()
                .stream()
                .filter(url -> !url.equals(serverConfig.getSelfUrl()))
                .collect(java.util.stream.Collectors.toList());
        log.info("URLs para eleição inicializadas: {}", allServerUrls);
    }

    public void startElection(){
        if (!electionInProgress.compareAndSet(false, true)){
            log.info("Eleição em andamento, ignorando nova solicitação");
            return;
        }

        log.info("Servidor {} iniciando eleição...", serverConfig.getServerId());

        boolean alguemComIdMaiorRespondeu = false;

        for (String url : allServerUrls) {
            // Extrai o ID do servidor a partir da porta (convenção do projeto)
            int urlPort = extrairPorta(url);
            int myId = serverConfig.getServerId();

            // No algoritmo Bully, só envia ELECTION para IDs maiores
            // Como ID == (porta - 8080), podemos comparar portas
            if (urlPort <= 8080 + myId) continue; // pula IDs menores ou iguais

            try {
                ElectionMessage mensagem = new ElectionMessage(
                        serverConfig.getServerId(),
                        serverConfig.getSelfUrl(),
                        "ELECTION"
                );
                restTemplate.postForObject(url + "/election/message", mensagem, String.class);
                alguemComIdMaiorRespondeu = true;
                log.info("Servidor {} (ID maior) respondeu à eleição", url);
            } catch (Exception e) {
                log.warn("Servidor {} não respondeu à eleição", url);
            }
        }

        if (!alguemComIdMaiorRespondeu){
            declararseCoordinator();
        } else {
            // Aguarda receber COORDINATOR de alguém com ID maior
            log.info("Aguardando COORDINATOR de servidor com ID maior...");
            electionInProgress.set(false);
        }
    }

    private int extrairPorta(String url) {
        try {
            return Integer.parseInt(url.replaceAll(".*:(\\d+)$", "$1"));
        } catch (Exception e) {
            return 0;
        }
    }


    public void processMessage(ElectionMessage mensagem){
        log.info("Mensagem recebida: tipo={}, remetente={}",
                mensagem.getType(), mensagem.getSenderId());

        switch (mensagem.getType()){
            case "ELECTION":

                if (serverConfig.getServerId() > mensagem.getSenderId()){
                    log.info("Meu ID ({}) é maior. Respondendo OK e iniciando minha eleição", serverConfig.getServerId());

                    try {
                        ElectionMessage ok = new ElectionMessage(
                                serverConfig.getServerId(),
                                serverConfig.getSelfUrl(),
                                "OK"
                        );
                        restTemplate.postForObject(
                                mensagem.getSenderUrl() + "/election/message", ok, String.class);

                    } catch (Exception e){
                        log.warn("Não consegui responder OK para {}", mensagem.getSenderUrl());
                    }
                    startElection();
                }
                break;
            case "COORDINATOR":
                log.info("Novo primário eleito: {} (ID: {}", mensagem.getSenderId(), mensagem.getSenderId());

                serverConfig.setPrimaryUrl(mensagem.getSenderUrl());
                serverConfig.setPrimary(false);
                electionInProgress.set(false);
                break;
            case "OK":
                log.info("Recebi OK de servidor com ID maior ({}). Encerrando minha eleição.", mensagem.getSenderId());
                electionInProgress.set(false);
                break;
            default:
                log.warn("Tipo de mensagem desconhecido: {}", mensagem.getType());
        }
    }

    private void declararseCoordinator(){
        log.info("Servidor {} se declara o novo COORDINATOR (Primário)!", serverConfig.getServerId());
        serverConfig.setPrimary(true);
        serverConfig.setPrimaryUrl(serverConfig.getSelfUrl());

        ElectionMessage coordMessage = new ElectionMessage(
                serverConfig.getServerId(),
                serverConfig.getSelfUrl(),
                "COORDINATOR"
        );

        for (String url : allServerUrls) {
            try {
                restTemplate.postForObject(url + "/election/message", coordMessage, String.class);
                log.info("Servidor {} notificado do novo primário", url);
            } catch (Exception e) {
                log.warn("Não consegui notificar {} sobre o novo primário", url);
            }
        }
    }

    public void setAllServerUrls(List<String> urls){
        this.allServerUrls = urls;
    }

}

