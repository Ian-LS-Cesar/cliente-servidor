package com.unifor.br.server_replica_2.controller;

import com.unifor.br.server_replica_2.config.ServerConfig;
import com.unifor.br.server_replica_2.model.ElectionMessage;
import com.unifor.br.server_replica_2.service.ElectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/election")
public class ElectionController {

    private final ElectionService electionService;
    private final ServerConfig serverConfig;

    public ElectionController(ElectionService electionService, ServerConfig serverConfig) {
        this.electionService = electionService;
        this.serverConfig = serverConfig;
    }

    @PostMapping("/message")
    public ResponseEntity<String> receiveElectionMessage(@RequestBody ElectionMessage message) {
        electionService.processMessage(message);
        return ResponseEntity.ok("Mensagem recebida");
    }

    @GetMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("Servidor primário ativo");
    }

    @GetMapping("/status")
    public ResponseEntity<String> status() {
        return ResponseEntity.ok(serverConfig.getPrimaryUrl());
    }
}
