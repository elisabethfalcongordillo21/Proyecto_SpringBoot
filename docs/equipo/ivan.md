# Iván — Datos reales y ofertas

Rama: *(por definir)* · Paquete: `com._daw.proyecto.datos`

> Archivo creado por Blas como punto de partida el 2026-12-04. A partir de ahora lo mantiene **solo Iván**.

## Tareas

- **Entidades**: Equipo, Jugador, PartidoReal, Juego, Oferta, Wishlist.
- **API externa**: PandaScore y CheapShark.
- **Obligatorio**: búsqueda avanzada (varios campos, rango de fechas, ordenación) y caché de datos;
  caché explícita con `@Cacheable` en consultas frecuentes (equipos, ofertas), además de guardar en BD lo importado.
- **Funcionalidad propia**: importar equipos y partidos reales, ficha de equipo y jugador, resultados públicos
  para invitados, buscador de ofertas, wishlist y aviso de oferta por email, confirmación al borrar elementos
  de la wishlist.
- **Gráfico Chart.js**: equipos por juego.
- **README**: sección del módulo, descripción general del proyecto y temática; rellenar el Excel de
  funcionalidades propias.

## Estado

| Tarea | Estado |
|---|---|
| Todo | ⏳ Pendiente (sin rama ni commits todavía) |

## Decisiones

- Eli ya importa `com._daw.proyecto.datos.entity.Juego`: la entidad Juego debe ir en ese paquete.

## Registro

*(Sin entradas todavía.)*
