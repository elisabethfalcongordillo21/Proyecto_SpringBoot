# Estado del proyecto Spring Boot

**Fecha de revisión:** 10/12/2026

> Estado provisional basado en los últimos avances conocidos. Las tareas de Blas e Iván deben actualizarse tras revisar sus ramas. Una tarea marcada como realizada no implica que haya superado todas las pruebas de integración.

## 1\. Eli \--- Torneos y correos electrónicos

### Realizado

- [x] Entidades Torneo, Inscripcion y PartidoTorneo.  
- [x] Enumeraciones de estados.  
- [x] Repositorios, servicios y controladores de torneos, inscripciones y partidos.  
- [x] Plantillas Thymeleaf de listado y formularios.  
- [x] Lógica de inscripción, cancelación, cuadro eliminatorio y resultados.  
- [x] Paginación y confirmaciones en las vistas.  
- [x] Configuración de Mailtrap mediante variables de entorno.  
- [x] EmailService y plantillas de bienvenida, confirmación, recuperación y resumen semanal.  
- [x] Prueba de envío de los cuatro correos en Mailtrap (resumen con lista vacía).  
- [x] Subida de los últimos cambios a parte\_eli.

### Pendiente

- [ ] Activar las tareas programadas y crear ResumenSemanalService.  
- [ ] Enviar el resumen semanal a usuarios activos y confirmados; probar con torneos reales.  
- [ ] Integrar bienvenida, confirmación y recuperación con el módulo de Blas.  
- [ ] Facilitar a Iván el servicio de correo para los avisos de ofertas.  
- [ ] Generar PDF con dos filtros (por ejemplo, juego y fechas), logo, cabecera y pie.  
- [ ] Crear gráfica de torneos por estado con Chart.js.  
- [ ] Revisar asignación del organizador, permisos y validaciones de torneos.  
- [ ] Probar inscripciones, cancelaciones, generación del cuadro y resultados.  
- [ ] Preparar datos de prueba (20 registros por tabla, salvo excepciones autorizadas).  
- [ ] Completar README con capturas y preparar dos diapositivas.

## 2\. Blas \--- Seguridad y gestión de usuarios

*Actualizado el 13/12/2026 en la rama Blas. Compila, pasan las pruebas y se ha recorrido la aplicación arrancada, con H2 y con MySQL.*

### Realizado

- [x] Entidades, repositorios y perfil dev con datos de prueba.  
- [x] Plantilla base Thymeleaf con Bootstrap y confirmaciones reutilizables.  
- [x] Registro, inicio y cierre de sesión local con contraseñas cifradas.  
- [x] Confirmación de cuenta y recuperación de contraseña con tokens de un solo uso.  
- [x] Tres roles con permisos por URL y barra de navegación según el usuario.  
- [x] Auditoría guardada en la base de datos.  
- [x] Panel de administración con activación y desactivación de usuarios.  
- [x] Consulta de logs con filtros, orden y paginación.  
- [x] Panel personal con actividad, edición de datos y fotografía.  
- [x] Gráficas Chart.js de usuarios activos y acciones por día.  
- [x] Script SQL (db/gamestock.sql) y configuración de MySQL.  
- [x] README de instalación, configuración y credenciales.  
- [x] Guion de las dos diapositivas.

### Pendiente

- [ ] Crear las claves de Google y GitHub y probar el login (el código está hecho).  
- [ ] Conectar los correos con EmailService de Eli (ahora el enlace sale en consola).  
- [ ] Llevar la rama Blas a develop y ajustar los permisos con las pantallas de Eli e Iván.  
- [ ] Revisar el diseño en móvil en un navegador.  
- [ ] Pasar el guion a la presentación común.

## 3\. Iván \--- Datos reales, videojuegos y ofertas

### Realizado según la última revisión

- [x] Entidades Equipo, Juego, Jugador, Oferta, PartidoReal y Wishlist.  
- [x] Repositorios correspondientes.

### Pendiente o por comprobar

- [ ] Corregir WishlistRepository en su rama (la corrección local de Eli no se ha subido).  
- [ ] Configurar las APIs PandaScore y CheapShark.  
- [ ] Obtener y persistir datos reales de juegos, equipos, jugadores, partidos y ofertas.  
- [ ] Implementar caché mediante @Cacheable.  
- [ ] Crear servicios, controladores y vistas Thymeleaf con Bootstrap.  
- [ ] Implementar búsqueda avanzada por varios campos, rango de fechas y ordenación.  
- [ ] Implementar paginación.  
- [ ] Crear vistas de detalle de equipos y jugadores.  
- [ ] Permitir consultar resultados sin iniciar sesión.  
- [ ] Implementar búsqueda de ofertas.  
- [ ] Implementar Wishlist (lista de deseos) y confirmación de eliminación.  
- [ ] Enviar avisos de ofertas a los usuarios interesados mediante EmailService.  
- [ ] Crear gráfica de equipos por videojuego con Chart.js.  
- [ ] Preparar datos de prueba y comprobar APIs y funcionalidades.  
- [ ] Completar descripción general, funcionalidades del Excel, README y dos diapositivas.

## 4\. Tareas comunes

- [x] Confirmar con la profesora la aprobación de las APIs y las excepciones de registros.  
- [ ] Unificar nombres y paquetes de entidades y revisar el modelo entidad-relación.  
- [ ] Integrar las ramas parte\_eli, Blas e Ivan en develop y resolver conflictos.  
- [ ] Incorporar correctamente las dependencias entre módulos; los archivos de datos de Iván están actualmente en local en el equipo de Eli.  
- [ ] Revisar relaciones LAZY, servicios, Pageable y permisos.  
- [ ] Mantener diseño común responsive con Bootstrap y confirmaciones reutilizables.  
- [ ] Comprobar los 20 registros por tabla, salvo excepciones autorizadas.  
- [ ] Documentar variables de entorno de Mailtrap y APIs sin publicar secretos.  
- [ ] Realizar pruebas de integración y corregir errores.  
- [ ] Unificar README con capturas.  
- [ ] Preparar presentación de 5--10 diapositivas, dos por integrante y una de arquitectura.  
- [ ] Subir y verificar la versión definitiva.

## 5\. Prioridades inmediatas

Integrante   Próximo paso

---

Eli          Resumen semanal, PDF y gráfica de torneos.

&nbsp;Blas         Autenticación, roles y tokens.&nbsp;

Iván         Repositorios, APIs e integración de entidades.

&nbsp;Equipo       Actualizar develop y comprobar dependencias.