package com.conectatec.ui.admin.grupos;

import com.conectatec.ui.admin.AdminDatos;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAdminGrupoDetalleBinding;
import com.conectatec.databinding.ItemMiembroBreveBinding;
import com.conectatec.databinding.ItemMiniDatoBinding;
import com.conectatec.ui.admin.DatosPruebaAdmin;
import com.conectatec.ui.admin.DatosPruebaAdmin.Grupo;
import com.conectatec.ui.admin.DatosPruebaAdmin.Usuario;
import com.conectatec.ui.common.componentes.Avatar;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.BotonActivar;
import com.conectatec.ui.common.componentes.Dialogos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstilosChip;
import com.conectatec.ui.common.componentes.FilasDatos;
import com.conectatec.ui.common.componentes.HojaOpciones;
import com.conectatec.ui.common.componentes.Margenes;

import java.util.Collections;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-07 Detalle de grupo: el conteo de miembros es el mismo de la lista y de Miembros (UX-A3, UX-A7).
@AndroidEntryPoint
public class AdminGrupoDetalleFragment extends Fragment {

    private static final int MIEMBROS_VISTA_PREVIA = 3;

    private FragmentAdminGrupoDetalleBinding binding;
    private Grupo grupo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminGrupoDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        grupo = DatosPruebaAdmin.grupo(getArguments() == null ? 0 : getArguments().getInt("grupoId"));
        if (grupo == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        Encabezado.interno(binding.encabezado, grupo.nombre, getString(R.string.nav_grupos),
                v -> Navigation.findNavController(v).navigateUp());
        Encabezado.accion(binding.encabezado, R.drawable.ic_mas_opciones, getString(R.string.cd_mas_opciones),
                v -> HojaOpciones.mostrar(requireContext(), null, Collections.singletonList(
                        new HojaOpciones.Opcion(R.drawable.ic_copiar, getString(R.string.cd_copiar_codigo))), -1,
                        i -> copiarCodigo()));
        Margenes.sobreNavegacion(binding.scrollGrupo);

        binding.tvMateria.setText(grupo.materia);
        FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_docente), DatosPruebaAdmin.docenteDe(grupo));
        FilasDatos.monoespaciada(FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_codigo), grupo.codigo));
        FilasDatos.agregar(binding.contenedorDatos, getString(R.string.adm_creado_el), grupo.creado);

        List<Usuario> alumnos = DatosPruebaAdmin.alumnosDe(grupo);
        dato(binding.datoAlumnos, R.drawable.ic_users, alumnos.size(), R.string.adm_alumnos);
        dato(binding.datoTareas, R.drawable.ic_clipboard, DatosPruebaAdmin.tareasDe(grupo), R.string.adm_tareas);
        dato(binding.datoAvisos, R.drawable.ic_megafono, grupo.avisos, R.string.adm_avisos);

        binding.tvTituloMiembros.setText(getString(R.string.adm_miembros_n, alumnos.size()));
        for (int i = 0; i < Math.min(MIEMBROS_VISTA_PREVIA, alumnos.size()); i++) {
            ItemMiembroBreveBinding fila = ItemMiembroBreveBinding.inflate(getLayoutInflater(),
                    binding.contenedorMiembros, false);
            Avatar.aplicar(fila.tvAvatar, alumnos.get(i).nombre, alumnos.get(i).id);
            fila.tvNombre.setText(alumnos.get(i).nombre);
            binding.contenedorMiembros.addView(fila.getRoot());
        }
        binding.btnVerTodos.setVisibility(alumnos.isEmpty() ? View.GONE : View.VISIBLE);
        binding.btnVerTodos.setOnClickListener(v -> {
            Bundle args = new Bundle();
            args.putInt("grupoId", grupo.id);
            Navigation.findNavController(v).navigate(R.id.action_grupo_detalle_to_miembros, args);
        });

        binding.btnDesactivar.setOnClickListener(v -> alternarGrupo());
        binding.btnEliminar.setOnClickListener(v -> Dialogos.confirmar(requireContext(),
                getString(R.string.dlg_eliminar_grupo_titulo, grupo.nombre),
                getString(R.string.dlg_eliminar_grupo_texto), getString(R.string.dlg_eliminar_ok), true, () -> {
                    com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.eliminarGrupo(requireContext(), grupo.id), () -> {
                        DatosPruebaAdmin.GRUPOS.remove(grupo);
                        Avisos.mostrar(requireActivity().findViewById(android.R.id.content),
                                getString(R.string.adm_grupo_eliminado));
                        Navigation.findNavController(requireView()).navigateUp();
                    });
                }));
        pintarEstado();
    }

    private void dato(ItemMiniDatoBinding b, @DrawableRes int icono, int numero, @StringRes int etiqueta) {
        b.ivIcono.setImageResource(icono);
        b.tvNumero.setText(String.valueOf(numero));
        b.tvEtiqueta.setText(etiqueta);
        b.contenidoMiniDato.setContentDescription(numero + " " + getString(etiqueta));
    }

    // Desactivar pide confirmación; activar solo muestra el Snackbar (UX-A7)
    private void alternarGrupo() {
        if (!grupo.activo) {
            com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.activarGrupo(requireContext(), grupo.id, true), () -> {
                grupo.activo = true;
                pintarEstado();
                Avisos.mostrar(binding.getRoot(), getString(R.string.adm_grupo_activado));
            });
            return;
        }
        Dialogos.confirmar(requireContext(), getString(R.string.dlg_desactivar_grupo_titulo, grupo.nombre),
                getString(R.string.dlg_desactivar_grupo_texto), getString(R.string.dlg_desactivar_ok), true, () -> {
                    com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.activarGrupo(requireContext(), grupo.id, false), () -> {
                        grupo.activo = false;
                        pintarEstado();
                        Avisos.mostrar(binding.getRoot(), getString(R.string.adm_grupo_desactivado));
                    });
                });
    }

    private void pintarEstado() {
        EstilosChip.estado(binding.chipEstado, grupo.activo ? "ACTIVO" : "INACTIVO");
        BotonActivar.pintar(binding.btnDesactivar, grupo.activo);
    }

    private void copiarCodigo() {
        ClipboardManager portapapeles = requireContext().getSystemService(ClipboardManager.class);
        if (portapapeles != null) portapapeles.setPrimaryClip(ClipData.newPlainText("codigo", grupo.codigo));
        Avisos.mostrar(binding.getRoot(), getString(R.string.snack_codigo_copiado));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
