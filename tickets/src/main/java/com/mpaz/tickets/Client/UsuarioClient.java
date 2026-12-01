package com.mpaz.tickets.Client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.mpaz.tickets.DTO.UsuarioResumenDTO;

@Component
public class UsuarioClient {

    private final RestClient restClient;

    public UsuarioClient(
            RestClient.Builder builder,
            @Value("${app.users-service.url}") String usersServiceUrl) {
        this.restClient = builder
                .baseUrl(usersServiceUrl)
                .build();
    }

    public UsuarioResumenDTO obtenerUsuarioPorId(Integer usuarioId) {
        return restClient.get()
                .uri("/api/usuarios/{id}", usuarioId)
                .retrieve()
                .body(UsuarioResumenDTO.class);
    }
}