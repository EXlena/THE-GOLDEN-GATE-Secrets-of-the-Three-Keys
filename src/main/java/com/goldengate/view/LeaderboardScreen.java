package com.goldengate.view;

import com.goldengate.controller.AppController;
import com.goldengate.dao.CsvExporter;
import com.goldengate.dao.ScoreRecord;
import com.goldengate.logic.Scoring;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Papan skor (skor + waktu bermain) dengan ekspor CSV. */
public class LeaderboardScreen extends MenuPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final AppController app;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"#", "Nickname", "Skor", "Waktu", "Kesulitan", "Tanggal"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final javax.swing.JLabel status = Ui.label("Memuat...", Theme.plain(15), Theme.TEXT);
    private List<ScoreRecord> rows = new ArrayList<>();

    public LeaderboardScreen(AppController app) {
        super("title_bg", 150);
        this.app = app;
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(28, 60, 24, 60));
        add(Ui.label("PAPAN SKOR", Theme.title(48), Theme.GOLD), BorderLayout.NORTH);
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(Theme.ui(17));
        table.setForeground(Theme.TEXT);
        table.setBackground(new Color(16, 13, 30));
        table.setGridColor(new Color(50, 44, 76));
        table.setSelectionBackground(Theme.GOLD_DARK);
        table.getTableHeader().setFont(Theme.ui(16));
        table.getTableHeader().setBackground(Theme.PANEL_LIGHT);
        table.getTableHeader().setForeground(Theme.GOLD);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                    Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                    ((javax.swing.JLabel) comp).setHorizontalAlignment(c == 1 ? javax.swing.SwingConstants.LEFT : javax.swing.SwingConstants.CENTER);
                    comp.setForeground(r == 0 ? Theme.GOLD : Theme.TEXT);
                    comp.setBackground(s ? Theme.GOLD_DARK : (r % 2 == 0 ? new Color(16, 13, 30) : new Color(24, 20, 44)));
                    return comp;
                }
            });
        }
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.GOLD_DARK, 3));
        sp.getViewport().setBackground(new Color(16, 13, 30));
        add(sp, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(status, BorderLayout.NORTH);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 10));
        btns.setOpaque(false);
        PixelButton refresh = new PixelButton("Muat Ulang", 200, 46);
        PixelButton export = new PixelButton("Ekspor CSV", 200, 46);
        PixelButton back = new PixelButton("Kembali", 200, 46);
        refresh.addActionListener(e -> load());
        export.addActionListener(e -> exportCsv());
        back.addActionListener(e -> app.showMainMenu());
        btns.add(refresh);
        btns.add(export);
        btns.add(back);
        south.add(btns, BorderLayout.CENTER);
        south.setPreferredSize(new Dimension(10, 100));
        add(south, BorderLayout.SOUTH);
        load();
    }

    private void load() {
        status.setText("Memuat papan skor...");
        new SwingWorker<List<ScoreRecord>, Void>() {
            @Override
            protected List<ScoreRecord> doInBackground() throws Exception {
                return app.getRepos().scores().top(20);
            }

            @Override
            protected void done() {
                try {
                    rows = get();
                    model.setRowCount(0);
                    int rank = 1;
                    for (ScoreRecord r : rows) {
                        model.addRow(new Object[]{rank++, r.nickname(), String.format("%,d", r.score()),
                            Scoring.formatTime(r.playSeconds()), r.difficulty().getTitle(), r.createdAt().format(FMT)});
                    }
                    status.setText(rows.isEmpty() ? "Belum ada skor. Tamatkan permainan untuk masuk papan skor!"
                            : "Urutan: skor tertinggi, lalu waktu tercepat. Sumber: " + (app.getRepos().isMysql() ? "MySQL" : "berkas lokal"));
                } catch (Exception ex) {
                    status.setText(ProfileScreen.messageOf(ex));
                }
            }
        }.execute();
    }

    private void exportCsv() {
        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada skor untuk diekspor.", "Ekspor CSV", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("papan-skor.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File target = fc.getSelectedFile();
        List<ScoreRecord> snapshot = new ArrayList<>(rows);
        status.setText("Mengekspor...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                CsvExporter.export(snapshot, target.toPath());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    status.setText("Berhasil diekspor ke " + target.getName());
                } catch (Exception ex) {
                    status.setText(ProfileScreen.messageOf(ex));
                }
            }
        }.execute();
    }

    @Override
    public void onShow() {
        Audio.get().music("music_menu");
    }
}
