package com.mpaz.tickets.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mpaz.tickets.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    List<Ticket> findByUsuarioId(Integer usuarioId);
}
