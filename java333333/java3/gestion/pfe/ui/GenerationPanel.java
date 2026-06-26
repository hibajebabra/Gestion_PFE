package gestion.pfe.ui;

import gestion.pfe.modele.PVEvaluation;
import gestion.pfe.modele.Soutenance;
import gestion.pfe.service.ExporteurDOCX;
import gestion.pfe.service.GenerationPVService;
import gestion.pfe.service.PlanningService;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.List;

public class GenerationPanel extends JPanel {
    private PlanningService planningService;
    private JTextArea logArea;

    public GenerationPanel(PlanningService planningService) {
        this.planningService = planningService;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel titleLabel = new JLabel("Génération en Masse des PV   ");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topPanel.add(titleLabel);

        JButton btnExportAllDOCX = new JButton("Générer tous les PV");

        btnExportAllDOCX.setBackground(new Color(40, 167, 69));
        btnExportAllDOCX.setForeground(Color.WHITE);
        btnExportAllDOCX.setFont(new Font("Arial", Font.BOLD, 12));
        btnExportAllDOCX.setFocusPainted(false);

        topPanel.add(btnExportAllDOCX);
        add(topPanel, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        logArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(logArea), BorderLayout.CENTER);

        btnExportAllDOCX.addActionListener(e -> {
            List<Soutenance> planned = planningService.getSoutenancesPlanifiees();
            if (planned.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Aucune soutenance planifiée à exporter. Veuillez d'abord générer le planning.", "Attention",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            File pvDir = new File("./data/pv");
            if (!pvDir.exists()) {
                pvDir.mkdirs();
            }

            StringBuilder log = new StringBuilder();
            log.append("========================================================================\n");
            log.append("DÉBUT DE LA GÉNÉRATION DES PV AU FORMAT DOCX (Word)\n");
            log.append("Dossier de destination : ./data/pv/\n");
            log.append("Gabarit de page : Unique (Fiche d'évaluation condensée sur 1 page)\n");
            log.append("========================================================================\n\n");

            int count = 0;
            for (Soutenance s : planned) {
                PVEvaluation pv = GenerationPVService.genererPV(s);
                
                // Clean student name and first name for filename
                String cleanNom = pv.getNomEtudiant().trim().replaceAll("[.\\s\\-\\\\/\\*\\?\\\"<>\\|\\:]+", "_").replaceAll("^_+|_+$", "");
                String cleanPrenom = pv.getPrenomEtudiant().trim().replaceAll("[.\\s\\-\\\\/\\*\\?\\\"<>\\|\\:]+", "_").replaceAll("^_+|_+$", "");
                String filename = "PV_" + cleanNom + "_" + cleanPrenom + ".docx";
                
                // Clean supervising teacher name for folder
                String encName = pv.getNomEncadrant().trim();
                if (encName.startsWith("Pr. ")) {
                    encName = "Pr_" + encName.substring(4).trim();
                }
                String cleanFolder = encName.replaceAll("[.\\s\\-\\\\/\\*\\?\\\"<>\\|\\:]+", "_").replaceAll("^_+|_+$", "");
                
                File teacherDir = new File(pvDir, cleanFolder);
                if (!teacherDir.exists()) {
                    teacherDir.mkdirs();
                }

                String path = new File(teacherDir, filename).getPath();

                try {
                    ExporteurDOCX.exporter(pv, path);
                    log.append(String.format("✓ [Word] Généré en 1 page : %s/%s (Étudiant: %s %s)\n",
                            cleanFolder, filename, pv.getNomEtudiant(), pv.getPrenomEtudiant()));
                    count++;
                } catch (Exception ex) {
                    log.append(String.format("✗ [Word] Échec de génération pour %s %s : %s\n",
                            pv.getNomEtudiant(), pv.getPrenomEtudiant(), ex.getMessage()));
                }
            }

            log.append("\n========================================================================\n");
            log.append("GÉNÉRATION DES DOCX TERMINÉE AVEC SUCCÈS !\n");
            log.append("Total exporté : ").append(count).append(" / ").append(planned.size())
                    .append(" PVs Word générés en une page.\n");
            log.append("========================================================================\n");

            logArea.setText(log.toString());
            logArea.setCaretPosition(0);

            JOptionPane.showMessageDialog(this,
                    "Génération en masse des fiches Word terminée avec succès !\n" + count
                            + " fichiers DOCX ont été créés et classés par encadrant dans './data/pv/'.",
                    "Export Word Réussi", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void rafraichir() {
        List<Soutenance> planned = planningService.getSoutenancesPlanifiees();
        if (planned.isEmpty()) {
            logArea.setText(
                    "Aucune soutenance planifiée.\nVeuillez d'abord générer le planning dans l'onglet '3. Planning'.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\n");
        sb.append("LISTE DES SOUTENANCES PLANIFIÉES ET PRÊTES POUR LA GÉNÉRATION DE PV (").append(planned.size())
                .append(" ÉTUDIANTS)\n");
        sb.append("\n");
        sb.append("\n\n");

        for (int i = 0; i < planned.size(); i++) {
            Soutenance s = planned.get(i);
            String j1 = s.getJury().size() > 0 ? s.getJury().get(0).getNomComplet() : "Aucun";
            String j2 = s.getJury().size() > 1 ? s.getJury().get(1).getNomComplet() : "Aucun";

            sb.append(String.format("[%03d] Étudiant: %-25s | Filière: %-6s | Encadrant: %-22s | Jury: %s & %s\n",
                    (i + 1),
                    s.getEtudiant().getNom() + " " + s.getEtudiant().getPrenom(),
                    s.getEtudiant().getFiliere() == null ? "N/A" : s.getEtudiant().getFiliere(),
                    s.getEncadrant() != null ? s.getEncadrant().getNomComplet() : "Aucun",
                    j1, j2));
        }

        logArea.setText(sb.toString());
        logArea.setCaretPosition(0);
    }
}
