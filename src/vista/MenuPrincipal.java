package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Menú principal del sistema escolar.
 * Presenta las opciones: Alumno, Materia y Salir.
 */
public class MenuPrincipal extends JFrame {

    // ── Paleta ──────────────────────────────────────────
    private static final Color C_BG     = new Color(29, 29, 43);
    private static final Color C_CARD   = new Color(30, 41, 59);
    private static final Color C_ACCENT = new Color(255, 107, 203);
    private static final Color C_ALT    = new Color(173, 142, 255);
    private static final Color C_EXIT   = new Color(255, 170, 222);
    private static final Color C_WHITE  = Color.WHITE;
    private static final Color C_MUTED  = new Color(255, 255, 255);
    private static final Font  F_TITLE  = new Font("Segoe UI", Font.BOLD,  28);
    private static final Font  F_SUB    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  F_BTN    = new Font("Segoe UI", Font.BOLD,  15);

    public MenuPrincipal() {
        setTitle("Sistema Escolar — Menú Principal");
        setSize(500, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        construirUI();
    }

    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);

        // ── Header ──────────────────────────────────────
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(C_BG);
        topPanel.setBorder(new EmptyBorder(40, 40, 20, 40));

        JLabel ico = new JLabel("🎓");
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        ico.setForeground(Color.WHITE);
        ico.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titulo = new JLabel("ESCOM");
        titulo.setFont(F_TITLE);
        titulo.setForeground(C_WHITE);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Gestión de Alumnos y Materias");
        sub.setFont(F_SUB);
        sub.setForeground(C_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        topPanel.add(ico);
        topPanel.add(Box.createVerticalStrut(8));
        topPanel.add(titulo);
        topPanel.add(Box.createVerticalStrut(4));
        topPanel.add(sub);
        root.add(topPanel, BorderLayout.NORTH);

        // ── Botones de menú ─────────────────────────────
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setBackground(C_BG);
        btnPanel.setBorder(new EmptyBorder(10, 60, 10, 60));

        btnPanel.add(crearBotonMenu("Gestión de Alumnos",
            "Insertar, buscar, editar y eliminar alumnos", C_ACCENT, () -> {
                AlumnoVista v = new AlumnoVista();
                v.setVisible(true);
            }));
        btnPanel.add(Box.createVerticalStrut(14));

        btnPanel.add(crearBotonMenu(" Gestión de Materias",
            "Insertar, buscar, editar y eliminar materias", C_ALT, () -> {
                MateriaVista v = new MateriaVista();
                v.setVisible(true);
            }));
        btnPanel.add(Box.createVerticalStrut(14));

        btnPanel.add(crearBotonMenu("Salir del Sistema",
            "Cerrar la aplicación", C_EXIT, () -> {
                int r = JOptionPane.showConfirmDialog(this,
                    "¿Deseas salir del sistema?", "Confirmar salida",
                    JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) System.exit(0);
            }));

        root.add(btnPanel, BorderLayout.CENTER);



        setContentPane(root);
    }

    /**
     * Crea un botón de menú con ícono, título y subtítulo.
     */
    private JPanel crearBotonMenu(String titulo, String subtitulo, Color color, Runnable accion) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getClientProperty("hover") != null
                    ? color.darker() : C_CARD;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // Barra lateral de color
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 20, 14, 20));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(F_BTN);
        lblTitulo.setForeground(C_WHITE);

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSub.setForeground(C_MUTED);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSub);
        card.add(textos, BorderLayout.CENTER);

        JLabel arrow = new JLabel("→");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 18));
        arrow.setForeground(color);
        card.add(arrow, BorderLayout.EAST);

        // Hover
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                card.putClientProperty("hover", true); card.repaint();
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                card.putClientProperty("hover", null); card.repaint();
            }
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                accion.run();
            }
        });

        return card;
    }

    // ── Main ────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            MenuPrincipal menu = new MenuPrincipal();
            menu.setVisible(true);
        });
    }
}
