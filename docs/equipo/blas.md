# Blas — Seguridad y administración

Rama: `Blas` · Paquete: `com._daw.proyecto.seguridad`

## Tareas

- **Entidades**: Usuario, Rol, AuditLog, ConfirmationToken, PasswordResetToken.
- **API externa**: OAuth2 (Google + GitHub).
- **Obligatorio**: 3 roles y permisos, auditoría, navbar con el usuario, mostrar/ocultar según rol,
  registro y login local (email + contraseña), endpoints de confirmación de cuenta y reseteo de contraseña
  (generan y validan el token; el email lo envía Eli), layout base Thymeleaf con Bootstrap y fragmento
  de confirmación.
- **Funcionalidad propia**: panel de admin (carcasa, estadísticas, gráficos), gestión de usuarios
  (activar/desactivar con confirmación), vista de logs, dashboard personal (actividad, editar datos y foto).
- **Gráfico Chart.js**: usuarios activos y acciones por día.
- **README**: sección del módulo, credenciales de prueba por rol, instalación y configuración
  (variables de entorno, claves OAuth2, BD).
- **Datos de prueba**: 20 registros por tabla en archivo aparte (consultar al profesor lo de la tabla Rol).

## Estado

| Tarea | Estado |
|---|---|
| Entidades Usuario, Rol, AuditLog, ConfirmationToken, PasswordResetToken | ✅ Hecho |
| Repositorios Usuario y Rol | ✅ Hecho |
| AuditService falso | ✅ Hecho |
| Perfil dev con 3 usuarios (admin, usuario, invitado) | ✅ Hecho |
| Layout base Bootstrap + fragmento de confirmación | ✅ Hecho (fragmento sin probar en una acción real) |
| Spring Security: login local, registro, 3 roles y permisos | ✅ Hecho (rutas de otros módulos sin probar) |
| OAuth2 (Google + GitHub) | ✅ Programado (falta crear las claves y probar con ellas) |
| Navbar con usuario logueado y mostrar/ocultar según rol | ✅ Hecho en el layout |
| Endpoints de confirmación de cuenta y reseteo de contraseña | ✅ Hecho |
| Envío real de esos correos | ⏳ Pendiente de unir con `EmailService` |
| AuditService real (guardar en AuditLog) | ✅ Hecho |
| Panel admin, gestión de usuarios, vista de logs, gráfico Chart.js | ✅ Hecho |
| Dashboard personal (actividad, editar datos y foto) | ✅ Hecho |
| Datos de prueba (20 registros por tabla) | ✅ `db/gamestock.sql` |
| Configuración MySQL (perfil `mysql`) | ✅ Hecho (mismo archivo que Eli) |
| README: sección, credenciales, instalación y configuración | ✅ Hecho |
| Dos diapositivas | ✅ Guion en `docs/presentacion/seguridad.md` (falta pasarlo a la presentación) |

## Esquema de mis tablas (diagrama E-R)

- **Usuario** (`usuario`): id_usuario (PK), nombre, apellidos, email (UQ), contrasena, foto, activo,
  confirmado, proveedor, id_proveedor, fecha_registro
- **Rol** (`rol`): id_rol (PK), nombre (UQ)
- **Usuario_Rol** (`usuario_rol`): id_usuario, id_rol → `@ManyToMany` en Usuario
- **AuditLog** (`audit_log`): id_log (PK), id_usuario (FK, opcional), accion, descripcion, fecha_hora
- **ConfirmationToken** (`confirmation_token`): id_token (PK), id_usuario (FK), token (UQ), fecha_creacion,
  fecha_expiracion, utilizado
- **PasswordResetToken** (`password_reset_token`): igual que ConfirmationToken

## Decisiones

- Las entidades van en `seguridad.model` (el nombre que usan las demás ramas).
- Roles en BD: `ADMIN`, `USUARIO`, `INVITADO` (sin prefijo `ROLE_`; añadirlo al mapear a Spring Security).
- `Usuario.roles` es LAZY. Para el login usar `UsuarioRepository.findWithRolesByEmail` (`@EntityGraph`).
- `AuditService` es interfaz; `AuditServiceImpl` guarda en `audit_log`.
- `DevDataLoader` (perfil dev) crea los 3 roles y un usuario de cada uno.
- Contraseñas cifradas con `DelegatingPasswordEncoder` (`{bcrypt}...`).
- El visitante sin sesión es el «invitado». Gestión de torneos y resultados: solo ADMIN (confirmar con Eli).
- Sin confirmar la cuenta no se puede entrar. Confirmación: 24 h; recuperación: 1 h.
- Layout con fragmentos de Thymeleaf (sin layout-dialect). Bootstrap y Bootstrap Icons por CDN.
- Confirmación: fragmento `fragments/confirmacion :: boton(...)` + modal en el layout + `static/js/confirmacion.js`.

## Pendiente de hablar con el grupo

- Avisar de los cambios en archivos compartidos: `pom.xml` (dependencia H2), `application.properties`
  (perfil `dev` por defecto) y el nuevo `CLAUDE.md` común.
- Avisar de que los pull requests van ahora hacia `develop`.
- Pedir a Eli la firma de `EmailService` (confirmación de cuenta y reseteo de contraseña).
- Preguntar a Iván cuál será su rama.
- Nombres de tabla: Eli usa plural (`torneos`) y yo singular (`usuario`). Decidir uno común.

## Registro

- **2026-12-04 20:25** — Clonado el repositorio.
- **2026-12-04 20:28** — Creada la rama `Blas` desde `main` y subida.
- **2026-12-04 20:37** — Entidades Usuario, Rol, AuditLog, ConfirmationToken y PasswordResetToken. Commit `7733729`.
- **2026-12-04 20:42** — AuditService falso, perfil dev con H2 y datos de prueba, repositorios, layout base. Commit `1d38ed8`.
- **2026-12-04 20:50** — Ajustes según la división: paquete `seguridad/`, roles LAZY, roles ADMIN/USUARIO/INVITADO
  y usuarios admin/usuario/invitado, layout con Bootstrap y fragmento de confirmación. Commit `601d35e`.
- **2026-12-04 20:51** — Creada la rama `develop` desde `main` y subida.
- **2026-12-04 21:00** — Renombrado `seguridad.model` → `seguridad.entity` para coincidir con lo que usa Eli
  (`com._daw.proyecto.seguridad.entity.Usuario`). Creado el sistema de seguimiento: `CLAUDE.md` común,
  `docs/equipo/{blas,eli,ivan}.md` y `CLAUDE.local.md` personal.
- **2026-12-04 21:07** — Subido a `Blas` el cambio de paquete y el sistema de seguimiento. Commit `161f049`.
- **2026-12-13 22:33** — Revisado mi módulo contra `gamestock.sql` (tablas coinciden, `mvnw test` correcto) y actualizada mi sección de `Estado_proyecto.md`. Detectado que `develop`, `parte_eli` e `Ivan` siguen con `seguridad.model`. Sin commit.
- **2026-12-13 22:45** — Spring Security: login local, registro, BCrypt, permisos por rol, usuario en la navbar, página 403, auditoría de accesos (con el servicio falso) y tests. Commit `5cc1bab`.
- **2026-12-13 22:46** — Renombrado `seguridad.entity` → `seguridad.model` para coincidir con `develop`, `parte_eli` e `Ivan`. Tests correctos.
- **2026-12-13 23:10** — Completado el resto del módulo: confirmación y recuperación, OAuth2, auditoría real, panel admin,
  usuarios, logs, gráficos, panel personal, script SQL, perfil MySQL, README y guion de diapositivas. Commit `9d3ef9e`.
