package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.conectatec.R;
import com.conectatec.databinding.ItemAjusteBinding;
import com.conectatec.databinding.LayoutPerfilBinding;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.ThemePreferenceManager;

import java.util.Arrays;

// Pantalla Perfil con la misma estructura en los tres roles: cabecera, Preferencias y Cuenta (UX-E1, UX-B1, UX-E3).
public final class PerfilComun {

    private static final int[] MODOS = {AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM};
    private static final int[] NOMBRES_TEMA = {R.string.tema_claro, R.string.tema_oscuro, R.string.tema_sistema};

    // El cambio de tema recrea la pantalla: el Snackbar se muestra al volver a dibujarla
    @Nullable private static String avisoPendiente;

    private PerfilComun() {}

    // alNotificaciones = null oculta la fila Notificaciones (el Administrativo no la tiene)
    public static void configurar(Fragment f, LayoutPerfilBinding b, String nombre, String correo, String rol,
                                  @Nullable Runnable alNotificaciones) {
        Context ctx = f.requireContext();
        Avatar.aplicar(b.tvAvatar, nombre);
        b.marcoAvatar.setContentDescription(ctx.getString(R.string.cd_foto_de, nombre) + ". "
                + ctx.getString(R.string.perfil_cambiar_foto));
        FotoPerfilUi.instalar(f, b.marcoAvatar, b.ivFotoPerfil, b.tvAvatar);
        FotoPerfilUi.mostrar(ctx, b.ivFotoPerfil, b.tvAvatar);
        b.tvNombre.setText(nombre);
        b.tvCorreo.setText(correo);
        EstilosChip.rol(b.chipRol, rol);

        if (alNotificaciones != null) {
            fila(b.filaNotificaciones, R.drawable.ic_notifications, ctx.getString(R.string.perfil_notificaciones), null);
            b.filaNotificaciones.ivChevron.setVisibility(View.VISIBLE);
            b.filaNotificaciones.filaAjuste.setOnClickListener(v -> alNotificaciones.run());
            b.filaNotificaciones.getRoot().setVisibility(View.VISIBLE);
            b.divisorNotificaciones.setVisibility(View.VISIBLE);
        }

        configurarApariencia(b.filaTema, b.filaAnimaciones);

        fila(b.filaCerrarSesion, R.drawable.ic_cerrar_sesion, ctx.getString(R.string.dlg_cerrar_sesion_ok), null);
        int error = ContextCompat.getColor(ctx, R.color.colorError);
        b.filaCerrarSesion.ivIcono.setImageTintList(ColorStateList.valueOf(error));
        b.filaCerrarSesion.tvTitulo.setTextColor(error);
        b.filaCerrarSesion.filaAjuste.setOnClickListener(v ->
                Dialogos.cerrarSesion(ctx, () -> Sesion.cerrar(f.requireActivity())));

        if (avisoPendiente != null) {
            Avisos.mostrar(b.getRoot(), avisoPendiente);
            avisoPendiente = null;
        }
    }

    // Filas Tema y Reducir animaciones; también las usa Ajustes (UX-B1, UX-E3)
    public static void configurarApariencia(ItemAjusteBinding filaTema, ItemAjusteBinding filaAnimaciones) {
        Context ctx = filaTema.getRoot().getContext();
        int actual = indiceTema(ctx);
        fila(filaTema, R.drawable.ic_tema, ctx.getString(R.string.perfil_tema), ctx.getString(NOMBRES_TEMA[actual]));
        filaTema.ivChevron.setVisibility(View.VISIBLE);
        filaTema.filaAjuste.setOnClickListener(v -> elegirTema(ctx, v.getRootView()));
        configurarAnimaciones(ctx, filaAnimaciones);
        if (avisoPendiente != null) {
            Avisos.mostrar(filaTema.getRoot(), avisoPendiente);
            avisoPendiente = null;
        }
    }

    public static void fila(ItemAjusteBinding fila, int icono, String titulo, @Nullable String subtitulo) {
        Context ctx = fila.getRoot().getContext();
        fila.ivIcono.setImageResource(icono);
        fila.ivIcono.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.colorOnSurface)));
        fila.tvTitulo.setText(titulo);
        fila.tvSubtitulo.setText(subtitulo);
        fila.tvSubtitulo.setVisibility(subtitulo == null ? View.GONE : View.VISIBLE);
    }

    private static int indiceTema(Context ctx) {
        int modo = ThemePreferenceManager.getCurrentMode(ctx);
        for (int i = 0; i < MODOS.length; i++) if (MODOS[i] == modo) return i;
        return 2;
    }

    // Hoja «Tema» con radio: se aplica al instante, sin botón Confirmar (UX-B1)
    private static void elegirTema(Context ctx, View raiz) {
        int actual = indiceTema(ctx);
        HojaOpciones.mostrar(ctx, ctx.getString(R.string.perfil_tema), Arrays.asList(
                new HojaOpciones.Opcion(R.drawable.ic_sol, ctx.getString(R.string.tema_claro)),
                new HojaOpciones.Opcion(R.drawable.ic_luna, ctx.getString(R.string.tema_oscuro)),
                new HojaOpciones.Opcion(R.drawable.ic_celular, ctx.getString(R.string.tema_sistema))), actual, i -> {
            String aviso = ctx.getString(R.string.snack_tema_aplicado, ctx.getString(NOMBRES_TEMA[i]));
            if (i == actual) {
                Avisos.mostrar(raiz, aviso);
                return;
            }
            avisoPendiente = aviso;
            ThemePreferenceManager.setThemeMode(ctx, MODOS[i]);
        });
    }

    // Si Android ya quitó las animaciones, el interruptor queda encendido y deshabilitado (UX-E3)
    private static void configurarAnimaciones(Context ctx, ItemAjusteBinding fila) {
        boolean sistema = ThemePreferenceManager.animacionesDesactivadasEnSistema(ctx);
        fila(fila, R.drawable.ic_animacion, ctx.getString(R.string.perfil_reducir_animaciones),
                sistema ? ctx.getString(R.string.perfil_animaciones_sistema) : null);
        fila.interruptor.setVisibility(View.VISIBLE);
        fila.interruptor.setChecked(ThemePreferenceManager.animacionesReducidas(ctx));
        fila.interruptor.setEnabled(!sistema);
        fila.interruptor.setContentDescription(ctx.getString(R.string.perfil_reducir_animaciones));
        fila.interruptor.setOnCheckedChangeListener((v, marcado) ->
                ThemePreferenceManager.setReducirAnimaciones(ctx, marcado));
        fila.filaAjuste.setOnClickListener(v -> {
            if (fila.interruptor.isEnabled()) fila.interruptor.toggle();
        });
    }
}
