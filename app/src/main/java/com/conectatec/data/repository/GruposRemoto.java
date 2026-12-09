package com.conectatec.data.repository;

import com.conectatec.data.network.ApiService;
import com.conectatec.data.model.AlumnoPerfil;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Miembro;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class GruposRemoto implements GruposRepository {

    private final ApiService api;

    @Inject
    public GruposRemoto(ApiService api) {
        this.api = api;
    }

    @Override
    public List<Grupo> getGrupos() throws Exception {
        return Respuesta.de(api.grupos());
    }

    @Override
    public Grupo getGrupoDetalle(int grupoId) throws Exception {
        return Respuesta.de(api.grupo(grupoId));
    }

    @Override
    public List<Miembro> getMiembros(int grupoId) throws Exception {
        return Respuesta.de(api.miembros(grupoId));
    }

    @Override
    public AlumnoPerfil getAlumnoPerfil(int alumnoId, String nombre, String iniciales,
                                  String correo, String matricula) throws Exception {
        return Respuesta.de(api.alumno(alumnoId));
    }

    @Override
    public void crear(String nombre, String materia, String descripcion) throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("nombre", nombre);
        body.put("materia", materia);
        body.put("descripcion", descripcion);
        Respuesta.de(api.crearGrupo(body));
    }

    @Override
    public void publicarAviso(int grupoId, String texto) throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("texto", texto);
        Respuesta.de(api.publicarAviso(grupoId, body));
    }
}
