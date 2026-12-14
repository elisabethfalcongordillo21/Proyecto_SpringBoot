package com._daw.proyecto.torneos.service;

import com._daw.proyecto.torneos.entity.Torneo;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {

    // Generar PDF de torneos
    public byte[] generarPdfTorneos(List<Torneo> torneos) {

        ByteArrayOutputStream salida = new ByteArrayOutputStream();

        Document documento = new Document(
            PageSize.A4.rotate(), 35, 35, 45, 50
        );

        try {

            PdfWriter escritor = PdfWriter.getInstance(documento, salida);

            // Pie de pagina
            HeaderFooter pie = new HeaderFooter(
                new Phrase("GameStock | Generado el "
                    + LocalDate.now().format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    ) + " | Página "),
                true
            );

            pie.setAlignment(Element.ALIGN_CENTER);
            documento.setFooter(pie);

            documento.open();

            // Logo de GameStock
            ClassPathResource archivoLogo =
                new ClassPathResource("static/img/logo.png");

            if (archivoLogo.exists()) {

                Image logo = Image.getInstance(archivoLogo.getURL());

                logo.scaleToFit(100, 60);
                logo.setAlignment(Element.ALIGN_CENTER);

                documento.add(logo);
            }

            // Fuente del titulo
            Font fuenteTitulo = new Font(
                Font.HELVETICA, 24, Font.BOLD,
                new Color(33, 37, 41)
            );

            // Titulo
            Paragraph titulo = new Paragraph(
                "GameStock - Informe de torneos",
                fuenteTitulo
            );

            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(15);

            documento.add(titulo);

            // Informacion del documento
            Paragraph informacion = new Paragraph(
                "Total de torneos: " + torneos.size()
            );

            informacion.setSpacingAfter(15);

            documento.add(informacion);

            // Crear tabla
            PdfPTable tabla = new PdfPTable(6);

            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{3, 3, 2, 2, 1, 2});

            String[] cabeceras = {
                "Nombre",
                "Videojuego",
                "Fecha de inicio",
                "Fecha de fin",
                "Plazas",
                "Estado"
            };

            Font fuenteCabecera = new Font(
                Font.HELVETICA, 10, Font.BOLD, Color.WHITE
            );

            // Cabeceras de la tabla
            for (String cabecera : cabeceras) {

                PdfPCell celda = new PdfPCell(
                    new Phrase(cabecera, fuenteCabecera)
                );

                celda.setBackgroundColor(new Color(33, 37, 41));
                celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                celda.setPadding(8);

                tabla.addCell(celda);
            }

            tabla.setHeaderRows(1);

            DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Añadir los torneos a la tabla
            for (Torneo torneo : torneos) {

                tabla.addCell(torneo.getNombre());

                if (torneo.getJuego() != null) {
                    tabla.addCell(torneo.getJuego().getNombre());
                } else {
                    tabla.addCell("-");
                }

                tabla.addCell(torneo.getFechaInicio().format(formato));
                tabla.addCell(torneo.getFechaFin().format(formato));

                tabla.addCell(
                    String.valueOf(torneo.getMaxParticipantes())
                );

                tabla.addCell(torneo.getEstado().name());
            }

            if (torneos.isEmpty()) {

                PdfPCell celda = new PdfPCell(
                    new Phrase("No hay torneos con los filtros seleccionados")
                );

                celda.setColspan(6);
                celda.setHorizontalAlignment(Element.ALIGN_CENTER);
                celda.setPadding(10);

                tabla.addCell(celda);
            }

            documento.add(tabla);

            documento.close();

            return salida.toByteArray();

        } catch (Exception e) {

            System.out.println(
                "Error al generar el PDF: " + e.getMessage()
            );

            return null;

        } finally {

            if (documento.isOpen()) {
                documento.close();
            }
        }
    }
}