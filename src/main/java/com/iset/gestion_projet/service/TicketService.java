package com.iset.gestion_projet.service;

import com.iset.gestion_projet.DTOS.TicketRequest;
import com.iset.gestion_projet.DTOS.TicketResponse;
import com.iset.gestion_projet.entity.Statut;
import com.iset.gestion_projet.entity.Ticket;
import com.iset.gestion_projet.entity.User;
import com.iset.gestion_projet.repository.TicketRepository;
import com.iset.gestion_projet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository   userRepository;

    // ── CREATE ────────────────────────────────────────────────────────────────
    @Transactional
    public TicketResponse createTicket(TicketRequest request, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

        Ticket ticket = Ticket.builder()
                .titre(request.getTitre())
                .description(request.getDescription())
                .statut(Statut.EN_COURS)   // toujours EN_COURS à la création
                .priorite(request.getPriorite())
                .dateSouhaite(request.getDateSouhaite())
                .dateCreation(LocalDate.now())
                .createdBy(user)
                .build();

        return mapToResponse(ticketRepository.save(ticket));
    }

    // ── GET ALL ───────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAllWithUser()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── GET MES TICKETS ───────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<TicketResponse> getMesTickets(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

        return switch (user.getRole()) {
            case METIER -> ticketRepository.findByCreatedById(user.getId())
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
            default -> ticketRepository.findAllWithUser()
                    .stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        };
    }

    // ── GET BY ID ─────────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public TicketResponse getById(Long id) {
        return mapToResponse(findTicket(id));
    }

    // ── GET BY USER ───────────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<TicketResponse> getByUserId(Long userId) {
        return ticketRepository.findByCreatedById(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────
    @Transactional
    public TicketResponse updateTicket(Long id, TicketRequest request) {
        Ticket t = findTicket(id);

        if (t.getStatut() != Statut.EN_COURS) {
            throw new RuntimeException(
                    "Ce ticket ne peut pas être modifié car son statut est : " + t.getStatut());
        }

        t.setTitre(request.getTitre());
        t.setDescription(request.getDescription());
        t.setPriorite(request.getPriorite());
        t.setDateSouhaite(request.getDateSouhaite());
        t.setDateMiseAJour(LocalDate.now());

        return mapToResponse(ticketRepository.save(t));
    }

    // ── DELETE ────────────────────────────────────────────────────────────────
    @Transactional
    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }

    // ── FILTER BY STATUT ──────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<TicketResponse> getByStatut(Statut statut) {
        return ticketRepository.findByStatut(statut)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ── APPROVE ───────────────────────────────────────────────────────────────
    @Transactional
    public TicketResponse approveTicket(Long id) {
        Ticket t = findTicket(id);
        if (t.getStatut() != Statut.ANALYZED) {
            throw new RuntimeException(
                    "Un ticket doit être ANALYZED avant d'être approuvé. Statut actuel : " + t.getStatut());
        }
        t.setStatut(Statut.APPROUVE);
        t.setDateMiseAJour(LocalDate.now());
        return mapToResponse(ticketRepository.save(t));
    }

    // ── REJECT ────────────────────────────────────────────────────────────────
    @Transactional
    public TicketResponse rejectTicket(Long id) {
        Ticket t = findTicket(id);
        if (t.getStatut() != Statut.ANALYZED) {
            throw new RuntimeException(
                    "Un ticket doit être ANALYZED avant d'être rejeté. Statut actuel : " + t.getStatut());
        }
        t.setStatut(Statut.REJETE);
        t.setDateMiseAJour(LocalDate.now());
        return mapToResponse(ticketRepository.save(t));
    }

    // ── START ANALYSIS ────────────────────────────────────────────────────────
    @Transactional
    public TicketResponse startAnalysis(Long id) {
        Ticket t = findTicket(id);
        if (t.getStatut() != Statut.EN_COURS) {
            throw new RuntimeException(
                    "L'analyse ne peut démarrer que si le ticket est EN_COURS. Statut actuel : " + t.getStatut());
        }
        t.setStatut(Statut.IN_ANALYSIS);
        t.setDateMiseAJour(LocalDate.now());
        return mapToResponse(ticketRepository.save(t));
    }

    // ── COMPLETE ANALYSIS ─────────────────────────────────────────────────────
    @Transactional
    public TicketResponse completeAnalysis(Long id) {
        Ticket t = findTicket(id);
        if (t.getStatut() != Statut.IN_ANALYSIS) {
            throw new RuntimeException(
                    "L'analyse ne peut être complétée que si le ticket est IN_ANALYSIS. Statut actuel : " + t.getStatut());
        }
        t.setStatut(Statut.ANALYZED);
        t.setDateMiseAJour(LocalDate.now());
        return mapToResponse(ticketRepository.save(t));
    }

    // ── MAPPING ───────────────────────────────────────────────────────────────
    private TicketResponse mapToResponse(Ticket ticket) {
        TicketResponse.TicketResponseBuilder builder = TicketResponse.builder()
                .id(ticket.getId())
                .titre(ticket.getTitre())
                .description(ticket.getDescription())
                .statut(ticket.getStatut())
                .priorite(ticket.getPriorite())
                .dateCreation(ticket.getDateCreation())
                .dateSouhaite(ticket.getDateSouhaite())
                .dateMiseAJour(ticket.getDateMiseAJour())
                .analyseIAEffectuee(ticket.getAnalyseIAEffectuee())
                .aiSummary(ticket.getAiSummary());

        if (ticket.getCreatedBy() != null) {
            builder.userId(ticket.getCreatedBy().getId());
            builder.userNomComplet(
                    ticket.getCreatedBy().getPrenom() + " " + ticket.getCreatedBy().getNom());
        }

        return builder.build();
    }

    private Ticket findTicket(Long id) {
        return ticketRepository.findByIdWithUser(id)
                .orElseThrow(() -> new RuntimeException("Ticket non trouvé."));
    }
}