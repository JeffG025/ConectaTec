package com.conectatec.data.repository;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.Nullable;

import com.conectatec.data.model.Adjunto;
import com.conectatec.data.model.FotoPerfil;
import com.conectatec.data.network.ApiService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;
import javax.inject.Singleton;

import dagger.hilt.android.qualifiers.ApplicationContext;
import okhttp3.ResponseBody;

/** Foto de perfil del usuario con sesión: se guarda una copia en caché para mostrarla sin esperar a la red. */
@Singleton
public class FotoPerfilRepository {

    private final ApiService api;
    private final ArchivosRepository archivos;
    private final Context contexto;
    private volatile boolean sincronizada;

    @Inject
    public FotoPerfilRepository(ApiService api, ArchivosRepository archivos, @ApplicationContext Context contexto) {
        this.api = api;
        this.archivos = archivos;
        this.contexto = contexto;
    }

    private File carpeta() {
        File c = new File(contexto.getCacheDir(), "foto_perfil");
        if (!c.exists()) //noinspection ResultOfMethodCallIgnored
            c.mkdirs();
        return c;
    }

    /** Copia guardada, o null. Es instantáneo: no usa la red. */
    @Nullable
    public File enCache() {
        File[] lista = carpeta().listFiles((dir, nombre) -> nombre.startsWith("foto_"));
        return lista == null || lista.length == 0 ? null : lista[0];
    }

    public boolean sincronizada() {
        return sincronizada;
    }

    /** Pregunta al servidor cuál es la foto y la descarga si no está en caché. Fuera del hilo principal. */
    @Nullable
    public File actual() throws Exception {
        FotoPerfil f = Respuesta.de(api.miFoto());
        if (f.archivoId == null) {
            limpiarCache();
            sincronizada = true;
            return null;
        }
        File destino = new File(carpeta(), "foto_" + f.archivoId + ".jpg");
        if (!destino.exists()) {
            File temporal = new File(carpeta(), "descarga.tmp");
            try (ResponseBody cuerpo = Respuesta.de(api.bajarArchivo(f.archivoId));
                 InputStream in = cuerpo.byteStream();
                 FileOutputStream out = new FileOutputStream(temporal)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            }
            limpiarCache(temporal);
            if (!temporal.renameTo(destino)) throw new IOException("No se pudo guardar la foto");
        }
        sincronizada = true;
        return destino;
    }

    /** Sube la imagen ya reducida y la deja como foto de perfil. */
    public File cambiar(File jpg) throws Exception {
        Adjunto subido = archivos.subir(Uri.fromFile(jpg));
        Map<String, Object> body = new HashMap<>();
        body.put("archivoId", subido.id);
        FotoPerfil f = Respuesta.de(api.cambiarMiFoto(body));
        File destino = new File(carpeta(), "foto_" + f.archivoId + ".jpg");
        limpiarCache();
        if (!jpg.renameTo(destino)) throw new IOException("No se pudo guardar la foto");
        sincronizada = true;
        return destino;
    }

    public void quitar() throws Exception {
        Respuesta.de(api.quitarMiFoto());
        limpiarCache();
        sincronizada = true;
    }

    /** Al cerrar sesión no debe quedar la foto de la cuenta anterior. */
    public void limpiarCache() {
        limpiarCache(null);
    }

    /** Borra la caché salvo un archivo (la descarga en curso, que se renombra después). */
    private void limpiarCache(@Nullable File conservar) {
        File[] lista = carpeta().listFiles();
        if (lista != null) for (File f : lista) {
            if (!f.equals(conservar)) //noinspection ResultOfMethodCallIgnored
                f.delete();
        }
    }

    public void olvidar() {
        limpiarCache();
        sincronizada = false;
    }
}
