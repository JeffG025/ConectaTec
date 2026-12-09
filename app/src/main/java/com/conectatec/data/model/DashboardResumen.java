package com.conectatec.data.model;

public class DashboardResumen {
    public final int gruposActivos;
    public final int alumnosTotales;
    public final int tareasEnCurso;
    // Accesos y gráficas del Inicio del Docente (UX-A4, UX-C6)
    public int porCalificar;
    public int[] tareasPorTipo = new int[4];          // Tarea, Trabajo, Examen, Proyecto
    public int[] entregasPorEstado = new int[3];      // Calificadas, Entregadas sin calificar, Sin entregar
    public int[] calificacionesPorRango = new int[4]; // 0–59, 60–79, 80–89, 90–100

    public DashboardResumen(int gruposActivos, int alumnosTotales, int tareasEnCurso) {
        this.gruposActivos = gruposActivos;
        this.alumnosTotales = alumnosTotales;
        this.tareasEnCurso = tareasEnCurso;
    }
}
