package gestion.pfe.ui;

import gestion.pfe.modele.*;
import gestion.pfe.service.AffectationService;
import gestion.pfe.service.PlanningService;
import gestion.pfe.service.HistoriqueService;
import gestion.pfe.observer.IObserver;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Properties;

public class MainFrame extends JFrame implements IObserver {
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private List<Salle> salles;
    private List<Creneau> creneaux;
    private AffectationService affectationService;
    private PlanningService planningService;
    private HistoriqueService historiqueService;

    private JTabbedPane tabbedPane;
    private FichiersPanel fichiersPanel;
    private AffectationPanel affectationPanel;
    private PlanningPanel planningPanel;
    private GenerationPanel generationPanel;
    private HistoriquePanel historiquePanel;
    private JLabel statusLabel;

    public MainFrame(List<Etudiant> etudiants, List<Professeur> professeurs, List<Salle> salles, List<Creneau> creneaux,
            AffectationService affectationService, PlanningService planningService, Properties config,
            HistoriqueService historiqueService) {
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.salles = salles;
        this.creneaux = creneaux;
        this.affectationService = affectationService;
        this.planningService = planningService;
        this.historiqueService = historiqueService;

        setTitle("Gestion des PFEs");
        setSize(1024, 768);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));

        fichiersPanel = new FichiersPanel(this, config);
        affectationPanel = new AffectationPanel(this, etudiants, professeurs, affectationService, historiqueService);
        planningPanel = new PlanningPanel(this, etudiants, professeurs, salles, creneaux, planningService,
                affectationService, historiqueService);
        generationPanel = new GenerationPanel(planningService);
        historiquePanel = new HistoriquePanel(historiqueService);

        DashboardPanel dashboardPanel = new DashboardPanel(affectationService, planningService, etudiants, professeurs);

        tabbedPane.addTab(" Fichiers & Config", fichiersPanel);
        tabbedPane.addTab(" Affectation", affectationPanel);
        tabbedPane.addTab(" Planning", planningPanel);
        tabbedPane.addTab(" Dashboard", dashboardPanel);
        tabbedPane.addTab(" Génération PV", generationPanel);
        tabbedPane.addTab(" Historique", historiquePanel);

        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedComponent() == fichiersPanel) {
                fichiersPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == affectationPanel) {
                affectationPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == planningPanel) {
                planningPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == generationPanel) {
                generationPanel.rafraichir();
            } else if (tabbedPane.getSelectedComponent() == historiquePanel) {
                historiquePanel.rafraichirTout();
            }
        });

        add(tabbedPane, BorderLayout.CENTER);

        statusLabel = new JLabel(" Prêt");
        statusLabel.setBorder(BorderFactory.createEtchedBorder());
        statusLabel.setForeground(Color.BLUE);
        add(statusLabel, BorderLayout.SOUTH);

        affectationService.addObserver(this);
        planningService.addObserver(this);
    }

    @Override
    public void update(String message) {
        statusLabel.setText(" Dernière action : " + message);
        rafraichirTout();
    }

    public void rafraichirTout() {
        if (fichiersPanel != null)
            fichiersPanel.rafraichir();
        if (affectationPanel != null)
            affectationPanel.rafraichir();
        if (planningPanel != null)
            planningPanel.rafraichir();
        if (generationPanel != null)
            generationPanel.rafraichir();
        if (historiquePanel != null)
            historiquePanel.rafraichirTout();
    }

    public List<Etudiant> getEtudiants() {
        return etudiants;
    }

    public List<Professeur> getProfesseurs() {
        return professeurs;
    }

    public List<Salle> getSalles() {
        return salles;
    }

    public List<Creneau> getCreneaux() {
        return creneaux;
    }
}
