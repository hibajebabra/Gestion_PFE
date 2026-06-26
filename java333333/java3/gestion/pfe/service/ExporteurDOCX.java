package gestion.pfe.service;

import gestion.pfe.modele.PVEvaluation;

import java.io.File;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class ExporteurDOCX {
    private static File findLogoFile(String name) {
        String[] paths = {
            "resources/logos/" + name,
            "java3/resources/logos/" + name,
            "java333333/java3/resources/logos/" + name,
            "../resources/logos/" + name
        };
        for (String path : paths) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                return f;
            }
        }
        return null;
    }

    private static String getDrawingXml(String rId, String name, int widthPx, int heightPx) {
        long cx = widthPx * 9525L;
        long cy = heightPx * 9525L;
        return "<w:drawing>" +
               "<wp:inline distT=\"0\" distB=\"0\" distL=\"0\" distR=\"0\">" +
               "<wp:extent cx=\"" + cx + "\" cy=\"" + cy + "\"/>" +
               "<wp:effectExtent l=\"0\" t=\"0\" r=\"0\" b=\"0\"/>" +
               "<wp:docPr id=\"1\" name=\"" + name + "\"/>" +
               "<wp:cNvGraphicFramePr>" +
               "<a:graphicFrameLocks xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\" noChangeAspect=\"1\"/>" +
               "</wp:cNvGraphicFramePr>" +
               "<a:graphic xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\">" +
               "<a:graphicData uri=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">" +
               "<pic:pic xmlns:pic=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">" +
               "<pic:nvPicPr>" +
               "<pic:cNvPr id=\"0\" name=\"" + name + "\"/>" +
               "<pic:cNvPicPr/>" +
               "</pic:nvPicPr>" +
               "<pic:blipFill>" +
               "<a:blip r:embed=\"" + rId + "\"/>" +
               "<a:stretch>" +
               "<a:fillRect/>" +
               "</a:stretch>" +
               "</pic:blipFill>" +
               "<pic:spPr>" +
               "<a:xfrm>" +
               "<a:off x=\"0\" y=\"0\"/>" +
               "<a:ext cx=\"" + cx + "\" cy=\"" + cy + "\"/>" +
               "</a:xfrm>" +
               "<a:prstGeom prst=\"rect\">" +
               "<a:avLst/>" +
               "</a:prstGeom>" +
               "</pic:spPr>" +
               "</pic:pic>" +
               "</a:graphicData>" +
               "</a:graphic>" +
               "</wp:inline>" +
               "</w:drawing>";
    }

    public static void exporter(PVEvaluation pv, String chemin) throws Exception {
        File file = new File(chemin);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }

        File fileUae = findLogoFile("logo_uae.png");
        File fileEnsah = findLogoFile("logo_ensah.png");

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file))) {
            ZipEntry entryContentTypes = new ZipEntry("[Content_Types].xml");
            zos.putNextEntry(entryContentTypes);
            String contentTypes = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                    "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">\n" +
                    "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>\n" +
                    "<Default Extension=\"xml\" ContentType=\"application/xml\"/>\n" +
                    "<Default Extension=\"png\" ContentType=\"image/png\"/>\n" +
                    "<Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>\n" +
                    "</Types>";
            zos.write(contentTypes.getBytes("UTF-8"));
            zos.closeEntry();

            ZipEntry entryRels = new ZipEntry("_rels/.rels");
            zos.putNextEntry(entryRels);
            String rels = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                    "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n" +
                    "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>\n" +
                    "</Relationships>";
            zos.write(rels.getBytes("UTF-8"));
            zos.closeEntry();

            if (fileUae != null || fileEnsah != null) {
                ZipEntry entryDocRels = new ZipEntry("word/_rels/document.xml.rels");
                zos.putNextEntry(entryDocRels);
                StringBuilder relsXml = new StringBuilder();
                relsXml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
                       .append("<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n");
                if (fileUae != null) {
                    relsXml.append("  <Relationship Id=\"rIdLogoUAE\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/image\" Target=\"media/logo_uae.png\"/>\n");
                }
                if (fileEnsah != null) {
                    relsXml.append("  <Relationship Id=\"rIdLogoENSAH\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/image\" Target=\"media/logo_ensah.png\"/>\n");
                }
                relsXml.append("</Relationships>");
                zos.write(relsXml.toString().getBytes("UTF-8"));
                zos.closeEntry();
            }

            if (fileUae != null) {
                ZipEntry imgEntry = new ZipEntry("word/media/logo_uae.png");
                zos.putNextEntry(imgEntry);
                try (java.io.FileInputStream fis = new java.io.FileInputStream(fileUae)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        zos.write(buffer, 0, bytesRead);
                    }
                }
                zos.closeEntry();
            }

            if (fileEnsah != null) {
                ZipEntry imgEntry = new ZipEntry("word/media/logo_ensah.png");
                zos.putNextEntry(imgEntry);
                try (java.io.FileInputStream fis = new java.io.FileInputStream(fileEnsah)) {
                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        zos.write(buffer, 0, bytesRead);
                    }
                }
                zos.closeEntry();
            }

            ZipEntry entryDoc = new ZipEntry("word/document.xml");
            zos.putNextEntry(entryDoc);

            StringBuilder docXml = new StringBuilder();
            docXml.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
                    .append("<w:document\n")
                    .append("  xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\"\n")
                    .append("  xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"\n")
                    .append("  xmlns:wp=\"http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing\"\n")
                    .append("  xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\"\n")
                    .append("  xmlns:pic=\"http://schemas.openxmlformats.org/drawingml/2006/picture\">\n")
                    .append("<w:body>\n");

            if (fileUae != null || fileEnsah != null) {
                docXml.append("<w:tbl>\n")
                      .append("  <w:tblPr>\n")
                      .append("    <w:tblW w:w=\"10000\" w:type=\"dxa\"/>\n")
                      .append("    <w:tblBorders>\n")
                      .append("      <w:top w:val=\"none\"/>\n")
                      .append("      <w:left w:val=\"none\"/>\n")
                      .append("      <w:bottom w:val=\"none\"/>\n")
                      .append("      <w:right w:val=\"none\"/>\n")
                      .append("      <w:insideH w:val=\"none\"/>\n")
                      .append("      <w:insideV w:val=\"none\"/>\n")
                      .append("    </w:tblBorders>\n")
                      .append("    <w:tblLayout w:type=\"fixed\"/>\n")
                      .append("  </w:tblPr>\n")
                      .append("  <w:tblGrid>\n")
                      .append("    <w:gridCol w:w=\"1500\"/>\n")
                      .append("    <w:gridCol w:w=\"7000\"/>\n")
                      .append("    <w:gridCol w:w=\"1500\"/>\n")
                      .append("  </w:tblGrid>\n")
                      .append("  <w:tr>\n");

                // Cell 1 (UAE Logo)
                docXml.append("    <w:tc>\n")
                      .append("      <w:tcPr><w:tcW w:w=\"1500\" w:type=\"dxa\"/></w:tcPr>\n");
                if (fileUae != null) {
                    docXml.append("      <w:p><w:pPr><w:jc w:val=\"left\"/><w:spacing w:before=\"0\" w:after=\"0\"/></w:pPr><w:r>")
                          .append(getDrawingXml("rIdLogoUAE", "logo_uae.png", 72, 90))
                          .append("</w:r></w:p>\n");
                } else {
                    docXml.append("      <w:p><w:r><w:t></w:t></w:r></w:p>\n");
                }
                docXml.append("    </w:tc>\n");

                // Cell 2 (Center Text)
                docXml.append("    <w:tc>\n")
                      .append("      <w:tcPr><w:tcW w:w=\"7000\" w:type=\"dxa\"/></w:tcPr>\n")
                      .append("      <w:p>\n")
                      .append("        <w:pPr><w:jc w:val=\"center\"/><w:spacing w:before=\"0\" w:after=\"20\"/></w:pPr>\n")
                      .append("        <w:r><w:rPr><w:b w:val=\"true\"/></w:rPr><w:t>UNIVERSITE ABDELMALEK ESSAADI</w:t></w:r>\n")
                      .append("      </w:p>\n")
                      .append("      <w:p>\n")
                      .append("        <w:pPr><w:jc w:val=\"center\"/><w:spacing w:before=\"0\" w:after=\"20\"/></w:pPr>\n")
                      .append("        <w:r><w:rPr><w:b w:val=\"true\"/></w:rPr><w:t>Ecole Nationale des Sciences Appliquées d'Al-Hoceima - Maroc</w:t></w:r>\n")
                      .append("      </w:p>\n")
                      .append("    </w:tc>\n");

                // Cell 3 (ENSAH Logo)
                docXml.append("    <w:tc>\n")
                      .append("      <w:tcPr><w:tcW w:w=\"1500\" w:type=\"dxa\"/></w:tcPr>\n");
                if (fileEnsah != null) {
                    docXml.append("      <w:p><w:pPr><w:jc w:val=\"right\"/><w:spacing w:before=\"0\" w:after=\"0\"/></w:pPr><w:r>")
                          .append(getDrawingXml("rIdLogoENSAH", "logo_ensah.png", 90, 72))
                          .append("</w:r></w:p>\n");
                } else {
                    docXml.append("      <w:p><w:r><w:t></w:t></w:r></w:p>\n");
                }
                docXml.append("    </w:tc>\n")
                      .append("  </w:tr>\n")
                      .append("</w:tbl>\n");
            } else {
                docXml.append("<w:p>\n")
                      .append("  <w:pPr><w:jc w:val=\"center\"/><w:spacing w:before=\"0\" w:after=\"20\"/></w:pPr>\n")
                      .append("  <w:r><w:rPr><w:b w:val=\"true\"/></w:rPr><w:t>UNIVERSITE ABDELMALEK ESSAADI</w:t></w:r>\n")
                      .append("</w:p>\n")
                      .append("<w:p>\n")
                      .append("  <w:pPr><w:jc w:val=\"center\"/><w:spacing w:before=\"0\" w:after=\"20\"/></w:pPr>\n")
                      .append("  <w:r><w:rPr><w:b w:val=\"true\"/></w:rPr><w:t>Ecole Nationale des Sciences Appliquées d'Al-Hoceima - Maroc</w:t></w:r>\n")
                      .append("</w:p>\n");
            }

            addEmptyLine(docXml);

            addCenteredTitle(docXml, "Département de Mathématiques et Informatique", false);
            addCenteredTitle(docXml, "Fiche d'évaluation du Projet de Fin d'Étude", true);
            addCenteredTitle(docXml, "Année Universitaire : " + ConfigManager.getAnneeUniversitaire(), false);
            addEmptyLine(docXml);

            addLabeledRow(docXml, "Nom - Prénom de l'élève ingénieur : ",
                    pv.getNomEtudiant() + " " + pv.getPrenomEtudiant());
            addLabeledRow(docXml, "Filière : ", pv.getFiliere() == null ? "N/A" : pv.getFiliere());
            addLabeledRow(docXml, "Intitulé du rapport : ",
                    "..................................................................................");
            addEmptyLine(docXml);

            addUnderlinedLabel(docXml, "Membres du jury et encadrant(e) :");
            addText(docXml, pv.getNomEncadrant());
            java.util.List<String> jury = pv.getNomsJury();
            for (String p : jury) {
                addText(docXml, p);
            }
            addEmptyLine(docXml);

            addUnderlinedLabel(docXml, "Grille d'évaluation :");
            addLabeledRow(docXml, "- Note du Contenu (Appréciation entreprise) : ", "C = ........... / 20");
            addLabeledRow(docXml, "- Note du Mémoire : ", "M = ........... / 20");
            addLabeledRow(docXml, "- Note de la Soutenance : ", "S = ........... / 20");
            addLabeledRow(docXml, "- MOYENNE GLOBAL (C * 0.5 + M * 0.2 + S * 0.3) : ", "Moyenne = ........... / 20");
            addEmptyLine(docXml);

            addLabeledRow(docXml, "Soutenance planifiée le : ",
                    pv.getDateSoutenance() + " à " + pv.getHeureSoutenance() + " (Salle " + pv.getNomSalle() + ")");
            addEmptyLine(docXml);

            addUnderlinedLabel(docXml, "Signature des membres du jury :");
            addEmptyLine(docXml);
            StringBuilder signatures = new StringBuilder();
            signatures.append(pv.getNomEncadrant()).append("          ");
            if (jury.size() > 0)
                signatures.append(jury.get(0)).append("          ");
            if (jury.size() > 1)
                signatures.append(jury.get(1));
            addText(docXml, signatures.toString());

            docXml.append("  <w:sectPr>\n")
                  .append("    <w:pgSz w:w=\"11907\" w:h=\"16839\"/>\n")
                  .append("    <w:pgMar w:top=\"1000\" w:bottom=\"1000\" w:left=\"1200\" w:right=\"1200\" w:header=\"720\" w:footer=\"720\" w:gutter=\"0\"/>\n")
                  .append("  </w:sectPr>\n")
                  .append("</w:body></w:document>");

            zos.write(docXml.toString().getBytes("UTF-8"));
            zos.closeEntry();
        }
    }

    private static void addCenteredTitle(StringBuilder sb, String text, boolean bold) {
        sb.append("<w:p><w:pPr><w:jc w:val=\"center\"/><w:spacing w:before=\"0\" w:after=\"40\"/></w:pPr><w:r><w:rPr>");
        if (bold)
            sb.append("<w:b w:val=\"true\"/>");
        sb.append("</w:rPr><w:t>").append(text).append("</w:t></w:r></w:p>\n");
    }

    private static void addUnderlinedLabel(StringBuilder sb, String text) {
        sb.append("<w:p><w:pPr><w:spacing w:before=\"80\" w:after=\"40\"/></w:pPr><w:r><w:rPr><w:b w:val=\"true\"/><w:u w:val=\"single\"/></w:rPr><w:t>")
                .append(text).append("</w:t></w:r></w:p>\n");
    }

    private static void addLabeledRow(StringBuilder sb, String label, String value) {
        sb.append("<w:p>")
                .append("<w:pPr><w:spacing w:before=\"0\" w:after=\"30\"/></w:pPr>")
                .append("<w:r><w:rPr><w:b w:val=\"true\"/></w:rPr><w:t>").append(label).append("</w:t></w:r>")
                .append("<w:r><w:t>").append(value).append("</w:t></w:r>")
                .append("</w:p>\n");
    }

    private static void addText(StringBuilder sb, String text) {
        sb.append("<w:p><w:pPr><w:spacing w:before=\"0\" w:after=\"20\"/></w:pPr><w:r><w:t>").append(text).append("</w:t></w:r></w:p>\n");
    }

    private static void addEmptyLine(StringBuilder sb) {
        sb.append("<w:p><w:pPr><w:spacing w:before=\"0\" w:after=\"0\"/></w:pPr><w:r><w:rPr><w:sz w:val=\"10\"/></w:rPr><w:t></w:t></w:r></w:p>\n");
    }
}
