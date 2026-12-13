package com._daw.proyecto.seguridad.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Guarda las fotos de perfil fuera del código. La imagen se vuelve a generar, así no se cuela otro fichero. */
@Service
public class FotoService {

    private static final int LADO_MAXIMO = 4000;

    private final Path carpeta;

    public FotoService(@Value("${app.fotos-dir:uploads/fotos}") String carpeta) {
        this.carpeta = Path.of(carpeta);
    }

    /** @return nombre del fichero guardado, o null si no es una imagen válida */
    public String guardar(MultipartFile fichero) {
        try (InputStream entrada = fichero.getInputStream();
                ImageInputStream datos = ImageIO.createImageInputStream(entrada)) {
            Iterator<ImageReader> lectores = ImageIO.getImageReaders(datos);
            if (!lectores.hasNext()) {
                return null;
            }
            ImageReader lector = lectores.next();
            try {
                lector.setInput(datos);
                if (lector.getWidth(0) > LADO_MAXIMO || lector.getHeight(0) > LADO_MAXIMO) {
                    return null;
                }
                BufferedImage imagen = lector.read(0);
                Files.createDirectories(carpeta);
                String nombre = UUID.randomUUID() + ".png";
                ImageIO.write(imagen, "png", carpeta.resolve(nombre).toFile());
                return nombre;
            } finally {
                lector.dispose();
            }
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** @return la ruta de la foto, o null si el nombre no es de una foto guardada por nosotros */
    public Path ruta(String nombre) {
        if (nombre == null || !nombre.matches("[0-9a-f-]{36}\\.png")) {
            return null;
        }
        Path ruta = carpeta.resolve(nombre);
        return Files.exists(ruta) ? ruta : null;
    }

    public void borrar(String nombre) {
        Path ruta = ruta(nombre);
        if (ruta != null) {
            ruta.toFile().delete();
        }
    }
}
