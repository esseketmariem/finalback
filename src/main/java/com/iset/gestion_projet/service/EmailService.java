package com.iset.gestion_projet.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    // ── Compte créé directement par admin ─────────────
    public void sendAccountCreatedEmail(String toEmail, String nom,
                                        String prenom, String password) {
        String subject = "✅ Vos accès à la plateforme de gestion des projets";
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;
                        border:1px solid #e0e0e0;border-radius:8px;overflow:hidden">
              <div style="background:#1565C0;padding:24px;text-align:center">
                <h2 style="color:white;margin:0">Bienvenue sur la plateforme</h2>
              </div>
              <div style="padding:24px">
                <p>Bonjour <strong>%s %s</strong>,</p>
                <p>Votre compte a été créé par l'administrateur. Voici vos identifiants :</p>
                <table style="width:100%%;background:#f5f5f5;border-radius:6px;padding:16px">
                  <tr><td><strong>Email :</strong></td><td>%s</td></tr>
                  <tr><td><strong>Mot de passe :</strong></td>
                      <td style="color:#1565C0;font-weight:bold">%s</td></tr>
                </table>
                <p style="color:#e53935;font-size:13px">
                  ⚠️ Pour des raisons de sécurité, veuillez changer votre mot de passe
                  après votre première connexion.
                </p>
              </div>
              <div style="background:#f5f5f5;padding:12px;text-align:center;
                          font-size:12px;color:#9e9e9e">
                Cet email a été envoyé automatiquement, merci de ne pas y répondre.
              </div>
            </div>
            """.formatted(prenom, nom, toEmail, password);
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Compte accepté après demande ──────────────────
    public void sendAccountAcceptedEmail(String toEmail, String nom,
                                         String prenom, String password) {
        String subject = "✅ Votre demande de compte a été acceptée";
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;
                        border:1px solid #e0e0e0;border-radius:8px;overflow:hidden">
              <div style="background:#2E7D32;padding:24px;text-align:center">
                <h2 style="color:white;margin:0">Demande acceptée ✓</h2>
              </div>
              <div style="padding:24px">
                <p>Bonjour <strong>%s %s</strong>,</p>
                <p>Votre demande de compte a été <strong>acceptée</strong>.
                   Voici vos identifiants de connexion :</p>
                <table style="width:100%%;background:#f5f5f5;border-radius:6px;padding:16px">
                  <tr><td><strong>Email :</strong></td><td>%s</td></tr>
                  <tr><td><strong>Mot de passe :</strong></td>
                      <td style="color:#2E7D32;font-weight:bold">%s</td></tr>
                </table>
                <p style="color:#e53935;font-size:13px">
                  ⚠️ Veuillez changer votre mot de passe dès votre première connexion.
                </p>
              </div>
              <div style="background:#f5f5f5;padding:12px;text-align:center;
                          font-size:12px;color:#9e9e9e">
                Cet email a été envoyé automatiquement, merci de ne pas y répondre.
              </div>
            </div>
            """.formatted(prenom, nom, toEmail, password);
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Compte refusé ─────────────────────────────────
    public void sendAccountRefusedEmail(String toEmail, String prenom, String nom) {
        String subject = "❌ Votre demande de compte a été refusée";
        String html = """
            <div style="font-family:Arial,sans-serif;max-width:600px;margin:auto;
                        border:1px solid #e0e0e0;border-radius:8px;overflow:hidden">
              <div style="background:#C62828;padding:24px;text-align:center">
                <h2 style="color:white;margin:0">Demande refusée</h2>
              </div>
              <div style="padding:24px">
                <p>Bonjour <strong>%s %s</strong>,</p>
                <p>Nous vous informons que votre demande de compte a été <strong>refusée</strong>.</p>
                <p>Pour toute question, veuillez contacter l'équipe d'administration.</p>
              </div>
              <div style="background:#f5f5f5;padding:12px;text-align:center;
                          font-size:12px;color:#9e9e9e">
                Cet email a été envoyé automatiquement, merci de ne pas y répondre.
              </div>
            </div>
            """.formatted(prenom, nom);
        sendHtmlEmail(toEmail, subject, html);
    }

    // ── Envoi générique HTML ──────────────────────────
    private void sendHtmlEmail(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email : " + e.getMessage());
        }
    }
}