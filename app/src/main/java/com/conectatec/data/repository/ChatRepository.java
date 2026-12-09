package com.conectatec.data.repository;

import com.conectatec.data.model.Mensaje;
import com.conectatec.data.model.Sala;

import java.util.List;

public interface ChatRepository {
    List<Sala> getSalas() throws Exception;
    List<Mensaje> getMensajes(int salaId) throws Exception;

    // Datos de una sala para el encabezado de la conversación; null si no existe
    Sala getSala(int salaId);

    // Mensajes con id mayor a «despues»; lo usa la consulta periódica de la conversación
    default List<Mensaje> getMensajesDespues(int salaId, int despues) throws Exception {
        return new java.util.ArrayList<>();
    }

    default Mensaje enviar(int salaId, String texto, List<Integer> archivos) throws Exception {
        throw new UnsupportedOperationException();
    }

    default Sala abrirPrivado(int usuarioId) throws Exception {
        throw new UnsupportedOperationException();
    }

    default int noLeidos() throws Exception {
        return 0;
    }
}
