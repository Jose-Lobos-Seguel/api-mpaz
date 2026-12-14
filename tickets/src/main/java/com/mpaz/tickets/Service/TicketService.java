package com.mpaz.tickets.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.mpaz.tickets.Client.UsuarioClient;
import com.mpaz.tickets.DTO.TicketDTO;
import com.mpaz.tickets.DTO.UsuarioResumenDTO;
import com.mpaz.tickets.Repository.ImagenRepository;
import com.mpaz.tickets.Repository.TicketRepository;
import com.mpaz.tickets.model.Imagen;
import com.mpaz.tickets.model.Ticket;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    public static final Integer ROL_ADMINISTRADOR = 2;

    private final TicketRepository ticketRepository;
    private final ImagenRepository imagenRepository;
    private final UsuarioClient usuarioClient;

    public TicketDTO toDTO(Ticket ticket) {
        if (ticket == null) {
            return null;
        }

        TicketDTO dto = new TicketDTO();
        dto.setTicket_id(ticket.getTicket_id());
        dto.setTicket_titulo(ticket.getTicket_titulo());
        dto.setTicket_descripcion(ticket.getTicket_descripcion());
        dto.setTicket_estado(ticket.getTicket_estado());
        dto.setTicket_prioridad(ticket.getTicket_prioridad());
        dto.setTicket_ubicacion(ticket.getTicket_ubicacion());
        dto.setImagen_id(ticket.getImagen() != null ? ticket.getImagen().getImagen_id() : null);
        dto.setUsuario_id(ticket.getUsuario_id());
        return dto;
    }

    public Ticket toEntity(TicketDTO dto) {
        if (dto == null) {
            return null;
        }

        Ticket ticket = new Ticket();
        ticket.setTicket_id(dto.getTicket_id());
        ticket.setTicket_titulo(dto.getTicket_titulo());
        ticket.setTicket_descripcion(dto.getTicket_descripcion());
        ticket.setTicket_estado(dto.getTicket_estado());
        ticket.setTicket_prioridad(dto.getTicket_prioridad());
        ticket.setTicket_ubicacion(dto.getTicket_ubicacion());
        ticket.setUsuario_id(dto.getUsuario_id());

        if (dto.getImagen_id() != null) {
            Imagen imagen = imagenRepository.findById(dto.getImagen_id())
                    .orElseThrow(() -> new RuntimeException("Imagen no encontrada con id: " + dto.getImagen_id()));
            ticket.setImagen(imagen);
        }

        return ticket;
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> listar() {
        return ticketRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TicketDTO> listarPorUsuario(Integer usuarioId) {
        return ticketRepository.findByUsuarioId(usuarioId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public TicketDTO crear(TicketDTO dto) {
        if (dto.getUsuario_id() != null) {
            UsuarioResumenDTO usuario = usuarioClient.obtenerUsuarioPorId(dto.getUsuario_id());
            if (usuario == null) {
                throw new RuntimeException("Usuario no encontrado con id: " + dto.getUsuario_id());
            }
        }

        Ticket ticket = toEntity(dto);
        ticket.setTicket_id(null);
        if (ticket.getTicket_estado() == null || ticket.getTicket_estado().isBlank()) {
            ticket.setTicket_estado("Esperando revision");
        }
        Ticket guardado = ticketRepository.save(ticket);
        return toDTO(guardado);
    }

    @Transactional(readOnly = true)
    public TicketDTO obtenerPorId(Integer id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> ticketNoEncontrado(id));
        return toDTO(ticket);
    }

    @Transactional
    public TicketDTO actualizar(Integer id, TicketDTO dto) {
        Ticket ticketExistente = ticketRepository.findById(id)
                .orElseThrow(() -> ticketNoEncontrado(id));

        ticketExistente.setTicket_titulo(dto.getTicket_titulo());
        ticketExistente.setTicket_descripcion(dto.getTicket_descripcion());
        ticketExistente.setTicket_ubicacion(dto.getTicket_ubicacion());

        if (dto.getTicket_estado() != null && !dto.getTicket_estado().isBlank()) {
            ticketExistente.setTicket_estado(dto.getTicket_estado());
        }
        if (dto.getTicket_prioridad() != null) {
            ticketExistente.setTicket_prioridad(dto.getTicket_prioridad());
        }
        if (dto.getImagen_id() != null) {
            Imagen imagen = imagenRepository.findById(dto.getImagen_id())
                    .orElseThrow(() -> new RuntimeException("Imagen no encontrada con id: " + dto.getImagen_id()));
            ticketExistente.setImagen(imagen);
        }
        if (dto.getUsuario_id() != null) {
            UsuarioResumenDTO usuario = usuarioClient.obtenerUsuarioPorId(dto.getUsuario_id());
            if (usuario == null) {
                throw new RuntimeException("Usuario no encontrado con id: " + dto.getUsuario_id());
            }
            ticketExistente.setUsuario_id(dto.getUsuario_id());
        }

        Ticket actualizado = ticketRepository.save(ticketExistente);
        return toDTO(actualizado);
    }

    @Transactional
    public void eliminar(Integer id, Integer usuarioSolicitanteId) {
        verificarAdministrador(usuarioSolicitanteId);

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> ticketNoEncontrado(id));
        Imagen imagen = ticket.getImagen();

        ticketRepository.delete(ticket);
        if (imagen != null) {
            imagenRepository.delete(imagen);
        }
    }

    private void verificarAdministrador(Integer usuarioId) {
        UsuarioResumenDTO usuario;
        try {
            usuario = usuarioClient.obtenerUsuarioPorId(usuarioId);
        } catch (RestClientResponseException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuario no autorizado");
        }
        if (usuario == null || !ROL_ADMINISTRADOR.equals(usuario.getRol_Id())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo un administrador puede eliminar tickets");
        }
    }

    private ResponseStatusException ticketNoEncontrado(Integer id) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket no encontrado con id: " + id);
    }
}