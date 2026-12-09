package com.conectatec.ui.common.componentes;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import com.conectatec.R;
import com.conectatec.databinding.ItemArchivoBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

// Lista de archivos adjuntos de tareas y entregas: hasta 5, de máximo 10 MB, en filas de 56 dp con Quitar (UX-C3).
public final class ArchivosAdjuntos {

    public static final int MAXIMO = 5;
    private static final long PESO_MAXIMO = 4L * 1024 * 1024;
    private static final List<String> EXTENSIONES = Arrays.asList("pdf", "docx", "xlsx", "pptx", "jpg", "jpeg", "png", "zip");

    public static final class Archivo {
        public final Uri uri;
        public final String nombre;
        public final String extension;
        public final long peso;

        Archivo(Uri uri, String nombre, String extension, long peso) {
            this.uri = uri;
            this.nombre = nombre;
            this.extension = extension;
            this.peso = peso;
        }
    }

    private final LinearLayout contenedor;
    private final Runnable alCambiar;
    private final List<Archivo> archivos = new ArrayList<>();

    public ArchivosAdjuntos(LinearLayout contenedor, Runnable alCambiar) {
        this.contenedor = contenedor;
        this.alCambiar = alCambiar;
    }

    public List<Archivo> lista() {
        return new ArrayList<>(archivos);
    }

    // Agrega los archivos elegidos; los que no cumplen se avisan con Snackbar
    public void agregar(List<Uri> uris) {
        Context ctx = contenedor.getContext();
        for (Uri uri : uris) {
            if (archivos.size() >= MAXIMO) {
                Avisos.mostrar(contenedor, ctx.getString(R.string.doc_archivo_maximo));
                break;
            }
            Archivo a = leer(ctx.getContentResolver(), uri);
            if (a == null || !EXTENSIONES.contains(a.extension)) {
                Avisos.mostrar(contenedor, ctx.getString(R.string.doc_archivo_formato));
            } else if (a.peso > PESO_MAXIMO) {
                Avisos.mostrar(contenedor, ctx.getString(R.string.doc_archivo_pesado));
            } else {
                archivos.add(a);
            }
        }
        dibujar();
    }

    // Archivos ya publicados (por ejemplo, los de una entrega): se muestran sin Quitar
    public static void mostrarFijo(LinearLayout contenedor, String nombre, String detalle, boolean imagen) {
        ItemArchivoBinding fila = ItemArchivoBinding.inflate(LayoutInflater.from(contenedor.getContext()), contenedor, false);
        fila.ivArchivo.setImageResource(imagen ? R.drawable.ic_galeria : R.drawable.ic_archivo);
        fila.tvNombreArchivo.setText(nombre);
        fila.tvDetalleArchivo.setText(detalle);
        fila.btnQuitar.setVisibility(View.GONE);
        contenedor.addView(fila.getRoot());
    }

    // Archivos que ya están en el servidor; al tocar uno se abre
    public static void mostrarAdjuntos(LinearLayout contenedor, java.util.List<com.conectatec.data.model.Adjunto> lista,
                                       java.util.function.Consumer<com.conectatec.data.model.Adjunto> alTocar) {
        contenedor.removeAllViews();
        if (lista == null) return;
        for (com.conectatec.data.model.Adjunto a : lista) {
            ItemArchivoBinding fila = ItemArchivoBinding.inflate(LayoutInflater.from(contenedor.getContext()), contenedor, false);
            fila.ivArchivo.setImageResource(a.imagen ? R.drawable.ic_galeria : R.drawable.ic_archivo);
            fila.tvNombreArchivo.setText(a.nombre);
            fila.tvDetalleArchivo.setText(detalle(a.extension, a.peso));
            fila.btnQuitar.setVisibility(View.GONE);
            fila.getRoot().setOnClickListener(v -> alTocar.accept(a));
            contenedor.addView(fila.getRoot());
        }
    }

    private void dibujar() {
        contenedor.removeAllViews();
        for (Archivo a : archivos) {
            ItemArchivoBinding fila = ItemArchivoBinding.inflate(LayoutInflater.from(contenedor.getContext()), contenedor, false);
            boolean imagen = a.extension.equals("jpg") || a.extension.equals("jpeg") || a.extension.equals("png");
            fila.ivArchivo.setImageResource(imagen ? R.drawable.ic_galeria : R.drawable.ic_archivo);
            fila.tvNombreArchivo.setText(a.nombre);
            fila.tvDetalleArchivo.setText(detalle(a.extension, a.peso));
            fila.btnQuitar.setVisibility(View.VISIBLE);
            fila.btnQuitar.setOnClickListener(v -> {
                archivos.remove(a);
                dibujar();
            });
            contenedor.addView(fila.getRoot());
        }
        alCambiar.run();
    }

    // «PDF · 1.2 MB»
    public static String detalle(String extension, long peso) {
        String tamano = peso >= 1024 * 1024 ? String.format(Locale.US, "%.1f MB", peso / 1048576f)
                : Math.max(1, peso / 1024) + " KB";
        return extension.toUpperCase(Locale.ROOT) + " · " + tamano;
    }

    @Nullable
    private static Archivo leer(ContentResolver cr, Uri uri) {
        String nombre = null;
        long peso = 0;
        try (Cursor c = cr.query(uri, new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                nombre = c.getString(0);
                if (!c.isNull(1)) peso = c.getLong(1);
            }
        } catch (Exception e) {
            return null;
        }
        if (nombre == null) return null;
        String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(cr.getType(uri));
        int punto = nombre.lastIndexOf('.');
        if (punto >= 0) extension = nombre.substring(punto + 1);
        return new Archivo(uri, nombre, extension == null ? "" : extension.toLowerCase(Locale.ROOT), peso);
    }
}
