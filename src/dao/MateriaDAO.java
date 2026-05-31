package dao;

import db.Conexion;
import modelo.Materia;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriaDAO {

    // ── INSERTAR ───────────────────────────────────────────
    public boolean insertar(Materia m) throws SQLException {
        String sql = "INSERT INTO materia (nombre, descripcion, creditos) VALUES (?,?,?)";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getDescripcion());
            ps.setInt   (3, m.getCreditos());
            return ps.executeUpdate() > 0;
        }
    }

    // ── ACTUALIZAR ────────────────────────────────────────
    public boolean actualizar(Materia m) throws SQLException {
        String sql = "UPDATE materia SET nombre=?, descripcion=?, creditos=? WHERE idMateria=?";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setString(1, m.getNombre());
            ps.setString(2, m.getDescripcion());
            ps.setInt   (3, m.getCreditos());
            ps.setInt   (4, m.getIdMateria());
            return ps.executeUpdate() > 0;
        }
    }

    // ── ELIMINAR ──────────────────────────────────────────
    public boolean eliminar(int idMateria) throws SQLException {
        String sql = "DELETE FROM materia WHERE idMateria=?";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idMateria);
            return ps.executeUpdate() > 0;
        }
    }

    // ── BUSCAR POR ID ─────────────────────────────────────
    public Materia buscarPorId(int idMateria) throws SQLException {
        String sql = "SELECT * FROM materia WHERE idMateria=?";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idMateria);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    // ── BUSCAR POR NOMBRE ─────────────────────────────────
    public List<Materia> buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT * FROM materia WHERE nombre LIKE ? OR descripcion LIKE ?";
        List<Materia> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            String like = "%" + nombre + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── LISTAR TODOS ──────────────────────────────────────
    public List<Materia> listarTodos() throws SQLException {
        String sql = "SELECT * FROM materia ORDER BY idMateria";
        List<Materia> lista = new ArrayList<>();
        try (Statement st = Conexion.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── HELPER ────────────────────────────────────────────
    private Materia mapear(ResultSet rs) throws SQLException {
        return new Materia(
            rs.getInt   ("idMateria"),
            rs.getString("nombre"),
            rs.getString("descripcion"),
            rs.getInt   ("creditos")
        );
    }
}
