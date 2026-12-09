package com.conectatec.ui.docente.tareas;

import com.conectatec.ui.common.componentes.Esqueleto;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.data.model.EntregaPendiente;
import com.conectatec.data.repository.TareasRepository;
import com.conectatec.databinding.FragmentDocentePorCalificarBinding;
import com.conectatec.databinding.ItemPersonaBinding;
import com.conectatec.ui.common.CargaViewModel;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.AdaptadorSimple;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

// Entregas sin calificar de todos los grupos; cada fila abre Calificar entrega.
@AndroidEntryPoint
public class DocentePorCalificarFragment extends Fragment {

    @Inject TareasRepository repositorio;
    private FragmentDocentePorCalificarBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocentePorCalificarBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Encabezado.interno(binding.encabezado, getString(R.string.doc_por_calificar_titulo), null,
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollPorCalificar);

        AdaptadorSimple<EntregaPendiente, ItemPersonaBinding> adaptador = new AdaptadorSimple<>(
                ItemPersonaBinding::inflate, (b, p, pos, total) -> {
            Avatar.aplicar(b.tvAvatar, p.entrega.alumnoNombre, p.entrega.alumnoId);
            b.tvNombre.setText(p.entrega.alumnoNombre);
            b.tvDetalle.setText(getString(R.string.doc_tarea_grupo, p.tarea.titulo, p.nombreGrupo));
            // Todas están entregadas: sin chip, y el detalle en dos líneas para que se lea el grupo
            b.chipEstado.setVisibility(View.GONE);
            b.tvDetalle.setMaxLines(2);
            b.divisor.setVisibility(pos == total - 1 ? View.GONE : View.VISIBLE);
            b.filaPersona.setOnClickListener(v -> {
                Bundle args = new Bundle();
                args.putInt("tareaId", p.tarea.id);
                args.putInt("alumnoId", p.entrega.alumnoId);
                args.putString("tituloTarea", p.tarea.titulo);
                Navigation.findNavController(v).navigate(R.id.action_por_calificar_to_calificar, args);
            });
        });
        binding.listaPorCalificar.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.listaPorCalificar.setAdapter(adaptador);

        CargaViewModel<List<EntregaPendiente>> vm = new ViewModelProvider(this).get(CargaViewModel.class);
        vm.getEstado().observe(getViewLifecycleOwner(), s -> {
            Esqueleto.segun(binding.listaPorCalificar, adaptador, s);
            if (!(s instanceof UiState.Success) || binding == null) return;
            List<EntregaPendiente> lista = ((UiState.Success<List<EntregaPendiente>>) s).data;
            adaptador.setDatos(lista);
            Encabezado.subtitulo(binding.encabezado, getResources().getQuantityString(
                    R.plurals.plural_entregas_por_calificar, lista.size(), lista.size()));
            binding.tarjetaLista.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
            if (lista.isEmpty()) {
                EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_entregas,
                        getString(R.string.vacio_por_calificar), getString(R.string.vacio_por_calificar_detalle), null, null);
            } else {
                EstadoVacio.ocultar(binding.estadoVacio);
            }
        });
        // Se recarga al volver de calificar para que la entrega salga de la lista
        // TODO: llamar a TareasService.porCalificar() cuando exista en el servidor
        vm.recargar(repositorio::getPorCalificar);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
