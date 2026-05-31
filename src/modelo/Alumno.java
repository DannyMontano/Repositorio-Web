package modelo;

public class Alumno {

    private int    idAlumno;
    private String nombre;
    private String paterno;
    private String materno;

    public Alumno() {}

    public Alumno(int idAlumno, String nombre, String paterno, String materno) {
        this.idAlumno = idAlumno;
        this.nombre   = nombre;
        this.paterno  = paterno;
        this.materno  = materno;
    }

    // ── Getters ────────────────────────────────────────────
    public int    getIdAlumno() { return idAlumno; }
    public String getNombre()   { return nombre;   }
    public String getPaterno()  { return paterno;  }
    public String getMaterno()  { return materno;  }

    // ── Setters ────────────────────────────────────────────
    public void setIdAlumno(int idAlumno)    { this.idAlumno = idAlumno; }
    public void setNombre(String nombre)     { this.nombre   = nombre;   }
    public void setPaterno(String paterno)   { this.paterno  = paterno;  }
    public void setMaterno(String materno)   { this.materno  = materno;  }

    @Override
    public String toString() {
        return idAlumno + " - " + nombre + " " + paterno + " " + materno;
    }
}
