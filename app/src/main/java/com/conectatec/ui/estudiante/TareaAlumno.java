package com.conectatec.ui.estudiante;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.conectatec.data.model.TareaEstudiante;
import com.conectatec.databinding.ItemTareaBinding;
import com.conectatec.ui.common.componentes.TarjetaTarea;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

// Tarjeta de tarea del Alumno: estado propio, fecha con aviso cuando faltan pocos días y calificación (UX-B7, UX-B13).
public final class TareaAlumno {

    // Con 3 días o menos la fecha se marca en color de advertencia
    private static final int DIAS_AVISO = 3;

    private TareaAlumno() {}

    public static void enlazar(ItemTareaBinding b, TareaEstudiante t, @Nullable String subtitulo) {
        Context ctx = b.getRoot().getContext();
        boolean pendiente = TareaEstudiante.EST_PENDIENTE.equals(t.estado);
        String calificacion = t.calificacion == null ? null
                : ctx.getString(R.string.est_n_de_100, formatoNota(t.calificacion));

        Integer dias = diasHasta(t.fechaVence);
        String fecha;
        if (!pendiente) {
            fecha = t.fechaVence;
        } else if (dias != null && dias >= 0 && dias <= DIAS_AVISO) {
            fecha = ctx.getString(R.string.est_vence_en, textoDias(ctx, dias), t.fechaVence);
        } else {
            fecha = ctx.getString(R.string.fmt_vence_el, t.fechaVence);
        }
        TarjetaTarea.enlazar(b, t.tipo, t.titulo, fecha, t.estado, -1, 0, calificacion);
        TarjetaTarea.subtitulo(b, subtitulo);
        boolean aviso = pendiente && dias != null && dias >= 0 && dias <= DIAS_AVISO;
        b.tvFecha.setTextColor(ContextCompat.getColor(ctx, aviso ? R.color.colorWarning : R.color.colorOnSurfaceVariant));
    }

    // «Hoy», «En 1 día» o «En 2 días»
    public static String textoDias(Context ctx, int dias) {
        return dias == 0 ? ctx.getString(R.string.est_vence_hoy)
                : ctx.getResources().getQuantityString(R.plurals.est_en_dias, dias, dias);
    }

    // Días que faltan para una fecha dd/MM/yyyy; null si no se puede leer
    @Nullable
    public static Integer diasHasta(String fecha) {
        try {
            Date limite = new SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).parse(fecha);
            if (limite == null) return null;
            Calendar hoy = Calendar.getInstance();
            hoy.set(Calendar.HOUR_OF_DAY, 0);
            hoy.set(Calendar.MINUTE, 0);
            hoy.set(Calendar.SECOND, 0);
            hoy.set(Calendar.MILLISECOND, 0);
            return (int) TimeUnit.MILLISECONDS.toDays(limite.getTime() - hoy.getTimeInMillis());
        } catch (ParseException e) {
            return null;
        }
    }

    public static String formatoNota(double nota) {
        return nota == Math.rint(nota) ? String.valueOf((int) nota) : String.format(Locale.US, "%.1f", nota);
    }
}
