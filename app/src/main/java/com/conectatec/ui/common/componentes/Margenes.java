package com.conectatec.ui.common.componentes;

import android.os.Build;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.conectatec.R;

// Ajusta rellenos a las barras del sistema para el modo de borde a borde.
public final class Margenes {

    private Margenes() {}

    // Reserva abajo los botones del sistema y el teclado para que ninguna pantalla quede detrás;
    // las pantallas internas ya no reciben ese espacio, solo el de la barra de estado
    public static void contenedorPantallas(View contenedor) {
        ViewCompat.setOnApplyWindowInsetsListener(contenedor, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), espacioInferior(insets));
            return new WindowInsetsCompat.Builder(insets)
                    .setInsets(WindowInsetsCompat.Type.systemBars(),
                            Insets.of(barras.left, barras.top, barras.right, 0))
                    .setInsets(WindowInsetsCompat.Type.ime(), Insets.NONE)
                    .build();
        });
        ViewCompat.requestApplyInsets(contenedor);
    }

    // Botones del sistema o teclado; antes de Android 11, adjustResize ya encoge la ventana hasta el teclado
    private static int espacioInferior(WindowInsetsCompat insets) {
        int barras = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Math.max(barras, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom);
        }
        return insets.isVisible(WindowInsetsCompat.Type.ime()) ? 0 : barras;
    }

    // Pantalla completa sin barra de navegación (acceso y registro): barra de estado arriba y sistema o teclado abajo
    public static void pantallaCompleta(View vista) {
        final int arriba = vista.getPaddingTop();
        final int abajo = vista.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(vista, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), arriba + barras.top, v.getPaddingRight(), abajo + espacioInferior(insets));
            return insets;
        });
        ViewCompat.requestApplyInsets(vista);
    }

    // Suma la altura de la barra de estado al relleno superior de la vista
    public static void bajoBarraEstado(View vista) {
        // El relleno original se guarda la primera vez para no sumar la barra dos veces si se vuelve a llamar
        Object guardado = vista.getTag(R.id.relleno_original);
        if (guardado == null) vista.setTag(R.id.relleno_original, vista.getPaddingTop());
        final int arriba = guardado == null ? vista.getPaddingTop() : (int) guardado;
        ViewCompat.setOnApplyWindowInsetsListener(vista, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), arriba + barras.top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(vista);
    }

    // Deja espacio al final de una lista para que la barra de navegación no tape el último elemento (UX-A1)
    public static void sobreNavegacion(View lista) {
        final int base = lista.getResources().getDimensionPixelSize(R.dimen.espacio_bajo_nav);
        ViewCompat.setOnApplyWindowInsetsListener(lista, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), base + barras.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(lista);
    }

    // Suma la barra de gestos del sistema al relleno inferior (pantallas sin barra de navegación)
    public static void sobreBarraSistema(View vista) {
        final int abajo = vista.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(vista, (v, insets) -> {
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), abajo + espacioInferior(insets));
            return insets;
        });
        ViewCompat.requestApplyInsets(vista);
    }
}
