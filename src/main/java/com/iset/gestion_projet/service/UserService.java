package com.iset.gestion_projet.service;

import com.iset.gestion_projet.Request.UserRequest;
import com.iset.gestion_projet.entity.Role;
import com.iset.gestion_projet.entity.StatutCompte;
import com.iset.gestion_projet.entity.User;
import com.iset.gestion_projet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ── Demande de compte (user métier) ──────────────────────────────────────
    public User demanderCompte(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé.");
        }
        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .role(request.getRole() != null ? request.getRole() : Role.METIER)
                .statut(StatutCompte.EN_ATTENTE)
                .build();
        return userRepository.save(user);
    }

    // ── Création directe par admin (+ envoi email) ────────────────────────────
    public User createUser(UserRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email est déjà utilisé.");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new RuntimeException("Un mot de passe est requis.");
        }

        String rawPassword = request.getPassword();

        User user = User.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .password(passwordEncoder.encode(rawPassword))
                .role(request.getRole() != null ? request.getRole() : Role.METIER)
                .statut(StatutCompte.ACCEPTE)
                .equipe(request.getEquipe())
                .dateNaissance(request.getDateNaissance())
                .build();

        User saved = userRepository.save(user);

        try {
            emailService.sendAccountCreatedEmail(
                    saved.getEmail(),
                    saved.getNom(),
                    saved.getPrenom(),
                    rawPassword
            );
        } catch (Exception e) {
            System.err.println("Email non envoyé (création) : " + e.getMessage());
        }

        return saved;
    }

    // ── Accepter un compte ────────────────────────────────────────────────────
    public User accepterCompte(Long id, String password) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));
        if (user.getStatut() != StatutCompte.EN_ATTENTE) {
            throw new RuntimeException("Ce compte a déjà été traité.");
        }
        user.setPassword(passwordEncoder.encode(password));
        user.setStatut(StatutCompte.ACCEPTE);
        userRepository.save(user);

        try {
            emailService.sendAccountAcceptedEmail(
                    user.getEmail(), user.getNom(), user.getPrenom(), password);
        } catch (Exception e) {
            System.err.println("Email non envoyé (acceptation) : " + e.getMessage());
        }

        return user;
    }

    // ── Refuser un compte ─────────────────────────────────────────────────────
    public User refuserCompte(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));
        if (user.getStatut() != StatutCompte.EN_ATTENTE) {
            throw new RuntimeException("Ce compte a déjà été traité.");
        }
        user.setStatut(StatutCompte.REFUSE);
        userRepository.save(user);

        try {
            emailService.sendAccountRefusedEmail(
                    user.getEmail(), user.getPrenom(), user.getNom());
        } catch (Exception e) {
            System.err.println("Email non envoyé (refus) : " + e.getMessage());
        }

        return user;
    }

    // ── Demandes en attente ───────────────────────────────────────────────────
    public List<User> getDemandesEnAttente() {
        return userRepository.findByStatut(StatutCompte.EN_ATTENTE);
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

        if (!user.getEmail().equals(request.getEmail())) {
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new RuntimeException("Cet email est déjà utilisé.");
            }
        }

        user.setNom(request.getNom());
        user.setPrenom(request.getPrenom());
        user.setEmail(request.getEmail());
        user.setRole(request.getRole());

        if (request.getEquipe()        != null) user.setEquipe(request.getEquipe());
        if (request.getDateNaissance() != null) user.setDateNaissance(request.getDateNaissance());
        if (request.getTelephone()     != null) user.setTelephone(request.getTelephone());
        if (request.getPoste()         != null) user.setPoste(request.getPoste());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Utilisateur non trouvé.");
        }
        userRepository.deleteById(id);
    }

    // ── Login ─────────────────────────────────────────────────────────────────
    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email introuvable."));
        if (!StatutCompte.ACCEPTE.equals(user.getStatut())) {
            throw new RuntimeException("Compte non encore activé. Statut : " + user.getStatut());
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Mot de passe incorrect.");
        }
        return user;
    }

    // ── Profile (self) ────────────────────────────────────────────────────────
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));
    }

    public User updateUserByEmail(String email, UserRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));

        if (request.getNom()           != null && !request.getNom().isBlank())      user.setNom(request.getNom());
        if (request.getPrenom()        != null && !request.getPrenom().isBlank())   user.setPrenom(request.getPrenom());
        if (request.getTelephone()     != null) user.setTelephone(request.getTelephone());
        if (request.getPoste()         != null) user.setPoste(request.getPoste());
        if (request.getEquipe()        != null) user.setEquipe(request.getEquipe());
        if (request.getDateNaissance() != null) user.setDateNaissance(request.getDateNaissance());
        if (request.getAvatarUrl()     != null) user.setAvatarUrl(request.getAvatarUrl());

        return userRepository.save(user);
    }

    public void changePassword(String email, String currentPassword, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé."));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new RuntimeException("Mot de passe actuel incorrect.");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}