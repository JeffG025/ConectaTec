package com.conectatec.ui.common.componentes;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.IdRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;

import com.conectatec.R;
import com.conectatec.databinding.ItemNavBinding;
import com.conectatec.databinding.LayoutNavInferiorBinding;
import com.conectatec.ui.common.ThemePreferenceManager;

import java.util.HashSet;
import java.util.Set;

// Barra de navegación flotante por rol (UX-A1, UX-A3, UX-A7).
public final class NavegacionInferior {

    private static final long DURACION_COLOR_MS = 180;

    // Una pestaña: su pantalla raíz, ícono, etiqueta y las pantallas internas que la mantienen resaltada
    public static final class Pestana {
        final @IdRes int raiz;
        final @DrawableRes int icono;
        final @StringRes int etiqueta;
        final int[] internas;

        public Pestana(@IdRes int raiz, @DrawableRes int icono, @StringRes int etiqueta, @IdRes int... internas) {
            this.raiz = raiz;
            this.icono = icono;
            this.etiqueta = etiqueta;
            this.internas = internas;
        }
    }

    private final LayoutNavInferiorBinding b;
    private final NavController nav;
    private final Pestana[] pestanas;
    private final ItemNavBinding[] destinos;
    private final GradientDrawable[] circulos;
    private final Set<Integer> sinBarra = new HashSet<>();
    private final Context ctx;
    private int activa = -1;
    private boolean tecladoAbierto;
    private boolean ocultaPorPantalla;

    private NavegacionInferior(LayoutNavInferiorBinding b, NavController nav, Pestana[] pestanas, int[] sinBarra) {
        this.b = b;
        this.nav = nav;
        this.pestanas = pestanas;
        this.ctx = b.getRoot().getContext();
        this.destinos = new ItemNavBinding[]{b.destino1, b.destino2, b.destino3, b.destino4, b.destino5};
        this.circulos = new GradientDrawable[destinos.length];
        for (int id : sinBarra) this.sinBarra.add(id);
    }

    // sinBarra: pantallas donde la barra se oculta (Conversación, Escanear QR)
    public static NavegacionInferior configurar(LayoutNavInferiorBinding b, NavController nav,
                                                Pestana[] pestanas, @IdRes int... sinBarra) {
        NavegacionInferior n = new NavegacionInferior(b, nav, pestanas, sinBarra);
        n.armar();
        return n;
    }

    // Cambia de pestaña desde un acceso directo del Inicio, igual que al tocar la barra (UX-A4);
    // con argumentos la pestaña se abre de nuevo en lugar de restaurar su estado
    public static void irAPestana(NavController nav, @IdRes int raiz, @Nullable Bundle args) {
        NavOptions opciones = new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setRestoreState(args == null)
                .setPopUpTo(nav.getGraph().getStartDestinationId(), false, true)
                .build();
        nav.navigate(raiz, args, opciones);
    }

    // Punto de 8 dp en color de error sobre el destino Chat (UX-D6)
    public void mostrarPunto(int indice, boolean visible) {
        destinos[indice].punto.setVisibility(visible ? View.VISIBLE : View.GONE);
        destinos[indice].columna.setContentDescription(visible
                ? ctx.getString(pestanas[indice].etiqueta) + ", " + ctx.getString(R.string.cd_mensajes_sin_leer)
                : null);
    }

    private void armar() {
        for (int i = 0; i < destinos.length; i++) {
            ItemNavBinding d = destinos[i];
            Pestana p = pestanas[i];
            d.icono.setImageResource(p.icono);
            d.etiqueta.setText(p.etiqueta);

            GradientDrawable circulo = new GradientDrawable();
            circulo.setShape(GradientDrawable.OVAL);
            circulo.setColor(ContextCompat.getColor(ctx, R.color.nav_circle_inactive));
            d.circulo.setBackground(circulo);
            circulos[i] = circulo;
            pintar(i, false, 1f);

            final int indice = i;
            d.columna.setOnClickListener(v -> alTocar(indice));
        }

        nav.addOnDestinationChangedListener((c, destino, args) -> {
            int id = destino.getId();
            ocultaPorPantalla = sinBarra.contains(id);
            actualizarVisibilidad();
            // Una pantalla interna que también cuelga de la pestaña activa la deja resaltada (UX-A3)
            if (activa >= 0 && perteneceA(activa, id)) return;
            int pestana = pestanaDe(id);
            if (pestana >= 0) seleccionar(pestana);
        });

        // Margen inferior sobre la barra de gestos y ocultar con el teclado abierto
        final int margen = ctx.getResources().getDimensionPixelSize(R.dimen.nav_margen);
        View raiz = b.getRoot();
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.bottomMargin = margen + barras.bottom;
            v.setLayoutParams(lp);
            tecladoAbierto = insets.isVisible(WindowInsetsCompat.Type.ime());
            actualizarVisibilidad();
            return insets;
        });
        ViewCompat.requestApplyInsets(raiz);
    }

    private boolean perteneceA(int indice, @IdRes int id) {
        if (pestanas[indice].raiz == id) return true;
        for (int interna : pestanas[indice].internas) if (interna == id) return true;
        return false;
    }

    private int pestanaDe(@IdRes int id) {
        for (int i = 0; i < pestanas.length; i++) {
            if (pestanas[i].raiz == id) return i;
            for (int interna : pestanas[i].internas) if (interna == id) return i;
        }
        return -1;
    }

    // Tocar el destino activo regresa a su pantalla principal; otro destino conserva su estado
    private void alTocar(int indice) {
        int raiz = pestanas[indice].raiz;
        if (indice == activa) {
            if (nav.getCurrentDestination() != null && nav.getCurrentDestination().getId() != raiz) {
                nav.popBackStack(raiz, false);
            }
            return;
        }
        // Se marca antes de navegar porque la pestaña puede restaurarse en una pantalla interna compartida
        seleccionar(indice);
        irAPestana(nav, raiz, null);
    }

    private void seleccionar(int indice) {
        if (indice == activa) return;
        int anterior = activa;
        activa = indice;
        boolean animar = anterior >= 0 && !ThemePreferenceManager.animacionesReducidas(ctx);
        for (int i = 0; i < destinos.length; i++) {
            boolean activo = i == indice;
            destinos[i].columna.setSelected(activo);
            if (i == anterior || activo) animarA(i, activo, animar);
        }
    }

    private void animarA(int i, boolean activo, boolean animar) {
        if (!animar) {
            pintar(i, activo, 1f);
            return;
        }
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f).setDuration(DURACION_COLOR_MS);
        a.addUpdateListener(an -> pintar(i, activo, (float) an.getAnimatedValue()));
        a.start();
    }

    // Mezcla los colores de inactivo a activo (o al revés) según la fracción
    private void pintar(int i, boolean activo, float fraccion) {
        ArgbEvaluator ev = new ArgbEvaluator();
        int circIn = ContextCompat.getColor(ctx, R.color.nav_circle_inactive);
        int circAc = ContextCompat.getColor(ctx, R.color.nav_circle_active);
        int iconIn = ContextCompat.getColor(ctx, R.color.nav_icon_inactive);
        int iconAc = ContextCompat.getColor(ctx, R.color.nav_icon_active);
        int etqIn = ContextCompat.getColor(ctx, R.color.nav_label);
        int etqAc = ContextCompat.getColor(ctx, R.color.nav_label_active);
        float f = activo ? fraccion : 1f - fraccion;

        circulos[i].setColor((int) ev.evaluate(f, circIn, circAc));
        destinos[i].icono.setImageTintList(ColorStateList.valueOf((int) ev.evaluate(f, iconIn, iconAc)));
        destinos[i].etiqueta.setTextColor((int) ev.evaluate(f, etqIn, etqAc));
    }

    private void actualizarVisibilidad() {
        b.getRoot().setVisibility(ocultaPorPantalla || tecladoAbierto ? View.GONE : View.VISIBLE);
    }
}
