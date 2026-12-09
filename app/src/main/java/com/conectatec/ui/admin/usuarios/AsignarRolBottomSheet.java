package com.conectatec.ui.admin.usuarios;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;

import androidx.core.content.ContextCompat;

import com.conectatec.R;
import com.conectatec.databinding.BottomSheetAsignarRolBinding;
import com.conectatec.databinding.ItemOpcionHojaBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin.Usuario;
import com.conectatec.ui.common.componentes.Dialogos;
import com.google.android.material.bottomsheet.BottomSheetDialog;

// ADM-05: hoja para cambiar el rol; Guardar pide confirmar «¿Cambiar el rol de…?» (UX-A7, UX-B14).
public final class AsignarRolBottomSheet {

    public interface AlGuardar {
        void alGuardar(String rolNuevo);
    }

    static final String[] ROLES = {"PENDIENTE", "ADMIN", "DOCENTE", "ESTUDIANTE"};
    private static final int[] ICONOS = {R.drawable.ic_reloj, R.drawable.ic_escudo, R.drawable.ic_school, R.drawable.ic_perfil};

    private AsignarRolBottomSheet() {}

    public static String nombreRol(Context ctx, String rol) {
        switch (rol) {
            case "ADMIN":      return ctx.getString(R.string.adm_rol_administrativo);
            case "DOCENTE":    return ctx.getString(R.string.rol_docente);
            case "ESTUDIANTE": return ctx.getString(R.string.rol_estudiante);
            default:           return ctx.getString(R.string.rol_pendiente);
        }
    }

    public static void mostrar(Context ctx, Usuario usuario, AlGuardar listener) {
        BottomSheetDialog hoja = new BottomSheetDialog(ctx);
        LayoutInflater inflater = LayoutInflater.from(ctx);
        BottomSheetAsignarRolBinding b = BottomSheetAsignarRolBinding.inflate(inflater);
        b.tvTituloRol.setText(ctx.getString(R.string.adm_cambiar_rol_de, usuario.nombre));

        ItemOpcionHojaBinding[] filas = new ItemOpcionHojaBinding[ROLES.length];
        String[] elegido = {usuario.rol};
        int colorIcono = ContextCompat.getColor(ctx, R.color.colorOnSurface);
        for (int i = 0; i < ROLES.length; i++) {
            ItemOpcionHojaBinding fila = ItemOpcionHojaBinding.inflate(inflater, b.contenedorRoles, false);
            fila.ivOpcion.setImageResource(ICONOS[i]);
            fila.ivOpcion.setImageTintList(ColorStateList.valueOf(colorIcono));
            fila.tvOpcion.setText(nombreRol(ctx, ROLES[i]));
            fila.radioOpcion.setVisibility(android.view.View.VISIBLE);
            fila.radioOpcion.setChecked(ROLES[i].equals(usuario.rol));
            final String rol = ROLES[i];
            fila.filaOpcion.setOnClickListener(v -> {
                elegido[0] = rol;
                for (int j = 0; j < filas.length; j++) filas[j].radioOpcion.setChecked(ROLES[j].equals(rol));
                // Guardar solo tiene sentido si el rol cambia
                b.btnGuardarRol.setEnabled(!rol.equals(usuario.rol));
            });
            filas[i] = fila;
            b.contenedorRoles.addView(fila.getRoot());
        }

        b.btnGuardarRol.setOnClickListener(v -> {
            hoja.dismiss();
            Dialogos.confirmar(ctx,
                    ctx.getString(R.string.dlg_cambiar_rol_titulo, usuario.nombre),
                    ctx.getString(R.string.dlg_cambiar_rol_texto, nombreRol(ctx, usuario.rol), nombreRol(ctx, elegido[0])),
                    ctx.getString(R.string.dlg_cambiar_rol_ok), false,
                    () -> listener.alGuardar(elegido[0]));
        });

        hoja.setContentView(b.getRoot());
        hoja.show();
    }
}
