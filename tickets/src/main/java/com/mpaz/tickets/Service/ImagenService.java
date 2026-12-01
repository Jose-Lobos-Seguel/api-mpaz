package com.mpaz.tickets.Service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mpaz.tickets.DTO.ImagenDTO;
import com.mpaz.tickets.Repository.ImagenRepository;
import com.mpaz.tickets.Repository.TicketRepository;
import com.mpaz.tickets.model.Imagen;
import com.mpaz.tickets.model.Ticket;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ImagenService {

    private final ImagenRepository imagenRepository;
    private final TicketRepository ticketRepository;

    public ImagenDTO toDTO(Imagen imagen) {
        if (imagen == null) {
            return null;
        }

        ImagenDTO dto = new ImagenDTO();
        dto.setImagen_id(imagen.getImagen_id());
        dto.setImagen_url(imagen.getImagen_url());
        dto.setTicket_id(imagen.getTicket() != null ? imagen.getTicket().getTicket_id() : null);
        return dto;
    }

    public Imagen toEntity(ImagenDTO dto) {
        if (dto == null) {
            return null;
        }

        Imagen imagen = new Imagen();
        imagen.setImagen_id(dto.getImagen_id());
        imagen.setImagen_url(dto.getImagen_url());

        if (dto.getTicket_id() != null) {
            Ticket ticket = ticketRepository.findById(dto.getTicket_id())
                    .orElseThrow(() -> new RuntimeException("Ticket no encontrado con id: " + dto.getTicket_id()));
            imagen.setTicket(ticket);
            ticket.setImagen(imagen);
        }

        return imagen;
    }

    @Transactional(readOnly = true)
    public List<ImagenDTO> listar() {
        return imagenRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ImagenDTO crear(ImagenDTO dto) {
        Imagen imagen = toEntity(dto);
        imagen.setImagen_id(null);
        Imagen guardada = imagenRepository.save(imagen);
        return toDTO(guardada);
    }

    @Transactional(readOnly = true)
    public ImagenDTO obtenerPorId(Integer id) {
        Imagen imagen = imagenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con id: " + id));
        return toDTO(imagen);
    }

    @Transactional
    public ImagenDTO actualizar(Integer id, ImagenDTO dto) {
        Imagen imagenExistente = imagenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Imagen no encontrada con id: " + id));

        imagenExistente.setImagen_url(dto.getImagen_url());

        if (dto.getTicket_id() != null) {
            Ticket ticket = ticketRepository.findById(dto.getTicket_id())
                    .orElseThrow(() -> new RuntimeException("Ticket no encontrado con id: " + dto.getTicket_id()));
            imagenExistente.setTicket(ticket);
            ticket.setImagen(imagenExistente);
        }

        Imagen actualizada = imagenRepository.save(imagenExistente);
        return toDTO(actualizada);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!imagenRepository.existsById(id)) {
            throw new RuntimeException("Imagen no encontrada con id: " + id);
        }
        imagenRepository.deleteById(id);
    }
}