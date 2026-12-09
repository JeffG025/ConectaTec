package com.conectatec.data.repository;

import com.conectatec.data.model.Mensaje;
import com.conectatec.data.model.Sala;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

// Datos de prueba del chat del Docente: salas de grupo y privadas con conversaciones cortas.
// TODO: reemplazar por ChatService (y mensajes en tiempo real) cuando el servidor esté listo.
@Singleton
public class ChatRepositoryImpl implements ChatRepository {

    private static final List<Sala> SALAS = Arrays.asList(
            new Sala(1, "Programación Móvil 6A", "GRUPO",   "PM", "Tú: Recuerden la entrega del viernes", "10:32", 3),
            new Sala(4, "Ana García",            "PRIVADO", "AG", "Profe, una consulta sobre la práctica", "11:05", 2),
            new Sala(2, "Bases de Datos 4B",     "GRUPO",   "BD", "Jorge: ¿Hay duda sobre el ER?",         "Ayer",  0),
            new Sala(3, "Cálculo Integral 2A",   "GRUPO",   "CI", "Práctica resuelta arriba",              "Lun",   1),
            new Sala(5, "Luis Martínez",         "PRIVADO", "LM", "Gracias por la asesoría",               "Mar",   0));

    static {
        for (Sala s : SALAS) if (s.tipo.equals("GRUPO")) s.miembros = 7;
    }

    @Inject
    public ChatRepositoryImpl() {}

    @Override
    public List<Sala> getSalas() throws Exception {
        Thread.sleep(300);
        return new ArrayList<>(SALAS);
    }

    @Override
    public Sala getSala(int salaId) {
        for (Sala s : SALAS) if (s.id == salaId) return s;
        return null;
    }

    @Override
    public List<Mensaje> getMensajes(int salaId) throws Exception {
        Thread.sleep(250);
        Sala sala = getSala(salaId);
        if (sala == null) return new ArrayList<>();
        if (sala.tipo.equals("GRUPO")) {
            return new ArrayList<>(Arrays.asList(
                    new Mensaje(1, "Profe, ¿la entrega es individual?", "10:12", false, "Ana García", "AG", false),
                    new Mensaje(2, "Sí, esta vez es individual.", "10:13", true, null, null, false),
                    new Mensaje(3, "Recuerden la entrega del viernes.", "10:30", true, null, null, false),
                    new Mensaje(4, "¡Gracias, profe!", "10:32", false, "Luis Martínez", "LM", false),
                    new Mensaje(5, "¿Se entrega en PDF o ZIP?", "10:33", false, "Luis Martínez", "LM", false),
                    new Mensaje(6, "Cualquiera de los dos.", "10:35", true, null, null, false)));
        }
        return new ArrayList<>(Arrays.asList(
                new Mensaje(1, "Buenas tardes, profe.", "11:01", false, sala.nombre, sala.avatarIniciales, false),
                new Mensaje(2, "Una consulta sobre la práctica: ¿el layout puede ser ConstraintLayout?", "11:05",
                        false, sala.nombre, sala.avatarIniciales, false),
                new Mensaje(3, "Claro, usa el que te resulte más cómodo.", "11:10", true, null, null, false)));
    }
}
