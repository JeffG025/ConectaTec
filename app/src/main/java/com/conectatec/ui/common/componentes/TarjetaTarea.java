package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.View;

import androidx.annotation.Nullable;

import com.conectatec.R;
import com.conectatec.databinding.ItemTareaBinding;

// Llena la tarjeta de tarea estándar (UX-B13, UX-B7) y su descripción para TalkBack (UX-F3).
public final class TarjetaTarea {

    private TarjetaTarea() {}

    // entregadas/total < 0 ocultan la barra de progreso (vistas del Alumno)
    public static void enlazar(ItemTareaBinding b, String tipo, String titulo, String fecha, String estado,
                               int entregadas, int total, @Nullable String calificacion) {
        Context ctx = b.getRoot().getContext();
        int color = EstilosChip.colorTipo(ctx, tipo);
        String nombreTipo = ctx.getString(EstilosChip.nombreTipo(tipo));

        b.tarjetaTarea.setClipToOutline(true);
        b.bordeTipo.setBackgroundColor(color);
        b.ivTipo.setImageResource(EstilosChip.iconoTipo(tipo));
        b.ivTipo.setImageTintList(ColorStateList.valueOf(color));
        b.tvTipo.setText(nombreTipo);
        b.tvTipo.setTextColor(color);
        EstilosChip.estado(b.chipEstado, estado);
        b.tvTitulo.setText(titulo);
        b.tvFecha.setText(fecha);

        boolean conProgreso = entregadas >= 0 && total > 0;
        b.contenedorProgreso.setVisibility(conProgreso ? View.VISIBLE : View.GONE);
        if (conProgreso) {
            b.barraEntregas.setMax(total);
            b.barraEntregas.setProgress(entregadas);
            b.tvEntregas.setText(ctx.getString(R.string.fmt_entregas_de, entregadas, total));
        }

        b.tvCalificacion.setVisibility(TextUtils.isEmpty(calificacion) ? View.GONE : View.VISIBLE);
        b.tvCalificacion.setText(calificacion);

        b.tarjetaTarea.setContentDescription(titulo + ", " + nombreTipo + ", " + fecha + ", "
                + b.chipEstado.getText());
    }

    // Línea opcional bajo el título, por ejemplo grupo y docente en Actividades
    public static void subtitulo(ItemTareaBinding b, @Nullable CharSequence texto) {
        b.tvSubtitulo.setText(texto);
        b.tvSubtitulo.setVisibility(TextUtils.isEmpty(texto) ? View.GONE : View.VISIBLE);
    }
}
