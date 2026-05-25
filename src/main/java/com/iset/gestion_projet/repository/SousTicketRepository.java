package com.iset.gestion_projet.repository;

import com.iset.gestion_projet.entity.SousTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface SousTicketRepository extends JpaRepository<SousTicket, Long> {

    @Query("SELECT st FROM SousTicket st JOIN FETCH st.ticket WHERE st.ticket.id = :ticketId")
    List<SousTicket> findByTicketId(@Param("ticketId") Long ticketId);

    @Query("SELECT st FROM SousTicket st JOIN FETCH st.ticket WHERE st.systeme = :systeme")
    List<SousTicket> findBySysteme(@Param("systeme") String systeme);

    @Query("SELECT CASE WHEN COUNT(st) > 0 THEN true ELSE false END " +
            "FROM SousTicket st WHERE st.ticket.id = :ticketId AND st.systeme = :systeme")
    boolean existsByTicketIdAndSysteme(@Param("ticketId") Long ticketId,
                                       @Param("systeme") String systeme);

    @Modifying
    @Transactional
    @Query("DELETE FROM SousTicket st WHERE st.ticket.id = :ticketId")
    void deleteByTicketId(@Param("ticketId") Long ticketId);

    // ── Mantis ────────────────────────────────────────────────────────────────
    Optional<SousTicket> findTopByOrderByIdDesc();

    Optional<SousTicket> findTopByTicketIdOrderByIdDesc(Long ticketId);
    @Query("SELECT st FROM SousTicket st JOIN FETCH st.ticket ORDER BY st.id DESC")
    Optional<SousTicket> findTopByOrderByIdDescWithTicket();

    @Query("SELECT st FROM SousTicket st JOIN FETCH st.ticket WHERE st.ticket.id = :ticketId ORDER BY st.id DESC")
    Optional<SousTicket> findTopByTicketIdOrderByIdDescWithTicket(@Param("ticketId") Long ticketId);
}