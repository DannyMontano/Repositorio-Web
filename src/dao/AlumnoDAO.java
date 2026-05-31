package dao;

import db.Conexion;
import modelo.Alumno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlumnoDAO {

    // ── INSERTAR ───────────────────────────────────────────
    public boolean insertar(Alumno a) throws SQLException {
        String sql = "INSERT INTO alumno (nombre, paterno, materno) VALUES (?,?,?)";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getPaterno());
            ps.setString(3, a.getMaterno());
            return ps.executeUpdate() > 0;
        }
    }

    // ── ACTUALIZAR ────────────────────────────────────────
    public boolean actualizar(Alumno a) throws SQLException {
        String sql = "UPDATE alumno SET nombre=?, paterno=?, materno=? WHERE idAlumno=?";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getPaterno());
            ps.setString(3, a.getMaterno());
            ps.setInt   (4, a.getIdAlumno());
            return ps.executeUpdate() > 0;
        }
    }

    // ── ELIMINAR ──────────────────────────────────────────
    public boolean eliminar(int idAlumno) throws SQLException {
        String sql = "DELETE FROM alumno WHERE idAlumno=?";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            return ps.executeUpdate() > 0;
        }
    }

    // ── BUSCAR POR ID ─────────────────────────────────────
    public Alumno buscarPorId(int idAlumno) throws SQLException {
        String sql = "SELECT * FROM alumno WHERE idAlumno=?";
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idAlumno);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        }
        return null;
    }

    // ── BUSCAR POR NOMBRE ─────────────────────────────────
    public List<Alumno> buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT * FROM alumno WHERE nombre LIKE ? OR paterno LIKE ? OR materno LIKE ?";
        List<Alumno> lista = new ArrayList<>();
        try (PreparedStatement ps = Conexion.getConnection().prepareStatement(sql)) {
            String like = "%" + nombre + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── LISTAR TODOS ──────────────────────────────────────
    public List<Alumno> listarTodos() throws SQLException {
        String sql = "SELECT * FROM alumno ORDER BY idAlumno";
        List<Alumno> lista = new ArrayList<>();
        try (Statement st = Conexion.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    // ── HELPER ────────────────────────────────────────────
    private Alumno mapear(ResultSet rs) throws SQLException {
        return new Alumno(
            rs.getInt   ("idAlumno"),
            rs.getString("nombre"),
            rs.getString("paterno"),
            rs.getString("materno")
        );
    }
}
