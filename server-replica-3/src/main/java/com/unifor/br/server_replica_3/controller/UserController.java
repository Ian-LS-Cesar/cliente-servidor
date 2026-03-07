package com.unifor.br.server_replica_3.controller;

import com.unifor.br.server_replica_3.config.ServerConfig;
import com.unifor.br.server_replica_3.model.User;
import com.unifor.br.server_replica_3.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ServerConfig serverConfig;

    @PostMapping
    public ResponseEntity<?> create (@RequestBody User user) throws IOException {
        if (!serverConfig.isPrimary()){
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Este servidor não é primário. Primário atual: " + serverConfig.getPrimaryUrl());
        }
        return ResponseEntity.ok(userService.save(user));
    }

    @GetMapping
    public List<User> list() throws IOException {
        return userService.findAll();
    }
}
