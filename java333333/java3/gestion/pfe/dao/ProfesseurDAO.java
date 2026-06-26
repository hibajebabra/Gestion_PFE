package gestion.pfe.dao;

import gestion.pfe.modele.Professeur;
import java.util.ArrayList;
import java.util.List;

public class ProfesseurDAO {
    public static List<Professeur> charger(String chemin) throws Exception {
        List<Professeur> professeurs = new ArrayList<>();
        List<String[]> lignes = ExcelParser.lireFeuilleOuPremier(chemin, "Profs");
        int compteur = 1;
        for (String[] l : lignes) {
            Professeur p = new Professeur();
            p.setId("PROF-" + compteur);
            p.setNom(l[0]);
            p.setPrenom(l[1]);
            p.setSpecialite(l[2]);
            int chargeMax = -1;
            try {
                if (l.length > 3 && l[3] != null && !l[3].trim().isEmpty()) {
                    chargeMax = Integer.parseInt(l[3].trim());
                }
            } catch (Exception ex) {
                System.err.println("Charge max invalide pour " + l[0] + ", valeur par défaut = -1");
            }
            p.setChargeMax(chargeMax);
            professeurs.add(p);
            compteur++;
        }
        return professeurs;
    }
}
