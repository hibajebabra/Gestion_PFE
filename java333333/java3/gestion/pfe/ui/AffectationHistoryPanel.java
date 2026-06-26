package gestion.pfe.ui;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import gestion.pfe.service.AffectationPdfExporter;
import gestion.pfe.service.HistoriqueAffectation;
import gestion.pfe.service.HistoriqueService;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class AffectationHistoryPanel extends AbstractHistoryPanel {
    private HistoriqueService historiqueService;

    public AffectationHistoryPanel(HistoriqueService historiqueService) {
        super("Historique des Affectations",
              new String[]{"ID", "Date Génération", "Heure Génération", "Nb d'affectations"},
              new String[]{"Étudiant", "Filière", "Ancien Encadrant", "Nouveau Encadrant"});
        this.historiqueService = historiqueService;
        chargerDonnees();
    }

    @Override
    protected void chargerDonnees() {
        modelMaster.setRowCount(0);
        modelDetail.setRowCount(0);
        List<HistoriqueAffectation> list = historiqueService.getHistoriqueAffectations();
        for (int i = 0; i < list.size(); i++) {
            HistoriqueAffectation ha = list.get(i);
            modelMaster.addRow(new Object[]{
                    (i + 1),
                    ha.getDate().format(DATE_FORMAT),
                    ha.getTime().format(TIME_FORMAT),
                    ha.getDetails().size()
            });
        }
    }

    @Override
    protected void afficherDetails(int masterModelIndex) {
        modelDetail.setRowCount(0);
        List<HistoriqueAffectation> list = historiqueService.getHistoriqueAffectations();
        if (masterModelIndex >= 0 && masterModelIndex < list.size()) {
            HistoriqueAffectation ha = list.get(masterModelIndex);
            for (HistoriqueAffectation.Detail det : ha.getDetails()) {
                modelDetail.addRow(new Object[]{
                        det.getStudent(),
                        det.getFiliere(),
                        det.getPreviousSupervisor(),
                        det.getNewSupervisor()
                });
            }
        }
    }

    @Override
    protected void exporterPdf() {
        int selectedRow = tblMaster.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une session d'affectation dans la liste du haut.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelIndex = selectedRow;
        List<HistoriqueAffectation> list = historiqueService.getHistoriqueAffectations();
        if (modelIndex >= 0 && modelIndex < list.size()) {
            HistoriqueAffectation ha = list.get(modelIndex);
            
            List<Etudiant> tempEtudiants = new ArrayList<>();
            List<Professeur> tempProfs = new ArrayList<>();
            
            java.util.Map<String, Professeur> mappedProfs = new java.util.HashMap<>();

            for (HistoriqueAffectation.Detail det : ha.getDetails()) {
                Etudiant et = new Etudiant();
                et.setNom(det.getNom());
                et.setPrenom(det.getPrenom());
                et.setFiliere(det.getFiliere());

                String newSupName = det.getNewSupervisor();
                if (newSupName != null && !newSupName.equals("Non affecté") && !newSupName.isEmpty()) {
                    Professeur pr = mappedProfs.computeIfAbsent(newSupName, key -> {
                        Professeur p = new Professeur();
                        p.setId(key);
                        p.setNom(key);
                        p.setPrenom("");
                        p.setSpecialite("N/A");
                        p.setChargeMax(10);
                        return p;
                    });
                    et.setEncadrant(pr);
                    pr.getEtudiantsEncadres().add(et);
                }
                tempEtudiants.add(et);
            }
            
            tempProfs.addAll(mappedProfs.values());

            String path = "./data/output/historique_affectations_session_" + (modelIndex + 1) + ".pdf";
            try {
                AffectationPdfExporter.exporter(tempEtudiants, tempProfs, path);
                JOptionPane.showMessageDialog(this, "Export PDF historique réussi dans : " + path, "Export Réussi", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur d'export PDF : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
