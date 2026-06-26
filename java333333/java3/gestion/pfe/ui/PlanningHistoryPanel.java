package gestion.pfe.ui;

import gestion.pfe.modele.Soutenance;
import gestion.pfe.service.ExporteurPlanningPDF;
import gestion.pfe.service.HistoriquePlanning;
import gestion.pfe.service.HistoriqueService;

import javax.swing.*;
import java.util.List;

public class PlanningHistoryPanel extends AbstractHistoryPanel {
    private HistoriqueService historiqueService;

    public PlanningHistoryPanel(HistoriqueService historiqueService) {
        super("Historique des Plannings",
              new String[]{"ID", "Date Génération", "Heure Génération", "Nombre de Soutenances"},
              new String[]{"Date", "Heure", "Salle", "Étudiant", "Encadrant", "Membre Jury 1", "Membre Jury 2"});
        this.historiqueService = historiqueService;
        chargerDonnees();
    }

    @Override
    protected void chargerDonnees() {
        modelMaster.setRowCount(0);
        modelDetail.setRowCount(0);
        List<HistoriquePlanning> list = historiqueService.getHistoriquePlannings();
        for (int i = 0; i < list.size(); i++) {
            HistoriquePlanning hp = list.get(i);
            modelMaster.addRow(new Object[]{
                    (i + 1),
                    hp.getDate().format(DATE_FORMAT),
                    hp.getTime().format(TIME_FORMAT),
                    hp.getSoutenances().size()
            });
        }
    }

    @Override
    protected void afficherDetails(int masterModelIndex) {
        modelDetail.setRowCount(0);
        List<HistoriquePlanning> list = historiqueService.getHistoriquePlannings();
        if (masterModelIndex >= 0 && masterModelIndex < list.size()) {
            HistoriquePlanning hp = list.get(masterModelIndex);
            for (Soutenance s : hp.getSoutenances()) {
                String j1 = s.getJury().size() > 0 ? s.getJury().get(0).getNomComplet() : "";
                String j2 = s.getJury().size() > 1 ? s.getJury().get(1).getNomComplet() : "";
                modelDetail.addRow(new Object[]{
                        s.getCreneau().getDate(),
                        s.getCreneau().getHeureDebut() + "-" + s.getCreneau().getHeureFin(),
                        s.getSalle().getNom(),
                        s.getEtudiant().getNomComplet(),
                        s.getEncadrant().getNomComplet(),
                        j1,
                        j2
                });
            }
        }
    }

    @Override
    protected void exporterPdf() {
        int selectedRow = tblMaster.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un planning dans la liste du haut.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelIndex = selectedRow;
        List<HistoriquePlanning> list = historiqueService.getHistoriquePlannings();
        if (modelIndex >= 0 && modelIndex < list.size()) {
            HistoriquePlanning hp = list.get(modelIndex);
            String path = "./data/output/historique_planning_session_" + (modelIndex + 1) + ".pdf";
            try {
                ExporteurPlanningPDF.exporter(hp.getSoutenances(), path);
                JOptionPane.showMessageDialog(this, "Export PDF historique réussi dans : " + path, "Export Réussi", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur d'export PDF : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
