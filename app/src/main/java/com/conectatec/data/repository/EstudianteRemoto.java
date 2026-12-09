package com.conectatec.data.repository;

import com.conectatec.data.network.ApiService;
import com.conectatec.data.model.GrupoEstudiante;
import com.conectatec.data.model.Mensaje;
import com.conectatec.data.model.ResumenEstudiante;
import com.conectatec.data.model.Sala;
import com.conectatec.data.model.TareaEstudiante;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class EstudianteRemoto implements EstudianteRepository {

    private final ApiService api;

    private final ChatRepository chat;

    @Inject
    public EstudianteRemoto(ApiService api, ChatRepository chat) {
        this.api = api;
        this.chat = chat;
    }

    @Override
    public ResumenEstudiante getResumen() throws Exception {
        return Respuesta.de(api.resumenAlumno());
    }

    @Override
    public List<GrupoEstudiante> getGrupos() throws Exception {
        return Respuesta.de(api.misGrupos());
    }

    @Override
    public GrupoEstudiante getGrupoDetalle(int grupoId) throws Exception {
        return Respuesta.de(api.miGrupo(grupoId));
    }

    @Override
    public List<TareaEstudiante> getTareas() throws Exception {
        return Respuesta.de(api.misTareas());
    }

    @Override
    public List<TareaEstudiante> getTareasPorGrupo(int grupoId) throws Exception {
        return Respuesta.de(api.misTareasDeGrupo(grupoId));
    }

    @Override
    public TareaEstudiante getTareaDetalle(int tareaId) throws Exception {
        return Respuesta.de(api.miTarea(tareaId));
    }

    @Override
    public boolean unirseAGrupo(String codigoInvitacion) throws Exception {
        Map<String, String> body = new HashMap<>();
        body.put("codigo", codigoInvitacion);
        try {
            Respuesta.de(api.unirse(body));
            return true;
        } catch (CuentaRepository.ErrorServidor e) {
            if (e.status == 404 || e.status == 409) return false;
            throw e;
        }
    }

    @Override
    public void entregarTarea(int tareaId, String respuestaTexto) throws Exception {
        entregarTarea(tareaId, respuestaTexto, new java.util.ArrayList<>());
    }

    @Override
    public void entregarTarea(int tareaId, String respuestaTexto, List<Integer> archivos) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("texto", respuestaTexto);
        body.put("archivos", archivos);
        Respuesta.de(api.entregar(tareaId, body));
    }

    @Override
    public List<com.conectatec.data.model.AvisoGrupo> getAvisos(int grupoId) throws Exception {
        return Respuesta.de(api.avisos(grupoId));
    }

    @Override
    public List<Sala> getSalas() throws Exception {
        return chat.getSalas();
    }

    @Override
    public List<Mensaje> getMensajes(int salaId) throws Exception {
        return chat.getMensajes(salaId);
    }
}
