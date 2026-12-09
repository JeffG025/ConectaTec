package com.conectatec.ui.common.componentes;

import android.text.TextUtils;
import android.view.View;

import androidx.annotation.DrawableRes;
import androidx.annotation.Nullable;

import com.conectatec.R;
import com.conectatec.databinding.LayoutEncabezadoBinding;

// Configura el encabezado común de pantalla (UX-B16, UX-A3).
public final class Encabezado {

    private Encabezado() {}

    // Pantalla principal de una pestaña: título de 22sp sin botón de volver
    public static void principal(LayoutEncabezadoBinding b, CharSequence titulo,
                                 @Nullable CharSequence subtitulo) {
        b.btnVolverEncabezado.setVisibility(View.GONE);
        b.tvTituloEncabezado.setTextAppearance(R.style.TextAppearance_ConectaTec_TituloPrincipal);
        b.tvTituloEncabezado.setMaxLines(2);
        b.tvTituloEncabezado.setText(titulo);
        subtitulo(b, subtitulo);
        Margenes.bajoBarraEstado(b.raizEncabezado);
    }

    // Pantalla interna: volver, título de 20sp en una línea y el nivel anterior como subtítulo
    public static void interno(LayoutEncabezadoBinding b, CharSequence titulo,
                               @Nullable CharSequence subtitulo, View.OnClickListener alVolver) {
        b.btnVolverEncabezado.setVisibility(View.VISIBLE);
        b.btnVolverEncabezado.setOnClickListener(alVolver);
        b.tvTituloEncabezado.setTextAppearance(R.style.TextAppearance_ConectaTec_TituloInterno);
        b.tvTituloEncabezado.setMaxLines(1);
        b.tvTituloEncabezado.setText(titulo);
        subtitulo(b, subtitulo);
        Margenes.bajoBarraEstado(b.raizEncabezado);
    }

    public static void subtitulo(LayoutEncabezadoBinding b, @Nullable CharSequence subtitulo) {
        b.tvSubtituloEncabezado.setText(subtitulo);
        b.tvSubtituloEncabezado.setVisibility(TextUtils.isEmpty(subtitulo) ? View.GONE : View.VISIBLE);
    }

    // Botón de ícono de 48 dp a la derecha; con más de una acción usar ic_mas_opciones
    public static void accion(LayoutEncabezadoBinding b, @DrawableRes int icono, CharSequence descripcion,
                              View.OnClickListener alTocar) {
        b.btnAccionEncabezado.setIconResource(icono);
        b.btnAccionEncabezado.setContentDescription(descripcion);
        b.btnAccionEncabezado.setOnClickListener(alTocar);
        b.btnAccionEncabezado.setVisibility(View.VISIBLE);
    }

    // Avatar con iniciales a la derecha (Inicio de cada rol)
    public static void avatar(LayoutEncabezadoBinding b, String nombre,
                              @Nullable View.OnClickListener alTocar) {
        Avatar.aplicar(b.tvAvatarEncabezado, nombre);
        b.tvAvatarEncabezado.setVisibility(View.VISIBLE);
        if (alTocar != null) {
            b.tvAvatarEncabezado.setOnClickListener(alTocar);
            b.ivAvatarEncabezado.setOnClickListener(alTocar);
        }
        FotoPerfilUi.mostrar(b.getRoot().getContext(), b.ivAvatarEncabezado, b.tvAvatarEncabezado);
    }
}
