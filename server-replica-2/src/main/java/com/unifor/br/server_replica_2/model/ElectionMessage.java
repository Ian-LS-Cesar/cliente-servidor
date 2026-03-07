package com.unifor.br.server_replica_2.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ElectionMessage {

    private int senderId;

    private String senderUrl;

    private String type;
}

