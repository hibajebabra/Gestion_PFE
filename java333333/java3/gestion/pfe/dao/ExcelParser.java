package gestion.pfe.dao;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class ExcelParser {

    private static Document parseXML(InputStream is) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(is);
    }

    public static List<String[]> lire(String chemin) throws Exception {
        return lire(chemin, "sheet1.xml");
    }

    public static List<String[]> lire(String chemin, String sheetXmlName) throws Exception {
        ZipFile zip = new ZipFile(chemin);

        List<String> sharedStrings = new ArrayList<>();
        ZipEntry ssEntry = zip.getEntry("xl/sharedStrings.xml");
        if (ssEntry != null) {
            Document doc = parseXML(zip.getInputStream(ssEntry));
            NodeList si = doc.getElementsByTagName("si");
            for (int i = 0; i < si.getLength(); i++) {
                sharedStrings.add(si.item(i).getTextContent().trim());
            }
        }

        String fullPath = sheetXmlName.startsWith("worksheets/") ? "xl/" + sheetXmlName : "xl/worksheets/" + sheetXmlName;
        ZipEntry sheetEntry = zip.getEntry(fullPath);
        if (sheetEntry == null) {
            sheetEntry = zip.getEntry("xl/worksheets/" + sheetXmlName);
        }
        if (sheetEntry == null) {
            zip.close();
            throw new Exception("Feuille " + sheetXmlName + " introuvable dans " + chemin);
        }
        Document sheet = parseXML(zip.getInputStream(sheetEntry));
        NodeList rows = sheet.getElementsByTagName("row");

        List<String[]> result = new ArrayList<>();
        for (int r = 1; r < rows.getLength(); r++) { // ignorer la première ligne
            Element row = (Element) rows.item(r);
            NodeList cells = row.getElementsByTagName("c");
            String[] ligne = new String[10];
            Arrays.fill(ligne, "");
            for (int c = 0; c < cells.getLength(); c++) {
                Element cell = (Element) cells.item(c);
                String ref = cell.getAttribute("r");
                int colIdx = colLetterToIndex(ref);
                if (colIdx >= 10) continue;
                String type = cell.getAttribute("t");
                NodeList v = cell.getElementsByTagName("v");
                if (v.getLength() > 0) {
                    String val = v.item(0).getTextContent().trim();
                    if ("s".equals(type)) {
                        try {
                            ligne[colIdx] = sharedStrings.get(Integer.parseInt(val));
                        } catch (Exception e) {
                            ligne[colIdx] = val;
                        }
                    } else {
                        ligne[colIdx] = val;
                    }
                }
            }
            if (!ligne[0].trim().isEmpty()) {
                result.add(ligne);
            }
        }
        zip.close();
        return result;
    }

    public static String getSheetXmlName(String chemin, String nomOnglet) throws Exception {
        ZipFile zip = new ZipFile(chemin);
        
        ZipEntry wbEntry = zip.getEntry("xl/workbook.xml");
        if (wbEntry == null) {
            zip.close();
            throw new Exception("Fichier xl/workbook.xml introuvable dans " + chemin);
        }
        Document wbDoc = parseXML(zip.getInputStream(wbEntry));
        NodeList sheets = wbDoc.getElementsByTagName("sheet");
        String rId = null;
        for (int i = 0; i < sheets.getLength(); i++) {
            Element sheet = (Element) sheets.item(i);
            String name = sheet.getAttribute("name");
            if (name.equalsIgnoreCase(nomOnglet) || name.toLowerCase().contains(nomOnglet.toLowerCase())) {
                rId = sheet.getAttribute("r:id");
                break;
            }
        }
        
        if (rId == null) {
            zip.close();
            throw new Exception("Onglet '" + nomOnglet + "' introuvable dans xl/workbook.xml");
        }
        
        ZipEntry relsEntry = zip.getEntry("xl/_rels/workbook.xml.rels");
        if (relsEntry == null) {
            zip.close();
            throw new Exception("Fichier xl/_rels/workbook.xml.rels introuvable");
        }
        Document relsDoc = parseXML(zip.getInputStream(relsEntry));
        NodeList rels = relsDoc.getElementsByTagName("Relationship");
        String target = null;
        for (int i = 0; i < rels.getLength(); i++) {
            Element rel = (Element) rels.item(i);
            if (rId.equals(rel.getAttribute("Id"))) {
                target = rel.getAttribute("Target");
                break;
            }
        }
        
        zip.close();
        if (target == null) {
            throw new Exception("Relation introuvable pour rId: " + rId);
        }
        
        return target;
    }

    public static List<String[]> lireFeuille(String chemin, String nomOnglet) throws Exception {
        String sheetXmlName = getSheetXmlName(chemin, nomOnglet);
        return lire(chemin, sheetXmlName);
    }

    public static List<String[]> lireFeuilleOuPremier(String chemin, String nomOnglet) throws Exception {
        try {
            return lireFeuille(chemin, nomOnglet);
        } catch (Exception e) {
            System.out.println("Onglet '" + nomOnglet + "' introuvable. Lecture du premier onglet.");
            return lire(chemin);
        }
    }

    private static int colLetterToIndex(String ref) {
        String letters = ref.replaceAll("[^A-Z]", "");
        int idx = 0;
        for (char ch : letters.toCharArray()) {
            idx = idx * 26 + (ch - 'A' + 1);
        }
        return idx - 1;
    }
}
