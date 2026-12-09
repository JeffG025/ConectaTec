package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.conectatec.data.model.Sala;
import com.conectatec.databinding.ItemSalaChatBinding;

// Fila de sala de chat: ícono de escuela en grupos, contador en píldora y nombre en medium si hay no leídos (UX-B13, UX-D6).
public final class FilaSala {

    private static final int MAXIMO_VISIBLE = 99;

    private FilaSala() {}

    public static void enlazar(ItemSalaChatBinding b, Sala s, boolean ultima, View.OnClickListener alTocar) {
        Context ctx = b.getRoot().getContext();
        boolean grupo = "GRUPO".equals(s.tipo);
        b.ivGrupo.setVisibility(grupo ? View.VISIBLE : View.GONE);
        b.tvAvatar.setVisibility(grupo ? View.GONE : View.VISIBLE);
        if (!grupo) Avatar.aplicar(b.tvAvatar, s.nombre);

        boolean sinLeer = s.noLeidos > 0;
        b.tvNombre.setText(s.nombre);
        b.tvNombre.setTypeface(Typeface.create(sinLeer ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        b.tvUltimoMensaje.setText(s.ultimoMensaje);
        b.tvUltimoMensaje.setTextColor(ContextCompat.getColor(ctx,
                sinLeer ? R.color.colorOnSurface : R.color.colorOnSurfaceVariant));
        b.tvHora.setText(s.fechaUltimo);
        b.tvHora.setTextColor(ContextCompat.getColor(ctx, sinLeer ? R.color.colorLink : R.color.colorOnSurfaceVariant));
        b.tvNoLeidos.setVisibility(sinLeer ? View.VISIBLE : View.GONE);
        b.tvNoLeidos.setText(s.noLeidos > MAXIMO_VISIBLE ? ctx.getString(R.string.mas_de_99) : String.valueOf(s.noLeidos));
        b.divisor.setVisibility(ultima ? View.GONE : View.VISIBLE);

        b.filaSala.setContentDescription(s.nombre + ", " + s.ultimoMensaje
                + (sinLeer ? ", " + s.noLeidos + " " + ctx.getString(R.string.cd_mensajes_sin_leer) : ""));
        b.filaSala.setOnClickListener(alTocar);
    }
}
