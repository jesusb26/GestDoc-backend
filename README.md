# GestDoc UFPS - Sistema de Gestión de Documentos

## Descripción General
**GestDoc UFPS** es una aplicación web desarrollada con **Spring Boot**, **Maven** y **Java 17** para la gestión integral de documentos, flujos de trabajo y procesos organizacionales en la Universidad Francisco de Paula Santander.

## Características Principales

### 1. **Autenticación y Seguridad**
- Registro de usuarios con validación de datos
- Login con email y contraseña
- Autenticación en dos pasos (2FA) vía correo electrónico
- Tokens JWT para sesiones seguras
- Control de acceso basado en roles (RBAC)

### 2. **Módulo de Usuarios**
- **Roles**: Administrador, Verificador, Recepcionista
- Gestión de perfiles de usuario
- Firma digital asociada a cada usuario
- Historial de accesos y auditoría

### 3. **Módulo Documental**
- CRUD completo de documentos (Crear, Editar, Descargar, Compartir)
- Control de versiones automático
- Trazabilidad de cambios mediante historial
- Estados del documento: Borrador, En Revisión, Pendiente Verificación, Verificado, Publicado, Rechazado, Archivado
- Compartición de documentos entre usuarios

### 4. **Módulo de Flujos de Trabajo**
- Creación de flujos de trabajo personalizados
- Editor visual de procesos (Inicio, Formulario, Revisión, Condición, Verificación, Publicar)
- Definición de secuencias, condiciones y aprobaciones
- Validación entre áreas y departamentos
- Seguimiento de estados en tiempo real

### 5. **Módulo de Verificación y Firma Digital**
- Generación de tokens únicos para firmar documentos
- Firma digital con auditoría completa
- Autenticación en dos pasos para firmantes
- Registro de razones de rechazo
- Tokens con fecha de expiración

### 6. **Auditoría y Trazabilidad**
- Historial completo de operaciones
- Registro de cambios con versiones
- Seguimiento de compartición de documentos
- Logs de acceso y operaciones críticas

## Arquitectura

La aplicación sigue una **arquitectura en capas**:

```
┌─────────────────────────────────────────┐
│        Controller (API REST)            │
├─────────────────────────────────────────┤
│        Service (Lógica de Negocio)      │
├─────────────────────────────────────────┤
│        Repository (DAO/Persistencia)    │
├─────────────────────────────────────────┤
│        Database (H2 / SQL)              │
└─────────────────────────────────────────┘
```

### Capas Implementadas

1. **Model**: Entidades JPA
   - Usuario
   - Documento
   - Flujo
   - Firma
   - HistorialDocumento
   - EstadoFlujoDocumento

2. **Repository**: Interfaces JpaRepository
   - UsuarioRepository
   - DocumentoRepository
   - FlujoRepository
   - FirmaRepository
   - HistorialDocumentoRepository
   - EstadoFlujoDocumentoRepository

3. **Service**: Lógica de negocio
   - AuthService (Autenticación y autorización)
   - DocumentoService (Gestión de documentos)
   - FlujoService (Gestión de flujos)
   - FirmaService (Gestión de firmas)
   - EmailService (Notificaciones por correo)

4. **Controller**: Endpoints REST
   - AuthController
   - DocumentoController
   - FlujoController
   - FirmaController

5. **Config**: Configuraciones
   - SecurityConfig (JWT, CORS, autenticación)
   - JwtTokenProvider
   - CustomUserDetailsService

6. **Exception**: Manejo centralizado de errores
   - GlobalExceptionHandler
   - ResourceNotFoundException
   - BadRequestException
   - UnauthorizedException

## Endpoints API

### Autenticación
```
POST /api/auth/registro                          - Registrar nuevo usuario
POST /api/auth/login                             - Login con correo y contraseña
POST /api/auth/verificar-dos-factores            - Verificar código 2FA
GET  /api/auth/perfil                            - Obtener perfil del usuario
PUT  /api/auth/perfil                            - Actualizar perfil del usuario
```

### Documentos
```
POST   /api/documentos/crear                     - Crear nuevo documento
GET    /api/documentos                           - Obtener mis documentos
GET    /api/documentos/{id}                      - Obtener documento por ID
PUT    /api/documentos/{id}/editar               - Editar documento
PUT    /api/documentos/{id}/cambiar-estado       - Cambiar estado del documento
POST   /api/documentos/{id}/compartir/{usuarioId} - Compartir documento
GET    /api/documentos/{id}/historial            - Obtener historial del documento
```

### Flujos
```
POST   /api/flujos/crear                         - Crear nuevo flujo
GET    /api/flujos                               - Obtener mis flujos
GET    /api/flujos/{id}                          - Obtener flujo por ID
GET    /api/flujos/publicados                    - Obtener flujos publicados
PUT    /api/flujos/{id}/actualizar               - Actualizar flujo
POST   /api/flujos/{id}/publicar                 - Publicar flujo (Admin)
POST   /api/flujos/{id}/pausar                   - Pausar flujo (Admin)
DELETE /api/flujos/{id}                          - Eliminar flujo (Admin)
```

### Firmas
```
POST   /api/firmas/crear/{documentoId}/{usuarioId}    - Crear firma para documento
GET    /api/firmas/token/{token}                      - Obtener firma por token
POST   /api/firmas/{token}/firmar                     - Firmar documento
POST   /api/firmas/{token}/rechazar                   - Rechazar firma
GET    /api/firmas/usuario/{usuarioId}/pendientes     - Obtener firmas pendientes
GET    /api/firmas/usuario/{usuarioId}               - Obtener todas las firmas
GET    /api/firmas/documento/{documentoId}           - Obtener firmas del documento
```

## Tecnologías Utilizadas

- **Java 17**: Lenguaje de programación
- **Spring Boot 3.5.15**: Framework web
- **Spring Security**: Autenticación y autorización
- **Spring Data JPA**: Persistencia de datos
- **Maven**: Gestor de dependencias y build
- **H2 Database**: Base de datos en memoria (desarrollo)
- **JWT (JSON Web Tokens)**: Autenticación sin estado
- **Lombok**: Generación de código boilerplate
- **Jakarta EE**: API estándar para aplicaciones empresariales

## Requerimientos Funcionales

- ✅ Registro de usuarios con validación
- ✅ Autenticación con JWT
- ✅ Autenticación en dos pasos vía correo
- ✅ CRUD de documentos
- ✅ Edición, descarga y compartición de documentos
- ✅ Control de versiones automático
- ✅ Creación y gestión de flujos de trabajo
- ✅ Firma digital de documentos
- ✅ Historial y trazabilidad completa
- ✅ Control de acceso por roles

## Requerimientos No Funcionales

- ✅ Tiempo de respuesta < 3 segundos
- ✅ Interfaz intuitiva (REST API)
- ✅ Alta disponibilidad (Stateless con JWT)
- ✅ Seguridad: Autenticación, Control de Acceso, Protección de Datos
- ✅ Auditoría: Historial completo de operaciones

## Instalación y Ejecución

### Prerequisitos
- Java 17 o superior
- Maven 3.6+
- Git

### Pasos de Instalación

1. **Clonar el repositorio**
```bash
git clone https://github.com/tu-usuario/gestdoc-ufps.git
cd gestdoc-ufps
```

2. **Compilar el proyecto**
```bash
mvn clean compile
```

3. **Ejecutar la aplicación**
```bash
mvn spring-boot:run
```

O crear el JAR y ejecutarlo:
```bash
mvn clean package
java -jar target/gestdoc-app-0.0.1-SNAPSHOT.jar
```

4. **Acceder a la aplicación**
- API: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`

## Configuración

### application.properties

Editar `src/main/resources/application.properties`:

```properties
# Servidor
server.port=8080

# Base de datos
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=update

# JWT
app.jwtSecret=tu-clave-secreta-aqui
app.jwtExpirationInMs=86400000

# Email
spring.mail.host=smtp.gmail.com
spring.mail.username=tu-email@gmail.com
spring.mail.password=tu-contraseña-aplicacion
```

## Estructura del Proyecto

```
gestdoc-app/
├── src/main/java/com/ufps/gestdoc/
│   ├── model/              # Entidades JPA
│   ├── repository/         # Interfaces de repositorio
│   ├── service/            # Lógica de negocio
│   ├── controller/         # Endpoints REST
│   ├── config/             # Configuraciones
│   ├── security/           # JWT y seguridad
│   ├── exception/          # Manejo de excepciones
│   ├── dto/                # Data Transfer Objects
│   ├── util/               # Utilidades
│   └── GestdocAppApplication.java  # Clase principal
├── src/main/resources/
│   ├── application.properties
│   └── META-INF/
├── pom.xml                 # Configuración Maven
└── README.md              # Este archivo
```

## Ejemplo de Uso - Flujo Completo

### 1. Registro de Usuario
```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan@ufps.edu.co",
    "password": "Password123!",
    "passwordConfirm": "Password123!",
    "departamento": "TI",
    "cargo": "Analista"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "juan@ufps.edu.co",
    "password": "Password123!"
  }'
```

Respuesta incluye token JWT y requiere verificación 2FA.

### 3. Crear Documento
```bash
curl -X POST http://localhost:8080/api/documentos/crear \
  -H "Authorization: Bearer {JWT_TOKEN}" \
  -F "titulo=Mi Documento" \
  -F "descripcion=Descripción del documento" \
  -F "archivo=@documento.pdf"
```

### 4. Crear y Publicar Flujo
```bash
curl -X POST http://localhost:8080/api/flujos/crear \
  -H "Authorization: Bearer {JWT_TOKEN}" \
  -d "nombre=Flujo de Aprobación&descripcion=Flujo para aprobar documentos"
```

### 5. Crear Firma
```bash
curl -X POST http://localhost:8080/api/firmas/crear/1/2 \
  -H "Authorization: Bearer {JWT_TOKEN}"
```

## Roles y Permisos

| Acción | Admin | Verificador | Recepcionista |
|--------|-------|-------------|---------------|
| Crear Documento | ✅ | ✅ | ✅ |
| Editar Documento | ✅ | ❌ | ✅ |
| Crear Flujo | ✅ | ❌ | ✅ |
| Publicar Flujo | ✅ | ❌ | ❌ |
| Firmar Documento | ✅ | ✅ | ❌ |
| Gestionar Usuarios | ✅ | ❌ | ❌ |

## Próximas Mejoras

- [ ] Interfaz gráfica (Frontend React/Angular)
- [ ] Base de datos PostgreSQL para producción
- [ ] Integración con OAuth2/SSO institucional
- [ ] Búsqueda avanzada con Elasticsearch
- [ ] Chat en tiempo real (WebSocket)
- [ ] Notificaciones push
- [ ] Generación de reportes avanzados
- [ ] Integración con sistemas externos
- [ ] Mobile App (Flutter/React Native)
- [ ] Backup automático y recuperación

## Contribución

Para contribuir al proyecto:

1. Fork el repositorio
2. Crear una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abrir un Pull Request

## Licencia

Este proyecto está bajo la licencia MIT. Ver el archivo LICENSE para más detalles.

## Contacto

- **Universidad**: UFPS
- **Equipo**: GestDoc Development Team
- **Email**: gestdoc@ufps.edu.co

## Notas Importantes

- Los tokens JWT expiran en 24 horas por defecto
- Los códigos de verificación en dos factores expiran en 10 minutos
- Los tokens de firma expiran en 7 días
- La base de datos H2 se reinicia al reiniciar la aplicación (desarrollo)
- Para producción, utilizar PostgreSQL o MySQL

---

**Última actualización**: Junio 2026
**Versión**: 0.0.1-SNAPSHOT
**Estado**: En desarrollo
