package com.conectatec.ui.admin.actividades;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAdminActividadDetalleBinding;
import com.conectatec.databinding.ItemChipConteoBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Actividad;
import com.conectatec.ui.admin.DatosPruebaAdmin.Grupo;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.FilasDatos;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.TarjetaTarea;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-11 Detalle de actividad: datos de la tarea y progreso de entregas por estado (UX-A3, UX-B5).
@AndroidEntryPoint
public class AdminActividadDetalleFragment extends Fragment {

    private FragmentAdminActividadDetalleBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminActividadDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Actividad a = DatosPruebaAdmin.actividad(getArguments() == null ? 0 : getArguments().getInt("actividadId"));
        if (a == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }
        Grupo g = DatosPruebaAdmin.grupo(a.grupoId);
        int alumnos = g == null ? 0 : g.alumnos.size();

        Encabezado.interno(binding.encabezado, a.titulo, g == null ? getString(R.string.nav_actividades)
                        : getString(R.string.adm_grupo_docente, getString(R.string.nav_actividades), g.nombre),
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollActividad);

        TarjetaTarea.enlazar(binding.tarjeta, a.tipo, a.titulo, AdminActividadesFragment.fecha(this, a),
                a.estado, -1, 0, null);
        TarjetaTarea.subtitulo(binding.tarjeta, g == null ? null : g.materia);
        binding.tarjeta.tarjetaTarea.setClickable(false);

        FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_docente),
                g == null ? "—" : DatosPruebaAdmin.docenteDe(g));
        FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_bloque), a.bloque);
        FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_publicada_el), a.publicada);
        FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_calificacion_max),
                getString(R.string.adm_puntos, a.calificacionMax));

        binding.barraAvance.setMax(Math.max(alumnos, 1));
        binding.barraAvance.setProgress(a.entregadas());
        binding.tvAvance.setText(getString(R.string.fmt_entregas_de, a.entregadas(), alumnos));
        conteo("CALIFICADA", a.calificadas);
        conteo("ENTREGADA", a.entregadasSinCalificar);
        conteo("SIN_ENTREGAR", Math.max(alumnos - a.entregadas(), 0));
    }

    private void conteo(String estado, int cantidad) {
        ItemChipConteoBinding fila = ItemChipConteoBinding.inflate(getLayoutInflater(), binding.contenedorAvance, false);
        EstilosChip.estado(fila.chipEstado, estado);
        fila.tvConteo.setText(String.valueOf(cantidad));
        fila.filaConteo.setContentDescription(fila.chipEstado.getText() + ": " + cantidad);
        binding.contenedorAvance.addView(fila.getRoot());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
