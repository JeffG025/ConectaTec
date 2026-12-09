package com.conectatec.data.model;

// Entrega sin calificar junto con su tarea y grupo (lista «Por calificar» del Docente).
public class EntregaPendiente {
    public final Entrega entrega;
    public final Tarea tarea;
    public final String nombreGrupo;

    public EntregaPendiente(Entrega entrega, Tarea tarea, String nombreGrupo) {
        this.entrega = entrega;
        this.tarea = tarea;
        this.nombreGrupo = nombreGrupo;
    }
}
