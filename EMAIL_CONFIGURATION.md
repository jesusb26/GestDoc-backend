# Configuración de Email en GestDoc UFPS

## Descripción

El sistema GestDoc UFPS requiere configuración de email para:
- Envío de códigos de verificación en dos factores (2FA)
- Notificaciones de nuevos documentos para firmar
- Confirmaciones de registro
- Recordatorios de tareas pendientes

## Opciones de Configuración

### Opción 1: Gmail (Recomendado para Desarrollo)

#### Pasos:

1. **Crear Contraseña de Aplicación en Gmail:**
   - Ir a https://myaccount.google.com/
   - Seleccionar "Seguridad" en el menú izquierdo
   - Habilitar "Autenticación en dos pasos"
   - Ir a "Contraseñas de aplicación"
   - Seleccionar "Correo" y "Computadora"
   - Google generará una contraseña de 16 caracteres

2. **Actualizar application.properties:**

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=tu-email@gmail.com
spring.mail.password=xxxx xxxx xxxx xxxx
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.socketFactory.port=587
spring.mail.properties.mail.smtp.socketFactory.class=javax.net.ssl.SSLSocketFactory
spring.mail.properties.mail.smtp.socketFactory.fallback=false
```

**Nota:** La contraseña debe ser la generada por Google (sin espacios en el archivo properties, o con comillas si tiene espacios).

---

### Opción 2: Office 365 (Recomendado para Producción Institucional)

```properties
spring.mail.host=smtp.office365.com
spring.mail.port=587
spring.mail.username=usuario@ufps.edu.co
spring.mail.password=tu-contraseña
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
spring.mail.properties.mail.smtp.connectiontimeout=5000
spring.mail.properties.mail.smtp.timeout=5000
spring.mail.properties.mail.smtp.writetimeout=5000
```

---

### Opción 3: SendGrid (Recomendado para Alta Disponibilidad)

#### Instalación de Dependencia:

```xml
<dependency>
    <groupId>com.sendgrid</groupId>
    <artifactId>sendgrid-java</artifactId>
    <version>4.9.3</version>
</dependency>
```

#### Implementación de Servicio:

```java
@Service
public class SendGridEmailService {
    
    @Value("${sendgrid.api.key}")
    private String sendGridApiKey;
    
    public void enviarEmail(String destinatario, String asunto, String contenido) {
        Email from = new Email("gestdoc@ufps.edu.co", "GestDoc UFPS");
        Email to = new Email(destinatario);
        Content content = new Content("text/html", contenido);
        Mail mail = new Mail(from, asunto, to, content);
        
        SendGrid sg = new SendGrid(sendGridApiKey);
        try {
            Request request = new Request();
            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            sg.api(request);
        } catch (IOException ex) {
            log.error("Error enviando email con SendGrid", ex);
        }
    }
}
```

#### Configuración:

```properties
sendgrid.api.key=tu-api-key-sendgrid
```

---

### Opción 4: Servidor SMTP Local/Corporativo

```properties
spring.mail.host=smtp.tu-empresa.com
spring.mail.port=25
spring.mail.username=usuario@tu-empresa.com
spring.mail.password=tu-contraseña
spring.mail.properties.mail.smtp.auth=false
spring.mail.properties.mail.smtp.starttls.enable=false
```

---

## Variables de Entorno (Recomendado para Producción)

En lugar de hardcodear credenciales, usar variables de entorno:

### application.properties:
```properties
spring.mail.host=${MAIL_HOST}
spring.mail.port=${MAIL_PORT}
spring.mail.username=${MAIL_USERNAME}
spring.mail.password=${MAIL_PASSWORD}
```

### Ejecutar con variables:
```bash
export MAIL_HOST=smtp.gmail.com
export MAIL_PORT=587
export MAIL_USERNAME=tu-email@gmail.com
export MAIL_PASSWORD=xxxx-xxxx-xxxx-xxxx

mvn spring-boot:run
```

### Docker Compose:
```yaml
services:
  app:
    environment:
      MAIL_HOST: smtp.gmail.com
      MAIL_PORT: 587
      MAIL_USERNAME: tu-email@gmail.com
      MAIL_PASSWORD: xxxx-xxxx-xxxx-xxxx
```

---

## Testing de Configuración

### Test de Conexión:

```java
@Service
public class EmailConfigTest {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void testEmail() {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo("destinatario@example.com");
            mensaje.setSubject("Test GestDoc");
            mensaje.setText("Prueba de conexión de email");
            mensaje.setFrom("gestdoc@ufps.edu.co");
            
            mailSender.send(mensaje);
            System.out.println("Email enviado exitosamente");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
```

### Controlador de Test:

```java
@RestController
@RequestMapping("/api/test")
public class EmailTestController {
    
    @Autowired
    private EmailService emailService;
    
    @GetMapping("/send-email")
    public ResponseEntity<String> testEmail(@RequestParam String email) {
        try {
            emailService.enviarCodigoVerificacion(email, "123456");
            return ResponseEntity.ok("Email enviado a: " + email);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}
```

---

## Plantillas de Email

### 1. Código de Verificación 2FA

```html
<!DOCTYPE html>
<html>
<head>
    <style>
        body { font-family: Arial, sans-serif; }
        .container { max-width: 600px; margin: 0 auto; }
        .header { background-color: #1e40af; color: white; padding: 20px; }
        .content { padding: 20px; }
        .code { font-size: 24px; font-weight: bold; color: #1e40af; }
        .footer { background-color: #f3f4f6; padding: 10px; font-size: 12px; }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>GestDoc UFPS - Verificación en Dos Factores</h1>
        </div>
        <div class="content">
            <p>Hola,</p>
            <p>Tu código de verificación es:</p>
            <p class="code">123456</p>
            <p>Este código expira en 10 minutos.</p>
            <p>Si no solicitaste este código, ignora este mensaje.</p>
        </div>
        <div class="footer">
            <p>© 2026 GestDoc UFPS. Todos los derechos reservados.</p>
        </div>
    </div>
</body>
</html>
```

### 2. Notificación de Nueva Firma

```html
<!DOCTYPE html>
<html>
<head>
    <style>
        body { font-family: Arial, sans-serif; }
        .container { max-width: 600px; margin: 0 auto; }
        .header { background-color: #059669; color: white; padding: 20px; }
        .content { padding: 20px; }
        .button { 
            display: inline-block; 
            background-color: #059669; 
            color: white; 
            padding: 10px 20px; 
            text-decoration: none; 
            border-radius: 5px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <h1>GestDoc UFPS - Nuevo Documento para Firmar</h1>
        </div>
        <div class="content">
            <p>Hola,</p>
            <p>Tienes un nuevo documento para firmar:</p>
            <p><strong>Documento:</strong> Contrato de Compra y Venta</p>
            <p><strong>Enviado por:</strong> Juan Pérez</p>
            <p><strong>Fecha de expiración:</strong> 25 de Junio de 2026</p>
            <p>
                <a href="http://localhost:8080/firmar/token123" class="button">
                    Ir a firmar documento
                </a>
            </p>
        </div>
    </div>
</body>
</html>
```

---

## Solución de Problemas

### Error: "SMTP host not set"
**Solución:** Verificar que `spring.mail.host` esté configurado en application.properties

### Error: "Authentication failed"
**Solución:** Verificar credenciales de email y que la cuenta esté habilitada para aplicaciones terceras

### Error: "Connection timeout"
**Solución:** Verificar puerto SMTP correcto (normalmente 587 para TLS, 465 para SSL)

### Error: "Relay access denied"
**Solución:** Verificar que el servidor SMTP acepte correos desde tu dirección IP

### Gmail no acepta contraseña
**Solución:** Usar contraseña de aplicación en lugar de contraseña personal

### Correos van a spam
**Solución:** Configurar SPF, DKIM y DMARC en tu dominio

---

## Monitoreo

### Logs de Email:

```properties
logging.level.org.springframework.mail=DEBUG
logging.level.org.springframework.mail.javamail=DEBUG
```

### Auditoría:

La tabla `historial_documentos` registra todas las operaciones de email.

---

## Buenas Prácticas

1. **No hardcodear credenciales** - Usar variables de entorno
2. **Usar contraseñas de aplicación** - En lugar de contraseñas principales
3. **Implementar retry** - Para fallos de envío
4. **Validar emails** - Antes de enviar
5. **Rate limiting** - Para evitar spam
6. **Templates HTML** - Para mejor presentación
7. **Logs detallados** - Para debugging
8. **Testing** - Antes de ir a producción

---

## Recursos

- [Spring Mail Documentation](https://spring.io/guides/gs/sending-email/)
- [Gmail SMTP Settings](https://support.google.com/mail/answer/7126229)
- [SendGrid Documentation](https://docs.sendgrid.com/)
- [JavaMail API](https://javaee.github.io/javamail/)

---

**Última actualización**: Junio 2026
