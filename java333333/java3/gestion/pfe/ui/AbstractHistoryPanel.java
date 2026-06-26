package gestion.pfe.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;

public abstract class AbstractHistoryPanel extends JPanel {
    protected JTable tblMaster;
    protected DefaultTableModel modelMaster;

    protected JTable tblDetail;
    protected DefaultTableModel modelDetail;

    protected JButton btnRefresh;
    protected JButton btnExport;

    protected static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    protected static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public AbstractHistoryPanel(String title, String[] masterColumns, String[] detailColumns) {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnRefresh = new JButton("Rafraîchir");
        btnExport = new JButton("Exporter PDF");

        styleButton(btnRefresh, new Color(108, 117, 125), Color.WHITE);
        styleButton(btnExport, new Color(40, 167, 69), Color.WHITE);

        topPanel.add(btnRefresh);
        topPanel.add(btnExport);

        add(topPanel, BorderLayout.NORTH);

        modelMaster = new DefaultTableModel(masterColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblMaster = new JTable(modelMaster);
        tblMaster.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        modelDetail = new DefaultTableModel(detailColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblDetail = new JTable(modelDetail);

        tblMaster.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tblMaster.getSelectedRow();
                if (selectedRow != -1) {
                    afficherDetails(selectedRow);
                } else {
                    modelDetail.setRowCount(0);
                }
            }
        });

        btnRefresh.addActionListener(e -> chargerDonnees());
        btnExport.addActionListener(e -> exporterPdf());

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(tblMaster),
                new JScrollPane(tblDetail));
        splitPane.setDividerLocation(220);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
    }

    protected abstract void chargerDonnees();
    protected abstract void afficherDetails(int masterModelIndex);
    protected abstract void exporterPdf();
}
