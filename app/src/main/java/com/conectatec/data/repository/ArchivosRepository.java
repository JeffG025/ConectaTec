package com.conectatec.data.repository;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;

import com.conectatec.data.model.Adjunto;
import com.conectatec.data.network.ApiService;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import okhttp3.MediaType;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;

/** Sube y descarga archivos (máximo 4 MB). Llamar fuera del hilo principal. */
@Singleton
public class ArchivosRepository {

    private final ApiService api;
    private final Context contexto;

    @Inject
    public ArchivosRepository(ApiService api, @ApplicationContext Context contexto) {
        this.api = api;
        this.contexto = contexto;
    }

    public Adjunto subir(Uri uri) throws Exception {
        ContentResolver cr = contexto.getContentResolver();
        String nombre = "foto.jpg";
        try (Cursor c = cr.query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst() && c.getString(0) != null) nombre = c.getString(0);
        } catch (Exception ignorada) {
            // Se queda con el nombre por defecto
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream in = cr.openInputStream(uri)) {
            if (in == null) throw new IOException("No se pudo leer el archivo");
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) bytes.write(buffer, 0, n);
        }
        RequestBody cuerpo = RequestBody.create(bytes.toByteArray(), MediaType.parse("application/octet-stream"));
        return Respuesta.de(api.subirArchivo(nombre, cuerpo));
    }

    /** Guarda el archivo en la caché y lo devuelve. */
    public File descargar(Adjunto a) throws Exception {
        File carpeta = new File(contexto.getCacheDir(), "descargas");
        if (!carpeta.exists() && !carpeta.mkdirs()) throw new IOException("Sin espacio para descargar");
        File destino = new File(carpeta, a.id + "_" + a.nombre.replaceAll("[^A-Za-z0-9._-]", "_"));
        try (ResponseBody cuerpo = Respuesta.de(api.bajarArchivo(a.id));
             InputStream in = cuerpo.byteStream();
             FileOutputStream out = new FileOutputStream(destino)) {
            byte[] buffer = new byte[8192];
            int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
        }
        return destino;
    }
}
