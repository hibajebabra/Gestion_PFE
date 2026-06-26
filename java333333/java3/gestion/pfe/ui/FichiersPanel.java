package gestion.pfe.ui;

import gestion.pfe.dao.*;
import gestion.pfe.modele.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Properties;

public class FichiersPanel extends JPanel {
    private MainFrame mainFrame;
    private Properties config;

    private JTextField txtInputUnique;
    private ConfigPanel configPanel;
    private JPanel containerPanel;

    public FichiersPanel(MainFrame mainFrame, Properties config) {
        this.mainFrame = mainFrame;
        this.config = config;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel fileSelectionPanel = new JPanel(new GridBagLayout());
        fileSelectionPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(67, 113, 196), 1),
                "Importation du Classeur Unique "));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 10, 5, 10);

        JLabel lblUnique = new JLabel("Fichier :");
        lblUnique.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        fileSelectionPanel.add(lblUnique, gbc);

        txtInputUnique = new JTextField();
        txtInputUnique.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        fileSelectionPanel.add(txtInputUnique, gbc);

        JButton btnParcourirUnique = creerBoutonParcourir(txtInputUnique);
        gbc.gridx = 2;
        gbc.weightx = 0.0;
        fileSelectionPanel.add(btnParcourirUnique, gbc);

        JButton btnChargerUnique = new JButton("Charger les données");
        btnChargerUnique.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnChargerUnique.setBackground(new Color(67, 113, 196));
        btnChargerUnique.setForeground(Color.WHITE);
        btnChargerUnique.setFocusPainted(false);
        btnChargerUnique.addActionListener(e -> chargerDonneesUnique());
        gbc.gridx = 3;
        fileSelectionPanel.add(btnChargerUnique, gbc);

        add(fileSelectionPanel, BorderLayout.NORTH);

        containerPanel = new JPanel(new BorderLayout());

        configPanel = new ConfigPanel(config, () -> {
            mainFrame.rafraichirTout();
        });

        containerPanel.add(configPanel, BorderLayout.CENTER);
        add(containerPanel, BorderLayout.CENTER);

        configPanel.setVisible(!mainFrame.getEtudiants().isEmpty());
    }

    private JButton creerBoutonParcourir(JTextField textField) {
        JButton btn = new JButton("Parcourir...");
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser(".");
            chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                textField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        return btn;
    }

    private void chargerDonneesUnique() {
        String path = txtInputUnique.getText().trim();
        if (path.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner le fichier ", "Erreur",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            List<Etudiant> etudiants = mainFrame.getEtudiants();
            List<Professeur> professeurs = mainFrame.getProfesseurs();
            List<Salle> salles = mainFrame.getSalles();
            List<Creneau> creneaux = mainFrame.getCreneaux();

            etudiants.clear();
            professeurs.clear();
            salles.clear();
            creneaux.clear();

            etudiants.addAll(EtudiantDAO.charger(path));
            professeurs.addAll(ProfesseurDAO.charger(path));
            salles.addAll(SalleDAO.charger(path));
            creneaux.addAll(CreneauDAO.charger(path, config));

            int chargeCalculee = (professeurs.isEmpty()) ? 0 : (int) Math.ceil((double) etudiants.size() / professeurs.size());
            for (Professeur p : professeurs) {
                if (p.getChargeMax() == -1) p.setChargeMax(chargeCalculee);
            }

            mainFrame.rafraichirTout();

            configPanel.setVisible(true);
            containerPanel.revalidate();
            containerPanel.repaint();

            JOptionPane.showMessageDialog(this,
                    "Toutes les données ont été chargées avec succès !");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement : format de fichier invalide", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public void rafraichir() {
        if (!mainFrame.getEtudiants().isEmpty()) {
            configPanel.setVisible(true);
            containerPanel.revalidate();
            containerPanel.repaint();
        }
    }
}
