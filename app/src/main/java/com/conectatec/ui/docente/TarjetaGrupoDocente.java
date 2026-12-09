package com.conectatec.ui.docente;

import android.content.Context;
import android.view.View;

import com.conectatec.R;
import com.conectatec.data.model.Grupo;
import com.conectatec.databinding.ItemGrupoBinding;
import com.conectatec.ui.common.componentes.EstilosChip;

// Tarjeta de grupo del Docente: la misma en Grupos (con código) y en Tareas (con tareas y por calificar) (UX-B13).
public final class TarjetaGrupoDocente {

    private TarjetaGrupoDocente() {}

    public static void enlazar(ItemGrupoBinding b, Grupo g, boolean conResumenTareas, View.OnClickListener alTocar) {
        Context ctx = b.getRoot().getContext();
        b.tvNombre.setText(g.nombre);
        b.tvMateria.setText(g.materia);
        b.tvAlumnos.setText(ctx.getResources().getQuantityString(R.plurals.plural_alumnos, g.totalAlumnos, g.totalAlumnos));
        EstilosChip.estado(b.chipEstado, g.activo ? "ACTIVO" : "INACTIVO");

        // En Tareas se ve cuántas hay y cuántas esperan calificación; en Grupos, el código de unión
        b.tvCodigo.setVisibility(conResumenTareas ? View.GONE : View.VISIBLE);
        b.tvCodigo.setText(g.codigoUnion);
        b.tvResumen.setVisibility(conResumenTareas ? View.VISIBLE : View.GONE);
        if (conResumenTareas) {
            String tareas = ctx.getResources().getQuantityString(R.plurals.plural_tareas, g.totalTareas, g.totalTareas);
            String pendientes = g.porCalificar > 0
                    ? ctx.getString(R.string.doc_n_por_calificar, g.porCalificar) : ctx.getString(R.string.doc_sin_pendientes);
            b.tvResumen.setText(tareas + " · " + pendientes);
            b.chipEstado.setVisibility(View.GONE);
        }
        b.tarjetaGrupo.setOnClickListener(alTocar);
    }
}
