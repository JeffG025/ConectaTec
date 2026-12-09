package com.conectatec.ui.common.ajustes;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAjustesBinding;
import com.conectatec.databinding.ItemAjusteBinding;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.PerfilComun;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// COM-01 Ajustes: Apariencia y un interruptor por tipo de notificación (UX-B1, UX-E2, UX-E3).
@AndroidEntryPoint
public class AjustesFragment extends Fragment {

    private static final String PREFS = "notificaciones";
    // Clave, título y descripción de cada tipo; la aprobación de cuenta y el cambio de rol siempre se notifican
    private static final Object[][] TIPOS = {
            {"tareas", R.string.notif_tareas, R.string.notif_tareas_desc},
            {"recordatorios", R.string.notif_recordatorios, R.string.notif_recordatorios_desc},
            {"calificaciones", R.string.notif_calificaciones, R.string.notif_calificaciones_desc},
            {"mensajes", R.string.notif_mensajes, R.string.notif_mensajes_desc},
            {"avisos", R.string.notif_avisos, R.string.notif_avisos_desc}};

    private FragmentAjustesBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAjustesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.interno(binding.encabezado, getString(R.string.ajustes_titulo), getString(R.string.nav_perfil),
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollAjustes);
        PerfilComun.configurarApariencia(binding.filaTema, binding.filaAnimaciones);

        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        // El Docente solo recibe Mensajes; el Alumno, los cinco tipos (UX-E2)
        boolean docente = "DOCENTE".equals(Sesion.manager(requireContext()).getRol());
        List<Object[]> tipos = new ArrayList<>();
        for (Object[] tipo : TIPOS) if (!docente || "mensajes".equals(tipo[0])) tipos.add(tipo);
        for (int i = 0; i < tipos.size(); i++) {
            Object[] tipo = tipos.get(i);
            String clave = (String) tipo[0];
            ItemAjusteBinding fila = ItemAjusteBinding.inflate(getLayoutInflater(), binding.contenedorNotificaciones, false);
            PerfilComun.fila(fila, R.drawable.ic_notifications, getString((int) tipo[1]), getString((int) tipo[2]));
            fila.interruptor.setVisibility(View.VISIBLE);
            fila.interruptor.setChecked(prefs.getBoolean(clave, true));
            fila.interruptor.setContentDescription(getString((int) tipo[1]));
            // TODO: llamar a NotificacionesService.guardarPreferencia(clave, activo); si falla, regresar el interruptor
            //  y mostrar «No se pudo guardar. Intenta de nuevo»
            fila.interruptor.setOnCheckedChangeListener((v, activo) -> prefs.edit().putBoolean(clave, activo).apply());
            fila.filaAjuste.setOnClickListener(v -> fila.interruptor.toggle());
            binding.contenedorNotificaciones.addView(fila.getRoot());
            if (i < tipos.size() - 1) {
                View divisor = new View(requireContext());
                divisor.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                        getResources().getDimensionPixelSize(R.dimen.borde_tipo_tarea) / 4));
                divisor.setBackgroundResource(R.color.colorDivider);
                binding.contenedorNotificaciones.addView(divisor);
            }
        }

        // «Sonido y vibración» abre los ajustes de notificaciones de la app; antes de Android 8 no existen y se abre su ficha
        binding.btnSonido.setOnClickListener(v -> {
            String paquete = requireContext().getPackageName();
            Intent intent = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    ? new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, paquete)
                    : new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", paquete, null));
            startActivity(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
