package gestion.pfe.ui;

import gestion.pfe.service.ConfigManager;

import javax.swing.*;
import java.awt.*;
import java.util.Properties;

public class ConfigPanel extends JPanel {
    private Properties config;
    private ConfigManager configManager;

    private JTextField txtEtabAnnee;
    private JTextField txtJours;

    public ConfigPanel(Properties config, Runnable onSaveCallback) {
        this.config = config;
        this.configManager = new ConfigManager();
        this.configManager.load(); // Assurer le chargement

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(67, 113, 196), 2),
                "Configuration de la Session "));

        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtEtabAnnee = new JTextField(config.getProperty("etablissement.annee", ""));
        txtJours = new JTextField(config.getProperty("creneaux.jours", ""));

        formPanel.add(new JLabel("Année Universitaire :"));
        formPanel.add(txtEtabAnnee);

        formPanel.add(new JLabel("Jours de soutenance (séparés par virgules) :"));
        formPanel.add(txtJours);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(formPanel, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        JButton btnSave = new JButton("Enregistrer la configuration");
        btnSave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSave.setBackground(new Color(40, 167, 69));
        btnSave.setForeground(Color.WHITE);
        btnSave.setFocusPainted(false);
        btnSave.addActionListener(e -> {
            config.setProperty("etablissement.annee", txtEtabAnnee.getText().trim());
            config.setProperty("creneaux.jours", txtJours.getText().trim());

            configManager.getProperties().putAll(config);
            configManager.save();

            JOptionPane.showMessageDialog(this, "Configuration enregistrée avec succès !");
            if (onSaveCallback != null) {
                onSaveCallback.run();
            }
        });

        JPanel btnPanel = new JPanel();
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        btnPanel.add(btnSave);
        add(btnPanel, BorderLayout.SOUTH);
    }
}
