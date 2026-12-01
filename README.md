# CORPALIV

Sistema de apoyo a la gestión y vinculación de CORPALIV, desarrollado como proyecto académico de Desarrollo de Aplicaciones Móviles.

El proyecto consiste en una aplicación móvil Android conectada a un backend basado en microservicios, que permite consultar información institucional, conocer programas e iniciativas y realizar solicitudes de contacto y colaboración.

## Tecnologías utilizadas

**Frontend**
- Kotlin
- Android Studio
- Jetpack Compose
- Arquitectura MVVM
- Retrofit

**Backend**
- Java
- Spring Boot
- Spring Data JPA
- MySQL

**Infraestructura y herramientas**
- Docker y Docker Compose
- AWS EC2
- Git y GitHub
- JUnit y Mockito
- JaCoCo

**API externa**
- OpenStreetMap, para visualizar la ubicación de CORPALIV y facilitar la navegación hacia la organización.

## Estructura del proyecto

```text
CORPALIV/
├── CORPALIV-FRONTEND/
│   └── Aplicación móvil Android
│
├── CORPALIV-BACKEND/
│   ├── api-gateway/
│   ├── ms-vinculacion/
│   ├── ms-contenidos/
│   └── ms-admin/
│
└── README.md
```

## Arquitectura del backend

El backend utiliza una arquitectura de microservicios:

| Servicio | Funcionalidad |
|---|---|
| API Gateway | Centraliza y distribuye las solicitudes. |
| ms-vinculacion | Gestiona contacto y colaboración. |
| ms-contenidos | Gestiona programas, historias e indicadores. |
| ms-admin | Gestiona usuarios y autenticación. |

## Bases de datos

Se utiliza MySQL para almacenar la información del sistema:

- `corpaliv_vinculacion`
- `corpaliv_contenidos`
- `corpaliv_admin`

## Funcionalidades principales

- Consulta de información institucional.
- Visualización de programas.
- Historias de impacto e indicadores.
- Formulario de contacto.
- Formulario de colaboración.
- Visualización de ubicación mediante OpenStreetMap.
- Comunicación entre la aplicación móvil y el backend.

## Ejecución del proyecto

### Backend

Ingresar a `CORPALIV-BACKEND` y configurar las variables de entorno utilizando `.env.example`.

Ejecutar los servicios con Docker Compose:

```bash
docker compose up --build -d
```

Comprobar su estado:

```bash
docker compose ps
```

### Frontend

Abrir la carpeta `CORPALIV-FRONTEND` desde Android Studio, sincronizar Gradle y ejecutar la aplicación en un emulador o dispositivo Android.

## Pruebas unitarias

**Backend:** pruebas implementadas con JUnit y Mockito en los microservicios.

**Frontend:** pruebas unitarias implementadas con JUnit en el proyecto Android.

## Equipo de desarrollo

- Diego
- Valentina Osses

---

**Proyecto académico – Desarrollo de Aplicaciones Móviles**

CORPALIV
