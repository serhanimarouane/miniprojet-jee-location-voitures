package ma.est.location.vue;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

public class MainFrame extends JFrame {

    // ====================== PALETTE ======================
    private static final Color BG_APP = new Color(241, 245, 249);
    private static final Color BG_CARD = Color.WHITE;
    private static final Color NAVY = new Color(15, 23, 42);
    private static final Color SLATE_TEXT = new Color(30, 41, 59);
    private static final Color MUTED_TEXT = new Color(100, 116, 139);
    private static final Color BORDER_SOFT = new Color(226, 232, 240);
    private static final Color BORDER_INPUT = new Color(203, 213, 225);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color ACCENT_TEAL = new Color(13, 148, 136);
    private static final Color ACCENT_AMBER = new Color(217, 119, 6);
    private static final Color DANGER = new Color(220, 38, 38);
    private static final Color ROW_ALT = new Color(248, 250, 252);
    private static final Color ROW_HOVER = new Color(239, 246, 255);
    private static final Color ROW_SELECT = new Color(219, 234, 254);

    private static final int TAB_CATALOGUE = 0;
    private static final int TAB_PARC = 1;
    private static final int TAB_LOCATIONS = 2;

    private static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    private static void enableAA(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    private static Color colorForCategory(String cat) {
        if ("SUV".equalsIgnoreCase(cat)) return ACCENT_AMBER;
        if ("Citadine".equalsIgnoreCase(cat)) return ACCENT_TEAL;
        return ACCENT_BLUE;
    }

    private static void onChange(JTextField tf, Runnable r) {
        tf.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { r.run(); }
            @Override public void removeUpdate(DocumentEvent e) { r.run(); }
            @Override public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    // ====================== PHOTOS ======================
    private static final Map<String, BufferedImage> IMG_CACHE = new HashMap<>();

    private static BufferedImage loadResource(String name) {
        if (IMG_CACHE.containsKey(name)) return IMG_CACHE.get(name);
        BufferedImage img = null;
        try (InputStream in = MainFrame.class.getResourceAsStream("images/" + name)) {
            if (in != null) img = ImageIO.read(in);
        } catch (IOException e) {
            img = null;
        }
        if (img == null) {
            String[] paths = {
                "src/ma/est/location/vue/images/" + name,
                "images/" + name,
                name
            };
            for (String p : paths) {
                File f = new File(p);
                if (f.exists()) {
                    try {
                        img = ImageIO.read(f);
                        if (img != null) break;
                    } catch (IOException e) {
                        img = null;
                    }
                }
            }
        }
        IMG_CACHE.put(name, img);
        return img;
    }

    private static BufferedImage autoPhoto(String marque, String modele) {
        String s = ((marque == null ? "" : marque) + " " + (modele == null ? "" : modele)).toLowerCase();
        if (s.contains("tucson") || s.contains("hyundai") || s.contains("suv")) return loadResource("tucson.jpg");
        if (s.contains("logan") || s.contains("dacia")) return loadResource("logan.jpg");
        if (s.contains("clio") || s.contains("renault") || s.contains("citadine")) return loadResource("clio.jpg");
        return null;
    }

    private static void drawCover(Graphics2D g2, BufferedImage img, int x, int y, int w, int h,
            int arc, boolean topOnly) {
        Graphics2D c = (Graphics2D) g2.create();
        enableAA(c);
        c.clip(new RoundRectangle2D.Float(x, y, w, topOnly ? h + arc : h, arc, arc));
        c.clipRect(x, y, w, h);
        double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
        int dw = (int) Math.ceil(img.getWidth() * scale);
        int dh = (int) Math.ceil(img.getHeight() * scale);
        int dx = x + (w - dw) / 2;
        int dy = y + (h - dh) / 2;
        c.drawImage(img, dx, dy, dw, dh, null);
        c.dispose();
    }

    private static void drawChip(Graphics2D g2, String text, int x, int y, Color bg, Color fg, boolean alignRight) {
        g2.setFont(font(Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int cw = fm.stringWidth(text) + 20;
        int ch = 24;
        int cx = alignRight ? x - cw : x;
        g2.setColor(bg);
        g2.fillRoundRect(cx, y, cw, ch, ch, ch);
        g2.setColor(fg);
        g2.drawString(text, cx + 10, y + (ch - fm.getHeight()) / 2 + fm.getAscent());
    }

    private static void drawCarIllustration(Graphics2D g2, int x0, int y0, int w, int h,
            String style, Color carColor) {
        int roadY = y0 + h - 24;
        Stroke old = g2.getStroke();
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
            10f, new float[]{9f, 6f}, 0f));
        g2.drawLine(x0 + 14, roadY, x0 + w - 14, roadY);
        g2.setStroke(old);

        int bodyW = 100;
        int bodyH = 20;
        int bodyY = roadY - 28;
        if ("SUV".equalsIgnoreCase(style)) {
            bodyH = 24;
            bodyY = roadY - 32;
        } else if ("Citadine".equalsIgnoreCase(style)) {
            bodyW = 84;
        }
        int cx = x0 + w / 2 - bodyW / 2;

        g2.setColor(new Color(15, 23, 42, 35));
        g2.fillOval(cx + 6, roadY - 4, bodyW - 12, 9);

        int cabinW = (int) (bodyW * 0.56);
        int cabinH = "SUV".equalsIgnoreCase(style) ? 18 : 14;
        int cabinX = cx + (bodyW - cabinW) / 2 - 4;
        int cabinY = bodyY - cabinH + 3;
        g2.setColor(carColor.darker());
        g2.fillRoundRect(cabinX, cabinY, cabinW, cabinH + 4, 10, 10);
        g2.setColor(new Color(224, 242, 254));
        g2.fillRoundRect(cabinX + 4, cabinY + 3, cabinW - 8, cabinH - 3, 6, 6);

        g2.setPaint(new GradientPaint(0, bodyY, carColor.brighter(), 0, bodyY + bodyH, carColor));
        g2.fillRoundRect(cx, bodyY, bodyW, bodyH, 10, 10);

        g2.setColor(new Color(254, 240, 138));
        g2.fillOval(cx + bodyW - 9, bodyY + 5, 6, 6);
        g2.setColor(new Color(248, 113, 113));
        g2.fillOval(cx + 3, bodyY + 5, 5, 5);

        int wheelR = 16;
        int wheelY = roadY - wheelR / 2 - 3;
        int w1x = cx + 14;
        int w2x = cx + bodyW - 14 - wheelR;
        g2.setColor(NAVY);
        g2.fillOval(w1x, wheelY, wheelR, wheelR);
        g2.fillOval(w2x, wheelY, wheelR, wheelR);
        g2.setColor(new Color(203, 213, 225));
        g2.fillOval(w1x + 4, wheelY + 4, wheelR - 8, wheelR - 8);
        g2.fillOval(w2x + 4, wheelY + 4, wheelR - 8, wheelR - 8);
    }

    // ====================== MODELES ======================
    private static class VehiculeItem {
        final String marque;
        final String modele;
        final String categorie;
        final String matricule;
        final double tarifJour;
        final BufferedImage photo;

        VehiculeItem(String marque, String modele, String categorie, String matricule,
                double tarifJour, BufferedImage photo) {
            this.marque = marque;
            this.modele = modele;
            this.categorie = categorie;
            this.matricule = matricule;
            this.tarifJour = tarifJour;
            this.photo = photo;
        }

        @Override
        public String toString() {
            return marque + " " + modele + " [" + categorie + "] • " + matricule
                + " (" + String.format("%.0f", tarifJour) + " DH/j)";
        }
    }

    private static class ClientItem {
        final String nom;
        final String telephone;
        final String cin;

        ClientItem(String nom, String telephone, String cin) {
            this.nom = nom;
            this.telephone = telephone;
            this.cin = cin;
        }

        @Override
        public String toString() {
            return nom + " • " + cin;
        }
    }

    // ====================== COMPOSANTS CUSTOM ======================
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color borderColor;

        RoundedPanel(int radius, Color bg, Color borderColor) {
            this.radius = radius;
            this.borderColor = borderColor;
            setBackground(bg);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color base;
        private final Color hover;
        private final Color press;
        private final Color borderColor;
        private boolean over;
        private boolean down;

        RoundedButton(String text, Color base, Color hover, Color press, Color fg, Color borderColor) {
            super(text);
            this.base = base;
            this.hover = hover;
            this.press = press;
            this.borderColor = borderColor;
            setForeground(fg);
            setFont(font(Font.BOLD, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 18, 9, 18));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { over = false; down = false; repaint(); }
                @Override public void mousePressed(MouseEvent e) { down = true; repaint(); }
                @Override public void mouseReleased(MouseEvent e) { down = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            g2.setColor(down ? press : (over ? hover : base));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ModernField extends JTextField {
        private boolean focused;
        private String placeholder;

        ModernField(String text, String placeholder) {
            super(text);
            this.placeholder = placeholder;
            setOpaque(false);
            setFont(font(Font.PLAIN, 13));
            setForeground(SLATE_TEXT);
            setCaretColor(ACCENT_BLUE);
            setBorder(new EmptyBorder(6, 12, 6, 12));
            setPreferredSize(new Dimension(115, 38));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        void setPlaceholder(String p) {
            this.placeholder = p;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();

            super.paintComponent(g);

            Graphics2D g3 = (Graphics2D) g.create();
            enableAA(g3);
            if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                g3.setFont(getFont());
                g3.setColor(new Color(148, 163, 184));
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.drawString(placeholder, getInsets().left, y);
            }
            g3.setColor(focused ? ACCENT_BLUE : BORDER_INPUT);
            g3.setStroke(new BasicStroke(focused ? 1.6f : 1f));
            g3.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g3.dispose();
        }
    }

    private static class IconBadge extends JComponent {
        private final String symbol;
        private final Color accent;

        IconBadge(String symbol, Color accent) {
            this.symbol = symbol;
            this.accent = accent;
            setPreferredSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            int d = Math.min(getWidth(), getHeight()) - 2;
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
            g2.fillOval(1, 1, d, d);
            g2.setColor(accent);
            g2.setFont(font(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int x = 1 + (d - fm.stringWidth(symbol)) / 2;
            int y = 1 + (d - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(symbol, x, y);
            g2.dispose();
        }
    }

    private static class LogoBadge extends JComponent {
        LogoBadge() {
            setPreferredSize(new Dimension(46, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            g2.setPaint(new GradientPaint(0, 0, ACCENT_BLUE, 46, 46, new Color(56, 189, 248)));
            g2.fillRoundRect(0, 0, 45, 45, 14, 14);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(14, 13, 18, 11, 7, 7);
            g2.fillRoundRect(8, 20, 30, 11, 7, 7);
            g2.setColor(new Color(37, 99, 235));
            g2.fillRoundRect(17, 16, 12, 6, 4, 4);
            g2.setColor(NAVY);
            g2.fillOval(11, 27, 9, 9);
            g2.fillOval(26, 27, 9, 9);
            g2.setColor(Color.WHITE);
            g2.fillOval(14, 30, 3, 3);
            g2.fillOval(29, 30, 3, 3);
            g2.dispose();
        }
    }

    private static class SlimScrollBarUI extends BasicScrollBarUI {
        private final Color track;

        SlimScrollBarUI(Color track) {
            this.track = track;
        }

        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(203, 213, 225);
            trackColor = track;
        }

        private JButton zeroButton() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(track);
            g.fillRect(r.x, r.y, r.width, r.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            g2.setColor(isThumbRollover() ? new Color(148, 163, 184) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(10, 10);
        }
    }

    private static class ModernTabsUI extends BasicTabbedPaneUI {
        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(10, 20, 10, 20);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex,
                int x, int y, int w, int h, boolean isSelected) {
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex,
                int x, int y, int w, int h, boolean isSelected) {
            if (isSelected) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableAA(g2);
                g2.setColor(ACCENT_BLUE);
                g2.fillRoundRect(x + 10, y + h - 3, w - 20, 3, 3, 3);
                g2.dispose();
            }
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects,
                int tabIndex, Rectangle iconRect, Rectangle textRect, boolean isSelected) {
        }
    }

    private static class CarPreviewPanel extends JPanel {
        private String carStyle = "Berline";
        private String titleText = "Berline Confort";
        private String subText = "Prêt pour location";
        private Color carColor = ACCENT_BLUE;
        private BufferedImage photo;

        CarPreviewPanel() {
            setPreferredSize(new Dimension(300, 170));
            setOpaque(false);
        }

        void setPreview(String style, String title, String sub, Color color, BufferedImage photo) {
            this.carStyle = style;
            this.titleText = (title == null || title.isBlank()) ? (style + " Auto") : title;
            this.subText = (sub == null || sub.isBlank()) ? "Tarif journalier actif" : sub;
            this.carColor = color != null ? color : ACCENT_BLUE;
            this.photo = photo;
            repaint();
        }

        private String fit(Graphics2D g2, String s, int maxW) {
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(s) <= maxW) return s;
            while (s.length() > 1 && fm.stringWidth(s + "…") > maxW) {
                s = s.substring(0, s.length() - 1);
            }
            return s + "…";
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);

            int w = getWidth();
            int h = getHeight();

            if (photo != null) {
                drawCover(g2, photo, 0, 0, w - 1, h - 1, 18, false);

                Graphics2D o = (Graphics2D) g2.create();
                o.clip(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 18, 18));
                o.setPaint(new GradientPaint(0, h - 90, new Color(15, 23, 42, 0), 0, h, new Color(15, 23, 42, 220)));
                o.fillRect(0, h - 90, w, 90);
                o.dispose();

                g2.setFont(font(Font.BOLD, 15));
                g2.setColor(Color.WHITE);
                g2.drawString(fit(g2, titleText, w - 32), 16, h - 34);
                g2.setFont(font(Font.PLAIN, 12));
                g2.setColor(new Color(203, 213, 225));
                g2.drawString(fit(g2, subText, w - 32), 16, h - 15);

                g2.setColor(BORDER_SOFT);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
            } else {
                g2.setPaint(new GradientPaint(0, 0, new Color(248, 250, 252), 0, h, new Color(226, 236, 248)));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);
                g2.setColor(BORDER_SOFT);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);

                g2.setFont(font(Font.BOLD, 13));
                g2.setColor(NAVY);
                g2.drawString(fit(g2, titleText, w - 32), 16, 26);
                g2.setFont(font(Font.PLAIN, 11));
                g2.setColor(MUTED_TEXT);
                g2.drawString(fit(g2, subText, w - 32), 16, 43);

                drawCarIllustration(g2, 0, 0, w, h, carStyle, carColor);
            }
            g2.dispose();
        }
    }

    private static class PhotoPanel extends JComponent {
        private final VehiculeItem v;

        PhotoPanel(VehiculeItem v) {
            this.v = v;
            setPreferredSize(new Dimension(300, 190));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            enableAA(g2);
            int w = getWidth();
            int h = getHeight();
            Color cat = colorForCategory(v.categorie);

            if (v.photo != null) {
                drawCover(g2, v.photo, 1, 1, w - 2, h - 1, 18, true);
                Graphics2D o = (Graphics2D) g2.create();
                o.clip(new RoundRectangle2D.Float(1, 1, w - 2, h + 18, 18, 18));
                o.clipRect(0, 0, w, h);
                o.setPaint(new GradientPaint(0, h - 70, new Color(15, 23, 42, 0), 0, h, new Color(15, 23, 42, 110)));
                o.fillRect(0, h - 70, w, 70);
                o.dispose();
            } else {
                Graphics2D o = (Graphics2D) g2.create();
                o.clip(new RoundRectangle2D.Float(1, 1, w - 2, h + 18, 18, 18));
                o.clipRect(0, 0, w, h);
                o.setPaint(new GradientPaint(0, 0, new Color(248, 250, 252), 0, h, new Color(219, 234, 254)));
                o.fillRect(0, 0, w, h);
                drawCarIllustration(o, 0, 0, w, h, v.categorie, cat);
                o.dispose();
            }

            drawChip(g2, v.categorie.toUpperCase(), 14, 14, new Color(255, 255, 255, 235), cat, false);
            drawChip(g2, String.format("%.0f DH / j", v.tarifJour), w - 14, 14,
                new Color(15, 23, 42, 205), Color.WHITE, true);
            g2.dispose();
        }
    }

    // ====================== ETAT ======================
    private final List<ClientItem> clientsList = new ArrayList<>();
    private final List<VehiculeItem> vehiculesList = new ArrayList<>();
    private final List<Object> parcEntries = new ArrayList<>();
    private final List<Double> locMontants = new ArrayList<>();

    private final DefaultTableModel parcModel;
    private final DefaultTableModel locModel;
    private final TableRowSorter<DefaultTableModel> parcSorter;

    private final JComboBox<ClientItem> comboLocClient;
    private final JComboBox<VehiculeItem> comboLocVehicule;

    private final JLabel lblKpiVehicules;
    private final JLabel lblKpiClients;
    private final JLabel lblKpiRevenus;
    private final JLabel lblApercuTotal;
    private final CarPreviewPanel parcPreview;
    private final CarPreviewPanel locPreview;

    private final JPanel catalogueGrid;
    private final JLabel lblCatCount;
    private final ModernField txtCatSearch;
    private final JComboBox<String> comboCatFilter;

    private JTabbedPane tabs;
    private double totalRevenus = 0.0;

    public MainFrame() {
        setTitle("AUTOLOC STUDIO | Gestion professionnelle de location");
        setSize(1360, 880);
        setMinimumSize(new Dimension(1080, 720));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(BG_APP);

        parcModel = new DefaultTableModel(
            new Object[]{"Categorie", "Nom / Marque", "Tel / Modele", "CIN / Matricule", "Tarif / Note"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        locModel = new DefaultTableModel(
            new Object[]{"Client", "Vehicule", "Date", "Jours", "Tarif / j", "Montant Total"}, 0
        ) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        parcSorter = new TableRowSorter<>(parcModel);
        comboLocClient = new JComboBox<>();
        comboLocVehicule = new JComboBox<>();

        lblKpiVehicules = new JLabel("0");
        lblKpiClients = new JLabel("0");
        lblKpiRevenus = new JLabel("0.00 DH");
        lblApercuTotal = new JLabel("Estimation: 0.00 DH");

        parcPreview = new CarPreviewPanel();
        locPreview = new CarPreviewPanel();

        catalogueGrid = new JPanel();
        catalogueGrid.setOpaque(false);
        lblCatCount = new JLabel("Nos vehicules");
        txtCatSearch = new ModernField("", "Rechercher un vehicule...");
        comboCatFilter = new JComboBox<>(new String[]{"Toutes categories", "Berline", "Citadine", "SUV"});

        JPanel topSection = new JPanel(new BorderLayout(0, 14));
        topSection.setOpaque(false);
        topSection.add(buildHeader(), BorderLayout.NORTH);
        topSection.add(buildKpiBar(), BorderLayout.CENTER);

        tabs = new JTabbedPane();
        tabs.setUI(new ModernTabsUI());
        tabs.setFont(font(Font.BOLD, 13));
        tabs.setBackground(BG_APP);
        tabs.setOpaque(false);
        tabs.setForeground(MUTED_TEXT);
        tabs.setBorder(new EmptyBorder(0, 20, 18, 20));

        tabs.addTab("Catalogue", buildCataloguePage());
        tabs.addTab("Parc & Clients", buildParcPage());
        tabs.addTab("Locations & Devis", buildLocationsPage());
        Runnable colorTabs = () -> {
            for (int i = 0; i < tabs.getTabCount(); i++) {
                tabs.setForegroundAt(i, i == tabs.getSelectedIndex() ? ACCENT_BLUE : MUTED_TEXT);
            }
        };
        tabs.addChangeListener(e -> colorTabs.run());
        colorTabs.run();

        add(topSection, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke("control E"), "exportData");
        getRootPane().getActionMap().put("exportData", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) {
                exportData();
            }
        });

        refreshCatalogue();
        refreshKpis();
    }

    // ====================== HEADER & KPI ======================
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                enableAA(g2);
                g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(), new Color(30, 64, 175)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillOval(getWidth() - 260, -120, 340, 340);
                g2.setColor(new Color(56, 189, 248, 26));
                g2.fillOval(getWidth() - 130, 10, 220, 220);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(20, 26, 20, 26));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        left.setOpaque(false);

        JLabel brand = new JLabel("AUTOLOC");
        brand.setForeground(Color.WHITE);
        brand.setFont(font(Font.BOLD, 24));

        JLabel badge = new JLabel("STUDIO");
        badge.setOpaque(true);
        badge.setBackground(ACCENT_BLUE);
        badge.setForeground(Color.WHITE);
        badge.setFont(font(Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(3, 8, 3, 8));

        JLabel sub = new JLabel("Louez la voiture parfaite • Flotte, clients & devis");
        sub.setForeground(new Color(148, 163, 184));
        sub.setFont(font(Font.PLAIN, 13));

        left.add(new LogoBadge());
        left.add(brand);
        left.add(badge);
        left.add(sub);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 0));
        headerActions.setOpaque(false);

        RoundedButton btnExport = new RoundedButton("Exporter CSV  ↓",
            new Color(255, 255, 255, 28), new Color(255, 255, 255, 55), new Color(255, 255, 255, 75),
            Color.WHITE, new Color(255, 255, 255, 70));
        btnExport.addActionListener(e -> exportData());

        RoundedButton btnDemo = new RoundedButton("Charger donnees test",
            new Color(255, 255, 255, 28), new Color(255, 255, 255, 55), new Color(255, 255, 255, 75),
            Color.WHITE, new Color(255, 255, 255, 70));
        btnDemo.addActionListener(e -> loadDemoData());

        headerActions.add(btnExport);
        headerActions.add(btnDemo);
        header.add(left, BorderLayout.WEST);
        header.add(headerActions, BorderLayout.EAST);
        return header;
    }

    private JPanel buildKpiBar() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 16, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 20, 0, 20));

        bar.add(createKpiCard("VEHICULES EN PARC", lblKpiVehicules, ACCENT_BLUE, "V"));
        bar.add(createKpiCard("CLIENTS ACTIFS", lblKpiClients, ACCENT_TEAL, "C"));
        bar.add(createKpiCard("TOTAL LOCATIONS", lblKpiRevenus, ACCENT_AMBER, "DH"));
        return bar;
    }

    private JPanel createKpiCard(String labelText, JLabel valueLabel, Color accent, String symbol) {
        RoundedPanel card = new RoundedPanel(16, BG_CARD, BORDER_SOFT);
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(font(Font.BOLD, 11));
        lbl.setForeground(MUTED_TEXT);

        valueLabel.setFont(font(Font.BOLD, 24));
        valueLabel.setForeground(NAVY);

        JPanel texts = new JPanel(new BorderLayout(0, 2));
        texts.setOpaque(false);
        texts.add(lbl, BorderLayout.NORTH);
        texts.add(valueLabel, BorderLayout.CENTER);

        card.add(new IconBadge(symbol, accent), BorderLayout.WEST);
        card.add(texts, BorderLayout.CENTER);
        return card;
    }

    // ====================== PAGE 0: CATALOGUE ======================
    private JPanel buildCataloguePage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(14, 0, 0, 0));

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);

        lblCatCount.setFont(font(Font.BOLD, 18));
        lblCatCount.setForeground(NAVY);

        styleCombo(comboCatFilter);
        comboCatFilter.setPreferredSize(new Dimension(200, 38));
        txtCatSearch.setPreferredSize(new Dimension(250, 38));

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(txtCatSearch);
        right.add(comboCatFilter);

        bar.add(lblCatCount, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        onChange(txtCatSearch, this::refreshCatalogue);
        comboCatFilter.addActionListener(e -> refreshCatalogue());

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(catalogueGrid, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(wrap);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI(BG_APP));
        sp.getVerticalScrollBar().setUnitIncrement(24);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        page.add(bar, BorderLayout.NORTH);
        page.add(sp, BorderLayout.CENTER);
        return page;
    }

    private void refreshCatalogue() {
        String q = txtCatSearch.getText().trim().toLowerCase();
        String cat = (String) comboCatFilter.getSelectedItem();

        List<VehiculeItem> shown = new ArrayList<>();
        for (VehiculeItem v : vehiculesList) {
            boolean okCat = cat == null || cat.startsWith("Toutes") || v.categorie.equalsIgnoreCase(cat);
            String hay = (v.marque + " " + v.modele + " " + v.matricule).toLowerCase();
            if (okCat && (q.isEmpty() || hay.contains(q))) {
                shown.add(v);
            }
        }

        catalogueGrid.removeAll();
        if (shown.isEmpty()) {
            catalogueGrid.setLayout(new BorderLayout());
            if (vehiculesList.isEmpty()) {
                catalogueGrid.add(createEmptyCard("Aucun vehicule pour le moment",
                    "Chargez les donnees de test ou ajoutez un vehicule dans l'onglet Parc & Clients.", true),
                    BorderLayout.CENTER);
            } else {
                catalogueGrid.add(createEmptyCard("Aucun resultat",
                    "Essayez un autre mot-cle ou une autre categorie.", false), BorderLayout.CENTER);
            }
        } else {
            catalogueGrid.setLayout(new GridLayout(0, 3, 18, 18));
            for (VehiculeItem v : shown) {
                catalogueGrid.add(createVehicleCard(v));
            }
        }
        lblCatCount.setText("Nos vehicules  •  " + shown.size());
        catalogueGrid.revalidate();
        catalogueGrid.repaint();
    }

    private JPanel createEmptyCard(String title, String subtitle, boolean withDemoButton) {
        RoundedPanel card = new RoundedPanel(18, BG_CARD, BORDER_SOFT);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(100, 240));

        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel t = new JLabel(title);
        t.setFont(font(Font.BOLD, 18));
        t.setForeground(NAVY);
        t.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel s = new JLabel(subtitle);
        s.setFont(font(Font.PLAIN, 13));
        s.setForeground(MUTED_TEXT);
        s.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(t);
        box.add(Box.createVerticalStrut(8));
        box.add(s);
        if (withDemoButton) {
            box.add(Box.createVerticalStrut(18));
            RoundedButton b = createPrimaryButton("Charger donnees test");
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.addActionListener(e -> loadDemoData());
            box.add(b);
        }
        card.add(box);
        return card;
    }

    private JPanel createVehicleCard(VehiculeItem v) {
        RoundedPanel card = new RoundedPanel(18, BG_CARD, BORDER_SOFT);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(300, 322));

        JPanel info = new JPanel(new BorderLayout(0, 10));
        info.setOpaque(false);
        info.setBorder(new EmptyBorder(14, 18, 16, 18));

        JLabel name = new JLabel(v.marque + " " + v.modele);
        name.setFont(font(Font.BOLD, 17));
        name.setForeground(NAVY);

        JLabel meta = new JLabel(v.categorie + "   •   " + v.matricule);
        meta.setFont(font(Font.PLAIN, 12));
        meta.setForeground(MUTED_TEXT);

        JPanel texts = new JPanel(new GridLayout(2, 1, 0, 2));
        texts.setOpaque(false);
        texts.add(name);
        texts.add(meta);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        JPanel price = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        price.setOpaque(false);
        JLabel pv = new JLabel(String.format("%.0f DH", v.tarifJour));
        pv.setFont(font(Font.BOLD, 20));
        pv.setForeground(ACCENT_BLUE);
        JLabel pu = new JLabel("/ jour");
        pu.setFont(font(Font.PLAIN, 12));
        pu.setForeground(MUTED_TEXT);
        price.add(pv);
        price.add(pu);

        RoundedButton btnLouer = createPrimaryButton("Louer");
        btnLouer.addActionListener(e -> {
            comboLocVehicule.setSelectedItem(v);
            tabs.setSelectedIndex(TAB_LOCATIONS);
        });

        bottom.add(price, BorderLayout.WEST);
        bottom.add(btnLouer, BorderLayout.EAST);

        info.add(texts, BorderLayout.NORTH);
        info.add(bottom, BorderLayout.SOUTH);

        card.add(new PhotoPanel(v), BorderLayout.NORTH);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    // ====================== PAGE 1: PARC & CLIENTS ======================
    private JPanel buildParcPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(14, 0, 0, 0));

        RoundedPanel formCard = createCard();
        formCard.setLayout(new BorderLayout(18, 10));

        JPanel formLeft = new JPanel(new BorderLayout(0, 12));
        formLeft.setOpaque(false);

        JLabel formTitle = createSectionTitle("Nouvel enregistrement");

        JPanel grid = new JPanel(new GridLayout(2, 5, 10, 6));
        grid.setOpaque(false);

        JComboBox<String> comboType = new JComboBox<>(new String[]{"Vehicule", "Client"});
        styleCombo(comboType);

        JComboBox<String> comboStyle = new JComboBox<>(new String[]{"Berline", "Citadine", "SUV"});
        styleCombo(comboStyle);

        JLabel l1 = createLabel("Marque");
        JLabel l2 = createLabel("Modele");
        JLabel l3 = createLabel("Matricule");
        JLabel l4 = createLabel("Tarif / j (DH)");

        ModernField f1 = createInput("", "Ex: Dacia");
        ModernField f2 = createInput("", "Ex: Logan");
        ModernField f3 = createInput("", "Ex: 12345-A-6");
        ModernField f4 = createInput("300", "Ex: 300");

        final BufferedImage[] chosenPhoto = {null};
        RoundedButton btnPhoto = createSecondaryButton("Choisir une photo...");

        Runnable syncParcPreview = () -> {
            String style = (String) comboStyle.getSelectedItem();
            boolean isVeh = "Vehicule".equals(comboType.getSelectedItem());
            String title = (f1.getText().trim() + " " + (isVeh ? f2.getText().trim() : "")).trim();
            String sub = isVeh
                ? (f4.getText().trim().isEmpty() ? "Tarif / jour" : f4.getText().trim() + " DH / jour")
                : "Fiche client";
            if (title.isEmpty()) title = isVeh ? style + " Auto" : "Nouveau client";
            BufferedImage img = null;
            if (isVeh) {
                img = chosenPhoto[0] != null ? chosenPhoto[0] : autoPhoto(f1.getText(), f2.getText());
            }
            parcPreview.setPreview(style, title, sub, colorForCategory(style), img);
        };

        comboType.addActionListener(e -> {
            chosenPhoto[0] = null;
            btnPhoto.setText("Choisir une photo...");
            if ("Vehicule".equals(comboType.getSelectedItem())) {
                l1.setText("Marque");
                l2.setText("Modele");
                l3.setText("Matricule");
                l4.setText("Tarif / j (DH)");
                f1.setPlaceholder("Ex: Dacia");
                f2.setPlaceholder("Ex: Logan");
                f3.setPlaceholder("Ex: 12345-A-6");
                f4.setPlaceholder("Ex: 300");
                f4.setText("300");
                comboStyle.setEnabled(true);
                btnPhoto.setEnabled(true);
            } else {
                l1.setText("Nom complet");
                l2.setText("Telephone");
                l3.setText("CIN");
                l4.setText("Categorie");
                f1.setPlaceholder("Ex: Youssef El Amrani");
                f2.setPlaceholder("Ex: 0661122334");
                f3.setPlaceholder("Ex: EE123456");
                f4.setPlaceholder("Ex: Standard");
                f4.setText("Standard");
                comboStyle.setEnabled(false);
                btnPhoto.setEnabled(false);
            }
            syncParcPreview.run();
        });

        comboStyle.addActionListener(e -> syncParcPreview.run());
        onChange(f1, syncParcPreview);
        onChange(f2, syncParcPreview);
        onChange(f4, syncParcPreview);

        btnPhoto.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Choisir la photo du vehicule");
            fc.setFileFilter(new FileNameExtensionFilter("Images (jpg, png)", "jpg", "jpeg", "png"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    BufferedImage im = ImageIO.read(fc.getSelectedFile());
                    if (im == null) throw new IOException("format");
                    chosenPhoto[0] = im;
                    String n = fc.getSelectedFile().getName();
                    if (n.length() > 18) n = n.substring(0, 15) + "...";
                    btnPhoto.setText("Photo: " + n);
                    syncParcPreview.run();
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this,
                        "Impossible de lire cette image.", "Photo invalide", JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        grid.add(createLabel("Type"));
        grid.add(l1);
        grid.add(l2);
        grid.add(l3);
        grid.add(l4);

        grid.add(comboType);
        grid.add(f1);
        grid.add(f2);
        grid.add(f3);
        grid.add(f4);

        JPanel formBottom = new JPanel(new BorderLayout(10, 0));
        formBottom.setOpaque(false);

        JPanel styleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        styleBox.setOpaque(false);
        styleBox.add(createLabel("Categorie:"));
        styleBox.add(comboStyle);
        styleBox.add(btnPhoto);

        RoundedButton btnAdd = createPrimaryButton("+  Ajouter");

        formBottom.add(styleBox, BorderLayout.WEST);
        formBottom.add(btnAdd, BorderLayout.EAST);

        JPanel formCenter = new JPanel(new BorderLayout(0, 10));
        formCenter.setOpaque(false);
        formCenter.add(formTitle, BorderLayout.NORTH);
        formCenter.add(grid, BorderLayout.CENTER);

        formLeft.add(formCenter, BorderLayout.CENTER);
        formLeft.add(formBottom, BorderLayout.SOUTH);

        formCard.add(formLeft, BorderLayout.CENTER);
        formCard.add(parcPreview, BorderLayout.EAST);

        RoundedPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableBar = new JPanel(new BorderLayout(10, 0));
        tableBar.setOpaque(false);

        ModernField txtSearch = createInput("", "Rechercher...");
        txtSearch.setPreferredSize(new Dimension(240, 36));
        onChange(txtSearch, () -> {
            String q = txtSearch.getText().trim();
            if (q.isEmpty()) {
                parcSorter.setRowFilter(null);
            } else {
                parcSorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(q)));
            }
        });

        JPanel tableRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        tableRight.setOpaque(false);
        RoundedButton btnSuppr = createDangerButton("Supprimer selection");
        tableRight.add(txtSearch);
        tableRight.add(btnSuppr);

        tableBar.add(createSectionTitle("Parc & clients enregistres"), BorderLayout.WEST);
        tableBar.add(tableRight, BorderLayout.EAST);

        JTable parcTable = createStyledTable(new JTable(parcModel), true, new int[]{});
        parcTable.setRowSorter(parcSorter);

        tableCard.add(tableBar, BorderLayout.NORTH);
        tableCard.add(createScroll(parcTable), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> {
            String v1 = f1.getText().trim();
            String v2 = f2.getText().trim();
            String v3 = f3.getText().trim();
            String v4 = f4.getText().trim();

            if (v1.isEmpty() || v2.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez remplir au minimum les deux premiers champs.",
                    "Champs requis", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if ("Vehicule".equals(comboType.getSelectedItem())) {
                double tarif = 250.0;
                if (!v4.isEmpty()) {
                    try {
                        tarif = Double.parseDouble(v4.replace(",", "."));
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this,
                            "Le tarif / jour doit etre un nombre (ex: 300).",
                            "Valeur invalide", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (tarif <= 0) {
                        JOptionPane.showMessageDialog(this,
                            "Le tarif / jour doit etre superieur a 0.",
                            "Valeur invalide", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                String matricule = v3.isEmpty() ? "MAT-01" : v3;
                for (VehiculeItem existing : vehiculesList) {
                    if (existing.matricule.equalsIgnoreCase(matricule)) {
                        JOptionPane.showMessageDialog(this,
                            "Un vehicule avec la matricule " + matricule + " existe deja.",
                            "Doublon", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                String style = (String) comboStyle.getSelectedItem();
                BufferedImage photo = chosenPhoto[0] != null ? chosenPhoto[0] : autoPhoto(v1, v2);
                addVehiculeInternal(v1, v2, style, matricule, tarif, photo);
            } else {
                addClientInternal(v1, v2, v3.isEmpty() ? "CIN-00" : v3, v4.isEmpty() ? "Standard" : v4);
            }

            f1.setText("");
            f2.setText("");
            f3.setText("");
            chosenPhoto[0] = null;
            btnPhoto.setText("Choisir une photo...");
            if ("Vehicule".equals(comboType.getSelectedItem())) {
                f4.setText("300");
            }
            f1.requestFocusInWindow();
            syncParcPreview.run();
            refreshKpis();
        });

        btnSuppr.addActionListener(e -> {
            int viewRow = parcTable.getSelectedRow();
            if (viewRow < 0) {
                JOptionPane.showMessageDialog(this,
                    "Selectionnez d'abord une ligne a supprimer.",
                    "Aucune selection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this,
                "Supprimer cette ligne ?", "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;

            int modelRow = parcTable.convertRowIndexToModel(viewRow);
            Object item = parcEntries.remove(modelRow);
            if (item instanceof VehiculeItem) {
                vehiculesList.remove(item);
                comboLocVehicule.removeItem(item);
            } else if (item instanceof ClientItem) {
                clientsList.remove(item);
                comboLocClient.removeItem(item);
            }
            parcModel.removeRow(modelRow);
            refreshKpis();
            refreshCatalogue();
        });

        syncParcPreview.run();

        page.add(formCard, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    // ====================== PAGE 2: LOCATIONS ======================
    private JPanel buildLocationsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(14, 0, 0, 0));

        RoundedPanel card = createCard();
        card.setLayout(new BorderLayout(18, 10));

        JPanel leftPanel = new JPanel(new BorderLayout(0, 12));
        leftPanel.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(2, 3, 12, 6));
        grid.setOpaque(false);

        styleCombo(comboLocClient);
        styleCombo(comboLocVehicule);

        ModernField txtJours = createInput("1", "Ex: 3");

        Runnable updateEstimation = () -> {
            VehiculeItem v = (VehiculeItem) comboLocVehicule.getSelectedItem();
            if (v == null) {
                lblApercuTotal.setText("Estimation: 0.00 DH");
                locPreview.setPreview("Berline", "Aucune voiture", "Ajoutez un véhicule", MUTED_TEXT, null);
                return;
            }
            Color col = colorForCategory(v.categorie);
            String name = v.marque + " " + v.modele;
            try {
                int j = Integer.parseInt(txtJours.getText().trim());
                if (j > 0) {
                    double est = j * v.tarifJour;
                    lblApercuTotal.setText(String.format("Estimation: %.2f DH", est));
                    locPreview.setPreview(v.categorie, name,
                        j + " j • " + String.format("%.0f DH", est), col, v.photo);
                    return;
                }
            } catch (NumberFormatException ex) {
                // tarif simple
            }
            lblApercuTotal.setText("Estimation: 0.00 DH");
            locPreview.setPreview(v.categorie, name, String.format("%.0f DH / jour", v.tarifJour), col, v.photo);
        };

        comboLocVehicule.addActionListener(e -> updateEstimation.run());
        onChange(txtJours, updateEstimation);

        grid.add(createLabel("Client"));
        grid.add(createLabel("Vehicule"));
        grid.add(createLabel("Nombre de jours"));

        grid.add(comboLocClient);
        grid.add(comboLocVehicule);
        grid.add(txtJours);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);

        lblApercuTotal.setFont(font(Font.BOLD, 16));
        lblApercuTotal.setForeground(ACCENT_BLUE);

        RoundedButton btnLouer = createPrimaryButton("Confirmer la location");

        bottom.add(lblApercuTotal, BorderLayout.WEST);
        bottom.add(btnLouer, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.add(createSectionTitle("Nouvelle location"), BorderLayout.NORTH);
        center.add(grid, BorderLayout.CENTER);

        leftPanel.add(center, BorderLayout.CENTER);
        leftPanel.add(bottom, BorderLayout.SOUTH);

        card.add(leftPanel, BorderLayout.CENTER);
        card.add(locPreview, BorderLayout.EAST);

        RoundedPanel tableCard = createCard();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        RoundedButton btnAnnuler = createDangerButton("Annuler la location selectionnee");
        bar.add(createSectionTitle("Historique des locations"), BorderLayout.WEST);
        bar.add(btnAnnuler, BorderLayout.EAST);

        JTable locTable = createStyledTable(new JTable(locModel), false, new int[]{3, 4, 5});

        tableCard.add(bar, BorderLayout.NORTH);
        tableCard.add(createScroll(locTable), BorderLayout.CENTER);

        btnLouer.addActionListener(e -> {
            ClientItem c = (ClientItem) comboLocClient.getSelectedItem();
            VehiculeItem v = (VehiculeItem) comboLocVehicule.getSelectedItem();

            if (c == null || v == null) {
                JOptionPane.showMessageDialog(this,
                    "Ajoutez au moins un client et un vehicule dans l'onglet Parc & Clients.",
                    "Selection incomplete", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int jours;
            try {
                jours = Integer.parseInt(txtJours.getText().trim());
                if (jours <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Le nombre de jours doit etre un entier superieur a 0.",
                    "Jours invalides", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double montant = jours * v.tarifJour;
            totalRevenus += montant;
            locMontants.add(montant);

            locModel.addRow(new Object[]{
                c.toString(),
                v.marque + " " + v.modele + " (" + v.matricule + ")",
                LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                jours + " j",
                String.format("%.2f DH", v.tarifJour),
                String.format("%.2f DH", montant)
            });

            txtJours.setText("1");
            updateEstimation.run();
            refreshKpis();
        });

        btnAnnuler.addActionListener(e -> {
            int viewRow = locTable.getSelectedRow();
            if (viewRow < 0) {
                JOptionPane.showMessageDialog(this,
                    "Selectionnez d'abord une location.",
                    "Aucune selection", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int ok = JOptionPane.showConfirmDialog(this,
                "Annuler cette location ?", "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return;

            int modelRow = locTable.convertRowIndexToModel(viewRow);
            totalRevenus -= locMontants.remove(modelRow);
            if (totalRevenus < 0) totalRevenus = 0;
            locModel.removeRow(modelRow);
            refreshKpis();
        });

        updateEstimation.run();

        page.add(card, BorderLayout.NORTH);
        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    // ====================== PIED DE PAGE ======================
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(2, 22, 10, 22));

        JLabel status = new JLabel("●  SYSTEME OPERATIONNEL");
        status.setFont(font(Font.BOLD, 10));
        status.setForeground(ACCENT_TEAL);

        JLabel hint = new JLabel("AUTOLOC STUDIO  •  Gestion de flotte, clients et locations  •  Ctrl + E : Exporter");
        hint.setFont(font(Font.PLAIN, 10));
        hint.setForeground(MUTED_TEXT);

        footer.add(status, BorderLayout.WEST);
        footer.add(hint, BorderLayout.EAST);
        return footer;
    }

    // ====================== EXPORT CSV ======================
    private void exportData() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Exporter les donnees AutoLoc");
        chooser.setSelectedFile(new File("autoloc_export.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Fichier CSV (*.csv)", "csv"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (java.io.PrintWriter out = new java.io.PrintWriter(
                new java.io.OutputStreamWriter(new java.io.FileOutputStream(file),
                    java.nio.charset.StandardCharsets.UTF_8))) {
            out.write('\uFEFF');
            out.println("TYPE;NOM_CLIENT_MARQUE;TELEPHONE_MODELE;CIN_MATRICULE;CATEGORIE;TARIF_OU_MONTANT;DATE;DUREE");

            for (VehiculeItem v : vehiculesList) {
                out.println(csv("VEHICULE", v.marque, v.modele, v.matricule,
                    v.categorie, String.format(java.util.Locale.US, "%.2f DH/j", v.tarifJour), "", ""));
            }
            for (ClientItem c : clientsList) {
                out.println(csv("CLIENT", c.nom, c.telephone, c.cin, "", "", "", ""));
            }
            for (int i = 0; i < locModel.getRowCount(); i++) {
                out.println(csv("LOCATION",
                    String.valueOf(locModel.getValueAt(i, 0)),
                    String.valueOf(locModel.getValueAt(i, 1)),
                    "", "",
                    String.valueOf(locModel.getValueAt(i, 5)),
                    String.valueOf(locModel.getValueAt(i, 2)),
                    String.valueOf(locModel.getValueAt(i, 3))));
            }

            JOptionPane.showMessageDialog(this,
                "Export termine avec succes.\n" + file.getAbsolutePath(),
                "Export CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Impossible d'exporter les donnees : " + ex.getMessage(),
                "Erreur d'export", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String csv(String... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) line.append(';');
            String value = values[i] == null ? "" : values[i];
            line.append('"').append(value.replace("\"", "\"\"")).append('"');
        }
        return line.toString();
    }

    // ====================== LOGIQUE ======================
    private void addVehiculeInternal(String marque, String modele, String categorie, String matricule,
            double tarif, BufferedImage photo) {
        VehiculeItem v = new VehiculeItem(marque, modele, categorie, matricule, tarif, photo);
        vehiculesList.add(v);
        parcEntries.add(v);
        comboLocVehicule.addItem(v);
        parcModel.addRow(new Object[]{
            "Vehicule (" + categorie + ")", v.marque, v.modele, v.matricule, String.format("%.2f DH/j", tarif)
        });
        refreshCatalogue();
    }

    private void addClientInternal(String nom, String tel, String cin, String note) {
        ClientItem c = new ClientItem(nom, tel, cin);
        clientsList.add(c);
        parcEntries.add(c);
        comboLocClient.addItem(c);
        parcModel.addRow(new Object[]{"Client", c.nom, c.telephone, c.cin, note});
    }

    private void loadDemoData() {
        if (vehiculesList.isEmpty()) {
            addVehiculeInternal("Dacia", "Logan", "Berline", "12345-A-6", 280.0, autoPhoto("Dacia", "Logan"));
            addVehiculeInternal("Renault", "Clio 5", "Citadine", "98765-B-1", 340.0, autoPhoto("Renault", "Clio 5"));
            addVehiculeInternal("Hyundai", "Tucson", "SUV", "45612-D-26", 560.0, autoPhoto("Hyundai", "Tucson"));
        }
        if (clientsList.isEmpty()) {
            addClientInternal("Youssef El Amrani", "0661122334", "EE123456", "Fidele");
            addClientInternal("Salma Benali", "0670987654", "HH654321", "Particulier");
        }
        refreshKpis();
        refreshCatalogue();
    }

    private void refreshKpis() {
        lblKpiVehicules.setText(String.valueOf(vehiculesList.size()));
        lblKpiClients.setText(String.valueOf(clientsList.size()));
        lblKpiRevenus.setText(String.format("%.2f DH", totalRevenus));
    }

    // ====================== HELPERS UI ======================
    private RoundedPanel createCard() {
        RoundedPanel p = new RoundedPanel(16, BG_CARD, BORDER_SOFT);
        p.setBorder(new EmptyBorder(16, 18, 16, 18));
        return p;
    }

    private JLabel createSectionTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 15));
        l.setForeground(NAVY);
        return l;
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(font(Font.BOLD, 12));
        l.setForeground(MUTED_TEXT);
        return l;
    }

    private ModernField createInput(String initial, String placeholder) {
        return new ModernField(initial, placeholder);
    }

    private <T> void styleCombo(JComboBox<T> cb) {
        cb.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        enableAA(g2);
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.setColor(MUTED_TEXT);
                        g2.fillPolygon(new int[]{cx - 4, cx + 4, cx}, new int[]{cy - 2, cy - 2, cy + 3}, 3);
                        g2.dispose();
                    }
                };
                b.setBorder(new EmptyBorder(0, 10, 0, 10));
                b.setContentAreaFilled(false);
                b.setFocusPainted(false);
                b.setOpaque(false);
                return b;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(Color.WHITE);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        cb.setFont(font(Font.PLAIN, 13));
        cb.setBackground(BG_CARD);
        cb.setForeground(SLATE_TEXT);
        cb.setPreferredSize(new Dimension(130, 38));
        cb.setBorder(new LineBorder(BORDER_INPUT, 1, true));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setBorder(new EmptyBorder(7, 12, 7, 12));
                l.setFont(font(Font.PLAIN, 13));
                if (isSelected) {
                    l.setBackground(ROW_SELECT);
                    l.setForeground(NAVY);
                } else {
                    l.setBackground(Color.WHITE);
                    l.setForeground(SLATE_TEXT);
                }
                return l;
            }
        });
    }

    private RoundedButton createPrimaryButton(String text) {
        return new RoundedButton(text, ACCENT_BLUE, new Color(29, 78, 216), new Color(30, 64, 175),
            Color.WHITE, null);
    }

    private RoundedButton createSecondaryButton(String text) {
        return new RoundedButton(text, new Color(241, 245, 249), new Color(226, 232, 240),
            new Color(203, 213, 225), SLATE_TEXT, BORDER_SOFT);
    }

    private RoundedButton createDangerButton(String text) {
        return new RoundedButton(text, new Color(254, 242, 242), new Color(254, 226, 226), new Color(254, 202, 202),
            DANGER, new Color(254, 202, 202));
    }

    private JScrollPane createScroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(BG_CARD);
        scroll.setBorder(new LineBorder(BORDER_SOFT, 1, false));
        scroll.getVerticalScrollBar().setUI(new SlimScrollBarUI(BG_CARD));
        scroll.getHorizontalScrollBar().setUI(new SlimScrollBarUI(BG_CARD));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private boolean inArray(int[] arr, int v) {
        for (int a : arr) {
            if (a == v) return true;
        }
        return false;
    }

    private JTable createStyledTable(JTable table, boolean badgeFirstCol, int[] rightCols) {
        table.setRowHeight(38);
        table.setFont(font(Font.PLAIN, 13));
        table.setForeground(SLATE_TEXT);
        table.setGridColor(new Color(241, 245, 249));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ROW_SELECT);
        table.setSelectionForeground(NAVY);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, false, false, row, col);
                l.setText(val == null ? "" : val.toString().toUpperCase());
                l.setOpaque(true);
                l.setBackground(ROW_ALT);
                l.setForeground(MUTED_TEXT);
                l.setFont(font(Font.BOLD, 11));
                l.setHorizontalAlignment(inArray(rightCols, col) ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_SOFT),
                    new EmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });

        final int[] hovered = {-1};
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint());
                if (r != hovered[0]) {
                    hovered[0] = r;
                    table.repaint();
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hovered[0] = -1;
                table.repaint();
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                    boolean hasFocus, int row, int col) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(t, val, isSelected, false, row, col);
                if (isSelected) {
                    c.setBackground(ROW_SELECT);
                } else if (row == hovered[0]) {
                    c.setBackground(ROW_HOVER);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                }
                c.setForeground(isSelected ? NAVY : SLATE_TEXT);
                c.setFont(font(Font.PLAIN, 13));
                c.setBorder(new EmptyBorder(0, 12, 0, 12));
                c.setHorizontalAlignment(inArray(rightCols, col) ? SwingConstants.RIGHT : SwingConstants.LEFT);

                if (badgeFirstCol && col == 0 && val != null) {
                    String s = val.toString();
                    c.setFont(font(Font.BOLD, 12));
                    if (s.startsWith("Client")) {
                        c.setForeground(ACCENT_TEAL);
                    } else if (s.contains("SUV")) {
                        c.setForeground(ACCENT_AMBER);
                    } else if (s.contains("Citadine")) {
                        c.setForeground(ACCENT_TEAL);
                    } else {
                        c.setForeground(ACCENT_BLUE);
                    }
                }
                if (!badgeFirstCol && col == table.getColumnCount() - 1) {
                    c.setFont(font(Font.BOLD, 13));
                    c.setForeground(isSelected ? NAVY : ACCENT_BLUE);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
        return table;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainFrame().setVisible(true);
        });
    }
}