package com.conectatec.data.model;

import java.util.List;

/** Lo nuevo para el usuario desde la última consulta; «ahora» es la hora del servidor. */
public class Novedades {
    public long ahora;
    public List<Novedad> novedades;

    public static class Novedad {
        public String id;
        public String tipo;
        public String titulo;
        public String texto;
    }
}
