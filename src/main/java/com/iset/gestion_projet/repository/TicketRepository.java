package com.iset.gestion_projet.repository;

import com.iset.gestion_projet.entity.Statut;
import com.iset.gestion_projet.entity.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.createdBy WHERE t.statut = :statut")
    List<Ticket> findByStatut(@Param("statut") Statut statut);

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.createdBy WHERE t.createdBy.id = :userId")
    List<Ticket> findByCreatedById(@Param("userId") Long userId);

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.createdBy")
    List<Ticket> findAllWithUser();

    @Query("SELECT t FROM Ticket t LEFT JOIN FETCH t.createdBy WHERE t.id = :id")
    Optional<Ticket> findByIdWithUser(@Param("id") Long id);
}