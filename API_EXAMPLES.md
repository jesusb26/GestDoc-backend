# Ejemplos de Uso de la API - GestDoc UFPS

## 1. AUTENTICACIÓN

### 1.1 Registro de Usuario

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@ufps.edu.co",
    "documento": "1234567890",
    "password": "Password123!@",
    "passwordConfirm": "Password123!@",
    "telefono": "3165551234",
    "departamento": "Tecnología",
    "cargo": "Analista de Sistemas"
  }'
```

**Response (201 Created):**
```json
{
  "exito": true,
  "mensaje": "Usuario registrado exitosamente",
  "datos": {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@ufps.edu.co",
    "documento": "1234567890",
    "telefono": "3165551234",
    "departamento": "Tecnología",
    "cargo": "Analista de Sistemas",
    "rol": "RECEPCIONISTA",
    "activo": true,
    "verificadoPorDosFactores": false,
    "fechaCreacion": "2026-06-18T16:04:39",
    "fechaActualizacion": "2026-06-18T16:04:39"
  }
}
```

---

### 1.2 Login

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "juan.perez@ufps.edu.co",
    "password": "Password123!@"
  }'
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Login exitoso. Verificación en dos factores requerida",
  "datos": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "tipoToken": "Bearer",
    "usuarioId": 1,
    "email": "juan.perez@ufps.edu.co",
    "nombre": "Juan",
    "apellido": "Pérez",
    "rol": "RECEPCIONISTA",
    "requiereVerificacionDosFactores": true,
    "codigoVerificacionEnviado": "Código enviado al email"
  }
}
```

---

### 1.3 Verificación en Dos Factores

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/verificar-dos-factores \
  -H "Content-Type: application/json" \
  -d '{
    "email": "juan.perez@ufps.edu.co",
    "codigo": "123456"
  }'
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Verificación exitosa",
  "datos": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "tipoToken": "Bearer",
    "usuarioId": 1,
    "email": "juan.perez@ufps.edu.co",
    "nombre": "Juan",
    "apellido": "Pérez",
    "rol": "RECEPCIONISTA",
    "requiereVerificacionDosFactores": false
  }
}
```

---

## 2. GESTIÓN DE DOCUMENTOS

### 2.1 Crear Documento

**Request:**
```bash
curl -X POST http://localhost:8080/api/documentos/crear \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -F "titulo=Contrato de Compra y Venta" \
  -F "descripcion=Contrato para la compra de bienes y servicios" \
  -F "archivo=@contrato.pdf"
```

**Response (201 Created):**
```json
{
  "exito": true,
  "mensaje": "Documento creado exitosamente",
  "datos": {
    "id": 1,
    "titulo": "Contrato de Compra y Venta",
    "descripcion": "Contrato para la compra de bienes y servicios",
    "nombreArchivo": "contrato.pdf",
    "tipoContenido": "application/pdf",
    "tamanioBytes": 204800,
    "usuarioCreador": {
      "id": 1,
      "nombre": "Juan",
      "apellido": "Pérez",
      "email": "juan.perez@ufps.edu.co"
    },
    "estado": "BORRADOR",
    "version": 1,
    "numeroVersionesTotales": 1,
    "fechaCreacion": "2026-06-18T16:05:00",
    "fechaActualizacion": "2026-06-18T16:05:00"
  }
}
```

---

### 2.2 Obtener Todos los Documentos del Usuario

**Request:**
```bash
curl -X GET http://localhost:8080/api/documentos \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Documentos obtenidos",
  "datos": [
    {
      "id": 1,
      "titulo": "Contrato de Compra y Venta",
      "estado": "BORRADOR",
      "version": 1,
      ...
    }
  ]
}
```

---

### 2.3 Cambiar Estado de Documento

**Request:**
```bash
curl -X PUT "http://localhost:8080/api/documentos/1/cambiar-estado?estado=EN_REVISION" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Estado del documento cambiado",
  "datos": "OK"
}
```

---

### 2.4 Compartir Documento

**Request:**
```bash
curl -X POST http://localhost:8080/api/documentos/1/compartir/2 \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Documento compartido",
  "datos": "OK"
}
```

---

### 2.5 Obtener Historial del Documento

**Request:**
```bash
curl -X GET http://localhost:8080/api/documentos/1/historial \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Historial obtenido",
  "datos": [
    {
      "id": 1,
      "tipoOperacion": "CREACION",
      "descripcion": "Documento creado",
      "versionNueva": 1,
      "fechaOperacion": "2026-06-18T16:05:00",
      "usuario": {
        "id": 1,
        "nombre": "Juan",
        "apellido": "Pérez"
      }
    },
    {
      "id": 2,
      "tipoOperacion": "CAMBIO_ESTADO",
      "descripcion": "Estado cambiado de BORRADOR a EN_REVISION",
      "fechaOperacion": "2026-06-18T16:06:00",
      "usuario": {
        "id": 1,
        "nombre": "Juan",
        "apellido": "Pérez"
      }
    }
  ]
}
```

---

## 3. GESTIÓN DE FLUJOS

### 3.1 Crear Flujo

**Request:**
```bash
curl -X POST "http://localhost:8080/api/flujos/crear?nombre=Aprobación%20de%20Documentos&descripcion=Flujo%20para%20aprobar%20documentos" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (201 Created):**
```json
{
  "exito": true,
  "mensaje": "Flujo creado exitosamente",
  "datos": {
    "id": 1,
    "nombre": "Aprobación de Documentos",
    "descripcion": "Flujo para aprobar documentos",
    "estado": "BORRADOR",
    "version": 1,
    "activo": true,
    "usuarioCreador": {
      "id": 1,
      "nombre": "Juan"
    },
    "fechaCreacion": "2026-06-18T16:07:00"
  }
}
```

---

### 3.2 Publicar Flujo (Admin)

**Request:**
```bash
curl -X POST http://localhost:8080/api/flujos/1/publicar \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Flujo publicado",
  "datos": {
    "id": 1,
    "nombre": "Aprobación de Documentos",
    "estado": "PUBLICADO",
    "fechaPublicacion": "2026-06-18T16:08:00"
  }
}
```

---

## 4. GESTIÓN DE FIRMAS

### 4.1 Crear Firma para Documento

**Request:**
```bash
curl -X POST http://localhost:8080/api/firmas/crear/1/2 \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (201 Created):**
```json
{
  "exito": true,
  "mensaje": "Firma creada",
  "datos": {
    "id": 1,
    "tokenFirma": "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6",
    "estado": "PENDIENTE",
    "fechaExpiracion": "2026-06-25T16:09:00",
    "documento": {
      "id": 1,
      "titulo": "Contrato de Compra y Venta"
    },
    "usuario": {
      "id": 2,
      "nombre": "María",
      "email": "maria@ufps.edu.co"
    }
  }
}
```

---

### 4.2 Firmar Documento

**Request:**
```bash
curl -X POST "http://localhost:8080/api/firmas/a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6/firmar?razonFirma=Aprobado&datosFirma=firma_digital_encriptada" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Documento firmado",
  "datos": {
    "id": 1,
    "tokenFirma": "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6",
    "estado": "FIRMADO",
    "fechaFirma": "2026-06-18T16:10:00",
    "razonFirma": "Aprobado"
  }
}
```

---

### 4.3 Rechazar Firma

**Request:**
```bash
curl -X POST "http://localhost:8080/api/firmas/a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6/rechazar?razonRechazo=Documento%20incompleto" \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Firma rechazada",
  "datos": {
    "id": 1,
    "estado": "RECHAZADO",
    "razonFirma": "Documento incompleto"
  }
}
```

---

### 4.4 Obtener Firmas Pendientes

**Request:**
```bash
curl -X GET http://localhost:8080/api/firmas/usuario/2/pendientes \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Firmas pendientes obtenidas",
  "datos": [
    {
      "id": 1,
      "documento": {
        "id": 1,
        "titulo": "Contrato de Compra y Venta"
      },
      "estado": "PENDIENTE",
      "fechaExpiracion": "2026-06-25T16:09:00"
    }
  ]
}
```

---

## 5. PERFILES DE USUARIO

### 5.1 Obtener Perfil

**Request:**
```bash
curl -X GET http://localhost:8080/api/auth/perfil \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Perfil obtenido",
  "datos": {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    "email": "juan.perez@ufps.edu.co",
    "documento": "1234567890",
    "telefono": "3165551234",
    "departamento": "Tecnología",
    "cargo": "Analista de Sistemas",
    "rol": "RECEPCIONISTA",
    "activo": true,
    "verificadoPorDosFactores": true
  }
}
```

---

### 5.2 Actualizar Perfil

**Request:**
```bash
curl -X PUT http://localhost:8080/api/auth/perfil \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Juan",
    "apellido": "Pérez García",
    "telefono": "3165559876",
    "departamento": "Tecnología",
    "cargo": "Senior Analyst"
  }'
```

**Response (200 OK):**
```json
{
  "exito": true,
  "mensaje": "Perfil actualizado",
  "datos": {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez García",
    "telefono": "3165559876",
    "cargo": "Senior Analyst"
  }
}
```

---

## Estados de Documento

| Estado | Descripción |
|--------|-------------|
| BORRADOR | Documento en creación |
| EN_REVISION | Documento siendo revisado |
| PENDIENTE_VERIFICACION | Esperando verificación |
| VERIFICADO | Documento verificado |
| PUBLICADO | Documento publicado |
| RECHAZADO | Documento rechazado |
| ARCHIVADO | Documento archivado |

## Estados de Flujo

| Estado | Descripción |
|--------|-------------|
| BORRADOR | Flujo en creación |
| PUBLICADO | Flujo publicado y activo |
| PAUSADO | Flujo pausado temporalmente |
| INACTIVO | Flujo inactivo |

## Estados de Firma

| Estado | Descripción |
|--------|-------------|
| PENDIENTE | Esperando firma |
| FIRMADO | Documento firmado |
| RECHAZADO | Firma rechazada |
| EXPIRADO | Token expirado |
| CANCELADO | Firma cancelada |

---

## Codigos de Respuesta HTTP

| Código | Significado |
|--------|-------------|
| 200 | OK - Solicitud exitosa |
| 201 | Created - Recurso creado |
| 400 | Bad Request - Solicitud inválida |
| 401 | Unauthorized - No autorizado |
| 404 | Not Found - Recurso no encontrado |
| 500 | Internal Server Error - Error interno |

---

## Notas Importantes

- Todos los endpoints autenticados requieren el header: `Authorization: Bearer {JWT_TOKEN}`
- Los tokens JWT expiran en 24 horas
- Los códigos 2FA expiran en 10 minutos
- Los tokens de firma expiran en 7 días
- Cambiar estado requiere estar autenticado
- Las operaciones administrativas requieren rol ADMINISTRADOR

