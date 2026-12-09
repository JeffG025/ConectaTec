package com.conectatec.data.repository;

import com.conectatec.data.model.Mensaje;
import com.conectatec.data.model.Sala;
import com.conectatec.data.network.ApiService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.inject.Inject;
import javax.inject.Singleton;

/** Chat de grupo y privado contra la API. */
@Singleton
public class ChatRemoto implements ChatRepository {

    private final ApiService api;
    // Salas vistas en la lista: el encabezado de la conversación las consulta sin ir a la red
    private final Map<Integer, Sala> salas = new ConcurrentHashMap<>();

    @Inject
    public ChatRemoto(ApiService api) {
        this.api = api;
    }

    @Override
    public List<Sala> getSalas() throws Exception {
        List<Sala> lista = Respuesta.de(api.salas());
        for (Sala s : lista) salas.put(s.id, s);
        return lista;
    }

    @Override
    public Sala getSala(int salaId) {
        return salas.get(salaId);
    }

    @Override
    public List<Mensaje> getMensajes(int salaId) throws Exception {
        return getMensajesDespues(salaId, 0);
    }

    @Override
    public List<Mensaje> getMensajesDespues(int salaId, int despues) throws Exception {
        return Respuesta.de(api.mensajes(salaId, despues));
    }

    @Override
    public Mensaje enviar(int salaId, String texto, List<Integer> archivos) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("texto", texto);
        body.put("archivos", archivos);
        return Respuesta.de(api.enviarMensaje(salaId, body));
    }

    @Override
    public Sala abrirPrivado(int usuarioId) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("usuarioId", usuarioId);
        Sala s = Respuesta.de(api.abrirPrivado(body));
        salas.put(s.id, s);
        return s;
    }

    @Override
    public int noLeidos() throws Exception {
        Integer total = Respuesta.de(api.noLeidos()).get("total");
        return total == null ? 0 : total;
    }
}
