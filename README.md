# Plataforma de torneos de videojuegos

Proyecto de Spring Boot de 2º DAW (Blas, Eli e Iván): torneos, datos reales de equipos y partidos y ofertas de juegos.

## Requisitos

- Java 25
- Maven no hace falta: se usa `mvnw.cmd`
- MySQL 8 (solo con el perfil `mysql`)

## Arranque

Con base de datos en memoria y datos de prueba (perfil `dev`, activo por defecto):

```powershell
.\mvnw.cmd spring-boot:run
```

Con MySQL: cargar antes [db/gamestock.sql](db/gamestock.sql) y arrancar con el perfil `mysql`.

```powershell
cmd /c "mysql -u root -p < db\gamestock.sql"
$env:MYSQL_USERNAME = "root"
$env:MYSQL_PASSWORD = "tu_contraseña"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

La aplicación queda en http://localhost:8080.

## Usuarios de prueba

Todos con contraseña `1234`.

| Rol | Email |
|---|---|
| Administrador | `admin@proyecto.com` |
| Usuario registrado | `usuario@proyecto.com` |
| Invitado | `invitado@proyecto.com` |

Sin iniciar sesión se navega como invitado.

## Módulo de seguridad y administración (Blas)

- Registro, confirmación de cuenta, login y recuperación de contraseña. Contraseñas con BCrypt.
- Login con Google y GitHub (OAuth2).
- Permisos por rol y auditoría de acciones en la base de datos.
- Panel de administración: cifras, gráficas, usuarios (activar y desactivar) y logs con filtros.
- Panel personal: actividad, datos y foto.

| Página | Quién entra |
|---|---|
| `/login`, `/registro`, `/recuperar` | Cualquiera |
| `/perfil` | Administrador y usuario registrado |
| `/admin`, `/admin/usuarios`, `/admin/logs` | Administrador |

### Correos de confirmación y recuperación

Por ahora **no se envían**: el enlace aparece en la consola, en una línea `[CORREO]`.

### Claves de Google y GitHub

Sin claves la aplicación funciona igual, pero no muestra esos botones.

1. Google: en https://console.cloud.google.com crear un «ID de cliente OAuth» de tipo aplicación web con la URI de
   redirección `http://localhost:8080/login/oauth2/code/google`.
2. GitHub: en https://github.com/settings/developers crear una «OAuth App» con la URL de callback
   `http://localhost:8080/login/oauth2/code/github`.
3. Definir las variables antes de arrancar. No se guardan en el repositorio.

```powershell
$env:GOOGLE_CLIENT_ID = "..."
$env:GOOGLE_CLIENT_SECRET = "..."
$env:GITHUB_CLIENT_ID = "..."
$env:GITHUB_CLIENT_SECRET = "..."
```

### Otros ajustes

| Propiedad | Por defecto | Para qué |
|---|---|---|
| `app.url-base` | `http://localhost:8080` | Dirección que llevan los enlaces de los correos |
| `app.fotos-dir` | `uploads/fotos` | Carpeta de las fotos de perfil |

## Pruebas

```powershell
.\mvnw.cmd test
```
