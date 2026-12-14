package com._daw.proyecto.torneos.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import com._daw.proyecto.torneos.entity.Torneo;
import com._daw.proyecto.torneos.enums.EstadoTorneo;
import com._daw.proyecto.torneos.repository.TorneoRepository;

@Service
public class ResumenSemanalService {

    @Autowired
    private EmailService emailService;

    @Autowired
    private TorneoRepository torneoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Enviar resumen todos los lunes a las 9 de la mañana
    @Scheduled(cron = "0 0 9 * * MON", zone = "Europe/Madrid")
    public void enviarResumenSemanal() {

        List<Torneo> torneos = torneoRepository.findByEstado(EstadoTorneo.ABIERTO);

        List<Usuario> usuarios = usuarioRepository.findByActivoTrueAndConfirmadoTrue();

        for (Usuario usuario : usuarios) {

            try {

                boolean enviado = emailService.enviarResumen(
                        usuario.getEmail(),
                        usuario.getNombre(),
                        torneos
                );

                if (enviado) {
                    System.out.println("Resumen enviado a: " + usuario.getEmail());
                } else {
                    System.out.println("No se ha podido enviar el resumen");
                }

            } catch (Exception e) {
                System.out.println("Error al enviar el resumen: " + e.getMessage());
            }
        }
    }
}