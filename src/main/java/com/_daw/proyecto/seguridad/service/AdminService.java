package com._daw.proyecto.seguridad.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.model.AuditLog;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.AuditLogRepository;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminService {

    private static final int DIAS_GRAFICO = 14;

    private final UsuarioRepository usuarioRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditService auditService;

    public record Estadisticas(long usuarios, long activos, long desactivados, long sinConfirmar, long accionesHoy) {
    }

    public record Actividad(List<String> dias, List<Integer> acciones, List<Integer> usuarios) {
    }

    public Estadisticas estadisticas() {
        return new Estadisticas(usuarioRepository.count(), usuarioRepository.countByActivo(true),
                usuarioRepository.countByActivo(false), usuarioRepository.countByConfirmado(false),
                auditLogRepository.countByFechaHoraGreaterThanEqual(LocalDate.now().atStartOfDay()));
    }

    /** Acciones y usuarios distintos con actividad en cada uno de los últimos días. */
    public Actividad actividad() {
        LocalDate inicio = LocalDate.now().minusDays(DIAS_GRAFICO - 1);
        Map<LocalDate, Integer> acciones = new LinkedHashMap<>();
        Map<LocalDate, Set<Object>> usuarios = new LinkedHashMap<>();
        for (int i = 0; i < DIAS_GRAFICO; i++) {
            acciones.put(inicio.plusDays(i), 0);
            usuarios.put(inicio.plusDays(i), new HashSet<>());
        }
        for (Object[] fila : auditLogRepository.actividadDesde(inicio.atStartOfDay())) {
            LocalDate dia = ((LocalDateTime) fila[0]).toLocalDate();
            if (acciones.containsKey(dia)) {
                acciones.merge(dia, 1, Integer::sum);
                if (fila[1] != null) {
                    usuarios.get(dia).add(fila[1]);
                }
            }
        }
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM");
        return new Actividad(acciones.keySet().stream().map(formato::format).toList(),
                new ArrayList<>(acciones.values()),
                usuarios.values().stream().map(Set::size).toList());
    }

    public Page<Usuario> usuarios(String texto, Boolean activo, Pageable pagina) {
        Page<Usuario> resultado = usuarioRepository.buscar(texto.trim(), activo, pagina);
        resultado.forEach(u -> u.getRoles().size()); // los roles son LAZY y la vista los muestra
        return resultado;
    }

    /** @return false si el administrador intenta desactivarse a sí mismo */
    @Transactional
    public boolean cambiarEstado(Long idUsuario, boolean activo, Long idAdministrador) {
        if (!activo && idUsuario.equals(idAdministrador)) {
            return false;
        }
        Usuario usuario = usuarioRepository.findById(idUsuario).orElseThrow();
        usuario.setActivo(activo);
        auditService.registrar(usuarioRepository.findById(idAdministrador).orElse(null),
                activo ? "ACTIVAR_USUARIO" : "DESACTIVAR_USUARIO", usuario.getEmail());
        return true;
    }

    public List<String> acciones() {
        return auditLogRepository.acciones();
    }

    public Page<AuditLog> logs(String email, String accion, LocalDate desde, LocalDate hasta, Pageable pagina) {
        Specification<AuditLog> filtro = (log, consulta, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            if (!email.isBlank()) {
                condiciones.add(cb.like(cb.lower(log.join("usuario").get("email")),
                        "%" + email.trim().toLowerCase(Locale.ROOT) + "%"));
            }
            if (!accion.isBlank()) {
                condiciones.add(cb.equal(log.get("accion"), accion));
            }
            if (desde != null) {
                condiciones.add(cb.greaterThanOrEqualTo(log.<LocalDateTime>get("fechaHora"), desde.atStartOfDay()));
            }
            if (hasta != null) {
                condiciones.add(cb.lessThan(log.<LocalDateTime>get("fechaHora"), hasta.plusDays(1).atStartOfDay()));
            }
            return cb.and(condiciones.toArray(Predicate[]::new));
        };
        return auditLogRepository.findAll(filtro, pagina);
    }
}
