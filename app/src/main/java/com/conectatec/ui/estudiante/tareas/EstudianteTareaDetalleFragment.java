package com.conectatec.ui.estudiante.tareas;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.data.model.TareaEstudiante;
import com.conectatec.data.repository.EstudianteRepository;
import com.conectatec.databinding.FragmentEstudianteTareaDetalleBinding;
import com.conectatec.databinding.ItemLineaIconoBinding;
import com.conectatec.ui.common.CargaViewModel;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.ArchivosAdjuntos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.estudiante.TareaAlumno;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

// EST-07 Detalle de tarea: datos, descripción, archivos y «Entregar» fijo mientras está pendiente (UX-A3, UX-B11).
@AndroidEntryPoint
public class EstudianteTareaDetalleFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.ArchivosRepository archivosRepo;

    @Inject EstudianteRepository repositorio;

    private FragmentEstudianteTareaDetalleBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentEstudianteTareaDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @SuppressWarnings("unchecked")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int tareaId = getArguments() == null ? 0 : getArguments().getInt("tareaId");
        Encabezado.interno(binding.encabezado, "", getString(R.string.nav_tareas),
                v -> Navigation.findNavController(v).navigateUp());

        CargaViewModel<TareaEstudiante> viewModel = new ViewModelProvider(this).get(CargaViewModel.class);
        viewModel.getEstado().observe(getViewLifecycleOwner(), s -> {
            if (s instanceof UiState.Success) mostrar(((UiState.Success<TareaEstudiante>) s).data);
        });
        viewModel.cargar(() -> repositorio.getTareaDetalle(tareaId));
    }

    private void mostrar(TareaEstudiante t) {
        if (binding == null) return;
        Encabezado.interno(binding.encabezado, t.titulo, getString(R.string.nav_tareas),
                v -> Navigation.findNavController(v).navigateUp());
        int color = EstilosChip.colorTipo(requireContext(), t.tipo);
        binding.ivTipo.setImageResource(EstilosChip.iconoTipo(t.tipo));
        binding.ivTipo.setImageTintList(ColorStateList.valueOf(color));
        binding.tvTipo.setText(EstilosChip.nombreTipo(t.tipo));
        binding.tvTipo.setTextColor(color);
        EstilosChip.estado(binding.chipEstado, t.estado);
        binding.tvTitulo.setText(t.titulo);

        binding.contenedorDatos.removeAllViews();
        linea(R.drawable.ic_school, t.nombreGrupo, false);
        linea(R.drawable.ic_perfil, "Prof. " + t.docente, false);
        linea(R.drawable.ic_clipboard, t.nombreBloque, false);
        // TODO: el servidor debe enviar la hora límite; mientras tanto se muestra 23:59
        Integer dias = TareaAlumno.diasHasta(t.fechaVence);
        boolean pendiente = TareaEstudiante.EST_PENDIENTE.equals(t.estado);
        linea(R.drawable.ic_calendario, getString(R.string.est_vence_el_hora, t.fechaVence, "23:59"),
                pendiente && dias != null && dias >= 0 && dias <= 3);

        binding.tvDescripcion.setText(t.descripcion);
        ArchivosAdjuntos.mostrarAdjuntos(binding.contenedorArchivos, t.archivos,
                a -> com.conectatec.ui.common.Descargas.abrir(this, archivosRepo, a));

        boolean calificada = t.calificacion != null;
        binding.tarjetaCalificacion.setVisibility(calificada ? View.VISIBLE : View.GONE);
        if (calificada) {
            binding.tvCalificacion.setText(getString(R.string.est_n_de_100, TareaAlumno.formatoNota(t.calificacion)));
            binding.tvRetro.setText(t.retroalimentacion);
            binding.tvRetro.setVisibility(TextUtils.isEmpty(t.retroalimentacion) ? View.GONE : View.VISIBLE);
        }

        // «Entregar tarea» solo mientras está pendiente; fijo abajo, sobre la barra
        binding.btnEntregar.setVisibility(pendiente ? View.VISIBLE : View.GONE);
        // Sin botón, la lista necesita el espacio de la barra de navegación
        if (!pendiente) Margenes.sobreNavegacion(binding.scrollTarea);
        binding.btnEntregar.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putInt("tareaId", t.id);
            args.putString("tituloTarea", t.titulo);
            args.putString("fechaVence", t.fechaVence);
            Navigation.findNavController(v).navigate(R.id.action_estudiante_tarea_detalle_to_entregar, args);
        });
    }

    private void linea(@DrawableRes int icono, String texto, boolean aviso) {
        ItemLineaIconoBinding fila = ItemLineaIconoBinding.inflate(getLayoutInflater(), binding.contenedorDatos, false);
        fila.ivIconoLinea.setImageResource(icono);
        fila.tvLinea.setText(texto);
        if (aviso) {
            int naranja = ContextCompat.getColor(requireContext(), R.color.colorWarning);
            fila.tvLinea.setTextColor(naranja);
            fila.ivIconoLinea.setImageTintList(ColorStateList.valueOf(naranja));
        }
        binding.contenedorDatos.addView(fila.getRoot());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
