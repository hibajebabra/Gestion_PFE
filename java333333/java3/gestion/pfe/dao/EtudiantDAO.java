package gestion.pfe.dao;

import gestion.pfe.modele.Etudiant;
import java.util.ArrayList;
import java.util.List;

public class EtudiantDAO {
    public static List<Etudiant> charger(String chemin) throws Exception {
        List<Etudiant> etudiants = new ArrayList<>();
        List<String[]> lignes = ExcelParser.lireFeuilleOuPremier(chemin, "etudiant");
        for (String[] l : lignes) {
            if (l.length < 1 || l[0].trim().isEmpty()) continue;
            Etudiant e = new Etudiant();
            e.setNom(l[0].trim());
            e.setPrenom(l.length > 1 ? l[1].trim() : "");
            e.setFiliere(l.length > 2 ? l[2].trim() : "Inconnue");
            etudiants.add(e);
        }
        return etudiants;
    }
}
