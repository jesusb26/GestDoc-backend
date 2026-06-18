package com.ufps.gestdoc.service;

import com.ufps.gestdoc.exception.ResourceNotFoundException;
import com.ufps.gestdoc.model.Usuario;
import com.ufps.gestdoc.repository.UsuarioRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class EmailService {

    private JavaMailSender mailSender;
    private UsuarioRepository usuarioRepository;

    public void enviarCodigoVerificacion(String email, String codigo) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(email);
            mensaje.setSubject("GestDoc UFPS - Código de Verificación");
            mensaje.setText("Tu código de verificación es: " + codigo + "\n\nEste código expira en 10 minutos.");
            mensaje.setFrom("gestdoc@ufps.edu.co");

            mailSender.send(mensaje);
            log.info("Código de verificación enviado a: {}", email);
        } catch (Exception e) {
            log.error("Error al enviar código de verificación: ", e);
        }
    }

    public void enviarConfirmacionRegistro(String email, String nombre) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(email);
            mensaje.setSubject("GestDoc UFPS - Bienvenido");
            mensaje.setText("Hola " + nombre + ",\n\nBienvenido a GestDoc UFPS. Tu registro ha sido completado exitosamente.");
            mensaje.setFrom("gestdoc@ufps.edu.co");

            mailSender.send(mensaje);
            log.info("Email de bienvenida enviado a: {}", email);
        } catch (Exception e) {
            log.error("Error al enviar email de bienvenida: ", e);
        }
    }

    public void enviarNotificacionNuevaFirma(String email, String nombreDocumento) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(email);
            mensaje.setSubject("GestDoc UFPS - Nuevo Documento para Firmar");
            mensaje.setText("Tienes un nuevo documento para firmar: " + nombreDocumento);
            mensaje.setFrom("gestdoc@ufps.edu.co");

            mailSender.send(mensaje);
            log.info("Notificación de firma enviada a: {}", email);
        } catch (Exception e) {
            log.error("Error al enviar notificación de firma: ", e);
        }
    }
}
