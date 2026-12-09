package com.conectatec.ui.docente.dashboard;

import com.conectatec.ui.common.componentes.Esqueleto;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.data.model.DashboardResumen;
import com.conectatec.databinding.FragmentDocenteDashboardBinding;
import com.conectatec.ui.common.Sesion;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.DonaGrafica;
import com.conectatec.ui.common.componentes.DonaGrafica.Grafica;
import com.conectatec.ui.common.componentes.DonaGrafica.Segmento;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.Indicadores;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.NavegacionInferior;

import java.util.Arrays;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-01 Inicio del Docente: accesos directos y gráficas (UX-A4, UX-C6).
@AndroidEntryPoint
public class DocenteDashboardFragment extends Fragment {

    private FragmentDocenteDashboardBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        NavController nav = Navigation.findNavController(view);
        String nombre = Sesion.manager(requireContext()).getNombre();
        if (nombre == null) nombre = "Carlos Bautista";

        Encabezado.principal(binding.encabezado, getString(R.string.nav_inicio),
                getString(R.string.adm_hola, "Prof. " + nombre));
        Encabezado.avatar(binding.encabezado, nombre,
                v -> NavegacionInferior.irAPestana(nav, R.id.docentePerfilFragment, null));
        Margenes.sobreNavegacion(binding.scrollInicio);

        // Nueva tarea abre Crear tarea con selectores de grupo y bloque
        Indicadores.primaria(binding.indNuevaTarea, R.drawable.ic_agregar, R.string.doc_ind_nueva_tarea,
                v -> nav.navigate(R.id.action_dashboard_to_crear_tarea));

        DocenteDashboardViewModel viewModel = new ViewModelProvider(this).get(DocenteDashboardViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), estado -> {
            Esqueleto.latido(binding.scrollInicio, estado instanceof UiState.Loading);
            if (estado instanceof UiState.Success) mostrar(nav, ((UiState.Success<DashboardResumen>) estado).data);
        });
        viewModel.cargarDatos();
    }

    private void mostrar(NavController nav, DashboardResumen r) {
        if (binding == null) return;
        Indicadores.numero(binding.indGrupos, R.drawable.ic_school, r.gruposActivos, R.string.doc_ind_grupos,
                v -> NavegacionInferior.irAPestana(nav, R.id.docenteGruposFragment, null));
        Indicadores.numero(binding.indAlumnos, R.drawable.ic_users, r.alumnosTotales, R.string.doc_ind_alumnos,
                v -> NavegacionInferior.irAPestana(nav, R.id.docenteGruposFragment, null));
        Indicadores.numero(binding.indPorCalificar, R.drawable.ic_calificar, r.porCalificar, R.string.doc_ind_por_calificar,
                v -> nav.navigate(R.id.action_dashboard_to_por_calificar));

        int[] t = r.tareasPorTipo, e = r.entregasPorEstado, c = r.calificacionesPorRango;
        DonaGrafica.carrusel(binding.carruselGraficas, binding.puntosCarrusel, Arrays.asList(
                new Grafica(getString(R.string.graf_tareas_tipo), Arrays.asList(
                        new Segmento(getString(R.string.tipo_tarea), t[0], R.color.colorTipoTarea),
                        new Segmento(getString(R.string.tipo_trabajo), t[1], R.color.colorTipoTrabajo),
                        new Segmento(getString(R.string.tipo_examen), t[2], R.color.colorTipoExamen),
                        new Segmento(getString(R.string.tipo_proyecto), t[3], R.color.colorTipoProyecto))),
                new Grafica(getString(R.string.graf_estado_entregas), Arrays.asList(
                        new Segmento(getString(R.string.graf_calificadas), e[0], R.color.colorEstadoCompletada),
                        new Segmento(getString(R.string.graf_entregadas), e[1], R.color.colorEstadoEnCurso),
                        new Segmento(getString(R.string.graf_sin_entregar), e[2], R.color.colorEstadoVencida))),
                new Grafica(getString(R.string.graf_calificaciones), Arrays.asList(
                        new Segmento("0–59", c[0], R.color.colorCalifBaja),
                        new Segmento("60–79", c[1], R.color.colorCalifMedia),
                        new Segmento("80–89", c[2], R.color.colorCalifBuena),
                        new Segmento("90–100", c[3], R.color.colorCalifAlta)))));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
