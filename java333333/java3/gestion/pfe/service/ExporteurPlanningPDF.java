package gestion.pfe.service;

import gestion.pfe.modele.Soutenance;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExporteurPlanningPDF implements Printable {
    private List<List<Soutenance>> paginatedSoutenances = new ArrayList<>();
    private Map<String, Color> profColors = new HashMap<>();

    private static final Color[] PASTEL_COLORS = {
            new Color(255, 230, 230), new Color(230, 245, 255), new Color(230, 255, 230),
            new Color(255, 245, 220), new Color(245, 230, 255), new Color(240, 240, 240),
            new Color(255, 225, 200), new Color(210, 245, 230), new Color(240, 255, 240),
            new Color(255, 240, 245), new Color(240, 248, 255), new Color(245, 245, 220),
            new Color(250, 235, 215), new Color(255, 250, 240), new Color(240, 255, 255),
            new Color(245, 255, 250), new Color(255, 250, 250), new Color(253, 242, 233),
            new Color(244, 246, 247), new Color(235, 245, 251), new Color(233, 247, 239),
            new Color(254, 249, 231), new Color(253, 235, 230), new Color(232, 248, 245)
    };

    public ExporteurPlanningPDF(List<Soutenance> soutenances) {
        paginate(soutenances);
    }

    private Color getProfColor(Professeur prof) {
        if (prof == null) {
            return null;
        }
        String id = prof.getId() != null ? prof.getId() : prof.getNomComplet();
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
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

    private int calculateRowHeight(Soutenance s, java.awt.FontMetrics fm) {
        int maxLines = 1;

        String enc = s.getEncadrant() != null ? s.getEncadrant().getNomComplet() : "Aucun";
        String j1 = s.getJury().size() > 0 ? s.getJury().get(0).getNomComplet() : "";
        String j2 = s.getJury().size() > 1 ? s.getJury().get(1).getNomComplet() : "";
        String nom = s.getEtudiant().getNom();
        String prenom = s.getEtudiant().getPrenom();

        maxLines = Math.max(maxLines, wrapText(enc, 110 - 8, fm).size());
        maxLines = Math.max(maxLines, wrapText(j1, 110 - 8, fm).size());
        maxLines = Math.max(maxLines, wrapText(j2, 110 - 8, fm).size());
        maxLines = Math.max(maxLines, wrapText(nom, 80 - 8, fm).size());
        maxLines = Math.max(maxLines, wrapText(prenom, 80 - 8, fm).size());

        return maxLines * fm.getHeight() + 8;
    }

    private void paginate(List<Soutenance> list) {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(1, 1,
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = img.createGraphics();
        Font dataFont = new Font("Segoe UI", Font.PLAIN, 9);
        g2d.setFont(dataFont);
        java.awt.FontMetrics fm = g2d.getFontMetrics();
        g2d.dispose();

        List<Soutenance> currentPage = new ArrayList<>();
        int currentHeight = 0;
        int maxHeight = 400;

        for (Soutenance s : list) {
            int rowHeight = calculateRowHeight(s, fm);
            if (currentHeight + rowHeight > maxHeight && !currentPage.isEmpty()) {
                paginatedSoutenances.add(currentPage);
                currentPage = new ArrayList<>();
                currentHeight = 0;
            }
            currentPage.add(s);
            currentHeight += rowHeight;
        }
        if (!currentPage.isEmpty()) {
            paginatedSoutenances.add(currentPage);
        }
        if (paginatedSoutenances.isEmpty()) {
            paginatedSoutenances.add(new ArrayList<>());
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
        if (pageIndex >= paginatedSoutenances.size()) {
            return NO_SUCH_PAGE;
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());

        int startX = 20;
        int tableWidth = 735;

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        String header1 = "Ecole Nationale des Sciences Appliquées - Al Hoceima";
        g2d.drawString(header1, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header1)) / 2, 45);

        String header2 = "Département Mathématiques et Informatique";
        g2d.drawString(header2, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header2)) / 2, 60);

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
        String header3 = "Planning des soutenances des Projets de Fin d'Etude";
        g2d.drawString(header3, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header3)) / 2, 80);

        g2d.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        String header4 = "(Première Session)";
        g2d.drawString(header4, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header4)) / 2, 95);

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        String header5 = "Année Universitaire " + ConfigManager.getAnneeUniversitaire().replace("-", "/");
        g2d.drawString(header5, startX + (tableWidth - g2d.getFontMetrics().stringWidth(header5)) / 2, 110);

        int wID = 25;
        int wEncadrant = 110;
        int wJury1 = 110;
        int wJury2 = 110;
        int wDate = 60;
        int wHeure = 75;
        int wSalle = 45;
        int wNom = 80;
        int wPrenom = 80;
        int wFiliere = 40;

        int cID = startX;
        int cEncadrant = cID + wID;
        int cJury1 = cEncadrant + wEncadrant;
        int cJury2 = cJury1 + wJury1;
        int cDate = cJury2 + wJury2;
        int cHeure = cDate + wDate;
        int cSalle = cHeure + wHeure;
        int cNom = cSalle + wSalle;
        int cPrenom = cNom + wNom;
        int cFiliere = cPrenom + wPrenom;

        int y = 125;
        int headerHeight = 24;

        Font headerFont = new Font("Segoe UI", Font.BOLD, 9);
        g2d.setFont(headerFont);
        java.awt.FontMetrics fmHeader = g2d.getFontMetrics();

        Color headerBg = new Color(67, 113, 196);
        drawCell(g2d, "ID", cID, wID, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Encadrant", cEncadrant, wEncadrant, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);
        drawCell(g2d, "Membre de jury 1", cJury1, wJury1, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);
        drawCell(g2d, "Membre de jury 2", cJury2, wJury2, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);
        drawCell(g2d, "Date", cDate, wDate, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Heure", cHeure, wHeure, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Salle", cSalle, wSalle, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Nom d'étudiant", cNom, wNom, y, headerHeight, true, headerBg, Color.WHITE, headerFont, fmHeader);
        drawCell(g2d, "Prénom d'étudiant", cPrenom, wPrenom, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);
        drawCell(g2d, "Filière", cFiliere, wFiliere, y, headerHeight, true, headerBg, Color.WHITE, headerFont,
                fmHeader);

        y += headerHeight;

        Font dataFont = new Font("Segoe UI", Font.PLAIN, 9);
        g2d.setFont(dataFont);
        java.awt.FontMetrics fmData = g2d.getFontMetrics();

        List<Soutenance> pageSoutenances = paginatedSoutenances.get(pageIndex);
        int overallIndex = 0;
        for (int p = 0; p < pageIndex; p++) {
            overallIndex += paginatedSoutenances.get(p).size();
        }

        for (int i = 0; i < pageSoutenances.size(); i++) {
            Soutenance s = pageSoutenances.get(i);
            int rowHeight = calculateRowHeight(s, fmData);
            int currentID = overallIndex + i + 1;

            String filiereStr = s.getEtudiant().getFiliere() != null ? s.getEtudiant().getFiliere() : "";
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

            Professeur enc = s.getEncadrant();
            Professeur j1 = s.getJury().size() > 0 ? s.getJury().get(0) : null;
            Professeur j2 = s.getJury().size() > 1 ? s.getJury().get(1) : null;

            Color bgEnc = getProfColor(enc);
            Color bgJury1 = getProfColor(j1);
            Color bgJury2 = getProfColor(j2);

            if (bgEnc == null)
                bgEnc = rowBgColor;
            if (bgJury1 == null)
                bgJury1 = rowBgColor;
            if (bgJury2 == null)
                bgJury2 = rowBgColor;

            drawCell(g2d, String.valueOf(currentID), cID, wID, y, rowHeight, true, rowBgColor, Color.BLACK, dataFont,
                    fmData);
            drawCell(g2d, enc != null ? enc.getNomComplet() : "Aucun", cEncadrant, wEncadrant, y, rowHeight, false,
                    bgEnc, Color.BLACK, dataFont, fmData);
            drawCell(g2d, j1 != null ? j1.getNomComplet() : "", cJury1, wJury1, y, rowHeight, false, bgJury1,
                    Color.BLACK, dataFont, fmData);
            drawCell(g2d, j2 != null ? j2.getNomComplet() : "", cJury2, wJury2, y, rowHeight, false, bgJury2,
                    Color.BLACK, dataFont, fmData);
            drawCell(g2d, s.getCreneau().getDate().toString(), cDate, wDate, y, rowHeight, true, rowBgColor,
                    Color.BLACK, dataFont, fmData);
            drawCell(g2d, s.getCreneau().getHeureDebut() + " - " + s.getCreneau().getHeureFin(), cHeure, wHeure, y,
                    rowHeight, true, rowBgColor, Color.BLACK, dataFont, fmData);
            drawCell(g2d, s.getSalle().getNom(), cSalle, wSalle, y, rowHeight, true, rowBgColor, Color.BLACK, dataFont,
                    fmData);
            drawCell(g2d, s.getEtudiant().getNom(), cNom, wNom, y, rowHeight, false, rowBgColor, Color.BLACK, dataFont,
                    fmData);
            drawCell(g2d, s.getEtudiant().getPrenom(), cPrenom, wPrenom, y, rowHeight, false, rowBgColor, Color.BLACK,
                    dataFont, fmData);
            drawCell(g2d, filiereStr, cFiliere, wFiliere, y, rowHeight, true, rowBgColor, Color.BLACK, dataFont,
                    fmData);

            y += rowHeight;
        }

        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2d.setColor(Color.BLACK);
        String pageStr = "Page " + (pageIndex + 1) + " / " + paginatedSoutenances.size();
        g2d.drawString(pageStr, startX + (tableWidth - g2d.getFontMetrics().stringWidth(pageStr)) / 2, 570);

        return PAGE_EXISTS;
    }

    public static void exporter(List<Soutenance> soutenances, String chemin) {
        PrinterJob job = PrinterJob.getPrinterJob();

        PageFormat pf = job.defaultPage();
        pf.setOrientation(PageFormat.LANDSCAPE);

        Paper paper = pf.getPaper();

        paper.setSize(595.275, 841.89);
        double margin = 20.0;
        paper.setImageableArea(margin, margin, 595.275 - 2 * margin, 841.89 - 2 * margin);
        pf.setPaper(paper);

        job.setPrintable(new ExporteurPlanningPDF(soutenances), pf);

        PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet();
        try {
            File f = new File(chemin);
            if (f.exists()) {
                f.delete();
            }
            if (f.getParentFile() != null && !f.getParentFile().exists()) {
                f.getParentFile().mkdirs();
            }
            attributes.add(new Destination(f.toURI()));
            job.print(attributes);
        } catch (PrinterException e) {
            System.err.println("Erreur d'impression du planning PDF: " + e.getMessage());
        }
    }
}
