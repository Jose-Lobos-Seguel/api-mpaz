package com.mpaz.tickets.Client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.mpaz.tickets.DTO.UsuarioResumenDTO;

@Component
public class UsuarioClient {

    private final RestClient restClient;

    public UsuarioClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("http://usuarios-service")
                .build();
    }

    public UsuarioResumenDTO obtenerUsuarioPorId(Integer usuarioId) {
        try {
            return restClient.get()
                    .uri("/api/usuarios/{id}", usuarioId)
                    .retrieve()
                    .body(UsuarioResumenDTO.class);
        } catch (RestClientResponseException ex) {
            throw new RuntimeException(
                    "Error al consultar usuarios-service para id " + usuarioId + ": " + ex.getStatusCode(),
                    ex
            );
        }
    }
}