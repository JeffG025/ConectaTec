package com.conectatec.data.repository;

import com.conectatec.data.model.Bloque;
import com.conectatec.data.model.Entrega;
import com.conectatec.data.model.EntregaPendiente;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Miembro;
import com.conectatec.data.model.Tarea;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

// Datos de prueba de tareas: las entregas salen de los mismos alumnos que muestra Miembros.
// TODO: reemplazar por llamadas a TareasService cuando el servidor esté listo.
@Singleton
public class TareasRepositoryImpl implements TareasRepository {

    private static final List<Tarea> DATASET = new ArrayList<>();

    static {
        DATASET.add(new Tarea(1, "Práctica 1: Layouts",      Tarea.TIPO_TAREA,    Tarea.EST_EN_CURSO,   1, 1, "01/02/2026", "10/05/2026", 6, 4));
        DATASET.add(new Tarea(2, "Examen parcial 1",         Tarea.TIPO_EXAMEN,   Tarea.EST_COMPLETADA, 1, 1, "15/02/2026", "28/02/2026", 6, 6));
        DATASET.add(new Tarea(3, "Práctica 2: RecyclerView", Tarea.TIPO_TAREA,    Tarea.EST_EN_CURSO,   1, 2, "01/03/2026", "15/05/2026", 6, 3));
        DATASET.add(new Tarea(4, "Trabajo de investigación", Tarea.TIPO_TRABAJO,  Tarea.EST_EN_CURSO,   1, 3, "10/04/2026", "25/05/2026", 6, 2));
        DATASET.add(new Tarea(5, "Proyecto final",           Tarea.TIPO_PROYECTO, Tarea.EST_EN_CURSO,   1, 4, "20/04/2026", "30/05/2026", 6, 1));
        DATASET.add(new Tarea(6, "Tarea 1: Modelo ER",       Tarea.TIPO_TAREA,    Tarea.EST_COMPLETADA, 2, 1, "20/01/2026", "05/02/2026", 6, 6));
        DATASET.add(new Tarea(7, "Examen parcial 2",         Tarea.TIPO_EXAMEN,   Tarea.EST_EN_CURSO,   2, 2, "15/03/2026", "12/05/2026", 6, 2));
        DATASET.add(new Tarea(8, "Normalización",            Tarea.TIPO_TRABAJO,  Tarea.EST_EN_CURSO,   2, 2, "20/03/2026", "18/05/2026", 6, 3));
        DATASET.add(new Tarea(9, "Tarea 5: Integrales",      Tarea.TIPO_TAREA,    Tarea.EST_VENCIDA,    3, 1, "01/02/2026", "20/04/2026", 6, 4));
        DATASET.add(new Tarea(10, "Tarea 6: Series",         Tarea.TIPO_TAREA,    Tarea.EST_EN_CURSO,   3, 2, "10/04/2026", "08/05/2026", 6, 2));
    }

    // Nombre temático de cada bloque por grupo; el número sale de la posición
    private static final String[][] BLOQUES = {
            {"Fundamentos", "Interfaces y layouts", "Fragments y navegación", "Proyecto final"},
            {"Modelo entidad-relación", "Modelo relacional"},
            {"Integral indefinida", "Series"}
    };

    private static final String[] COMENTARIOS = {
            "Adjunto el documento con lo solicitado.", null, "Entrego antes de la fecha límite.", null, null, null};

    @Inject
    public TareasRepositoryImpl() {}

    @Override
    public List<Bloque> getBloques(int grupoId) throws Exception {
        Thread.sleep(300);
        List<Bloque> lista = new ArrayList<>();
        String[] nombres = grupoId >= 1 && grupoId <= BLOQUES.length ? BLOQUES[grupoId - 1] : new String[0];
        for (int i = 0; i < nombres.length; i++) {
            int bloqueId = i + 1;
            int total = 0;
            int enCurso = 0;
            for (Tarea t : DATASET) {
                if (t.grupoId != grupoId || t.bloqueId != bloqueId) continue;
                total++;
                if (t.estado.equals(Tarea.EST_EN_CURSO)) enCurso++;
            }
            Bloque b = new Bloque(bloqueId, bloqueId, nombres[i], total);
            b.enCurso = enCurso;
            lista.add(b);
        }
        return lista;
    }

    @Override
    public List<Tarea> getTareas(int grupoId, int bloqueId) throws Exception {
        Thread.sleep(300);
        List<Tarea> result = new ArrayList<>();
        for (Tarea t : DATASET) {
            if (t.grupoId == grupoId && t.bloqueId == bloqueId) result.add(t);
        }
        return result;
    }

    @Override
    public List<Entrega> getEntregas(int tareaId) throws Exception {
        Thread.sleep(300);
        Tarea tarea = buscarPorId(tareaId);
        return tarea == null ? new ArrayList<>() : entregasDe(tarea);
    }

    @Override
    public Entrega getEntrega(int tareaId, int alumnoId) throws Exception {
        for (Entrega e : getEntregas(tareaId)) {
            if (e.alumnoId == alumnoId) return e;
        }
        throw new Exception("Entrega no encontrada");
    }

    @Override
    public Tarea getTareaById(int tareaId) throws Exception {
        Tarea t = buscarPorId(tareaId);
        if (t == null) throw new Exception("Tarea no encontrada");
        return t;
    }

    @Override
    public List<EntregaPendiente> getPorCalificar() throws Exception {
        Thread.sleep(300);
        List<EntregaPendiente> lista = new ArrayList<>();
        for (Tarea t : DATASET) {
            String grupo = "";
            for (Grupo g : GruposRepositoryImpl.todos()) if (g.id == t.grupoId) grupo = g.nombre;
            for (Entrega e : entregasDe(t)) {
                if (e.estado == Entrega.ESTADO_ENTREGADA) lista.add(new EntregaPendiente(e, t, grupo));
            }
        }
        return lista;
    }

    public static Tarea buscarPorId(int id) {
        for (Tarea t : DATASET) {
            if (t.id == id) return t;
        }
        return null;
    }

    public static List<Tarea> todas() {
        return new ArrayList<>(DATASET);
    }

    // Las primeras entregas ya están calificadas, las siguientes esperan calificación y el resto no entregó
    public static List<Entrega> entregasDe(Tarea tarea) {
        List<Miembro> alumnos = GruposRepositoryImpl.miembrosDe(tarea.grupoId);
        int calificadas = tarea.estado.equals(Tarea.EST_COMPLETADA) ? tarea.entregadas : tarea.entregadas / 2;
        List<Entrega> lista = new ArrayList<>();
        for (int i = 0; i < alumnos.size(); i++) {
            Miembro m = alumnos.get(i);
            Entrega e;
            if (i < calificadas) {
                e = new Entrega(m.id, m.nombre, m.iniciales, Entrega.ESTADO_CALIFICADA,
                        "0" + (3 + i) + "/05/2026", 58 + (i * 9 + tarea.id * 7) % 42);
            } else if (i < tarea.entregadas) {
                e = new Entrega(m.id, m.nombre, m.iniciales, Entrega.ESTADO_ENTREGADA,
                        "0" + (3 + i) + "/05/2026", null);
            } else {
                e = new Entrega(m.id, m.nombre, m.iniciales, Entrega.ESTADO_SIN_ENTREGAR, null, null);
            }
            e.comentario = COMENTARIOS[i % COMENTARIOS.length];
            lista.add(e);
        }
        return lista;
    }

    public static int contarTareas(int grupoId) {
        int n = 0;
        for (Tarea t : DATASET) if (t.grupoId == grupoId) n++;
        return n;
    }

    // Entregas que esperan calificación en todo el grupo
    public static int porCalificar(int grupoId) {
        int n = 0;
        for (Tarea t : DATASET) {
            if (t.grupoId != grupoId) continue;
            for (Entrega e : entregasDe(t)) if (e.estado == Entrega.ESTADO_ENTREGADA) n++;
        }
        return n;
    }
}
