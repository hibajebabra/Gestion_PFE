package gestion.pfe.service;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Destination;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AffectationPdfExporter implements Printable {
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private List<List<Etudiant>> paginatedEtudiants = new ArrayList<>();
    private String generationDate;

    private Map<String, Color> profColors = new HashMap<>();

    private static final Color[] PASTEL_COLORS = {
            new Color(255, 230, 230), new Color(230, 245, 255), new Color(230, 255, 230),
            new Color(255, 245, 220), new Color(245, 230, 255), new Color(240, 240, 240),
            new Color(255, 225, 200), new Color(210, 245, 230), new Color(240, 255, 240),
            new Color(255, 240, 245), new Color(240, 248, 255), new Color(245, 245, 220),
            new Color(250, 235, 215), new Color(255, 250, 240), new Color(240, 255, 255),
            new Color(245, 255, 250), new Color(255, 250, 250), new Color(253, 242, 233)
    };

    public AffectationPdfExporter(List<Etudiant> etudiants, List<Professeur> professeurs) {
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.generationDate = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        paginate(etudiants);
    }

    private Color getProfColor(Professeur prof) {
        if (prof == null)
            return null;
        String id = prof.getId() != null ? prof.getId() : prof.getNomComplet();
        if (id == null || id.trim().isEmpty())
            return null;
        return profColors.computeIfAbsent(id, key -> {
            int hash = Math.abs(key.hashCode());
            return PASTEL_COLORS[hash % PASTEL_COLORS.length];
        });
    }

    private List<String> wrapText(String text, int maxWidth, java.awt.FontMetrics fm) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            lines.add("");
            return lines;
        }
        String[] words = text.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (sb.length() == 0) {
                sb.append(word);
            } else {
                String test = sb.toString() + " " + word;
                if (fm.stringWidth(test) <= maxWidth) {
                    sb.append(" ").append(word);
                } else {
                    lines.add(sb.toString());
                    sb = new StringBuilder(word);
                }
            }
        }
        if (sb.length() > 0) {
            lines.add(sb.toString());
        }
        return lines;
    }

    private int calculateRowHeight(Etudiant e, java.awt.FontMetrics fm) {
        int maxLines = 1;
        String nom = e.getNom() != null ? e.getNom() : "";
        String prenom = e.getPrenom() != null ? e.getPrenom() : "";
        String enc = e.getEncadrant() != null ? e.getEncadrant().getNomComplet() : "Aucun";

        maxLines = Math.max(maxLines, wrapText(nom, 180 - 8, fm).size());
        maxLines = Math.max(maxLines, wrapText(prenom, 180 - 8, fm).size());
        maxLines = Math.max(maxLines, wrapText(enc, 220 - 8, fm).size());

        return maxLines * fm.getHeight() + 8;
    }

    private void paginate(List<Etudiant> list) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(1, 1,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        Font dataFont = new Font("Segoe UI", Font.PLAIN, 9);
        g2d.setFont(dataFont);
        java.awt.FontMetrics fm = g2d.getFontMetrics();
        g2d.dispose();

        List<Etudiant> currentPage = new ArrayList<>();
        int currentHeight = 0;
        int maxHeight = 380; // height limit per page

        for (Etudiant e : list) {
            int rowHeight = calculateRowHeight(e, fm);
            if (currentHeight + rowHeight > maxHeight && !currentPage.isEmpty()) {
                paginatedEtudiants.add(currentPage);
                currentPage = new ArrayList<>();
                currentHeight = 0;
            }
            currentPage.add(e);
            currentHeight += rowHeight;
        }
        if (!currentPage.isEmpty()) {
            paginatedEtudiants.add(currentPage);
        }
        if (paginatedEtudiants.isEmpty()) {
            paginatedEtudiants.add(new ArrayList<>());
        }
    }

    private void drawCell(Graphics2D g2d, String text, int colX, int colW, int y, int h, boolean center, Color bgColor,
            Color textColor, Font font, java.awt.FontMetrics fm) {
        g2d.setColor(bgColor);
        g2d.fillRect(colX, y, colW, h);
        g2d.setColor(Color.BLACK);
        g2d.drawRect(colX, y, colW, h);
        g2d.setFont(font);
        g2d.setColor(textColor);
        List<String> lines = wrapText(text, colW - 8, fm);
        int textHeight = lines.size() * fm.getHeight();
        int startY = y + (h - textHeight) / 2 + fm.getAscent();
        for (int j = 0; j < lines.size(); j++) {
            String line = lines.get(j);
            int startX = colX + 4;
            if (center) {
                startX = colX + (colW - fm.stringWidth(line)) / 2;
            }
            g2d.drawString(line, startX, startY + j * fm.getHeight());
        }
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        int totalPages = paginatedEtudiants.size();
        if (pageIndex >= totalPages) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());

        int startX = 70;
        int tableWidth = 700;

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String header1 = "Ecole Nationale des Sciences Appliquées - Al Hoceima";
        g2d.drawString(header1, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header1)) / 2, 45);

        String header2 = "Département Mathématiques et Informatique";
        g2d.drawString(header2, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header2)) / 2, 60);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        String header3 = "Affectations Étudiants ↔ Encadrants (PFE)";
        g2d.drawString(header3, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header3)) / 2, 80);

        g2d.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        String header4 = "Date de génération : " + generationDate;
        g2d.drawString(header4, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header4)) / 2, 95);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        String header5 = "Année Universitaire " + ConfigManager.getAnneeUniversitaire().replace("-", "/");
        g2d.drawString(header5, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header5)) / 2, 110);

        int wID = 40;
        int wNom = 180;
        int wPrenom = 180;
        int wFiliere = 80;
        int wEncadrant = 220;

        int cID = startX;
        int cNom = cID + wID;
        int cPrenom = cNom + wNom;
        int cFiliere = cPrenom + wPrenom;
        int cEncadrant = cFiliere + wFiliere;

        int y = 125;
        int headerHeight = 24;

        Font headerFont = new Font("Segoe UI", Font.BOLD, 9);
        g2d.setFont(headerFont);
        java.awt.FontMetrics fmHeader = g2d.getFontMetrics();

        Color headerBg = new Color(67, 113, 196);
        drawCell(g2d, "ID", cID, wID, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Nom d'étudiant", cNom, wNom, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Prénom d'étudiant", cPrenom, wPrenom, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);
        drawCell(g2d, "Filière", cFiliere, wFiliere, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);
        drawCell(g2d, "Encadrant", cEncadrant, wEncadrant, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);

        y += headerHeight;

        Font dataFont = new Font("Segoe UI", Font.PLAIN, 9);
        g2d.setFont(dataFont);
        java.awt.FontMetrics fmData = g2d.getFontMetrics();

        List<Etudiant> pageEtudiants = paginatedEtudiants.get(pageIndex);
        int overallIndex = 0;
        for (int p = 0; p < pageIndex; p++) {
            overallIndex += paginatedEtudiants.get(p).size();
        }

        for (int i = 0; i < pageEtudiants.size(); i++) {
            Etudiant e = pageEtudiants.get(i);
            int rowHeight = calculateRowHeight(e, fmData);
            int currentID = overallIndex + i + 1;

            String filiereStr = e.getFiliere() != null ? e.getFiliere() : "";
            if (filiereStr.equalsIgnoreCase("GL")) {
                filiereStr = "GI";
            }

            Color rowBgColor = Color.WHITE;
            boolean isEven = (i % 2 == 0);
            if (filiereStr.equalsIgnoreCase("GI")) {
                rowBgColor = isEven ? new Color(226, 239, 218) : new Color(198, 224, 180);
            } else if (filiereStr.equalsIgnoreCase("ID")) {
                rowBgColor = isEven ? new Color(221, 235, 247) : new Color(189, 215, 238);
            } else if (filiereStr.equalsIgnoreCase("TDIA")) {
                rowBgColor = isEven ? new Color(252, 228, 214) : new Color(244, 176, 132);
            }

            Professeur enc = e.getEncadrant();
            Color bgEnc = getProfColor(enc);
            if (bgEnc == null)
                bgEnc = rowBgColor;

            drawCell(g2d, String.valueOf(currentID), cID, wID, y, rowHeight, true, rowBgColor, Color.BLACK, dataFont,
                    fmData);
            drawCell(g2d, e.getNom() != null ? e.getNom() : "", cNom, wNom, y, rowHeight, false, rowBgColor,
                    Color.BLACK, dataFont, fmData);
            drawCell(g2d, e.getPrenom() != null ? e.getPrenom() : "", cPrenom, wPrenom, y, rowHeight, false, rowBgColor,
                    Color.BLACK, dataFont, fmData);
            drawCell(g2d, filiereStr, cFiliere, wFiliere, y, rowHeight, true, rowBgColor, Color.BLACK, dataFont,
                    fmData);
            drawCell(g2d, enc != null ? enc.getNomComplet() : "Non affecté", cEncadrant, wEncadrant, y, rowHeight,
                    false, bgEnc, Color.BLACK, dataFont, fmData);

            y += rowHeight;
        }

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2d.setColor(Color.BLACK);
        String pageStr = "Page " + (pageIndex + 1) + " / " + totalPages;
        g2d.drawString(pageStr, startX + (tableWidth - g2d.getFontMetrics().stringWidth(pageStr)) / 2, 570);

        return PAGE_EXISTS;
    }

    public static void exporter(List<Etudiant> etudiants, List<Professeur> professeurs, String chemin) {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE);
        Paper paper = pf.getPaper();
        paper.setSize(595.275, 841.89);
        double margin = 20.0;
        paper.setImageableArea(margin, margin, 595.275 - 2 * margin, 841.89 - 2 * margin);
        pf.setPaper(paper);

        job.setPrintable(new AffectationPdfExporter(etudiants, professeurs), pf);

        PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
        try {
            File f = new File(chemin);
            if (f.exists())
                f.delete();
            if (f.getParentFile() != null && !f.getParentFile().exists())
                f.getParentFile().mkdirs();
            attributes.add(new Destination(f.toURI()));
            job.print(attributes);
        } catch (PrinterException e) {
            System.err.println("Erreur d'impression PDF des affectations : " + e.getMessage());
        }
    }
}
