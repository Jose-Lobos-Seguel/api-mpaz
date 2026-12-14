package com.mpaz.tickets.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpaz.tickets.DTO.TicketDTO;
import com.mpaz.tickets.Service.TicketService;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public ResponseEntity<List<TicketDTO>> listar() {
        return ResponseEntity.ok(ticketService.listar());
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<TicketDTO>> listarPorUsuario(@PathVariable Integer usuarioId) {
        return ResponseEntity.ok(ticketService.listarPorUsuario(usuarioId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TicketDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(ticketService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<TicketDTO> crear(@Valid @RequestBody TicketDTO dto) {
        TicketDTO creado = ticketService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TicketDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody TicketDTO dto) {
        return ResponseEntity.ok(ticketService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Integer id,
            @RequestHeader("X-Usuario-Id") Integer usuarioId) {
        ticketService.eliminar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}