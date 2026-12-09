package com.conectatec.ui.common;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import com.conectatec.data.model.Mensaje;
import com.conectatec.data.repository.ArchivosRepository;
import com.conectatec.data.repository.ChatRepository;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.ListaMensajes;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Consulta los mensajes nuevos cada pocos segundos mientras la conversación está a la vista y envía los propios. */
public final class ChatEnVivo implements DefaultLifecycleObserver {

    private static final long INTERVALO_MS = 4000;
    private static final ExecutorService FONDO = Executors.newSingleThreadExecutor();

    private final Fragment fragment;
    private final ChatRepository chat;
    private final ArchivosRepository archivos;
    private final int salaId;
    private final ListaMensajes lista;
    private final Runnable alLlegar;
    private final Handler hilo = new Handler(Looper.getMainLooper());
    private int ultimoId;
    private boolean activo;
    private boolean listo;

    private final Runnable ciclo = new Runnable() {
        @Override
        public void run() {
            if (!activo) return;
            FONDO.execute(() -> {
                try {
                    List<Mensaje> nuevos = chat.getMensajesDespues(salaId, ultimoId);
                    hilo.post(() -> aplicar(nuevos));
                } catch (Exception ignorada) {
                    // Se reintenta en el siguiente ciclo
                }
                hilo.postDelayed(ciclo, INTERVALO_MS);
            });
        }
    };

    public ChatEnVivo(Fragment fragment, ChatRepository chat, ArchivosRepository archivos, int salaId,
                      ListaMensajes lista, Runnable alLlegar) {
        this.fragment = fragment;
        this.chat = chat;
        this.archivos = archivos;
        this.salaId = salaId;
        this.lista = lista;
        this.alLlegar = alLlegar;
        fragment.getViewLifecycleOwner().getLifecycle().addObserver(this);
    }

    /** Se llama con los mensajes de la primera carga; desde aquí empieza la consulta periódica. */
    public void iniciar(List<Mensaje> primeros) {
        for (Mensaje m : primeros) ultimoId = Math.max(ultimoId, m.id);
        listo = true;
        if (activo) {
            hilo.removeCallbacks(ciclo);
            hilo.postDelayed(ciclo, INTERVALO_MS);
        }
    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {
        activo = true;
        if (listo) hilo.post(ciclo);
    }

    @Override
    public void onPause(@NonNull LifecycleOwner owner) {
        activo = false;
        hilo.removeCallbacks(ciclo);
    }

    /** Envía texto y, si hay, un archivo; el mensaje aparece cuando el servidor responde. */
    public void enviar(String texto, @Nullable Uri archivo) {
        FONDO.execute(() -> {
            String error = null;
            Mensaje enviado = null;
            try {
                List<Integer> ids = new ArrayList<>();
                if (archivo != null) ids.add(archivos.subir(archivo).id);
                enviado = chat.enviar(salaId, texto, ids);
            } catch (java.io.IOException e) {
                error = "Sin conexión con el servidor";
            } catch (Exception e) {
                error = e.getMessage();
            }
            Mensaje m = enviado;
            String mensaje = error;
            hilo.post(() -> {
                if (fragment.getView() == null) return;
                if (m != null) aplicar(java.util.Collections.singletonList(m));
                else Avisos.mostrar(fragment.requireView(), mensaje);
            });
        });
    }

    // Ignora lo que ya se mostró: el envío y la consulta pueden traer el mismo mensaje
    private void aplicar(List<Mensaje> nuevos) {
        boolean hubo = false;
        for (Mensaje m : nuevos) {
            if (m.id <= ultimoId) continue;
            lista.agregar(m);
            ultimoId = m.id;
            hubo = true;
        }
        if (hubo) alLlegar.run();
    }
}
