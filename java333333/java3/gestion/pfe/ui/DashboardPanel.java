package gestion.pfe.ui;

import gestion.pfe.modele.*;
import gestion.pfe.service.*;
import gestion.pfe.observer.IObserver;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class DashboardPanel extends JPanel implements IObserver {
    private AffectationService affectationService;
    private PlanningService planningService;
    private List<Etudiant> etudiants;
    private List<Professeur> professeurs;

    private JPanel chartsPanel;

    public DashboardPanel(AffectationService affectationService, PlanningService planningService,
            List<Etudiant> etudiants, List<Professeur> professeurs) {
        this.affectationService = affectationService;
        this.planningService = planningService;
        this.etudiants = etudiants;
        this.professeurs = professeurs;

        this.affectationService.addObserver(this);
        this.planningService.addObserver(this);

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("TABLEAU DE BORD STATISTIQUE", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(41, 128, 185));
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        add(title, BorderLayout.NORTH);

        chartsPanel = new JPanel();
        chartsPanel.setLayout(new BoxLayout(chartsPanel, BoxLayout.Y_AXIS));
        chartsPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        chartsPanel.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(chartsPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        rafraichirDashboard();
    }

    @Override
    public void update(String message) {
        rafraichirDashboard();
    }

    private void rafraichirDashboard() {
        chartsPanel.removeAll();

        JPanel kpiContainer = new JPanel(new GridLayout(1, 5, 15, 15));
        kpiContainer.setBackground(Color.WHITE);
        kpiContainer.setMaximumSize(new Dimension(1000, 80));
        kpiContainer.setPreferredSize(new Dimension(800, 80));

        int planifiees = planningService.getSoutenancesPlanifiees().size();
        double workloadMoyen = professeurs.isEmpty() ? 0.0
                : (double) etudiants.stream().filter(e -> e.getEncadrant() != null).count() / professeurs.size();

        kpiContainer.add(new KPICard("Total Étudiants", String.valueOf(etudiants.size()), new Color(235, 245, 251),
                new Color(41, 128, 185)));
        kpiContainer.add(new KPICard("Total Professeurs", String.valueOf(professeurs.size()), new Color(238, 249, 242),
                new Color(46, 204, 113)));
        kpiContainer.add(new KPICard("Soutenances Planifiées", String.valueOf(planifiees), new Color(245, 238, 248),
                new Color(155, 89, 182)));
        kpiContainer.add(new KPICard("Moyenne Supervision", String.format("%.2f", workloadMoyen),
                new Color(254, 249, 231), new Color(241, 196, 15)));



        chartsPanel.add(kpiContainer);
        chartsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        Map<String, Integer> etudiantsParEncadrant = new HashMap<>();
        for (Etudiant e : etudiants) {
            if (e.getEncadrant() != null) {
                etudiantsParEncadrant.merge(e.getEncadrant().getNomComplet(), 1, Integer::sum);
            }
        }

        Map<String, Integer> soutenancesParProf = new HashMap<>();
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            soutenancesParProf.merge(s.getEncadrant().getNomComplet(), 1, Integer::sum);
            for (Professeur j : s.getJury()) {
                soutenancesParProf.merge(j.getNomComplet(), 1, Integer::sum);
            }
        }

        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 20, 20));
        splitPanel.setBackground(Color.WHITE);
        splitPanel.add(new HorizontalBarChartPanel("Étudiants par Encadrant (Supervision)", etudiantsParEncadrant,
                new Color(52, 152, 219)));
        splitPanel.add(new HorizontalBarChartPanel("Participations Soutenances par Prof (Encadrant + Jury)",
                soutenancesParProf,
                new Color(230, 126, 34)));
        splitPanel.setPreferredSize(new Dimension(800,
                Math.max(320, Math.max(etudiantsParEncadrant.size(), soutenancesParProf.size()) * 40 + 60)));

        chartsPanel.add(splitPanel);
        chartsPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        Map<String, Integer> defensesParFiliere = new HashMap<>();
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            String filiere = s.getEtudiant().getFiliere() != null ? s.getEtudiant().getFiliere() : "Inconnue";
            defensesParFiliere.merge(filiere, 1, Integer::sum);
        }

        Map<LocalDate, Map<String, Integer>> soutenancesParJour = new TreeMap<>();
        for (Soutenance s : planningService.getSoutenancesPlanifiees()) {
            String filiere = s.getEtudiant().getFiliere() != null ? s.getEtudiant().getFiliere() : "Inconnue";
            LocalDate date = s.getCreneau().getDate();
            soutenancesParJour.computeIfAbsent(date, k -> new HashMap<>()).merge(filiere, 1, Integer::sum);
        }

        JPanel doughnutSection = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        doughnutSection.setBackground(Color.WHITE);

        if (!defensesParFiliere.isEmpty()) {
            doughnutSection.add(new DoughnutChartPanel("Répartition Globale par Filière", defensesParFiliere));
        }

        for (Map.Entry<LocalDate, Map<String, Integer>> entry : soutenancesParJour.entrySet()) {
            doughnutSection.add(new DoughnutChartPanel("Soutenances le " + entry.getKey(), entry.getValue()));
        }

        if (defensesParFiliere.isEmpty() && soutenancesParJour.isEmpty()) {
            JLabel emptyLbl = new JLabel("Aucune soutenance planifiée pour générer les graphiques circulaires.",
                    SwingConstants.CENTER);
            emptyLbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            emptyLbl.setForeground(Color.GRAY);
            chartsPanel.add(emptyLbl);
        } else {
            chartsPanel.add(doughnutSection);
        }

        chartsPanel.revalidate();
        chartsPanel.repaint();
    }

    class KPICard extends JPanel {
        public KPICard(String title, String value, Color bgColor, Color textColor) {
            setLayout(new BorderLayout());
            setBackground(bgColor);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(bgColor.darker(), 1, true),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));

            JLabel lblVal = new JLabel(value, SwingConstants.CENTER);
            lblVal.setFont(new Font("Segoe UI", Font.BOLD, 22));
            lblVal.setForeground(textColor);

            JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lblTitle.setForeground(new Color(110, 120, 130));

            add(lblVal, BorderLayout.CENTER);
            add(lblTitle, BorderLayout.SOUTH);
        }
    }

    class HorizontalBarChartPanel extends JPanel {
        private String title;
        private Map<String, Integer> data;
        private Color barColor;

        public HorizontalBarChartPanel(String title, Map<String, Integer> data, Color barColor) {
            this.title = title;
            this.data = data;
            this.barColor = barColor;
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 235, 240), 1, true),
                    BorderFactory.createEmptyBorder(12, 12, 12, 12)));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth() - 20;

            g2d.setColor(new Color(44, 62, 80));
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2d.drawString(title, 10, 20);

            if (data == null || data.isEmpty()) {
                g2d.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                g2d.setColor(Color.GRAY);
                g2d.drawString("Aucune donnée disponible", 10, 60);
                return;
            }

            int maxVal = Collections.max(data.values());
            if (maxVal == 0)
                maxVal = 1;

            int barHeight = 30;

            int y = 40;

            List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(data.entrySet());
            sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

            for (Map.Entry<String, Integer> entry : sortedEntries) {
                String key = entry.getKey();
                int val = entry.getValue();

                int barWidth = (int) (((double) val / maxVal) * (width - 60));
                if (barWidth < 5)
                    barWidth = 5;

                g2d.setColor(barColor);
                g2d.fillRoundRect(10, y, barWidth, barHeight, 8, 8);

                g2d.setColor(barColor.darker());
                g2d.drawRoundRect(10, y, barWidth, barHeight, 8, 8);

                g2d.setColor(Color.DARK_GRAY);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 11));

                String text = key + " (" + val + ")";
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(text);

                if (textWidth + 15 < barWidth) {
                    g2d.drawString(text, 20, y + 19);
                } else {
                    g2d.drawString(text, 15 + barWidth + 5, y + 19);
                }

                y += barHeight + 8;
            }
        }
    }

    class DoughnutChartPanel extends JPanel {
        private String title;
        private Map<String, Integer> data;

        public DoughnutChartPanel(String title, Map<String, Integer> data) {
            this.title = title;
            this.data = data;
            int numItems = data != null ? data.size() : 0;
            setPreferredSize(new Dimension(280, 240 + numItems * 18));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 235, 240), 1, true),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(new Color(44, 62, 80));
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2d.drawString(title, 10, 20);

            if (data == null || data.isEmpty())
                return;

            int total = data.values().stream().mapToInt(Integer::intValue).sum();
            int currentAngle = 0;

            int size = 140;
            int x = (getWidth() - size) / 2;
            int y = 35;

            Color[] colors = {
                    new Color(52, 152, 219), new Color(46, 204, 113),
                    new Color(155, 89, 182), new Color(241, 196, 15),
                    new Color(230, 126, 34), new Color(26, 188, 156),
                    new Color(231, 76, 60), new Color(52, 73, 94)
            };

            int colorIdx = 0;
            int legendY = y + size + 20;

            List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(data.entrySet());
            sortedEntries.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

            for (Map.Entry<String, Integer> entry : sortedEntries) {
                int value = entry.getValue();
                int angle = (int) Math.round((value * 360.0) / total);

                g2d.setColor(colors[colorIdx % colors.length]);
                g2d.fillArc(x, y, size, size, currentAngle, angle);

                g2d.fillRect(15, legendY, 10, 10);
                g2d.setColor(Color.DARK_GRAY);
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2d.drawString(entry.getKey() + " (" + value + ")", 32, legendY + 9);

                legendY += 16;
                currentAngle += angle;
                colorIdx++;
            }

            int holeSize = size / 2;
            int hx = x + (size - holeSize) / 2;
            int hy = y + (size - holeSize) / 2;
            g2d.setColor(Color.WHITE);
            g2d.fillOval(hx, hy, holeSize, holeSize);

            g2d.setColor(new Color(44, 62, 80));
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            FontMetrics fm = g2d.getFontMetrics();
            String totalStr = String.valueOf(total);
            g2d.drawString(totalStr, hx + holeSize / 2 - fm.stringWidth(totalStr) / 2,
                    hy + holeSize / 2 + fm.getAscent() / 2 - 4);
        }
    }
}
