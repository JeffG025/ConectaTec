package com.conectatec.ui.docente.grupos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.data.model.Grupo;
import com.conectatec.data.model.Miembro;
import com.conectatec.databinding.DialogoAvisoBinding;
import com.conectatec.databinding.FragmentDocenteGrupoDetalleBinding;
import com.conectatec.databinding.ItemMiembroBreveBinding;
import com.conectatec.databinding.ItemMiniDatoBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.Margenes;
import com.conectatec.ui.common.componentes.Portapapeles;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-04 Detalle de grupo: código con Copiar y accesos a Miembros, Bloques, Aviso y QR (UX-C5, UX-A4).
@AndroidEntryPoint
public class DocenteGrupoDetalleFragment extends Fragment {

    @javax.inject.Inject com.conectatec.data.repository.GruposRepository gruposRepository;

    private static final int MIEMBROS_VISTA_PREVIA = 3;

    private FragmentDocenteGrupoDetalleBinding binding;
    private int grupoId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteGrupoDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        grupoId = getArguments() == null ? 0 : getArguments().getInt("grupoId");
        Encabezado.interno(binding.encabezado, "", getString(R.string.nav_grupos),
                v -> Navigation.findNavController(v).navigateUp());
        Margenes.sobreNavegacion(binding.scrollGrupo);

        Bundle args = new Bundle();
        args.putInt("grupoId", grupoId);
        acceso(binding.accesoMiembros, R.drawable.ic_users, R.string.doc_acceso_miembros,
                v -> Navigation.findNavController(v).navigate(R.id.action_grupo_detalle_to_miembros, args));
        acceso(binding.accesoBloques, R.drawable.ic_clipboard, R.string.doc_acceso_bloques,
                v -> Navigation.findNavController(v).navigate(R.id.action_grupo_detalle_to_tareas_grupo, args));
        acceso(binding.accesoAviso, R.drawable.ic_megafono, R.string.doc_acceso_aviso, v -> publicarAviso());
        binding.btnVerTodos.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_grupo_detalle_to_miembros, args));

        DocenteGrupoDetalleViewModel grupoVm = new ViewModelProvider(this).get(DocenteGrupoDetalleViewModel.class);
        grupoVm.getState().observe(getViewLifecycleOwner(), estado -> {
            if (estado instanceof UiState.Success) mostrarGrupo(((UiState.Success<Grupo>) estado).data);
        });
        grupoVm.cargarDetalle(grupoId);

        DocenteMiembrosViewModel miembrosVm = new ViewModelProvider(this).get(DocenteMiembrosViewModel.class);
        miembrosVm.getState().observe(getViewLifecycleOwner(), estado -> {
            if (estado instanceof UiState.Success) mostrarMiembros(((UiState.Success<List<Miembro>>) estado).data);
        });
        miembrosVm.cargarMiembros(grupoId);
    }

    private void mostrarGrupo(Grupo g) {
        if (binding == null) return;
        Encabezado.interno(binding.encabezado, g.nombre, getString(R.string.nav_grupos),
                v -> Navigation.findNavController(v).navigateUp());
        binding.tvMateria.setText(g.materia);
        EstilosChip.estado(binding.chipEstado, g.activo ? "ACTIVO" : "INACTIVO");
        binding.tvCodigoUnion.setText(g.codigoUnion);
        binding.btnCopiar.setOnClickListener(v ->
                Portapapeles.copiar(binding.getRoot(), g.codigoUnion, getString(R.string.snack_codigo_copiado)));
        binding.tvResumen.setText(getString(R.string.doc_resumen_grupo,
                getResources().getQuantityString(R.plurals.plural_alumnos, g.totalAlumnos, g.totalAlumnos),
                getResources().getQuantityString(R.plurals.plural_tareas, g.totalTareas, g.totalTareas),
                g.fechaCreacion));

        acceso(binding.accesoQr, R.drawable.ic_qr, R.string.doc_acceso_qr, v -> {
            Bundle qr = new Bundle();
            qr.putInt("grupoId", g.id);
            qr.putString("codigoUnion", g.codigoUnion);
            qr.putString("nombreGrupo", g.nombre);
            qr.putString("materiaGrupo", g.materia);
            qr.putInt("totalAlumnos", g.totalAlumnos);
            qr.putString("fechaCreacion", g.fechaCreacion);
            Navigation.findNavController(v).navigate(R.id.action_grupo_detalle_to_qr, qr);
        });
    }

    private void mostrarMiembros(List<Miembro> miembros) {
        if (binding == null) return;
        binding.contenedorMiembros.removeAllViews();
        for (int i = 0; i < Math.min(MIEMBROS_VISTA_PREVIA, miembros.size()); i++) {
            ItemMiembroBreveBinding fila = ItemMiembroBreveBinding.inflate(getLayoutInflater(),
                    binding.contenedorMiembros, false);
            Avatar.aplicar(fila.tvAvatar, miembros.get(i).nombre, miembros.get(i).id);
            fila.tvNombre.setText(miembros.get(i).nombre);
            binding.contenedorMiembros.addView(fila.getRoot());
        }
    }

    // Acceso con ícono y etiqueta clara en una tarjeta tocable (UX-A4)
    private void acceso(ItemMiniDatoBinding b, @DrawableRes int icono, @StringRes int etiqueta, View.OnClickListener alTocar) {
        b.ivIcono.setImageResource(icono);
        b.tvNumero.setVisibility(View.GONE);
        b.tvEtiqueta.setText(etiqueta);
        b.getRoot().setContentDescription(getString(etiqueta));
        b.getRoot().setOnClickListener(alTocar);
    }

    // Aviso para el grupo en un diálogo de varias líneas
    private void publicarAviso() {
        DialogoAvisoBinding campo = DialogoAvisoBinding.inflate(getLayoutInflater());
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.doc_publicar_aviso)
                .setView(campo.getRoot())
                .setNegativeButton(R.string.accion_cancelar, null)
                .setPositiveButton(R.string.doc_publicar, (d, w) -> {
                    if (campo.etAviso.getText() == null || campo.etAviso.getText().toString().trim().isEmpty()) return;
                    String texto = campo.etAviso.getText().toString().trim();
                    com.conectatec.ui.common.Envio.enviar(this, null, () -> gruposRepository.publicarAviso(grupoId, texto),
                            () -> Avisos.mostrar(binding.getRoot(), getString(R.string.doc_aviso_publicado)));
                })
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
