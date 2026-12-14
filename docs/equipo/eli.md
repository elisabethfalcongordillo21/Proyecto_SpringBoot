# Eli — Torneos y email

Rama: `parte_eli` · Paquete: `com._daw.proyecto.torneos`

> Archivo creado por Blas como punto de partida, con lo que había en la rama `parte_eli` el 2026-12-04.
> A partir de ahora lo mantiene **solo Eli**.

## Tareas

- **Entidades**: Torneo, Inscripcion, PartidoTorneo.
- **API externa**: servicio de email (Mailtrap o similar).
- **Obligatorio**: los 4 emails (bienvenida, confirmación de cuenta, reseteo de contraseña, resumen semanal),
  tarea programada (`@Scheduled`) del resumen semanal y/o botón de envío manual, plantillas HTML de los emails.
- **Funcionalidad propia**: generación del bracket (eliminatoria o liga), inscripción de usuarios, estados del
  torneo, exportación a PDF con dos filtros (p. ej. juego y fechas), PDF profesional (cabecera, pie, logo),
  confirmación al cancelar inscripción o borrar torneo.
- **Gráfico Chart.js**: torneos por estado.
- **Servicio falso**: `EmailService` con la firma final imprimiendo por consola, incluida la firma de los emails
  de confirmación y reseteo para que Blas los use desde el registro.
- **README**: sección del módulo y unir las secciones al final.

## Estado

| Tarea | Estado |
|---|---|
| Entidades Torneo, Inscripcion, PartidoTorneo + enums de estado | ✅ Hecho (rama `parte_eli`) |
| EmailService falso | ⏳ Pendiente |
| Resto de tareas | ⏳ Pendiente |

## Decisiones

- Entidades en `torneos/entity`, enums en `torneos/enums` (EstadoTorneo, EstadoInscripcion, EstadoPartido).
- Importa `com._daw.proyecto.seguridad.entity.Usuario` y `com._daw.proyecto.datos.entity.Juego`.
- Tablas en plural (`torneos`, ...).

## Registro

- **2026-12-03 16:08** — Creación de entidades y enumerados del módulo de torneos. Commit `7ef955a`.
- **2026-12-03 16:09** — Commit torneo. Commit `8c27312`.
