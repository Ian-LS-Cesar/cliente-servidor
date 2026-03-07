package com.unifor.br.server_replica_3.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Getter
@Setter
@Component
public class ServerConfig {
    @Value("${server.id}")
    private int serverId;

    @Value("${server.self.url}")
    private String selfUrl;

    @Value("${primary.url}")
    private String primaryUrl;

    @Value("${replica.urls}")
    private String replicaUrlsRaw;

    public List<String> getReplicaUrls() {
        return Arrays.asList(replicaUrlsRaw.split(","));
    }

    private boolean isPrimary = false;

    private boolean electionInProgress = false;
}
