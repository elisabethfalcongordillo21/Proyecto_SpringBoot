# CLAUDE.md (común a todo el grupo)

Proyecto grupal de Spring Boot (2º DAW) hecho por **Blas, Eli e Iván**. Este archivo lo carga Claude
automáticamente en cada sesión. Es común: no pongas aquí cosas de una sola persona.

## Cómo está organizado el seguimiento

| Archivo | Para qué | ¿Se sube a git? |
|---|---|---|
| `CLAUDE.md` | Contexto y normas comunes (este archivo) | Sí |
| `docs/equipo/blas.md` | Estado, decisiones y registro de Blas | Sí (lo edita solo Blas) |
| `docs/equipo/eli.md` | Estado, decisiones y registro de Eli | Sí (lo edita solo Eli) |
| `docs/equipo/ivan.md` | Estado, decisiones y registro de Iván | Sí (lo edita solo Iván) |
| `CLAUDE.local.md` | Quién es la persona que usa Claude en este ordenador y su rama | **No** (está en `.gitignore`) |

Si no existe `CLAUDE.local.md`, **pregunta al usuario quién es** (Blas, Eli o Iván) y su rama, y créalo con la plantilla del final.

## Órdenes para Claude (obligatorias)

### Al empezar cada sesión

1. Mira en `CLAUDE.local.md` quién es el usuario.
2. Ejecuta `git fetch --all -q` y **lee los archivos de seguimiento de los otros dos** desde sus ramas remotas,
   porque es ahí donde están actualizados (ver tabla «Ramas»):
   ```
   git show origin/<rama>:docs/equipo/<persona>.md
   ```
   Si no existe en su rama, prueba en `origin/develop`; si tampoco, la persona aún no lo ha subido.
3. Lee también el tuyo (`docs/equipo/<tu-persona>.md`).
4. Antes de hacer nada, ten en cuenta lo que han hecho los demás: si algo suyo afecta a la tarea
   (por ejemplo, un nombre de paquete, una firma de método o una entidad que uses), adáptate a ello y avisa al usuario.

### Al terminar cada tarea

1. Añade una entrada al «Registro» de **tu** archivo `docs/equipo/<tu-persona>.md` con **fecha y hora**
   (sácala con `Get-Date -Format "yyyy-MM-dd HH:mm"`), qué se hizo y el commit si lo hay. Formato:
   ```
   - **2026-12-04 20:37** — Qué se hizo. Commit `abc1234`.
   ```
2. Actualiza la tabla «Estado» y, si se decidió algo, la sección «Decisiones» de tu archivo.
3. Si la decisión afecta a todo el grupo, añádela también a «Acuerdos comunes» de este archivo y avisa al usuario.
4. **Nunca edites el archivo de seguimiento de otra persona.**

### Siempre

- Responde en **español**, breve y claro.
- Trabaja **solo en la parte del usuario**. No toques entidades ni paquetes de los otros.
- **Ve por partes**: haz solo lo que se pide y pregunta antes de seguir con lo siguiente.
- **Comprueba** lo que hagas: como mínimo `.\mvnw.cmd -q compile`; si afecta al arranque, `.\mvnw.cmd test`.
- **Git**: no hagas commit ni push sin que el usuario lo pida. Mensajes cortos en español.
- **Archivos compartidos** (`pom.xml`, `application.properties`, `templates/layout/base.html`, `CLAUDE.md`):
  avisa al usuario si los cambias, porque hay que comunicarlo al grupo.

## Proyecto

- **Temática**: plataforma de torneos de videojuegos/esports con datos reales de equipos y partidos (PandaScore)
  y ofertas de juegos (CheapShark).
- **Stack**: Spring Boot 4.2, Java 25, Maven (`mvnw.cmd`), Spring Data JPA, Thymeleaf, Lombok,
  MySQL (producción, aún sin configurar), H2 en memoria (perfil `dev`), Bootstrap 5.3 por CDN.
- **Repositorio**: https://github.com/elisabethfalcongordillo21/Proyecto_SpringBoot
- **Sistema**: Windows, PowerShell. Comandos: `.\mvnw.cmd compile`, `.\mvnw.cmd test`,
  `.\mvnw.cmd spring-boot:run` (http://localhost:8080).

### Requisitos obligatorios del enunciado (resumen)

- OAuth2 con 2 proveedores. 3 roles: administrador, usuario registrado, invitado. Mostrar/ocultar según rol.
  Auditoría. Usuario logueado en la navbar.
- 3 APIs: email (bienvenida, confirmación, reset contraseña, resumen semanal) + 2 adicionales.
- Panel admin (estadísticas, gráficos Chart.js, logs, activar/desactivar usuarios). Exportación PDF/Excel con
  2 filtros. Búsqueda avanzada (varios campos, rango de fechas, ordenación). Dashboard personal.
- Técnicos: servicios llamados desde controladores, Bootstrap responsive, confirmación en acciones críticas,
  paginación en todos los listados, `FetchType.LAZY`, caché (`@Cacheable`).
- Entregables: código en Git, README.md, script SQL o faker con **mínimo 20 registros por tabla**,
  presentación de 5-10 slides.

## Reparto

| Persona | Módulo | Paquete | Entidades |
|---|---|---|---|
| Blas («Blats» en el documento de reparto) | Seguridad y administración | `seguridad` | Usuario, Rol, AuditLog, ConfirmationToken, PasswordResetToken |
| Eli | Torneos y email | `torneos` | Torneo, Inscripcion, PartidoTorneo |
| Iván | Datos reales y ofertas | `datos` | Equipo, Jugador, PartidoReal, Juego, Oferta, Wishlist |

Las tareas detalladas de cada uno están en su archivo de `docs/equipo/`.

## Ramas

| Rama | Uso |
|---|---|
| `main` | Versión estable |
| `develop` | Destino de todos los pull requests |
| `Blas` | Rama de trabajo de Blas |
| `parte_eli` | Rama de trabajo de Eli |
| *(por definir)* | Rama de trabajo de Iván |

En Windows salen avisos «LF will be replaced by CRLF»: son normales.

## Acuerdos comunes

- **Paquetes**: `com._daw.proyecto.<modulo>.{model, enums, repository, service, controller, config}`
  (`torneos` usa hoy `entity` en lugar de `model`).
- **Entidades**: Lombok, columnas en snake_case como en el diagrama E-R, campos Java en camelCase,
  todas las relaciones `FetchType.LAZY`.
- **Usuario**: `com._daw.proyecto.seguridad.model.Usuario` (id `idUsuario`, columna `id_usuario`, tabla `usuario`).
  Las relaciones hacia Usuario (Inscripcion, Torneo.organizador, Wishlist) las crea cada uno en su entidad.
- **Auditoría**: `com._daw.proyecto.seguridad.service.AuditService` →
  `registrar(Usuario usuario, String accion, String descripcion)` (usuario puede ser null). Guarda en `audit_log`.
- **Seguridad**: permisos por URL en `seguridad/config/SecurityConfig`; una ruta nueva exige sesión salvo que se añada allí.
  Usuario actual: `@AuthenticationPrincipal UsuarioAutenticado actual` → `actual.getIdUsuario()` (no recibir el id por
  parámetro). Los formularios POST deben usar `th:action` (CSRF). En plantillas: `sec:authorize="hasRole('ADMIN')"`.
- **Email**: `EmailService` de Eli. Seguridad usa la interfaz `seguridad/service/CorreoSeguridad`; al juntar ramas hay
  que sustituir `CorreoConsola` por una implementación que llame a `EmailService`.
- **Layout**: cada página usa `th:replace="~{layout/base :: layout(~{::title}, ~{::main})}"`
  y pone su contenido en `<main class="container py-4 flex-grow-1">`.
- **Confirmación de acciones críticas**: `fragments/confirmacion :: boton(accion, mensaje, texto, clase)`.
- **Perfil `dev`** (activo por defecto): H2 en memoria, tablas creadas desde las entidades.
  Usuarios de prueba: `admin@proyecto.com`, `usuario@proyecto.com`, `invitado@proyecto.com` (contraseña `1234`).

## Plantilla de `CLAUDE.local.md`

```markdown
# CLAUDE.local.md (personal, no se sube a git)

- Soy: <Blas | Eli | Iván>
- Mi rama: <rama>
- Mi archivo de seguimiento: docs/equipo/<blas | eli | ivan>.md
```
