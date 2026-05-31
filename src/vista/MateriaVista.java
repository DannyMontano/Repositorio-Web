package vista;

import dao.MateriaDAO;
import modelo.Materia;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Ventana CRUD de Materia.
 */
public class MateriaVista extends JFrame {

    // ── Paleta ──────────────────────────────────────────
    private static final Color C_BG      = new Color(245, 247, 250);
    private static final Color C_HEADER  = new Color(15,  23,  42);
    private static final Color C_ACCENT  = new Color(113, 141, 255);
    private static final Color C_BTN_DEL = new Color(255, 107, 203);
    private static final Color C_BTN_SEA = new Color(173, 142, 255);
    private static final Color C_BTN_LST = new Color(255, 149, 216);
    private static final Font  FONT_LBL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_HDR  = new Font("Segoe UI", Font.BOLD,  20);
    private static final Font  FONT_BTN  = new Font("Segoe UI", Font.BOLD,  13);

    // ── Campos ──────────────────────────────────────────
    private JTextField txtId, txtNombre, txtCreditos;
    private JTextArea  txtDescripcion;

    // ── Tabla ───────────────────────────────────────────
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private final MateriaDAO dao = new MateriaDAO();

    // ════════════════════════════════════════════════════
    public MateriaVista() {
        setTitle("Gestión de Materias");
        setSize(860, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        construirUI();
    }

    // ── UI ──────────────────────────────────────────────
    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(C_BG);

        // Header
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(C_HEADER);
        JLabel lblTitulo = new JLabel("Materia");
        lblTitulo.setFont(FONT_HDR);
        lblTitulo.setForeground(Color.WHITE);
        header.add(lblTitulo);
        root.add(header, BorderLayout.NORTH);

        // Centro
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(C_BG);
        centro.setBorder(new EmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // Campos izquierda
        txtId        = campoTexto(); txtId.setEditable(false);
        txtNombre    = campoTexto();
        txtCreditos  = campoTexto();
        txtDescripcion = new JTextArea(3, 20);
        txtDescripcion.setFont(FONT_LBL);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203,213,225),1,true),
            BorderFactory.createEmptyBorder(4,8,4,8)));

        String[] lbs = {"ID Materia", "Nombre", "Créditos"};
        JTextField[] cps = {txtId, txtNombre, txtCreditos};

        for (int i = 0; i < lbs.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            centro.add(etiqueta(lbs[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            centro.add(cps[i], gbc);
        }
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        centro.add(etiqueta("Descripción"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        centro.add(new JScrollPane(txtDescripcion), gbc);

        // Separador
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 4;
        gbc.fill = GridBagConstraints.VERTICAL; gbc.weightx = 0;
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(2, 160));
        sep.setForeground(new Color(200, 210, 220));
        centro.add(sep, gbc);
        gbc.gridheight = 1; gbc.fill = GridBagConstraints.HORIZONTAL;

        // Botones derecha


        JButton btnGuardar  = boton("Guardar",  C_ACCENT);
        JButton btnBuscar   = boton("Buscar",   C_BTN_SEA);
        JButton btnEliminar = boton("Eliminar", C_BTN_DEL);
        JButton btnListas   = boton("Listar",   C_BTN_LST);
        JButton btnRegresar = boton("Regresar", new Color(71, 85, 105));
        JButton[] bots = {btnGuardar, btnBuscar, btnEliminar, btnListas, btnRegresar};
        for (int i = 0; i < bots.length; i++) {
            gbc.gridx = 3; gbc.gridy = i;
            centro.add(bots[i], gbc);
        }
        root.add(centro, BorderLayout.CENTER);

        // Tabla
        String[] cols = {"ID", "Nombre", "Créditos", "Descripción"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(C_HEADER);
        tabla.getTableHeader().setForeground(Color.BLACK);
        tabla.setSelectionBackground(new Color(255, 255, 255));
        tabla.setGridColor(new Color(255, 255, 255));

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));
        scroll.setPreferredSize(new Dimension(810, 200));
        root.add(scroll, BorderLayout.SOUTH);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) cargarDesdeTabla();
        });

        btnGuardar .addActionListener(e -> accionGuardar());
        btnBuscar  .addActionListener(e -> accionBuscar());
        btnEliminar.addActionListener(e -> accionEliminar());
        btnListas  .addActionListener(e -> accionListar());
        btnRegresar.addActionListener(e -> {
            dispose();
            new MenuPrincipal().setVisible(true);
        });
        setContentPane(root);
    }

    // ── Helpers ─────────────────────────────────────────
    private JTextField campoTexto() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_LBL);
        tf.setPreferredSize(new Dimension(200, 32));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203,213,225),1,true),
            BorderFactory.createEmptyBorder(4,8,4,8)));
        return tf;
    }

    private JLabel etiqueta(String t) {
        JLabel l = new JLabel(t + ":"); l.setFont(FONT_LBL);
        l.setForeground(new Color(51,65,85)); return l;
    }

    private JButton boton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? color.darker()
                           : getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.dispose(); super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN); btn.setForeground(Color.WHITE);
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160,36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Acciones ────────────────────────────────────────
    private void accionGuardar() {
        try {
            String nombre = txtNombre.getText().trim();
            String credTxt = txtCreditos.getText().trim();
            if (nombre.isEmpty() || credTxt.isEmpty()) {
                mostrarError("Nombre y Créditos son obligatorios."); return;
            }
            int creditos = Integer.parseInt(credTxt);
            String desc = txtDescripcion.getText().trim();
            String idTxt = txtId.getText().trim();

            if (idTxt.isEmpty()) {
                Materia m = new Materia(0, nombre, desc, creditos);
                if (dao.insertar(m)) { mostrarInfo("Materia guardada."); limpiarCampos(); accionListar(); }
            } else {
                Materia m = new Materia(Integer.parseInt(idTxt), nombre, desc, creditos);
                if (dao.actualizar(m)) { mostrarInfo("Materia actualizada."); limpiarCampos(); accionListar(); }
            }
        } catch (NumberFormatException e) {
            mostrarError("Créditos debe ser un número entero.");
        } catch (SQLException ex) { mostrarError("Error BD: " + ex.getMessage()); }
    }

    private void accionBuscar() {
        String texto = txtNombre.getText().trim();
        if (texto.isEmpty()) {
            String idTxt = txtId.getText().trim();
            if (!idTxt.isEmpty()) {
                try {
                    Materia m = dao.buscarPorId(Integer.parseInt(idTxt));
                    modeloTabla.setRowCount(0);
                    if (m != null) agregarFilaTabla(m);
                    else mostrarInfo("No se encontró la materia con ID " + idTxt);
                } catch (SQLException ex) { mostrarError(ex.getMessage()); }
            } else mostrarError("Ingresa un ID o nombre para buscar.");
            return;
        }
        try {
            List<Materia> lista = dao.buscarPorNombre(texto);
            modeloTabla.setRowCount(0);
            lista.forEach(this::agregarFilaTabla);
            if (lista.isEmpty()) mostrarInfo("Sin resultados.");
        } catch (SQLException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionEliminar() {
        String idTxt = txtId.getText().trim();
        if (idTxt.isEmpty()) { mostrarError("Selecciona un ID para eliminar."); return; }
        int c = JOptionPane.showConfirmDialog(this, "¿Eliminar materia ID " + idTxt + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c != JOptionPane.YES_OPTION) return;
        try {
            if (dao.eliminar(Integer.parseInt(idTxt))) {
                mostrarInfo("Materia eliminada."); limpiarCampos(); accionListar();
            } else mostrarError("No se encontró el registro.");
        } catch (SQLException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionListar() {
        try {
            List<Materia> lista = dao.listarTodos();
            modeloTabla.setRowCount(0);
            lista.forEach(this::agregarFilaTabla);
        } catch (SQLException ex) { mostrarError(ex.getMessage()); }
    }

    // ── Utilidades ──────────────────────────────────────
    private void agregarFilaTabla(Materia m) {
        modeloTabla.addRow(new Object[]{
            m.getIdMateria(), m.getNombre(), m.getCreditos(), m.getDescripcion()
        });
    }

    private void cargarDesdeTabla() {
        int fila = tabla.getSelectedRow(); if (fila < 0) return;
        txtId.setText(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        txtNombre.setText((String) modeloTabla.getValueAt(fila, 1));
        txtCreditos.setText(String.valueOf(modeloTabla.getValueAt(fila, 2)));
        txtDescripcion.setText((String) modeloTabla.getValueAt(fila, 3));
    }

    private void limpiarCampos() {
        txtId.setText(""); txtNombre.setText("");
        txtCreditos.setText(""); txtDescripcion.setText("");
        tabla.clearSelection();
    }

    private void mostrarInfo (String msg) { JOptionPane.showMessageDialog(this, msg, "Info",  JOptionPane.INFORMATION_MESSAGE); }
    private void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
