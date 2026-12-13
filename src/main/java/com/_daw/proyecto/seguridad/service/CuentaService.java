package com._daw.proyecto.seguridad.service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com._daw.proyecto.seguridad.model.ConfirmationToken;
import com._daw.proyecto.seguridad.model.PasswordResetToken;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.ConfirmationTokenRepository;
import com._daw.proyecto.seguridad.repository.PasswordResetTokenRepository;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

/** Confirmación de cuenta y recuperación de contraseña. Los tokens son de un solo uso. */
@Service
@Transactional
@RequiredArgsConstructor
public class CuentaService {

    private static final int HORAS_CONFIRMACION = 24;
    private static final int HORAS_RECUPERACION = 1;

    private final UsuarioRepository usuarioRepository;
    private final ConfirmationTokenRepository confirmationRepository;
    private final PasswordResetTokenRepository resetRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoSeguridad correo;
    private final AuditService auditService;

    // Dirección fija: no se toma de la petición para que nadie pueda falsear los enlaces
    @Value("${app.url-base:http://localhost:8080}")
    private String urlBase;

    public void enviarConfirmacion(Usuario usuario) {
        confirmationRepository.findByUsuarioIdUsuarioAndUtilizadoFalse(usuario.getIdUsuario())
                .forEach(anterior -> anterior.setUtilizado(true));

        ConfirmationToken token = new ConfirmationToken();
        token.setUsuario(usuario);
        token.setToken(UUID.randomUUID().toString());
        token.setFechaExpiracion(LocalDateTime.now().plusHours(HORAS_CONFIRMACION));
        confirmationRepository.save(token);

        correo.enviarConfirmacion(usuario, urlBase + "/confirmar?token=" + token.getToken());
    }

    /** No indica si el email existe. */
    public void reenviarConfirmacion(String email) {
        buscar(email)
                .filter(u -> !u.getConfirmado() && u.getActivo())
                .ifPresent(this::enviarConfirmacion);
    }

    /** @return false si el token no existe, ya se usó o ha caducado */
    public boolean confirmar(String valor) {
        ConfirmationToken token = confirmationRepository.findByToken(valor).orElse(null);
        if (token == null || token.getUtilizado() || token.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            return false;
        }
        token.setUtilizado(true);
        Usuario usuario = token.getUsuario();
        usuario.setConfirmado(true);
        correo.enviarBienvenida(usuario);
        auditService.registrar(usuario, "CONFIRMAR_CUENTA", "Cuenta confirmada");
        return true;
    }

    /** No indica si el email existe. */
    public void solicitarRecuperacion(String email) {
        buscar(email).filter(Usuario::getActivo).ifPresent(usuario -> {
            resetRepository.findByUsuarioIdUsuarioAndUtilizadoFalse(usuario.getIdUsuario())
                    .forEach(anterior -> anterior.setUtilizado(true));

            PasswordResetToken token = new PasswordResetToken();
            token.setUsuario(usuario);
            token.setToken(UUID.randomUUID().toString());
            token.setFechaExpiracion(LocalDateTime.now().plusHours(HORAS_RECUPERACION));
            resetRepository.save(token);

            correo.enviarRecuperacion(usuario, urlBase + "/restablecer?token=" + token.getToken());
            auditService.registrar(usuario, "SOLICITAR_RECUPERACION", "Pedido cambio de contraseña");
        });
    }

    @Transactional(readOnly = true)
    public boolean tokenRecuperacionValido(String valor) {
        return resetRepository.findByToken(valor)
                .filter(t -> !t.getUtilizado() && t.getFechaExpiracion().isAfter(LocalDateTime.now()))
                .isPresent();
    }

    public boolean restablecer(String valor, String contrasena) {
        if (!tokenRecuperacionValido(valor)) {
            return false;
        }
        PasswordResetToken token = resetRepository.findByToken(valor).orElseThrow();
        token.setUtilizado(true);
        Usuario usuario = token.getUsuario();
        usuario.setContrasena(passwordEncoder.encode(contrasena));
        // Quien usa el enlace ha demostrado que el correo es suyo
        usuario.setConfirmado(true);
        auditService.registrar(usuario, "CAMBIAR_CONTRASENA", "Contraseña restablecida");
        return true;
    }

    private java.util.Optional<Usuario> buscar(String email) {
        return usuarioRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT));
    }
}
