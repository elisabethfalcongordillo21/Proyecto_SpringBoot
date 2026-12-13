## Descripción del proyecto

Portal de videojuegos y esports. Los usuarios pueden apuntarse a torneos, consultar equipos, jugadores y partidos reales, buscar ofertas de juegos y guardar los que les interesan en su wishlist. Elegimos esta temática porque permite usar datos reales de APIs y juntar en una sola web la competición y la compra de juegos.

## Módulo de datos reales y ofertas (Iván)

Este módulo trae datos reales de esports y de ofertas de videojuegos, los guarda en la base de datos y los muestra en páginas públicas (accesibles para invitados).

### Funcionalidades

| Funcionalidad | Ruta | Acceso |
|---|---|---|
| Listado de equipos con buscador por nombre y paginación | `/equipos` | Público |
| Ficha de equipo: jugadores y partidos paginados | `/equipos/{id}` | Público |
| Ficha de jugador | `/jugadores/{id}` | Público |
| Aviso por email de ofertas nuevas de juegos de la wishlist (se envía al importar) | — | Usuario registrado |
| Búsqueda avanzada de partidos: equipo, juego, estado, rango de fechas, ordenación y paginación | `/buscar` | Público |
| Buscador de ofertas: juego, tienda, precio máximo, descuento mínimo, ordenación y paginación | `/ofertas` | Público |
| Wishlist: añadir juegos, activar o desactivar el aviso de ofertas y eliminar | `/wishlist` | Usuario registrado |
| Gráfico de equipos por juego (Chart.js) | `/estadisticas/equipos` | Panel de administración |
| Importación de datos desde las APIs | `/datos/importar/...` | Administración |

Otros puntos del módulo:

- Los datos importados se guardan en la base de datos y se muestran desde ahí, no se consultan a la API en cada visita.
- Importar es idempotente: cada elemento guarda el identificador de la API (`id_api`), así que repetir la importación actualiza en lugar de duplicar.
- Paginación en todos los listados y relaciones con carga perezosa (`FetchType.LAZY`).
- Caché con `@Cacheable` en consultas frecuentes (lista de tiendas y de juegos).
- Datos de prueba propios (`DatosSeeder`, perfil `dev`): 20 juegos, 24 equipos, 120 jugadores, 30 partidos, 30 ofertas y 20 elementos de wishlist.

### APIs utilizadas y justificación

**PandaScore** (esports): equipos, jugadores y partidos reales de videojuegos competitivos como League of Legends. Encaja con la temática del portal y ofrece datos estructurados y actualizados. Requiere registro y un token personal, y el plan gratuito limita las peticiones (1000 por hora), por eso se importan a la base de datos.

**CheapShark** (ofertas): ofertas reales de juegos de PC en varias tiendas, con precio original, precio rebajado y descuento. No necesita registro ni clave. Solo exige una cabecera `User-Agent` descriptiva. Alimenta el buscador de ofertas y los avisos de la wishlist.

### Configuración

Variables de entorno (nunca se suben al repositorio):

```powershell
$env:PANDASCORE_TOKEN="tu_token"
$env:CHEAPSHARK_USER_AGENT="ProyectoDAW/1.0 (tu_email@ejemplo.com)"
./mvnw spring-boot:run
```

Importar datos reales (con la aplicación arrancada):

```powershell
curl.exe -X POST "http://localhost:8080/datos/importar/equipos?juego=lol&paginas=1"
curl.exe -X POST "http://localhost:8080/datos/importar/partidos?juego=lol&tipo=past&paginas=1"
curl.exe -X POST "http://localhost:8080/datos/importar/partidos?juego=lol&tipo=upcoming&paginas=1"
curl.exe -X POST "http://localhost:8080/datos/importar/ofertas?paginas=1"
curl.exe "http://localhost:8080/datos/importar/estado"
```

Sin token, el perfil `dev` carga datos de prueba al arrancar y todas las pantallas funcionan igualmente.

### Capturas

- [CAPTURA: listado de equipos `/equipos`]
- [CAPTURA: ficha de un equipo `/equipos/{id}`]
- [CAPTURA: ficha de un jugador `/jugadores/{id}`]
- [CAPTURA: búsqueda avanzada de partidos `/buscar`]
- [CAPTURA: buscador de ofertas `/ofertas`]
- [CAPTURA: wishlist `/wishlist`]
- [CAPTURA: gráfico de equipos por juego]

### Problemas encontrados y soluciones

- **El token de la API no debe estar en el código.** Se lee de una variable de entorno con `@Value`.
- **Los partidos traen equipos que aún no estaban importados.** El servicio los crea con los datos del propio partido para no romper la clave foránea.
- **CheapShark rechaza peticiones sin `User-Agent` descriptivo.** Se envía una cabecera propia en el cliente HTTP.
- **Datos de H2 en memoria.** Se pierden al reiniciar, por lo que existe un seeder que los regenera.
- **`LazyInitializationException` y consultas repetidas.** Se resuelven con `@EntityGraph` en las consultas de listados.

### Posibles mejoras

- Importación programada con `@Scheduled` en lugar de manual.
- Enlazar los juegos de PandaScore con los de CheapShark.
- Avisar también cuando baje el precio de una oferta ya guardada.
- Usar MySQL para conservar los datos importados entre arranques.
