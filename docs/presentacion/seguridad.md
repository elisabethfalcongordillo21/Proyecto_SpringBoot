# Diapositiva 1 · Seguridad y acceso

- Tres roles: administrador, usuario registrado e invitado (sin sesión)
- Login local con confirmación por enlace y recuperación de contraseña
- Login con Google y GitHub (OAuth2)
- Contraseñas cifradas con BCrypt, tokens de un solo uso y con caducidad, protección CSRF

**Demo:** registrarse, confirmar la cuenta y entrar.

# Diapositiva 2 · Administración y panel personal

- Panel con cifras y gráficas (Chart.js): usuarios activos y acciones por día
- Activar y desactivar usuarios con confirmación; la sesión abierta se cierra al instante
- Logs de auditoría con filtros por email, acción y fechas, orden y paginación
- Panel personal: actividad, datos y foto

**Demo:** desactivar un usuario y ver la acción en los logs.
