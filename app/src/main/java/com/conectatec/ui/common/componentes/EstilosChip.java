package com.conectatec.ui.common.componentes;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.conectatec.R;

import java.util.Locale;

// Colores, textos e íconos de estados (UX-B5), roles (UX-B6) y tipos de tarea (UX-B7).
public final class EstilosChip {

    private EstilosChip() {}

    // Acepta "EN_CURSO", "En curso" o "en curso"
    private static String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT).replace(' ', '_');
    }

    // Chip relleno de estado: el texto siempre se escribe, nunca solo el color
    public static void estado(TextView chip, String estado) {
        @ColorRes int color;
        @StringRes int texto;
        switch (normalizar(estado)) {
            case "COMPLETADA":   color = R.color.colorEstadoCompletada; texto = R.string.estado_completada; break;
            case "CALIFICADA":   color = R.color.colorEstadoCompletada; texto = R.string.estado_calificada; break;
            case "ACTIVO":       color = R.color.colorEstadoCompletada; texto = R.string.estado_activo; break;
            case "VENCIDA":      color = R.color.colorEstadoVencida;    texto = R.string.estado_vencida; break;
            case "SIN_ENTREGAR": color = R.color.colorEstadoVencida;    texto = R.string.estado_sin_entregar; break;
            case "PENDIENTE":    color = R.color.colorEstadoPendiente;  texto = R.string.estado_pendiente; break;
            case "ENTREGADA":    color = R.color.colorEstadoEnCurso;    texto = R.string.estado_entregada; break;
            case "INACTIVO":     color = R.color.colorEstadoInactivo;   texto = R.string.estado_inactivo; break;
            default:             color = R.color.colorEstadoEnCurso;    texto = R.string.estado_en_curso; break;
        }
        chip.setText(texto);
        chip.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(chip.getContext(), color)));
    }

    // Chip delineado de rol: borde y texto del color del rol
    public static void rol(TextView chip, String rol) {
        @ColorRes int color;
        @StringRes int texto;
        switch (normalizar(rol)) {
            case "ADMIN":
            case "ADMINISTRATIVO": color = R.color.colorRolAdmin;      texto = R.string.rol_admin; break;
            case "DOCENTE":        color = R.color.colorRolDocente;    texto = R.string.rol_docente; break;
            case "ESTUDIANTE":
            case "ALUMNO":         color = R.color.colorRolEstudiante; texto = R.string.rol_estudiante; break;
            default:               color = R.color.colorRolPendiente;  texto = R.string.rol_pendiente; break;
        }
        int c = ContextCompat.getColor(chip.getContext(), color);
        chip.setText(texto);
        chip.setTextColor(c);
        chip.setBackgroundTintList(ColorStateList.valueOf(c));
    }

    @ColorInt
    public static int colorTipo(Context context, String tipo) {
        @ColorRes int color;
        switch (normalizar(tipo)) {
            case "TRABAJO":  color = R.color.colorTipoTrabajo; break;
            case "EXAMEN":   color = R.color.colorTipoExamen; break;
            case "PROYECTO": color = R.color.colorTipoProyecto; break;
            default:         color = R.color.colorTipoTarea; break;
        }
        return ContextCompat.getColor(context, color);
    }

    @DrawableRes
    public static int iconoTipo(String tipo) {
        switch (normalizar(tipo)) {
            case "TRABAJO":  return R.drawable.ic_trabajo;
            case "EXAMEN":   return R.drawable.ic_examen;
            case "PROYECTO": return R.drawable.ic_proyecto;
            default:         return R.drawable.ic_tarea;
        }
    }

    @StringRes
    public static int nombreTipo(String tipo) {
        switch (normalizar(tipo)) {
            case "TRABAJO":  return R.string.tipo_trabajo;
            case "EXAMEN":   return R.string.tipo_examen;
            case "PROYECTO": return R.string.tipo_proyecto;
            default:         return R.string.tipo_tarea;
        }
    }
}
