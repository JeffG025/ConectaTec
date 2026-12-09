package com.conectatec.ui.common;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.conectatec.data.model.Adjunto;
import com.conectatec.data.repository.ArchivosRepository;
import com.conectatec.ui.common.componentes.Avisos;

import java.io.File;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Descarga un archivo del servidor y lo abre con la aplicación del teléfono. */
public final class Descargas {

    private static final ExecutorService FONDO = Executors.newCachedThreadPool();

    private Descargas() {}

    public static void abrir(Fragment f, ArchivosRepository repo, Adjunto a) {
        View raiz = f.getView();
        if (raiz != null) Avisos.mostrar(raiz, "Descargando " + a.nombre + "…");
        FONDO.execute(() -> {
            File archivo = null;
            String error = null;
            try {
                archivo = repo.descargar(a);
            } catch (java.io.IOException e) {
                error = "Sin conexión con el servidor";
            } catch (Exception e) {
                error = e.getMessage();
            }
            File listo = archivo;
            String mensaje = error;
            if (raiz == null) return;
            raiz.post(() -> {
                if (f.getView() == null) return;
                if (listo == null) {
                    Avisos.mostrar(f.requireView(), mensaje);
                    return;
                }
                Uri uri = FileProvider.getUriForFile(f.requireContext(),
                        f.requireContext().getPackageName() + ".fileprovider", listo);
                Intent intent = new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(uri, tipo(a.extension))
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    f.startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Avisos.mostrar(f.requireView(), "No hay una aplicación para abrir ." + a.extension);
                }
            });
        });
    }

    private static String tipo(String extension) {
        switch (extension == null ? "" : extension.toLowerCase(Locale.ROOT)) {
            case "pdf": return "application/pdf";
            case "jpg": case "jpeg": return "image/jpeg";
            case "png": return "image/png";
            case "docx": return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xlsx": return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "pptx": return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            case "zip": return "application/zip";
            default: return "*/*";
        }
    }
}
