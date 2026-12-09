package com.conectatec.ui.common.componentes;

import android.text.TextUtils;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import com.conectatec.R;
import com.conectatec.databinding.LayoutEmptyStateBinding;

// Configura el estado vacío o de error compartido (UX-A6).
public final class EstadoVacio {

    private EstadoVacio() {}

    public static void mostrar(LayoutEmptyStateBinding b, @DrawableRes int ilustracion, CharSequence titulo,
                               @Nullable CharSequence detalle, @Nullable CharSequence boton,
                               @Nullable View.OnClickListener alTocar) {
        b.ivEmptyIcon.setImageResource(ilustracion);
        b.tvEmptyMessage.setText(titulo);
        b.tvEmptyDetalle.setText(detalle);
        b.tvEmptyDetalle.setVisibility(TextUtils.isEmpty(detalle) ? View.GONE : View.VISIBLE);
        boolean conBoton = !TextUtils.isEmpty(boton) && alTocar != null;
        b.btnEmptyAccion.setVisibility(conBoton ? View.VISIBLE : View.GONE);
        if (conBoton) {
            b.btnEmptyAccion.setText(boton);
            b.btnEmptyAccion.setOnClickListener(alTocar);
        }
        b.getRoot().setVisibility(View.VISIBLE);
    }

    public static void ocultar(LayoutEmptyStateBinding b) {
        b.getRoot().setVisibility(View.GONE);
    }

    // "Sin resultados para «{texto}»"
    public static void sinResultados(LayoutEmptyStateBinding b, String texto) {
        mostrar(b, R.drawable.ic_empty_busqueda,
                b.getRoot().getContext().getString(R.string.vacio_busqueda, texto), null, null, null);
    }

    public static void errorRed(LayoutEmptyStateBinding b, View.OnClickListener reintentar) {
        mostrar(b, R.drawable.ic_error_red, b.getRoot().getContext().getString(R.string.error_red_titulo),
                b.getRoot().getContext().getString(R.string.error_red_detalle),
                b.getRoot().getContext().getString(R.string.accion_reintentar), reintentar);
    }

    public static void errorServidor(LayoutEmptyStateBinding b, View.OnClickListener reintentar) {
        mostrar(b, R.drawable.ic_error_servidor, b.getRoot().getContext().getString(R.string.error_servidor_titulo),
                b.getRoot().getContext().getString(R.string.error_servidor_detalle),
                b.getRoot().getContext().getString(R.string.accion_reintentar), reintentar);
    }
}
