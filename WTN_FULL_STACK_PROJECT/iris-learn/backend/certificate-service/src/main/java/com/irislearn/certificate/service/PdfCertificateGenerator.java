package com.irislearn.certificate.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;

@Service
public class PdfCertificateGenerator {

    private final Path certDir;

    public PdfCertificateGenerator(@Value("${iris.storage.certificates-dir:./storage/certificates}") String dir) {
        this.certDir = Path.of(dir).toAbsolutePath().normalize();
    }

    public String generate(String code, String studentName, String courseTitle,
                           String instructorName, BigDecimal score, LocalDate issueDate) {
        try {
            Files.createDirectories(certDir);
            Path target = certDir.resolve(code + ".pdf").normalize();
            Document doc = new Document(PageSize.A4.rotate(), 48, 48, 48, 48);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(target.toFile()));
            doc.open();

            PdfContentByte cb = writer.getDirectContent();
            cb.setColorStroke(new Color(67, 56, 202));
            cb.setLineWidth(5);
            cb.rectangle(24, 24, doc.getPageSize().getWidth() - 48, doc.getPageSize().getHeight() - 48);
            cb.stroke();
            cb.setColorStroke(new Color(14, 165, 233));
            cb.setLineWidth(1.5f);
            cb.rectangle(34, 34, doc.getPageSize().getWidth() - 68, doc.getPageSize().getHeight() - 68);
            cb.stroke();

            Font brand = new Font(Font.HELVETICA, 20, Font.BOLD, new Color(67, 56, 202));
            Font heading = new Font(Font.HELVETICA, 34, Font.BOLD, new Color(15, 23, 42));
            Font sub = new Font(Font.HELVETICA, 14, Font.NORMAL, new Color(71, 85, 105));
            Font nameFont = new Font(Font.TIMES_ROMAN, 30, Font.BOLDITALIC, new Color(30, 41, 59));
            Font courseFont = new Font(Font.HELVETICA, 22, Font.BOLD, new Color(67, 56, 202));
            Font meta = new Font(Font.HELVETICA, 11, Font.NORMAL, new Color(100, 116, 139));

            addCentered(doc, "IRIS LEARN  |  LEARNING MANAGEMENT SYSTEM", brand, 26);
            addCentered(doc, "Certificate of Completion", heading, 28);
            addCentered(doc, "This certifies that", sub, 12);
            addCentered(doc, studentName, nameFont, 18);
            addCentered(doc, "has successfully completed the course", sub, 12);
            addCentered(doc, courseTitle, courseFont, 22);
            addCentered(doc, "Completion Score: " + score + "%   •   Instructor: " + instructorName, sub, 30);

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(85);
            table.setSpacingBefore(24);
            addCell(table, "Issue Date\n" + issueDate, meta);
            addCell(table, "Certificate ID\n" + code, meta);
            addCell(table, "Verified Signature\nIris Learn Academic Board", meta);
            doc.add(table);

            doc.close();
            return target.toString();
        } catch (Exception e) {
            throw new IllegalStateException("Failed generating certificate PDF", e);
        }
    }

    private void addCentered(Document doc, String text, Font font, float spaceAfter) throws DocumentException {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setSpacingAfter(spaceAfter);
        doc.add(p);
    }

    private void addCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColor(new Color(203, 213, 225));
        cell.setPaddingTop(10);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(cell);
    }
}
