package gestion.pfe.dao;

import gestion.pfe.modele.Creneau;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class CreneauDAO {
    public static List<Creneau> charger(String chemin, Properties config) throws Exception {
        File file = new File(chemin);
        List<Creneau> creneaux = new ArrayList<>();
        if (file.exists()) {
            List<String[]> lignes = ExcelParser.lireFeuilleOuPremier(chemin, "créneaux horaires");
            String[] jours = config.getProperty("creneaux.jours", "").split(",");
            for (String[] l : lignes) {
                if (l.length == 0 || l[0].trim().isEmpty()) continue;
                try {
                    String plage = l[0].trim();
                    if (!plage.contains("-")) continue;
                    String[] parts = plage.split("-");
                    if (parts.length != 2) continue;
                    
                    LocalTime heureDebut = LocalTime.parse(parts[0].trim());
                    LocalTime heureFin = LocalTime.parse(parts[1].trim());
                    String type = heureDebut.isBefore(LocalTime.of(12, 0)) ? "MATIN" : "APRES_MIDI";

                    for (String jourStr : jours) {
                        if (jourStr.trim().isEmpty()) continue;
                        LocalDate date = LocalDate.parse(jourStr.trim());
                        creneaux.add(new Creneau(date, heureDebut, heureFin, type));
                    }
                } catch (Exception ex) {
                    System.out.println("Ignoré ligne creneau invalide : " + String.join(" | ", l));
                }
            }
        }
        
        if (creneaux.isEmpty()) {
            return genererParDefaut(config);
        }
        return creneaux;
    }

    public static List<Creneau> genererParDefaut(Properties config) {
        List<Creneau> creneaux = new ArrayList<>();
        String[] jours = config.getProperty("creneaux.jours", "").split(",");

        for (String jourStr : jours) {
            if (jourStr.trim().isEmpty()) continue;
            LocalDate date = LocalDate.parse(jourStr.trim());
            creneaux.add(new Creneau(date, LocalTime.of(9, 0), LocalTime.of(10, 0), "MATIN"));
            creneaux.add(new Creneau(date, LocalTime.of(14, 0), LocalTime.of(15, 0), "APRES_MIDI"));
        }
        return creneaux;
    }
}
