package gestion.pfe.ui;

import gestion.pfe.modele.Etudiant;
import gestion.pfe.modele.Professeur;
import gestion.pfe.service.AffectationEquitable;
import gestion.pfe.service.AffectationService;
import gestion.pfe.service.HistoriqueAffectation;
import gestion.pfe.service.HistoriqueService;
import gestion.pfe.service.AffectationPdfExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AffectationPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;
    private AffectationService affectationService;
    private HistoriqueService historiqueService;

    public AffectationPanel(JFrame parent, List<Etudiant> etudiants, List<Professeur> professeurs, AffectationService affectationService, HistoriqueService historiqueService) {
        this.etudiants = etudiants;
        this.professeurs = professeurs;
        this.affectationService = affectationService;
        this.historiqueService = historiqueService;
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Filtrer");
        topPanel.add(new JLabel("Rechercher (Nom/Filière): "));
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Nom", "Prénom", "Filière", "Encadrant"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if ("Non affecté".equals(value)) {
                    c.setForeground(Color.RED);
                } else {
                    c.setForeground(new Color(0, 128, 0));
                }
                return c;
            }
        });

        searchBtn.addActionListener(e -> {
            String text = searchField.getText();
            if (text.trim().length() == 0) {
                sorter.setRowFilter(null);
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel boutonsPanel = new JPanel();
        JButton btnAffecter = new JButton("Affecter automatiquement");
        JButton btnModifier = new JButton("Modifier");
        JButton btnValider = new JButton("Valider");
        JButton btnExporterPdf = new JButton("Exporter PDF");

        boutonsPanel.add(btnAffecter);
        boutonsPanel.add(btnModifier);
        boutonsPanel.add(btnValider);
        boutonsPanel.add(btnExporterPdf);

        add(boutonsPanel, BorderLayout.SOUTH);

        btnAffecter.addActionListener(e -> {
            List<String> oldSupervisors = new ArrayList<>();
            for (Etudiant et : etudiants) {
                oldSupervisors.add(et.getEncadrant() != null ? et.getEncadrant().getNomComplet() : "Non affecté");
            }

            affectationService.setStrategie(new AffectationEquitable());
            affectationService.executerAffectation(etudiants, professeurs);
            
            List<HistoriqueAffectation.Detail> details = new ArrayList<>();
            for (int i = 0; i < etudiants.size(); i++) {
                Etudiant et = etudiants.get(i);
                String prev = oldSupervisors.get(i);
                String next = et.getEncadrant() != null ? et.getEncadrant().getNomComplet() : "Non affecté";
                details.add(new HistoriqueAffectation.Detail(et.getNom(), et.getPrenom(), et.getFiliere(), prev, next));
            }
            historiqueService.ajouterAffectation(new HistoriqueAffectation(
                java.time.LocalDate.now(),
                java.time.LocalTime.now(),
                details
            ));

            rafraichir();
        });

        btnModifier.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int modelRow = table.convertRowIndexToModel(row);
                Etudiant etudiant = etudiants.get(modelRow);
                modifierAffectation(parent, etudiant);
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez sélectionner un étudiant.");
            }
        });

        btnValider.addActionListener(e -> {
            boolean hasUnassigned = false;
            for (Etudiant et : etudiants) {
                if (et.getEncadrant() == null) {
                    hasUnassigned = true;
                    break;
                }
            }

            if (hasUnassigned) {
                affectationService.setAffectationValidee(false);
                JOptionPane.showMessageDialog(this, 
                        "<html><font color='red'><b>Tu dois cliquer sur l'affectation !</b></font></html>", 
                        "Attention", 
                        JOptionPane.WARNING_MESSAGE);
            } else {
                affectationService.setAffectationValidee(true);
                JOptionPane.showMessageDialog(this, "Affectations validées.");
            }
        });

        btnExporterPdf.addActionListener(e -> {
            try {
                String path = "./data/output/affectations_etudiants.pdf";
                AffectationPdfExporter.exporter(etudiants, professeurs, path);
                JOptionPane.showMessageDialog(this, "Export PDF des affectations réussi dans " + path, "Export PDF Réussi", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erreur d'export PDF : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        rafraichir();
    }

    private void modifierAffectation(JFrame parent, Etudiant e) {
        JDialog dialog = new JDialog(parent, "Modifier Affectation", true);
        dialog.setLayout(new FlowLayout());
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem("Aucun");
        for (Professeur p : professeurs) {
            combo.addItem(p.getId() + " - " + p.getNomComplet() + " - " + p.getSpecialite());
        }
        if (e.getEncadrant() != null) {
            combo.setSelectedItem(e.getEncadrant().getId() + " - " + e.getEncadrant().getNomComplet() + " - " + e.getEncadrant().getSpecialite());
        }
        JButton ok = new JButton("OK");
        ok.addActionListener(ev -> {
            String prevName = e.getEncadrant() != null ? e.getEncadrant().getNomComplet() : "Non affecté";
            List<HistoriqueAffectation.Detail> details = new ArrayList<>();

            if (combo.getSelectedIndex() == 0) {
                if (e.getEncadrant() != null) {
                    details.add(new HistoriqueAffectation.Detail(e.getNom(), e.getPrenom(), e.getFiliere(), prevName, "Non affecté"));
                    historiqueService.ajouterAffectation(new HistoriqueAffectation(
                        java.time.LocalDate.now(),
                        java.time.LocalTime.now(),
                        details
                    ));
                    e.getEncadrant().getEtudiantsEncadres().remove(e);
                    e.setEncadrant(null);
                }
            } else {
                Professeur newProf = professeurs.get(combo.getSelectedIndex() - 1);
                if (e.getEncadrant() != null) e.getEncadrant().getEtudiantsEncadres().remove(e);
                e.setEncadrant(newProf);
                newProf.getEtudiantsEncadres().add(e);

                details.add(new HistoriqueAffectation.Detail(e.getNom(), e.getPrenom(), e.getFiliere(), prevName, newProf.getNomComplet()));
                historiqueService.ajouterAffectation(new HistoriqueAffectation(
                    java.time.LocalDate.now(),
                    java.time.LocalTime.now(),
                    details
                ));
            }
            affectationService.setAffectationValidee(false);
            rafraichir();
            dialog.dispose();
        });
        dialog.add(new JLabel("Nouveau encadrant : "));
        dialog.add(combo);
        dialog.add(ok);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    public void rafraichir() {
        model.setRowCount(0);
        for (Etudiant e : etudiants) {
            model.addRow(new Object[]{
                    e.getNom(), e.getPrenom(), e.getFiliere(),
                    e.getEncadrant() != null ? e.getEncadrant().getNomComplet() : "Non affecté"
            });
        }

    }
}
