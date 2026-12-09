package com.conectatec.ui.admin;

import android.content.Context;

import androidx.fragment.app.Fragment;

import com.conectatec.data.repository.Respuesta;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.componentes.Avisos;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Carga lo del administrador desde el servidor en las listas que usan sus pantallas. */
public final class AdminDatos {

    public static class Resumen {
        public List<DatosPruebaAdmin.Usuario> usuarios;
        public List<DatosPruebaAdmin.Grupo> grupos;
        public List<DatosPruebaAdmin.Actividad> actividades;
        public int[] calificacionesPorRango;
        public List<AlumnoGrupo> resumenes;
    }

    public static class AlumnoGrupo {
        public int alumnoId;
        public int grupoId;
        public int entregadas;
        public int total;
        public int calificadas;
    }

    private static final ExecutorService FONDO = Executors.newSingleThreadExecutor();

    /** Falso hasta la primera carga y después de cerrar sesión. */
    public static volatile boolean cargado;

    private AdminDatos() {}

    /** Pide el resumen y, ya en el hilo principal, ejecuta «alTerminar» para volver a pintar. */
    public static void refrescar(Fragment f, Runnable alTerminar) {
        Context ctx = f.requireContext().getApplicationContext();
        FONDO.execute(() -> {
            String error = null;
            try {
                reemplazar(Respuesta.de(Sesion.api(ctx).resumenAdmin()));
            } catch (java.io.IOException e) {
                error = "Sin conexión con el servidor";
            } catch (Exception e) {
                error = e.getMessage();
            }
            String mensaje = error;
            android.view.View raiz = f.getView();
            if (raiz == null) return;
            raiz.post(() -> {
                if (f.getView() == null) return;
                if (mensaje != null) Avisos.mostrar(f.requireView(), mensaje);
                alTerminar.run();
            });
        });
    }

    private static synchronized void reemplazar(Resumen r) {
        DatosPruebaAdmin.USUARIOS.clear();
        DatosPruebaAdmin.USUARIOS.addAll(r.usuarios);
        DatosPruebaAdmin.GRUPOS.clear();
        DatosPruebaAdmin.GRUPOS.addAll(r.grupos);
        DatosPruebaAdmin.ACTIVIDADES.clear();
        DatosPruebaAdmin.ACTIVIDADES.addAll(r.actividades);
        System.arraycopy(r.calificacionesPorRango, 0, DatosPruebaAdmin.CALIFICACIONES_POR_RANGO, 0, 4);
        Map<String, int[]> mapa = new HashMap<>();
        for (AlumnoGrupo a : r.resumenes) mapa.put(a.alumnoId + ":" + a.grupoId, new int[]{a.entregadas, a.total, a.calificadas});
        DatosPruebaAdmin.RESUMENES.clear();
        DatosPruebaAdmin.RESUMENES.putAll(mapa);
        cargado = true;
    }

    /** Al cerrar sesión no deben quedar datos del administrador en memoria. */
    public static synchronized void limpiar() {
        cargado = false;
        DatosPruebaAdmin.USUARIOS.clear();
        DatosPruebaAdmin.GRUPOS.clear();
        DatosPruebaAdmin.ACTIVIDADES.clear();
        DatosPruebaAdmin.RESUMENES.clear();
    }

    // ---- Acciones: se hacen en el servidor y, si salen bien, se actualiza la lista local ----

    public static void cambiarRol(Context ctx, int usuarioId, String rol) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("rol", rol);
        Respuesta.de(Sesion.api(ctx).cambiarUsuario(usuarioId, body));
    }

    public static void activarUsuario(Context ctx, int usuarioId, boolean activo) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("activo", activo);
        Respuesta.de(Sesion.api(ctx).cambiarUsuario(usuarioId, body));
    }

    public static void eliminarUsuario(Context ctx, int usuarioId) throws Exception {
        Respuesta.de(Sesion.api(ctx).eliminarUsuario(usuarioId));
    }

    public static void activarGrupo(Context ctx, int grupoId, boolean activo) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("activo", activo);
        Respuesta.de(Sesion.api(ctx).cambiarGrupo(grupoId, body));
    }

    public static void eliminarGrupo(Context ctx, int grupoId) throws Exception {
        Respuesta.de(Sesion.api(ctx).eliminarGrupo(grupoId));
    }
}
