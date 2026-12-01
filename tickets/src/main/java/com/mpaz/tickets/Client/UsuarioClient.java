package com.mpaz.tickets.Client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.mpaz.tickets.DTO.UsuarioResumenDTO;

@Component
public class UsuarioClient {

    private final RestClient restClient;

    public UsuarioClient(
            RestClient.Builder builder,
            @Value("${users.service.url:http://localhost:8081}") String usersServiceUrl
    ) {
        this.restClient = builder
                .baseUrl(usersServiceUrl)
                .build();
    }

    public UsuarioResumenDTO obtenerUsuarioPorId(Integer usuarioId) {
        try {
            return restClient.get()
                    .uri("/api/usuarios/{id}", usuarioId)
                    .retrieve()
                    .body(UsuarioResumenDTO.class);
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return null;
            }
            throw new RuntimeException(
                    "Error al consultar users para id " + usuarioId + ": " + ex.getStatusCode(),
                    ex
            );
        }
    }
}