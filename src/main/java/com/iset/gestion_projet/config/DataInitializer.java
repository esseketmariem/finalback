package com.iset.gestion_projet.config;

import com.iset.gestion_projet.entity.Role;
import com.iset.gestion_projet.entity.StatutCompte;
import com.iset.gestion_projet.entity.User;
import com.iset.gestion_projet.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(ApplicationArguments args) {
        userRepository.findByEmail("admin@iset.tn").ifPresentOrElse(
                user -> {
                    user.setStatut(StatutCompte.ACCEPTE);
                    user.setPassword(passwordEncoder.encode("admin123")); // ← toujours réinitialiser
                    user.setRole(Role.ADMIN); // ← s'assurer du rôle
                    userRepository.save(user);
                    log.info("[Init] Admin mis à jour : statut=ACCEPTE, password réinitialisé");
                },
                () -> {
                    User admin = User.builder()
                            .nom("Admin").prenom("System")
                            .email("admin@iset.tn")
                            .password(passwordEncoder.encode("admin123"))
                            .role(Role.ADMIN)
                            .statut(StatutCompte.ACCEPTE)
                            .build();
                    userRepository.save(admin);
                    log.info("[Init] Admin créé");
                }
        );
    }
}