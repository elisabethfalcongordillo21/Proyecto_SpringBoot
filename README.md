# GameStock

Plataforma web de videojuegos y esports: torneos con inscripción y cuadro eliminatorio, equipos y partidos reales,
ofertas de juegos y lista de deseos. Proyecto de 2º DAW.

![Página de inicio](docs/img/01-inicio.png)

**Tecnologías:** Java 25 · Spring Boot 4.2 · Spring Security · Spring Data JPA · Thymeleaf · Bootstrap 5 · Chart.js ·
MySQL y H2 · Maven

## Arranque rápido

Solo hace falta Java 25 (Maven va incluido como `mvnw.cmd`).

```powershell
.\mvnw.cmd spring-boot:run
```

Abre http://localhost:8080. Por defecto usa el perfil `dev`: base de datos en memoria, que se borra al parar, con
usuarios y datos de juegos, equipos, partidos y ofertas. Los torneos se crean desde la aplicación.

### Usuarios de prueba

| Rol | Email | Contraseña |
|---|---|---|
| Administrador | `admin@proyecto.com` | `1234` |
| Usuario registrado | `usuario@proyecto.com` | `1234` |
| Invitado | `invitado@proyecto.com` | `1234` |

Sin iniciar sesión también se navega como invitado.

### Con MySQL

[db/gamestock.sql](db/gamestock.sql) crea la base de datos `gamestock` con datos de prueba, incluidos torneos.
**Borra y vuelve a crear las tablas** si ya existen.

```powershell
cmd /c "mysql -u root -p < db\gamestock.sql"
$env:MYSQL_USERNAME = "root"
$env:MYSQL_PASSWORD = "tu_contraseña"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=mysql"
```

## Funcionalidades

| Área | Qué hace | Rutas principales |
|---|---|---|
| Cuentas | Registro con confirmación, recuperación de contraseña, login local, con Google y con GitHub | `/login`, `/registro`, `/recuperar` |
| Panel personal | Actividad, datos y foto | `/perfil` |
| Administración | Cifras y gráficas, activar o desactivar usuarios, logs con filtros | `/admin` |
| Torneos | Alta y gestión, inscripciones, cuadro, resultados, PDF por juego y fechas, gráfica por estado | `/torneo/lista` |
| Esports | Equipos, jugadores y búsqueda avanzada de partidos | `/equipos`, `/buscar` |
| Juegos y ofertas | Catálogo, buscador de ofertas, lista de deseos con avisos, gráfica de equipos por juego | `/juegos`, `/ofertas`, `/wishlist` |
| Correo | Bienvenida, confirmación, recuperación y resumen semanal (lunes a las 9:00) | — |

### Permisos

| Quién | Puede |
|---|---|
| Invitado | Consultar torneos, cuadros, juegos, equipos, partidos y ofertas |
| Usuario registrado | Además: inscribirse, usar la lista de deseos, descargar el PDF y entrar en su panel |
| Administrador | Además: gestionar torneos y resultados, administrar usuarios, ver logs e importar datos |

## Capturas

Con los datos de `db/gamestock.sql`.

### Cuentas

**Inicio de sesión**

![Inicio de sesión](docs/img/02-login.png)

**Registro**

![Registro](docs/img/03-registro.png)

### Torneos

**Listado de torneos con búsqueda y paginación**

![Listado de torneos con búsqueda y paginación](docs/img/04-torneos.png)

**Gráfica de torneos por estado**

![Gráfica de torneos por estado](docs/img/05-torneos-estadisticas.png)

**Cuadro de un torneo**

![Cuadro de un torneo](docs/img/06-cuadro-torneo.png)

### Equipos y partidos

**Listado de equipos**

![Listado de equipos](docs/img/07-equipos.png)

**Ficha de equipo**

![Ficha de equipo](docs/img/08-ficha-equipo.png)

**Búsqueda avanzada de partidos**

![Búsqueda avanzada de partidos](docs/img/09-buscar-partidos.png)

### Ofertas y lista de deseos

**Buscador de ofertas**

![Buscador de ofertas](docs/img/10-ofertas.png)

**Lista de deseos**

![Lista de deseos](docs/img/11-wishlist.png)

### Panel personal y administración

**Panel personal**

![Panel personal](docs/img/12-panel-personal.png)

**Administración: resumen y gráficas**

![Administración: resumen y gráficas](docs/img/13-admin-panel.png)

**Administración: usuarios**

![Administración: usuarios](docs/img/14-admin-usuarios.png)

**Administración: logs**

![Administración: logs](docs/img/15-admin-logs.png)

## Configuración

Las claves se definen como variables de entorno y **nunca se suben al repositorio**.

| Variable | Para qué | Sin ella |
|---|---|---|
| `MAILTRAP_API_KEY` | Envío de correos | No salen correos: las cuentas nuevas no se pueden confirmar ni recuperar |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Login con Google | No aparece el botón |
| `GITHUB_CLIENT_ID`, `GITHUB_CLIENT_SECRET` | Login con GitHub | No aparece el botón |
| `PANDASCORE_TOKEN` | Importar equipos y partidos reales | No se pueden importar |
| `CHEAPSHARK_USER_AGENT` | Identificar la aplicación ante CheapShark | Se usa un valor genérico |

```powershell
$env:MAILTRAP_API_KEY = "..."
.\mvnw.cmd spring-boot:run
```

Los correos van al buzón de pruebas (sandbox) de Mailtrap, no a direcciones reales.

Para crear las claves de acceso externo, usa estas direcciones de retorno:

- Google ([consola](https://console.cloud.google.com), ID de cliente OAuth web):
  `http://localhost:8080/login/oauth2/code/google`
- GitHub ([Developer settings](https://github.com/settings/developers), OAuth App):
  `http://localhost:8080/login/oauth2/code/github`

## APIs externas

| API | Uso |
|---|---|
| Mailtrap | Envío de los correos |
| PandaScore | Equipos, jugadores y partidos reales (1000 peticiones por hora en el plan gratuito) |
| CheapShark | Ofertas de juegos de PC; no necesita clave |
| Google y GitHub | Inicio de sesión (OAuth2) |

Los datos importados se guardan en la base de datos, así que las páginas no consultan la API en cada visita, y
repetir una importación actualiza en lugar de duplicar.

### Importar datos reales

Solo el administrador. Inicia sesión, abre la consola del navegador (F12) en cualquier página y ejecuta:

```js
const importar = ruta => fetch('/datos/importar/' + ruta, {
  method: 'POST',
  headers: { 'X-CSRF-TOKEN': document.querySelector('input[name=_csrf]').value }
}).then(r => r.json()).then(console.log);

importar('equipos?juego=lol&paginas=1');
importar('partidos?juego=lol&tipo=past&paginas=1');      // o tipo=upcoming
importar('ofertas?paginas=1');
```

## Seguridad

- Contraseñas cifradas con BCrypt y protección CSRF en los formularios.
- Enlaces de confirmación (24 h) y recuperación (1 h) de un solo uso.
- Al desactivar un usuario se cierra su sesión abierta.
- Las acciones de cuentas y administración quedan registradas en la base de datos.

## Estructura

```
src/main/java/com/_daw/proyecto/
├── seguridad/   cuentas, roles, auditoría y administración
├── torneos/     torneos, inscripciones, correo y PDF
└── datos/       juegos, equipos, partidos, ofertas y lista de deseos
src/main/resources/templates/   vistas Thymeleaf (layout común en layout/base.html)
db/gamestock.sql                datos de prueba para MySQL
```

## Pruebas

```powershell
.\mvnw.cmd test
```

## Limitaciones conocidas

- La lista de deseos es todavía común: se guarda siempre a nombre de `usuario@proyecto.com`.

## Equipo

| Integrante | Módulo |
|---|---|
| Blas | Seguridad y administración |
| Eli | Torneos y correo |
| Iván | Datos reales y ofertas |
