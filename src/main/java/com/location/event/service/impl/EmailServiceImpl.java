package com.location.event.service.impl;

import com.location.event.entity.Reservation;
import com.location.event.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Value("${app.email:contact@florelocation.com}")
    private String fromEmail;

    @Value("${app.name:FloreLocation}")
    private String appName;

    @Async
    @Override
    public void sendReservationEmail(Reservation reservation) {
        String toEmail = reservation.getUser().getEmail();
        String clientName = reservation.getUser().getName();
        String productName = reservation.getProduct().getName();
        String startDate = reservation.getStartDate().format(dateFormatter);
        String endDate = reservation.getEndDate().format(dateFormatter);
        Double totalPrice = reservation.getTotalPrice();
        
        String pickupLocation = "Livry-sur-Seine, 77000, 06 73 15 56 39";

        if (reservation.getStatus() == Reservation.ReservationStatus.PENDING) {
            sendReservationPending(toEmail, clientName, productName, startDate, endDate, totalPrice, pickupLocation);
        } else {
            sendReservationConfirmed(toEmail, clientName, productName, startDate, endDate, totalPrice);
        }
    }

    @Async
    private void sendReservationPending(String toEmail, String clientName, String productName,
            String startDate, String endDate, Double totalPrice, String pickupLocation) {
        String subject = "Réservation enregistrée - En attente de paiement - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Votre réservation a bien été enregistrée et est en attente de paiement.
            
            📦 Produit: %s
            📅 Période: du %s au %s
            💰 Montant total: %.2f €
            📍 Lieu de retrait: %s
            
            ⚠️ Important: Le paiement sera effectué sur place lors du retrait de votre matériel.
            
            Merci de vous présenter à l'heure convenue avec le montant exact.
            
            L'équipe %s
            """, clientName, productName, startDate, endDate, totalPrice, pickupLocation, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Async
    @Override
    public void sendReservationConfirmed(String toEmail, String clientName, String productName, 
            String startDate, String endDate, Double totalPrice) {
        String subject = "Réservation confirmée - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Votre réservation a été confirmée !
            
            📦 Produit: %s
            📅 Période: du %s au %s
            💰 Total: %.2f €
            
            Nous vous attendons pour le retrait.
            
            L'équipe %s
            """, clientName, productName, startDate, endDate, totalPrice, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Async
    @Override
    public void sendReservationPaid(String toEmail, String clientName, String productName, Double totalPrice) {
        String subject = "Paiement reçu - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Nous avons bien reçu votre paiement de %.2f € pour la location de %s.
            
            Votre réservation est maintenant confirmée !
            
            L'équipe %s
            """, clientName, totalPrice, productName, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Async
    @Override
    public void sendReservationCancelled(String toEmail, String clientName, String productName) {
        String subject = "Réservation annulée - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Votre réservation pour %s a été annulée.
            
            Si vous avez des questions, n'hésitez pas à nous contacter.
            
            L'équipe %s
            """, clientName, productName, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Async
    @Override
    public void sendReservationReturned(String toEmail, String clientName, String productName) {
        String subject = "Produit retourné - Merci ! - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Nous avons bien reçu le retour de %s.
            
            Merci pour votre confiance et votre fidélité !
            
            Nous serions ravis de connaître votre retour d'expérience. 
            N'hésitez pas à laisser un avis sur notre site.
            
            À bientôt !
            
            L'équipe %s
            """, clientName, productName, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Async
    @Override
    public void sendFeedbackRequest(String toEmail, String clientName, Long reservationId) {
        String subject = "Votre avis nous intéresse - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Merci d'avoir choisi %s !
            
            Nous serions ravis de connaître votre retour d'expérience.
            Cela nous aide à améliorer notre service.
            
            Cliquez ici pour laisser un avis: http://localhost:8080/reviews
            
            L'équipe %s
            """, clientName, appName, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Async
    @Override
    public void sendDeliveryScheduled(String toEmail, String clientName, String address, String date) {
        String subject = "Livraison prévue - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Votre livraison est prévue le %s.
            
            📍 Adresse: %s
            
            Notre livreur vous contactera avant son arrivée.
            
            L'équipe %s
            """, clientName, date, address, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String clientName, String resetLink) {
        String subject = "Réinitialisation de votre mot de passe - " + appName;
        String body = String.format("""
            Bonjour %s,
            
            Vous avez demandé la réinitialisation de votre mot de passe.
            
            Cliquez sur le lien ci-dessous pour définir un nouveau mot de passe:
            %s
            
            Ce lien expire dans 1 heure.
            
            Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.
            
            L'équipe %s
            """, clientName, resetLink, appName);
        
        sendSimpleEmail(toEmail, subject, body);
    }

    @Override
    public void sendSimpleEmail(String toEmail, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(body);
            
            mailSender.send(message);
            log.info("Email sent successfully to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", toEmail, e.getMessage());
        }
    }

    @Async
    @Override
    public void sendNewProductNotification(String toEmail, String clientName, String productName, String description, Double price) {
        String subject = "Nouveau produit disponible - " + appName;
        
        StringBuilder body = new StringBuilder();
        body.append("Bonjour ").append(clientName).append(",\n\n");
        body.append("Nous avons le plaisir de vous annoncer l'arrivee d'un nouveau produit dans notre catalogue !\n\n");
        body.append("Produit : ").append(productName).append("\n");
        body.append("Description : ").append(description != null ? description : "Disponible maintenant").append("\n");
        body.append("Prix : ").append(String.format("%.2f", (price != null ? price : 0.0))).append(" €/jour\n\n");
        body.append("Consultez notre catalogue pour voir ce produit.\n\n");
        body.append("N'attendez plus pour reserver votre materiel pour votre prochain evenement !\n\n");
        body.append("L'equipe ").append(appName);
        
        sendSimpleEmail(toEmail, subject, body.toString());
    }
}
