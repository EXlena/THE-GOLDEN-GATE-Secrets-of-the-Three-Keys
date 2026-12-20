package com.goldengate.view;

import com.goldengate.controller.AppController;
import com.goldengate.dao.PlayerProfile;
import com.goldengate.exception.GameException;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;

/** Layar pertama: Pemain Baru (isi nickname) atau Pemain Terdaftar (pilih dari daftar). CRUD profil lewat GUI. */
public class ProfileScreen extends MenuPanel {

    private final AppController app;
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);
    private final JTextField nickField = Ui.field(14);
    private final javax.swing.JLabel newError = Ui.label(" ", Theme.plain(15), new Color(255, 120, 110));
    private final javax.swing.JLabel listError = Ui.label(" ", Theme.plain(15), new Color(255, 120, 110));
    private final DefaultListModel<PlayerProfile> model = new DefaultListModel<>();
    private final JList<PlayerProfile> list = new JList<>(model);

    public ProfileScreen(AppController app) {
        super("title_bg", 120);
        this.app = app;
        setLayout(new java.awt.GridBagLayout());
        JPanel card = Ui.card();
        Ui.add(card, Ui.label("THE GOLDEN GATE", Theme.title(54), Theme.GOLD), 0, 0);
        Ui.add(card, Ui.label("Siapa yang akan menjelajah dungeon?", Theme.plain(18), Theme.TEXT), 1, 4);
        stack.setOpaque(false);
        stack.add(choicePanel(), "choice");
        stack.add(newPanel(), "new");
        stack.add(listPanel(), "list");
        Ui.add(card, stack, 2, 18);
        javax.swing.JLabel status = Ui.label(app.getRepos().getStatus(), Theme.plain(13),
                app.getRepos().isMysql() ? Theme.GREEN : new Color(255, 200, 90));
        status.setPreferredSize(new Dimension(620, 36));
        status.setText("<html><div style='text-align:center;width:600px'>" + escape(app.getRepos().getStatus()) + "</div></html>");
        Ui.add(card, status, 3, 14);
        add(card);
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private JPanel choicePanel() {
        JPanel p = Ui.column();
        PixelButton newBtn = new PixelButton("Pemain Baru", 360, 56);
        PixelButton oldBtn = new PixelButton("Pemain Terdaftar", 360, 56);
        PixelButton quit = new PixelButton("Keluar", 360, 46);
        newBtn.addActionListener(e -> {
            nickField.setText("");
            newError.setText(" ");
            cards.show(stack, "new");
            nickField.requestFocusInWindow();
        });
        oldBtn.addActionListener(e -> {
            listError.setText(" ");
            cards.show(stack, "list");
            reload();
        });
        quit.addActionListener(e -> System.exit(0));
        Ui.add(p, newBtn, 0, 0);
        Ui.add(p, oldBtn, 1, 12);
        Ui.add(p, quit, 2, 12);
        return p;
    }

    private JPanel newPanel() {
        JPanel p = Ui.column();
        Ui.add(p, Ui.label("Masukkan nickname (3-16 karakter)", Theme.plain(17), Theme.TEXT), 0, 0);
        nickField.setPreferredSize(new Dimension(360, 52));
        Ui.add(p, nickField, 1, 10);
        Ui.add(p, newError, 2, 6);
        PixelButton save = new PixelButton("Simpan & Lanjut", 360, 52);
        PixelButton back = new PixelButton("Kembali", 360, 46);
        save.addActionListener(e -> createPlayer());
        nickField.addActionListener(e -> createPlayer());
        back.addActionListener(e -> cards.show(stack, "choice"));
        Ui.add(p, save, 3, 6);
        Ui.add(p, back, 4, 10);
        return p;
    }

    private JPanel listPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFont(Theme.ui(20));
        list.setBackground(new Color(18, 15, 34));
        list.setForeground(Theme.TEXT);
        list.setSelectionBackground(Theme.GOLD_DARK);
        list.setSelectionForeground(Color.WHITE);
        list.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                javax.swing.JLabel c = (javax.swing.JLabel) super.getListCellRendererComponent(l, v, i, sel, foc);
                c.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 14, 6, 14));
                String extra = app.hasSave(((PlayerProfile) v).nickname()) ? "   (ada simpanan)" : "";
                c.setText(((PlayerProfile) v).nickname() + extra);
                return c;
            }
        });
        JScrollPane sp = new JScrollPane(list);
        sp.setPreferredSize(new Dimension(420, 210));
        sp.setBorder(javax.swing.BorderFactory.createLineBorder(Theme.GOLD_DARK, 3));
        p.add(Ui.label("Pilih pemain", Theme.plain(17), Theme.TEXT), BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout(0, 4));
        mid.setOpaque(false);
        mid.add(sp, BorderLayout.CENTER);
        mid.add(listError, BorderLayout.SOUTH);
        p.add(mid, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        btns.setOpaque(false);
        btns.setPreferredSize(new Dimension(430, 110));
        PixelButton play = new PixelButton("Pilih", 130, 44);
        PixelButton ren = new PixelButton("Ubah Nama", 130, 44);
        PixelButton del = new PixelButton("Hapus", 130, 44);
        PixelButton back = new PixelButton("Kembali", 130, 44);
        play.addActionListener(e -> choose());
        list.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    choose();
                }
            }
        });
        ren.addActionListener(e -> rename());
        del.addActionListener(e -> delete());
        back.addActionListener(e -> cards.show(stack, "choice"));
        btns.add(play);
        btns.add(ren);
        btns.add(del);
        btns.add(back);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    // ------------------------------------------------------------------ aksi (semua akses DB lewat SwingWorker)
    private void createPlayer() {
        String nick = nickField.getText();
        newError.setText("Menyimpan...");
        new SwingWorker<PlayerProfile, Void>() {
            @Override
            protected PlayerProfile doInBackground() throws Exception {
                return app.getRepos().players().create(nick);
            }

            @Override
            protected void done() {
                try {
                    app.selectProfile(get());
                } catch (Exception ex) {
                    newError.setText(messageOf(ex));
                    Audio.get().sfx("error");
                }
            }
        }.execute();
    }

    private void reload() {
        model.clear();
        new SwingWorker<List<PlayerProfile>, Void>() {
            @Override
            protected List<PlayerProfile> doInBackground() throws Exception {
                return app.getRepos().players().findAll();
            }

            @Override
            protected void done() {
                try {
                    List<PlayerProfile> all = get();
                    all.forEach(model::addElement);
                    listError.setText(all.isEmpty() ? "Belum ada pemain. Buat dulu lewat 'Pemain Baru'." : " ");
                    if (!all.isEmpty()) {
                        list.setSelectedIndex(0);
                    }
                } catch (Exception ex) {
                    listError.setText(messageOf(ex));
                }
            }
        }.execute();
    }

    private void choose() {
        PlayerProfile p = list.getSelectedValue();
        if (p == null) {
            listError.setText("Pilih salah satu pemain dulu.");
            return;
        }
        app.selectProfile(p);
    }

    private void rename() {
        PlayerProfile p = list.getSelectedValue();
        if (p == null) {
            listError.setText("Pilih salah satu pemain dulu.");
            return;
        }
        String nn = JOptionPane.showInputDialog(this, "Nickname baru untuk \"" + p.nickname() + "\":", p.nickname());
        if (nn == null) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                app.getRepos().players().rename(p.id(), nn);
                app.renameSave(p.nickname(), nn.trim());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    listError.setText("Nama diubah.");
                    reload();
                } catch (Exception ex) {
                    listError.setText(messageOf(ex));
                    Audio.get().sfx("error");
                }
            }
        }.execute();
    }

    private void delete() {
        PlayerProfile p = list.getSelectedValue();
        if (p == null) {
            listError.setText("Pilih salah satu pemain dulu.");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this,
                "Hapus pemain \"" + p.nickname() + "\" beserta skor dan simpanannya?\nTindakan ini tidak bisa dibatalkan.",
                "Hapus pemain", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                app.getRepos().players().delete(p.id());
                app.getSaves().delete(p.nickname());
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    listError.setText("Pemain dihapus.");
                    reload();
                } catch (Exception ex) {
                    listError.setText(messageOf(ex));
                }
            }
        }.execute();
    }

    static String messageOf(Throwable ex) {
        Throwable c = ex.getCause() != null ? ex.getCause() : ex;
        if (c instanceof GameException) {
            return c.getMessage();
        }
        return "Terjadi kesalahan: " + c.getMessage();
    }

    @Override
    public void onShow() {
        Audio.get().music("music_menu");
    }
}
