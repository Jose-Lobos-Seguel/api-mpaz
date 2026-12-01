package com.mpaz.tickets.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.mpaz.tickets.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {
    @Query("SELECT t FROM Ticket t WHERE t.usuario_id = :usuarioId")
    List<Ticket> findByUsuarioId(@Param("usuarioId") Integer usuarioId);
}
