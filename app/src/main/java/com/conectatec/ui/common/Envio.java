package com.conectatec.ui.common;

import com.conectatec.ui.common.componentes.Avisos;

import android.view.View;

import androidx.fragment.app.Fragment;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Manda un formulario al servidor: bloquea el botón y avisa el resultado. */
public final class Envio {

    private static final ExecutorService FONDO = Executors.newSingleThreadExecutor();

    public interface Accion {
        void ejecutar() throws Exception;
    }

    private Envio() {}

    public static void enviar(Fragment f, View boton, Accion accion, Runnable alTerminar) {
        if (boton != null) boton.setEnabled(false);
        FONDO.execute(() -> {
            String error = null;
            try {
                accion.ejecutar();
            } catch (java.io.IOException e) {
                error = "Sin conexión con el servidor";
            } catch (Exception e) {
                error = e.getMessage();
            }
            String mensaje = error;
            f.requireView().post(() -> {
                if (f.getView() == null) return;
                if (boton != null) boton.setEnabled(true);
                if (mensaje == null) alTerminar.run();
                else Avisos.mostrar(f.requireView(), mensaje);
            });
        });
    }
}
