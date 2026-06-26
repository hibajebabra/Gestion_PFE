package gestion.pfe.service;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {
    private static final String FILE_PATH = "config.properties";
    private Properties properties = new Properties();

    public Properties getProperties() {
        return properties;
    }

    public static String getAnneeUniversitaire() {
        Properties prop = new Properties();
        try (java.io.FileInputStream in = new java.io.FileInputStream("config.properties")) {
            prop.load(in);
        } catch (Exception ignored) {}
        return prop.getProperty("etablissement.annee", "2025-2026");
    }

    public void load() {
        try (FileInputStream fis = new FileInputStream(FILE_PATH)) {
            properties.load(fis);
        } catch (IOException e) {
            System.err.println("Warning: config.properties could not be loaded, using defaults.");
            setDefaults();
        }
    }

    public void save() {
        try (FileOutputStream fos = new FileOutputStream(FILE_PATH)) {
            properties.store(fos, "Updated via GUI Config Manager");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setDefaults() {
        properties.setProperty("excel.dossier.defaut", "./");
        properties.setProperty("export.dossier", "./");
        properties.setProperty("creneaux.matin.heures", "09:00,10:00,11:00");
        properties.setProperty("creneaux.apmidi.heures", "14:00,15:00,16:00,17:00");
        properties.setProperty("creneaux.duree.minutes", "60");
        properties.setProperty("creneaux.jours", "2025-06-10,2025-06-11,2025-06-12,2025-06-13");
        properties.setProperty("encadrement.min", "2");
        properties.setProperty("encadrement.max", "6");
        properties.setProperty("encadrement.cible", "4");
        properties.setProperty("jury.membres.exactement", "2");
        properties.setProperty("jury.encadrant.dans.jury", "false");
        properties.setProperty("pause.inter.soutenances.minutes", "60");
        properties.setProperty("export.pv.format", "PDF");
        properties.setProperty("etablissement.nom", "École Nationale des Sciences Appliquées");
        properties.setProperty("etablissement.annee", "2024-2025");
    }
}
