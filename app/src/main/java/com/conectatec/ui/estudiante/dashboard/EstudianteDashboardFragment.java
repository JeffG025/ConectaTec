package com.conectatec.ui.estudiante.dashboard;

import com.conectatec.ui.common.componentes.Esqueleto;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.data.model.ResumenEstudiante;
import com.conectatec.data.model.TareaEstudiante;
import com.conectatec.databinding.FragmentEstudianteDashboardBinding;
import com.conectatec.databinding.ItemProximaBinding;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Indicadores;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.NavegacionInferior;
import com.conectatec.ui.estudiante.TareaAlumno;

import dagger.hilt.android.AndroidEntryPoint;

// EST-01 Inicio del Alumno: las 3 tareas más cercanas y accesos a sus grupos; sin gráficas (UX-A4).
@AndroidEntryPoint
public class EstudianteDashboardFragment extends Fragment {

    private static final int PROXIMAS = 3;

    private FragmentEstudianteDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NavController nav = Navigation.findNavController(view);
        String nombre = Sesion.manager(requireContext()).getNombre();
        if (nombre == null) nombre = "Ana López Ruiz";

        Encabezado.principal(binding.encabezado, getString(R.string.nav_inicio),
                getString(R.string.adm_hola, nombre.trim().split("\\s+")[0]));
        Encabezado.avatar(binding.encabezado, nombre,
                v -> NavegacionInferior.irAPestana(nav, R.id.estudiantePerfilFragment, null));
        Margenes.sobreNavegacion(binding.scrollInicio);
        Indicadores.primaria(binding.indUnirme, R.drawable.ic_qr, R.string.accion_unirme_grupo,
                v -> nav.navigate(R.id.action_dashboard_to_escanear_qr));

        EstudianteDashboardViewModel viewModel = new ViewModelProvider(this).get(EstudianteDashboardViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.latido(binding.scrollInicio, s instanceof UiState.Loading);
            if (s instanceof UiState.Success) mostrar(nav, ((UiState.Success<ResumenEstudiante>) s).data);
        });
        viewModel.cargarDatos();
    }

    private void mostrar(NavController nav, ResumenEstudiante r) {
        if (binding == null) return;
        Indicadores.numero(binding.indGrupos, R.drawable.ic_school, r.totalGrupos, R.string.est_mis_grupos,
                v -> NavegacionInferior.irAPestana(nav, R.id.estudianteGruposFragment, null));

        binding.contenedorProximas.removeAllViews();
        int n = Math.min(PROXIMAS, r.proximasTareas.size());
        if (n == 0) {
            TextView vacio = new TextView(requireContext());
            vacio.setText(R.string.est_sin_proximas);
            vacio.setTextAppearance(R.style.TextAppearance_ConectaTec_CuerpoSecundario);
            int relleno = getResources().getDimensionPixelSize(R.dimen.relleno_tarjeta);
            vacio.setPadding(relleno, relleno / 2, relleno, relleno / 2);
            binding.contenedorProximas.addView(vacio);
        }
        for (int i = 0; i < n; i++) {
            TareaEstudiante t = r.proximasTareas.get(i);
            ItemProximaBinding fila = ItemProximaBinding.inflate(getLayoutInflater(), binding.contenedorProximas, false);
            fila.ivTipo.setImageResource(EstilosChip.iconoTipo(t.tipo));
            fila.ivTipo.setImageTintList(ColorStateList.valueOf(EstilosChip.colorTipo(requireContext(), t.tipo)));
            fila.tvTitulo.setText(t.titulo);
            fila.tvGrupo.setText(t.nombreGrupo);

            // Con 3 días o menos se muestran los días restantes en color de advertencia
            Integer dias = TareaAlumno.diasHasta(t.fechaVence);
            boolean cerca = dias != null && dias >= 0 && dias <= 3;
            fila.tvCuando.setText(cerca ? TareaAlumno.textoDias(requireContext(), dias)
                    : t.fechaVence.length() >= 5 ? t.fechaVence.substring(0, 5) : t.fechaVence);
            fila.tvCuando.setTextColor(ContextCompat.getColor(requireContext(),
                    cerca ? R.color.colorWarning : R.color.colorOnSurfaceVariant));
            fila.filaProxima.setContentDescription(t.titulo + ", " + t.nombreGrupo + ", " + fila.tvCuando.getText());
            fila.filaProxima.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putInt("tareaId", t.id);
                nav.navigate(R.id.action_dashboard_to_tarea_detalle, args);
            });
            binding.contenedorProximas.addView(fila.getRoot());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
