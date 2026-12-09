package com.conectatec.data.repository;

import com.conectatec.data.model.Bloque;
import com.conectatec.data.model.Entrega;
import com.conectatec.data.model.EntregaPendiente;
import com.conectatec.data.model.Tarea;

import java.util.List;

public interface TareasRepository {
    List<Bloque> getBloques(int grupoId) throws Exception;
    List<Tarea> getTareas(int grupoId, int bloqueId) throws Exception;
    List<Entrega> getEntregas(int tareaId) throws Exception;
    Entrega getEntrega(int tareaId, int alumnoId) throws Exception;
    Tarea getTareaById(int tareaId) throws Exception;

    // Entregas que esperan calificación en todos los grupos del docente (acceso «Por calificar» del Inicio)
    List<EntregaPendiente> getPorCalificar() throws Exception;

    default void crearBloque(int grupoId, String nombre) throws Exception {
        throw new UnsupportedOperationException();
    }

    default void publicar(int grupoId, int bloqueId, String tipo, String titulo, String descripcion,
                          String fechaVence, java.util.List<Integer> archivos) throws Exception {
        throw new UnsupportedOperationException();
    }

    default void calificar(int tareaId, int alumnoId, int calificacion, String retroalimentacion) throws Exception {
        throw new UnsupportedOperationException();
    }
}
