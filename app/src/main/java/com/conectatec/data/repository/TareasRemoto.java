package com.conectatec.data.repository;

import com.conectatec.data.network.ApiService;
import com.conectatec.data.model.Bloque;
import com.conectatec.data.model.Entrega;
import com.conectatec.data.model.EntregaPendiente;
import com.conectatec.data.model.Tarea;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class TareasRemoto implements TareasRepository {

    private final ApiService api;

    @Inject
    public TareasRemoto(ApiService api) {
        this.api = api;
    }

    @Override
    public List<Bloque> getBloques(int grupoId) throws Exception {
        return Respuesta.de(api.bloques(grupoId));
    }

    @Override
    public List<Tarea> getTareas(int grupoId, int bloqueId) throws Exception {
        return Respuesta.de(api.tareas(grupoId, bloqueId));
    }

    @Override
    public List<Entrega> getEntregas(int tareaId) throws Exception {
        return Respuesta.de(api.entregas(tareaId));
    }

    @Override
    public Tarea getTareaById(int tareaId) throws Exception {
        return Respuesta.de(api.tarea(tareaId));
    }

    @Override
    public List<EntregaPendiente> getPorCalificar() throws Exception {
        return Respuesta.de(api.porCalificar());
    }

    @Override
    public Entrega getEntrega(int tareaId, int alumnoId) throws Exception {
        for (Entrega e : getEntregas(tareaId)) {
            if (e.alumnoId == alumnoId) return e;
        }
        throw new Exception("Entrega no encontrada");
    }

    @Override
    public void crearBloque(int grupoId, String nombre) throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("nombre", nombre);
        Respuesta.de(api.crearBloque(grupoId, body));
    }

    @Override
    public void publicar(int grupoId, int bloqueId, String tipo, String titulo, String descripcion,
                         String fechaVence, java.util.List<Integer> archivos) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("archivos", archivos);
        body.put("tipo", tipo);
        body.put("titulo", titulo);
        body.put("descripcion", descripcion);
        body.put("fechaVence", fechaVence);
        Respuesta.de(api.publicar(grupoId, bloqueId, body));
    }

    @Override
    public void calificar(int tareaId, int alumnoId, int calificacion, String retroalimentacion) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("calificacion", calificacion);
        body.put("retroalimentacion", retroalimentacion);
        Respuesta.de(api.calificar(tareaId, alumnoId, body));
    }
}
