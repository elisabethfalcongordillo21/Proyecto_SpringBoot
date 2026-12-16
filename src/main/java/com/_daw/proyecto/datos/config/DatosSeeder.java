package com._daw.proyecto.datos.config;

import com._daw.proyecto.datos.model.*;
import com._daw.proyecto.datos.repository.*;
import com._daw.proyecto.seguridad.model.Usuario;
import com._daw.proyecto.seguridad.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Component
@Profile("dev")
@Order(2)
@RequiredArgsConstructor
public class DatosSeeder implements CommandLineRunner {
    private static final String[] JUEGOS = {
            "League of Legends", "Counter-Strike 2", "Valorant", "Dota 2", "Rocket League",
            "Overwatch 2", "Fortnite", "Apex Legends", "Rainbow Six Siege", "Call of Duty",
            "Street Fighter 6", "Tekken 8", "StarCraft II", "Hearthstone", "EA Sports FC 25",
            "Rust", "Hades", "Elden Ring", "Cyberpunk 2077", "Hollow Knight"
    };

    // 4 equipos por cada uno de los 6 primeros juegos: {nombre, siglas, pais}
    private static final String[][] EQUIPOS = {
            {"G2 Esports", "G2", "DE"}, {"Fnatic", "FNC", "GB"}, {"T1", "T1", "KR"}, {"Gen.G", "GEN", "KR"},
            {"Natus Vincere", "NAVI", "UA"}, {"FaZe Clan", "FAZE", "US"}, {"Vitality", "VIT", "FR"}, {"MOUZ", "MOUZ", "DE"},
            {"Team Heretics", "TH", "ES"}, {"KOI", "KOI", "ES"}, {"Paper Rex", "PRX", "SG"}, {"LOUD", "LOUD", "BR"},
            {"Team Spirit", "TS", "RU"}, {"Team Liquid", "TL", "NL"}, {"OG", "OG", "EU"}, {"Tundra Esports", "TUN", "GB"},
            {"Karmine Corp", "KC", "FR"}, {"Team BDS", "BDS", "CH"}, {"Gentle Mates", "M8", "FR"}, {"Moist Esports", "MST", "CA"},
            {"Crazy Raccoon", "CR", "JP"}, {"Toronto Defiant", "TOR", "CA"}, {"Dallas Fuel", "DAL", "US"}, {"Seoul Dynasty", "SEO", "KR"}
    };

    private static final String[] ALIAS = {"Nova", "Blaze", "Shadow", "Viper", "Ghost", "Raven", "Titan", "Pixel",
            "Storm", "Rogue", "Falcon", "Echo", "Zenith", "Cobra", "Drift"};
    private static final String[] NOMBRES = {"Carlos", "Marta", "Lucas", "Sofía", "Hugo", "Elena", "Pablo", "Laura",
            "Diego", "Claudia", "Mario", "Irene"};
    private static final String[] APELLIDOS = {"García", "Müller", "Kim", "Silva", "Rossi", "Novak", "Dubois", "Smith"};
    private static final String[] PAISES = {"ES", "DE", "FR", "KR", "US", "BR", "SE", "PL"};
    private static final String[] TIENDAS = {"Steam", "GOG", "Humble Store", "Epic Games Store", "Fanatical"};

    private final JuegoRepository juegoRepository;
    private final EquipoRepository equipoRepository;
    private final JugadorRepository jugadorRepository;
    private final PartidoRealRepository partidoRepository;
    private final OfertaRepository ofertaRepository;
    private final UsuarioRepository usuarioRepository;
    private final WishlistRepository wishlistRepository;

    private final Random rnd = new Random(42); //siempre los mismos datos

    @Override
    @Transactional
    public void run(String... args) {
        if (juegoRepository.count() > 0) {
            return; // ya hay datos (por ejemplo, importados de la API)
        }
        List<Juego> juegos = crearJuegos();
        List<Equipo> equipos = crearEquipos(juegos);
        crearJugadores(equipos);
        crearPartidos(juegos, equipos);
        crearOfertas(juegos);
        crearWishlist(juegos);
        System.out.println("[DEV] Datos de prueba de datos/: " + juegos.size() + " juegos, "
                + equipos.size() + " equipos");
    }

    private List<Juego> crearJuegos() {
        List<Juego> lista = new ArrayList<>();
        for (String nombre : JUEGOS) {
            Juego j = new Juego();
            j.setNombre(nombre);
            j.setDescripcion("Datos de prueba de " + nombre + ".");
            lista.add(juegoRepository.save(j));
        }
        return lista;
    }

    private List<Equipo> crearEquipos(List<Juego> juegos) {
        List<Equipo> lista = new ArrayList<>();
        for (int i = 0; i < EQUIPOS.length; i++) {
            Equipo e = new Equipo();
            e.setJuego(juegos.get(i / 4)); // 4 equipos por juego
            e.setNombre(EQUIPOS[i][0]);
            e.setSiglas(EQUIPOS[i][1]);
            e.setPais(EQUIPOS[i][2]);
            lista.add(equipoRepository.save(e));
        }
        return lista;
    }

    private void crearJugadores(List<Equipo> equipos) {
        int n = 0;
        for (Equipo equipo : equipos) {
            for (int k = 0; k < 5; k++) { // 5 jugadores por equipo
                Jugador j = new Jugador();
                j.setEquipo(equipo);
                String alias = ALIAS[n % ALIAS.length] + (n >= ALIAS.length ? String.valueOf(n / ALIAS.length) : "");
                j.setAlias(alias);
                j.setNombre(NOMBRES[rnd.nextInt(NOMBRES.length)] + " " + APELLIDOS[rnd.nextInt(APELLIDOS.length)]);
                j.setNacionalidad(PAISES[rnd.nextInt(PAISES.length)]);
                jugadorRepository.save(j);
                n++;
            }
        }
    }

    private void crearPartidos(List<Juego> juegos, List<Equipo> equipos) {
        for (int i = 0; i < 30; i++) {
            int g = rnd.nextInt(6); // solo los 6 juegos con equipos
            int a = rnd.nextInt(4);
            int b = (a + 1 + rnd.nextInt(3)) % 4; // distinto de a
            Equipo e1 = equipos.get(g * 4 + a);
            Equipo e2 = equipos.get(g * 4 + b);

            PartidoReal p = new PartidoReal();
            p.setJuego(juegos.get(g));
            p.setEquipo1(e1);
            p.setEquipo2(e2);
            EstadoPartido estado = EstadoPartido.values()[rnd.nextInt(EstadoPartido.values().length)];
            p.setEstado(estado);

            switch (estado) {
                case FINALIZADO -> {
                    p.setFechaPartido(LocalDateTime.now().minusDays(1 + rnd.nextInt(60)));
                    int perdedor = rnd.nextInt(3); // 0, 1 o 2
                    boolean gana1 = rnd.nextBoolean();
                    p.setPuntuacion1(gana1 ? 3 : perdedor);
                    p.setPuntuacion2(gana1 ? perdedor : 3);
                    p.setGanador(gana1 ? e1 : e2);
                }
                case NO_INICIADO, APLAZADO -> p.setFechaPartido(LocalDateTime.now().plusDays(1 + rnd.nextInt(30)));
                default -> p.setFechaPartido(LocalDateTime.now().minusHours(rnd.nextInt(5)));
            }
            partidoRepository.save(p);
        }
    }

    private void crearOfertas(List<Juego> juegos) {
        for (int i = 0; i < 30; i++) {
            Oferta o = new Oferta();
            o.setJuego(juegos.get(rnd.nextInt(juegos.size())));
            o.setTienda(TIENDAS[rnd.nextInt(TIENDAS.length)]);
            BigDecimal original = BigDecimal.valueOf(10 + rnd.nextInt(51)); // 10 a 60 EUR
            int descuento = 10 + rnd.nextInt(81);                          // 10 a 90 %
            o.setPrecioOriginal(original.setScale(2));
            o.setDescuento(BigDecimal.valueOf(descuento).setScale(2));
            o.setPrecioOferta(original.multiply(BigDecimal.valueOf(100 - descuento))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            o.setUrl("https://example.com/oferta/" + (i + 1));
            o.setFechaActualizacion(LocalDateTime.now().minusHours(rnd.nextInt(72)));
            ofertaRepository.save(o);
        }
    }

    private void crearWishlist(List<Juego> juegos) {
        String[] emails = {"usuario@proyecto.com", "admin@proyecto.com", "invitado@proyecto.com"};
        int[] cantidades = {12, 5, 3}; // 20 en total
        for (int u = 0; u < emails.length; u++) {
            Usuario usuario = usuarioRepository.findByEmail(emails[u]).orElse(null);
            if (usuario == null) continue; // el usuario lo crea el seeder de Blats
            for (int k = 0; k < cantidades[u]; k++) {
                Wishlist w = new Wishlist();
                w.setUsuario(usuario);
                w.setJuego(juegos.get(k));
                w.setNotificarOfertas(k % 2 == 0);
                wishlistRepository.save(w);
            }
        }
    }
}
