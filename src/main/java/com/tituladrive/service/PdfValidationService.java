package com.tituladrive.service;

import com.tituladrive.dto.PdfValidationResult;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.io.IOException;

@Service
public class PdfValidationService {

    @Value("${app.pdf.max-size-bytes:20971520}")
    private long maxSizeBytes;

    @Value("${app.pdf.blur-threshold:35.0}")
    private double blurThreshold;

    public PdfValidationResult validar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return new PdfValidationResult(false, false, "No se seleccionó ningún archivo.", 0, 0);
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase();

        if (!originalName.endsWith(".pdf") || !contentType.contains("pdf")) {
            return new PdfValidationResult(false, false, "Solo se permiten archivos PDF.", 0, 0);
        }

        if (file.getSize() > maxSizeBytes) {
            return new PdfValidationResult(false, false, "El PDF excede el peso máximo permitido.", 0, 0);
        }

        try {
            byte[] bytes = file.getBytes();
            try (PDDocument document = Loader.loadPDF(bytes)) {
                if (document.isEncrypted()) {
                    return new PdfValidationResult(false, false, "El PDF tiene contraseña o está protegido.", 0, 0);
                }

                int pages = document.getNumberOfPages();
                if (pages <= 0) {
                    return new PdfValidationResult(false, false, "El PDF no contiene páginas.", 0, 0);
                }

                PDFRenderer renderer = new PDFRenderer(document);
                BufferedImage firstPage = renderer.renderImageWithDPI(0, 120);

                if (estaEnBlanco(firstPage)) {
                    return new PdfValidationResult(false, false, "La primera página parece estar en blanco.", pages, 0);
                }

                double nitidez = calcularVarianzaLaplaciana(firstPage);
                if (nitidez < blurThreshold) {
                    return new PdfValidationResult(true, true,
                            "El PDF se pudo abrir, pero podría verse borroso. El revisor debe confirmarlo.",
                            pages, nitidez);
                }

                return new PdfValidationResult(true, false, "PDF válido y visualizable.", pages, nitidez);
            }
        } catch (IOException | RuntimeException e) {
            return new PdfValidationResult(false, false, "El PDF está dañado o no se pudo abrir.", 0, 0);
        }
    }

    private boolean estaEnBlanco(BufferedImage image) {
        long count = 0;
        double sum = 0;
        double sumSq = 0;
        int step = Math.max(1, Math.min(image.getWidth(), image.getHeight()) / 120);

        for (int y = 0; y < image.getHeight(); y += step) {
            for (int x = 0; x < image.getWidth(); x += step) {
                int gray = gris(image.getRGB(x, y));
                sum += gray;
                sumSq += gray * gray;
                count++;
            }
        }

        double mean = sum / count;
        double variance = (sumSq / count) - (mean * mean);
        return mean > 245 && variance < 30;
    }

    private double calcularVarianzaLaplaciana(BufferedImage image) {
        int step = 4;
        int width = image.getWidth();
        int height = image.getHeight();
        double sum = 0;
        double sumSq = 0;
        long count = 0;

        for (int y = step; y < height - step; y += step) {
            for (int x = step; x < width - step; x += step) {
                int center = gris(image.getRGB(x, y));
                int left = gris(image.getRGB(x - step, y));
                int right = gris(image.getRGB(x + step, y));
                int top = gris(image.getRGB(x, y - step));
                int bottom = gris(image.getRGB(x, y + step));

                int laplacian = (4 * center) - left - right - top - bottom;
                sum += laplacian;
                sumSq += laplacian * laplacian;
                count++;
            }
        }

        if (count == 0) return 0;
        double mean = sum / count;
        return (sumSq / count) - (mean * mean);
    }

    private int gris(int rgb) {
        int r = (rgb >> 16) & 0xff;
        int g = (rgb >> 8) & 0xff;
        int b = rgb & 0xff;
        return (int) (0.299 * r + 0.587 * g + 0.114 * b);
    }
}
