package gestion.pfe.dao;

import gestion.pfe.modele.Salle;
import java.util.ArrayList;
import java.util.List;

public class SalleDAO {
    public static List<Salle> charger(String chemin) throws Exception {
        List<Salle> salles = new ArrayList<>();
        List<String[]> lignes = ExcelParser.lireFeuilleOuPremier(chemin, "salles");
        for (String[] l : lignes) {
            Salle s = new Salle();
            s.setId(l[0]);
            s.setNom(l[1].trim().isEmpty() ? l[0] : l[1]);
            int capacite = 30;
            try {
                if (!l[2].trim().isEmpty()) capacite = Integer.parseInt(l[2].trim());
            } catch (Exception ex) {
                 System.err.println("Capacité invalide pour salle " + l[0] + ", valeur par défaut = 30");
            }
            s.setCapacite(capacite);
            salles.add(s);
        }
        return salles;
    }
}
