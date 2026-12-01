# CORPALIV - Dockerización inicial

Este paquete contiene los archivos de despliegue Docker para los cuatro proyectos Spring Boot existentes:
- api-gateway (8080)
- ms-vinculacion (8081)
- ms-contenidos (8082)
- ms-admin (8083)
- MySQL 8.4 con tres bases de datos y volumen persistente

## 1. Copiar archivos

Extrae este ZIP en la carpeta raíz `CORPALIV-BACKEND`, conservando las rutas. Los Dockerfile deben quedar dentro de cada microservicio. Reemplaza los cuatro archivos de configuración `application.yml`/`application.yaml` por los incluidos.

## 2. Preparar variables

En PowerShell, desde la raíz del backend:

```powershell
Copy-Item .env.example .env
notepad .env
```

Cambia todas las contraseñas y `JWT_SECRET`. No compartas ni subas `.env` a Git.

## 3. Construir y levantar

Asegúrate de tener Docker Desktop iniciado y ejecuta:

```powershell
docker compose config
docker compose up --build -d
docker compose ps
```

Ver logs:

```powershell
docker compose logs -f
```

Probar el Gateway:

```powershell
Invoke-RestMethod http://localhost:8080/api/programas
Invoke-RestMethod http://localhost:8080/api/historias-impacto
Invoke-RestMethod http://localhost:8080/api/indicadores
```

Para detener:

```powershell
docker compose down
```

Los datos MySQL quedan en el volumen `corpaliv_mysql_data`. `docker compose down` NO lo elimina.

**Cuidado:** `docker compose down -v` elimina el volumen y con ello los datos de las bases de datos.

## 4. Importante sobre los datos actuales

Este Compose crea bases de datos nuevas y vacías. No migra automáticamente los datos que hoy tienes en el MySQL instalado en Windows. Antes de cambiar a Docker, exporta y luego importa tus bases de datos actuales (`corpaliv_vinculacion`, `corpaliv_contenidos`, `corpaliv_admin`) si necesitas conservar registros.

El script `docker/mysql/init-databases.sql` solo se ejecuta cuando MySQL inicializa un volumen nuevo.

## 5. Android

Mientras pruebas en el mismo PC/emulador, la app puede seguir usando el host local a través del Gateway publicado en el puerto 8080. Para AWS habrá que cambiar la URL base de Retrofit a la dirección HTTPS pública del despliegue.

## 6. Antes de AWS

Esto es una base de desarrollo/prueba local, no una configuración de producción terminada. Para AWS se deben usar secretos administrados (por ejemplo, Secrets Manager), TLS/HTTPS, una base de datos administrada (RDS), reglas de red restringidas, copias de seguridad y revisar CORS/autenticación. No expongas MySQL ni los puertos internos de los microservicios públicamente.
