package gestion.pfe.main;

import gestion.pfe.dao.*;
import gestion.pfe.modele.*;
import gestion.pfe.service.AffectationService;
import gestion.pfe.service.PlanningService;
import gestion.pfe.ui.MainFrame;

import javax.swing.SwingUtilities;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                Properties config = new Properties();
                try (FileInputStream in = new FileInputStream("config.properties")) {
                    config.load(in);
                } catch (Exception e) {
                    System.out.println("config.properties introuvable, utilisation de valeurs par défaut.");
                    config.setProperty("excel.dossier.defaut", "./");
                }

                String path = config.getProperty("excel.dossier.defaut", "./");
                if (!path.endsWith("/") && !path.endsWith("\\")) {
                    path += "/";
                }
                
                // Charger les données
                List<Etudiant> etudiants = new ArrayList<>();
                List<Professeur> professeurs = new ArrayList<>();
                List<Salle> salles = new ArrayList<>();
                List<Creneau> creneaux = new ArrayList<>();
                
                String inputUniquePath = path + "INPUT.xlsx";
                boolean checkUnique = new java.io.File(inputUniquePath).exists();
                
                try {
                    etudiants = EtudiantDAO.charger(checkUnique ? inputUniquePath : path + "etudiant.xlsx");
                } catch (Exception e) {
                    System.out.println("Erreur chargement etudiants : " + e.getMessage());
                }
                
                try {
                    professeurs = ProfesseurDAO.charger(checkUnique ? inputUniquePath : path + "Liste des Profs.xlsx");
                } catch (Exception e) {
                    System.out.println("Erreur chargement professeurs : " + e.getMessage());
                }
                
                try {
                    salles = SalleDAO.charger(checkUnique ? inputUniquePath : path + "salles.xlsx");
                } catch (Exception e) {
                    System.out.println("Erreur chargement salles : " + e.getMessage());
                }
                
                try {
                    creneaux = CreneauDAO.charger(checkUnique ? inputUniquePath : path + "créneaux horaires.xlsx", config);
                } catch (Exception e) {
                    System.out.println("Erreur chargement creneaux : " + e.getMessage());
                }

                AffectationService affectationService = new AffectationService();
                PlanningService planningService = new PlanningService();
                gestion.pfe.service.HistoriqueService historiqueService = new gestion.pfe.service.HistoriqueService();

                MainFrame frame = new MainFrame(etudiants, professeurs, salles, creneaux, affectationService, planningService, config, historiqueService);
                frame.setVisible(true);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
