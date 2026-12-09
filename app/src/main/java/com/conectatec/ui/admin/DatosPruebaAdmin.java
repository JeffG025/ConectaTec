package com.conectatec.ui.admin;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Datos de prueba del módulo Administrativo en un solo lugar para que los conteos coincidan entre pantallas.
// TODO: reemplazar por UsuariosService, GruposService y TareasService cuando el servidor esté listo.
public final class DatosPruebaAdmin {

    public static final class Usuario {
        public final int id;
        public final String nombre;
        public final String correo;
        public String rol;
        public boolean activo;
        public final String registro;
        public final String registroTexto;
        public final String ultimoAcceso;
        public final boolean fotoVerificada;
        public final String matricula;
        public final String carrera;
        public final int semestre;

        Usuario(int id, String nombre, String correo, String rol, boolean activo, String registro,
                String registroTexto, String ultimoAcceso, boolean fotoVerificada,
                String matricula, String carrera, int semestre) {
            this.id = id;
            this.nombre = nombre;
            this.correo = correo;
            this.rol = rol;
            this.activo = activo;
            this.registro = registro;
            this.registroTexto = registroTexto;
            this.ultimoAcceso = ultimoAcceso;
            this.fotoVerificada = fotoVerificada;
            this.matricula = matricula;
            this.carrera = carrera;
            this.semestre = semestre;
        }
    }

    public static final class Grupo {
        public final int id;
        public final String nombre;
        public final String materia;
        public final int docenteId;
        public final String codigo;
        public final String creado;
        public boolean activo;
        public final List<Integer> alumnos;
        public final int avisos;

        Grupo(int id, String nombre, String materia, int docenteId, String codigo, String creado,
              boolean activo, int avisos, Integer... alumnos) {
            this.id = id;
            this.nombre = nombre;
            this.materia = materia;
            this.docenteId = docenteId;
            this.codigo = codigo;
            this.creado = creado;
            this.activo = activo;
            this.avisos = avisos;
            this.alumnos = new ArrayList<>(Arrays.asList(alumnos));
        }
    }

    public static final class Actividad {
        public final int id;
        public final String titulo;
        public final String tipo;
        public final String estado;
        public final String fecha;
        public final int grupoId;
        public final String bloque;
        public final String publicada;
        public final int calificadas;
        public final int entregadasSinCalificar;
        public final int calificacionMax;

        Actividad(int id, String titulo, String tipo, String estado, String fecha, int grupoId, String bloque,
                  String publicada, int calificadas, int entregadasSinCalificar) {
            this.id = id;
            this.titulo = titulo;
            this.tipo = tipo;
            this.estado = estado;
            this.fecha = fecha;
            this.grupoId = grupoId;
            this.bloque = bloque;
            this.publicada = publicada;
            this.calificadas = calificadas;
            this.entregadasSinCalificar = entregadasSinCalificar;
            this.calificacionMax = 100;
        }

        public int entregadas() { return calificadas + entregadasSinCalificar; }
    }

    // Se llenan desde el servidor con AdminDatos.refrescar
    public static final List<Usuario> USUARIOS = new ArrayList<>();
    public static final List<Grupo> GRUPOS = new ArrayList<>();
    public static final List<Actividad> ACTIVIDADES = new ArrayList<>();

    // Rangos 0–59, 60–79, 80–89 y 90–100 de las calificaciones capturadas
    public static final int[] CALIFICACIONES_POR_RANGO = new int[4];

    // Entregas de cada alumno en cada grupo, clave «alumnoId:grupoId»: {entregadas, total, calificadas}
    static final java.util.Map<String, int[]> RESUMENES = new java.util.HashMap<>();

    private DatosPruebaAdmin() {}

    @Nullable
    public static Usuario usuario(int id) {
        for (Usuario u : USUARIOS) if (u.id == id) return u;
        return null;
    }

    @Nullable
    public static Grupo grupo(int id) {
        for (Grupo g : GRUPOS) if (g.id == id) return g;
        return null;
    }

    @Nullable
    public static Actividad actividad(int id) {
        for (Actividad a : ACTIVIDADES) if (a.id == id) return a;
        return null;
    }

    public static int contarRol(String rol) {
        int n = 0;
        for (Usuario u : USUARIOS) if (u.rol.equals(rol)) n++;
        return n;
    }

    public static List<Usuario> pendientes() {
        List<Usuario> lista = new ArrayList<>();
        for (Usuario u : USUARIOS) if (u.rol.equals("PENDIENTE")) lista.add(u);
        return lista;
    }

    public static int gruposActivos() {
        int n = 0;
        for (Grupo g : GRUPOS) if (g.activo) n++;
        return n;
    }

    public static int contarTipo(String tipo) {
        int n = 0;
        for (Actividad a : ACTIVIDADES) if (a.tipo.equals(tipo)) n++;
        return n;
    }

    public static String docenteDe(Grupo g) {
        Usuario d = usuario(g.docenteId);
        return d == null ? "—" : "Prof. " + d.nombre;
    }

    public static int tareasDe(Grupo g) {
        int n = 0;
        for (Actividad a : ACTIVIDADES) if (a.grupoId == g.id) n++;
        return n;
    }

    public static List<Usuario> alumnosDe(Grupo g) {
        List<Usuario> lista = new ArrayList<>();
        for (int id : g.alumnos) {
            Usuario u = usuario(id);
            if (u != null) lista.add(u);
        }
        return lista;
    }

    // Grupos que imparte un docente o en los que está inscrito un alumno
    public static List<Grupo> gruposDe(Usuario u) {
        List<Grupo> lista = new ArrayList<>();
        for (Grupo g : GRUPOS) {
            if (g.docenteId == u.id || g.alumnos.contains(u.id)) lista.add(g);
        }
        return lista;
    }

    // Resumen del alumno en un grupo: {entregadas, total, calificadas, pendientes}
    public static int[] resumenAlumno(Usuario alumno, Grupo g) {
        int[] r = RESUMENES.get(alumno.id + ":" + g.id);
        if (r == null) r = new int[]{0, tareasDe(g), 0};
        return new int[]{r[0], r[1], r[2], Math.max(r[1] - r[0], 0)};
    }
}
