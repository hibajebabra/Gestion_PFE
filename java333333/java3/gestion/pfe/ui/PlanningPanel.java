package gestion.pfe.ui;

import gestion.pfe.modele.*;
import gestion.pfe.service.ExporteurPlanningPDF;
import gestion.pfe.service.PlanningService;
import gestion.pfe.service.AffectationService;
import gestion.pfe.service.HistoriqueService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PlanningPanel extends JPanel {
    private PlanningService planningService;
    private AffectationService affectationService;
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private List<Salle> salles;
    private List<Creneau> creneaux;

    private JTable table;
    private DefaultTableModel model;

    private HistoriqueService historiqueService;

    public PlanningPanel(JFrame parent, List<Etudiant> etudiants, List<Professeur> professeurs, List<Salle> salles, List<Creneau> creneaux, PlanningService planningService, AffectationService affectationService, HistoriqueService historiqueService) {
        this.planningService = planningService;
        this.affectationService = affectationService;
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.salles = salles;
        this.creneaux = creneaux;
        this.historiqueService = historiqueService;

        setLayout(new BorderLayout());

        JPanel boutonsPanel = new JPanel();
        JButton btnGenerer = new JButton("Générer le planning");
        JButton btnExporterPdf = new JButton("Exporter PDF");

        boutonsPanel.add(btnGenerer);
        boutonsPanel.add(btnExporterPdf);
        add(boutonsPanel, BorderLayout.NORTH);

        String[] columns = {"Date", "Heure", "Salle", "Nom", "Prénom", "Filière", "Encadrant", "Jury 1", "Jury 2"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnGenerer.addActionListener(e -> {
            if (!this.affectationService.isAffectationValidee()) {
                JOptionPane.showMessageDialog(this,
                        "Veuillez valider l'affectation dans l'onglet '2. Affectation' avant de générer le planning.",
                        "Affectation non validée",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                planningService.genererPlanning(this.etudiants, this.professeurs, this.salles, this.creneaux);
                
                List<Anomalie> anomalies = planningService.getAnomalies();
                if (!anomalies.isEmpty()) {
                    java.util.Set<String> typesTrouves = new java.util.LinkedHashSet<>();
                    for (Anomalie a : anomalies) {
                        if (a.getType() != null) {
                            typesTrouves.add(a.getType());
                        }
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append("Le planning n'a pas été généré car une anomalie a été détectée.\n\n");
                    sb.append("Type(s) d'anomalie :\n\n");
                    for (String type : typesTrouves) {
                        sb.append("* ").append(type).append("\n");
                    }
                    JOptionPane.showMessageDialog(this, sb.toString(), "Anomalie détectée", JOptionPane.WARNING_MESSAGE);
                    rafraichir();
                } else {
                    this.historiqueService.ajouterPlanning(new gestion.pfe.service.HistoriquePlanning(
                        java.time.LocalDate.now(), java.time.LocalTime.now(), planningService.getSoutenancesPlanifiees()
                    ));
                    rafraichir();
                    JOptionPane.showMessageDialog(this, "Planning généré avec succès.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur lors de la génération du planning : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnExporterPdf.addActionListener(e -> {
            try {
                if (planningService.getSoutenancesPlanifiees().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Aucun planning généré à exporter.", "Attention", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String path = "./data/output/planning_soutenances.pdf";
                ExporteurPlanningPDF.exporter(planningService.getSoutenancesPlanifiees(), path);
                JOptionPane.showMessageDialog(this, "Export PDF réussi dans " + path);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur d'export PDF : " + ex.getMessage());
            }
        });
    }

    public void rafraichir() {
        model.setRowCount(0);
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            String j1 = s.getJury().size() > 0 ? s.getJury().get(0).getNomComplet() : "";
            String j2 = s.getJury().size() > 1 ? s.getJury().get(1).getNomComplet() : "";
            model.addRow(new Object[]{
                    s.getCreneau().getDate(),
                    s.getCreneau().getHeureDebut() + "-" + s.getCreneau().getHeureFin(),
                    s.getSalle().getNom(),
                    s.getEtudiant().getNom(),
                    s.getEtudiant().getPrenom(),
                    s.getEtudiant().getFiliere(),
                    s.getEncadrant().getNomComplet(),
                    j1, j2
            });
        }
    }
}
