package vista;

import dao.AlumnoDAO;
import modelo.Alumno;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AlumnoVista extends JFrame {

    // ── Paleta ──────────────────────────────────────────
    private static final Color C_BG      = new Color(245, 247, 250);
    private static final Color C_HEADER  = new Color(30, 41, 59);
    private static final Color C_ACCENT  = new Color(113, 141, 255);
    private static final Color C_BTN_FG  = Color.WHITE;
    private static final Color C_BTN_DEL = new Color(255, 107, 203);
    private static final Color C_BTN_SEA = new Color(173, 142, 255);
    private static final Color C_BTN_LST = new Color(255, 149, 216);
    private static final Font  FONT_LBL  = new Font("Segoe UI", Font.PLAIN,  13);
    private static final Font  FONT_HDR  = new Font("Segoe UI", Font.BOLD,   20);
    private static final Font  FONT_BTN  = new Font("Segoe UI", Font.BOLD,   13);

    // ── Campos ──────────────────────────────────────────
    private JTextField txtId, txtNombre, txtPaterno, txtMaterno;

    // ── Tabla ───────────────────────────────────────────
    private JTable tabla;
    private DefaultTableModel modeloTabla;

    private final AlumnoDAO dao = new AlumnoDAO();

    // ════════════════════════════════════════════════════
    public AlumnoVista() {
        setTitle("Gestión de Alumnos");
        setSize(820, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setBackground(C_BG);
        construirUI();
    }

    // ── UI ──────────────────────────────────────────────
    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(C_BG);

        // ── Header ──
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 12));
        header.setBackground(C_HEADER);
        JLabel lblTitulo = new JLabel("Alumno");
        lblTitulo.setFont(FONT_HDR);
        lblTitulo.setForeground(Color.WHITE);
        header.add(lblTitulo);
        root.add(header, BorderLayout.NORTH);

        // ── Centro: campos + botones ──
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setBackground(C_BG);
        centro.setBorder(new EmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 8, 7, 8);
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        // ─ Columna izquierda: etiquetas + campos ─
        String[] labels = {"ID Alumno", "Nombre", "Apellido Paterno", "Apellido Materno"};
        txtId      = campoTexto(); txtId.setEditable(false);
        txtNombre  = campoTexto();
        txtPaterno = campoTexto();
        txtMaterno = campoTexto();
        JTextField[] campos = {txtId, txtNombre, txtPaterno, txtMaterno};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            centro.add(etiqueta(labels[i]), gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            centro.add(campos[i], gbc);
        }

        // ─ Separador vertical ─
        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 4;
        gbc.fill = GridBagConstraints.VERTICAL; gbc.weightx = 0;
        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(2, 140));
        sep.setForeground(new Color(200, 210, 220));
        centro.add(sep, gbc);
        gbc.gridheight = 1; gbc.fill = GridBagConstraints.HORIZONTAL;

        // ─ Columna derecha: botones ─


        JButton btnGuardar  = boton("Guardar",  C_ACCENT);
        JButton btnBuscar   = boton("Buscar",   C_BTN_SEA);
        JButton btnEliminar = boton("Eliminar", C_BTN_DEL);
        JButton btnListas   = boton("Listar",   C_BTN_LST);
        JButton btnRegresar = boton("Regresar", new Color(71, 85, 105));

        JButton[] botones = {btnGuardar, btnBuscar, btnEliminar, btnListas, btnRegresar};
        for (int i = 0; i < botones.length; i++) {
            gbc.gridx = 3; gbc.gridy = i;
            centro.add(botones[i], gbc);
        }

        root.add(centro, BorderLayout.CENTER);

        // ── Tabla ──
        String[] cols = {"ID", "Nombre", "Paterno", "Materno"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setRowHeight(24);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabla.getTableHeader().setBackground(C_HEADER);
        tabla.getTableHeader().setForeground(Color.BLACK);
        tabla.setSelectionBackground(new Color(219, 234, 254));
        tabla.setGridColor(new Color(226, 232, 240));

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));
        scroll.setPreferredSize(new Dimension(780, 200));
        root.add(scroll, BorderLayout.SOUTH);

        // ── Seleccionar fila → cargar campos ──
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) cargarDesdeTabla();
        });

        // ── Acciones ──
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

    // ── Helpers de UI ───────────────────────────────────
    private JTextField campoTexto() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_LBL);
        tf.setPreferredSize(new Dimension(200, 32));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    private JLabel etiqueta(String texto) {
        JLabel lbl = new JLabel(texto + ":");
        lbl.setFont(FONT_LBL);
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private JButton boton(String texto, Color color) {
        JButton btn = new JButton(texto) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? color.darker()
                           : getModel().isRollover() ? color.brighter() : color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BTN);
        btn.setForeground(C_BTN_FG);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(160, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Acciones ────────────────────────────────────────
    private void accionGuardar() {
        try {
            String nombre  = txtNombre .getText().trim();
            String paterno = txtPaterno.getText().trim();
            String materno = txtMaterno.getText().trim();

            if (nombre.isEmpty() || paterno.isEmpty()) {
                mostrarError("Nombre y Apellido Paterno son obligatorios.");
                return;
            }

            String idTxt = txtId.getText().trim();
            if (idTxt.isEmpty()) {
                // Insertar
                Alumno a = new Alumno(0, nombre, paterno, materno);
                if (dao.insertar(a)) {
                    mostrarInfo("Alumno guardado correctamente.");
                    limpiarCampos();
                    accionListar();
                }
            } else {
                // Actualizar
                int id = Integer.parseInt(idTxt);
                Alumno a = new Alumno(id, nombre, paterno, materno);
                if (dao.actualizar(a)) {
                    mostrarInfo("Alumno actualizado correctamente.");
                    limpiarCampos();
                    accionListar();
                }
            }
        } catch (SQLException ex) {
            mostrarError("Error BD: " + ex.getMessage());
        }
    }

    private void accionBuscar() {
        String texto = txtNombre.getText().trim();
        if (texto.isEmpty()) {
            // Intentar buscar por ID
            String idTxt = txtId.getText().trim();
            if (!idTxt.isEmpty()) {
                try {
                    Alumno a = dao.buscarPorId(Integer.parseInt(idTxt));
                    modeloTabla.setRowCount(0);
                    if (a != null) agregarFilaTabla(a);
                    else mostrarInfo("No se encontró el alumno con ID " + idTxt);
                } catch (SQLException ex) { mostrarError(ex.getMessage()); }
            } else {
                mostrarError("Ingresa un ID o nombre para buscar.");
            }
            return;
        }
        try {
            List<Alumno> lista = dao.buscarPorNombre(texto);
            modeloTabla.setRowCount(0);
            lista.forEach(this::agregarFilaTabla);
            if (lista.isEmpty()) mostrarInfo("No se encontraron coincidencias.");
        } catch (SQLException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionEliminar() {
        String idTxt = txtId.getText().trim();
        if (idTxt.isEmpty()) { mostrarError("Selecciona o ingresa un ID para eliminar."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Eliminar el alumno con ID " + idTxt + "?", "Confirmar",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (dao.eliminar(Integer.parseInt(idTxt))) {
                mostrarInfo("Alumno eliminado.");
                limpiarCampos();
                accionListar();
            } else {
                mostrarError("No se encontró el registro.");
            }
        } catch (SQLException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionListar() {
        try {
            List<Alumno> lista = dao.listarTodos();
            modeloTabla.setRowCount(0);
            lista.forEach(this::agregarFilaTabla);
        } catch (SQLException ex) { mostrarError(ex.getMessage()); }
    }

    // ── Utilidades ──────────────────────────────────────
    private void agregarFilaTabla(Alumno a) {
        modeloTabla.addRow(new Object[]{
            a.getIdAlumno(), a.getNombre(), a.getPaterno(), a.getMaterno()
        });
    }

    private void cargarDesdeTabla() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) return;
        txtId     .setText(String.valueOf(modeloTabla.getValueAt(fila, 0)));
        txtNombre .setText((String) modeloTabla.getValueAt(fila, 1));
        txtPaterno.setText((String) modeloTabla.getValueAt(fila, 2));
        txtMaterno.setText((String) modeloTabla.getValueAt(fila, 3));
    }

    private void limpiarCampos() {
        txtId.setText(""); txtNombre.setText("");
        txtPaterno.setText(""); txtMaterno.setText("");
        tabla.clearSelection();
    }

    private void mostrarInfo (String msg) { JOptionPane.showMessageDialog(this, msg, "Info",  JOptionPane.INFORMATION_MESSAGE); }
    private void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
