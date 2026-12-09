package com.conectatec.data.repository;

import com.conectatec.data.model.DashboardResumen;
import com.conectatec.data.model.Entrega;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Tarea;

import javax.inject.Inject;
import javax.inject.Singleton;

// Resumen del Inicio del Docente calculado con los mismos datos de prueba de grupos y tareas.
// TODO: reemplazar por DashboardService.resumenDocente() cuando el servidor esté listo.
@Singleton
public class DashboardRepositoryImpl implements DashboardRepository {

    private static final String[] TIPOS = {Tarea.TIPO_TAREA, Tarea.TIPO_TRABAJO, Tarea.TIPO_EXAMEN, Tarea.TIPO_PROYECTO};

    @Inject
    public DashboardRepositoryImpl() {}

    @Override
    public DashboardResumen getResumen() throws Exception {
        Thread.sleep(200);
        int grupos = 0, alumnos = 0, enCurso = 0;
        for (Grupo g : GruposRepositoryImpl.todos()) {
            if (!g.activo) continue;
            grupos++;
            alumnos += g.totalAlumnos;
        }

        int[] tipos = new int[4], estados = new int[3], rangos = new int[4];
        for (Tarea t : TareasRepositoryImpl.todas()) {
            if (t.estado.equals(Tarea.EST_EN_CURSO)) enCurso++;
            for (int i = 0; i < TIPOS.length; i++) if (TIPOS[i].equals(t.tipo)) tipos[i]++;
            for (Entrega e : TareasRepositoryImpl.entregasDe(t)) {
                if (e.estado == Entrega.ESTADO_CALIFICADA) {
                    estados[0]++;
                    int nota = e.calificacion == null ? 0 : e.calificacion;
                    rangos[nota < 60 ? 0 : nota < 80 ? 1 : nota < 90 ? 2 : 3]++;
                } else if (e.estado == Entrega.ESTADO_ENTREGADA) {
                    estados[1]++;
                } else {
                    estados[2]++;
                }
            }
        }
        DashboardResumen r = new DashboardResumen(grupos, alumnos, enCurso);
        r.porCalificar = estados[1];
        r.tareasPorTipo = tipos;
        r.entregasPorEstado = estados;
        r.calificacionesPorRango = rangos;
        return r;
    }
}
