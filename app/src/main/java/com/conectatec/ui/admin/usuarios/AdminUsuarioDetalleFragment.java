package com.conectatec.ui.admin.usuarios;

import com.conectatec.ui.admin.AdminDatos;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.conectatec.R;
import com.conectatec.databinding.FragmentAdminUsuarioDetalleBinding;
import com.conectatec.databinding.ItemDatoBinding;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

// ADM-04 Detalle de usuario: cambiar rol, desactivar o eliminar con confirmación (UX-A7, UX-B5, UX-B6).
@AndroidEntryPoint
public class AdminUsuarioDetalleFragment extends Fragment {

    private FragmentAdminUsuarioDetalleBinding binding;
    private Usuario usuario;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminUsuarioDetalleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int id = getArguments() == null ? 0 : getArguments().getInt("usuarioId");
        usuario = DatosPruebaAdmin.usuario(id);
        if (usuario == null) {
            Navigation.findNavController(view).navigateUp();
            return;
        }

        Encabezado.interno(binding.encabezado, usuario.nombre, getString(R.string.nav_usuarios),
                v -> Navigation.findNavController(v).navigateUp());
        Encabezado.accion(binding.encabezado, R.drawable.ic_mas_opciones, getString(R.string.cd_mas_opciones),
                v -> HojaOpciones.mostrar(requireContext(), null, Collections.singletonList(
                        new HojaOpciones.Opcion(R.drawable.ic_copiar, getString(R.string.adm_copiar_correo))), -1,
                        i -> copiarCorreo()));
        Margenes.sobreNavegacion(binding.scrollDetalle);

        Avatar.aplicar(binding.tvAvatar, usuario.nombre, usuario.id);
        binding.tvNombre.setText(usuario.nombre);
        binding.tvCorreo.setText(usuario.correo);
        llenarInformacion();

        binding.btnCambiarRol.setText(usuario.rol.equals("PENDIENTE") ? R.string.adm_asignar_rol : R.string.adm_cambiar_rol);
        binding.btnCambiarRol.setOnClickListener(v -> AsignarRolBottomSheet.mostrar(requireContext(), usuario, rol -> {
            com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.cambiarRol(requireContext(), usuario.id, rol), () -> {
                usuario.rol = rol;
                binding.btnCambiarRol.setText(R.string.adm_cambiar_rol);
                pintarEstado();
                Avisos.mostrar(binding.getRoot(), getString(R.string.adm_rol_cambiado,
                        AsignarRolBottomSheet.nombreRol(requireContext(), rol)));
            });
        }));
        binding.btnDesactivar.setOnClickListener(v -> alternarCuenta());
        binding.btnEliminar.setOnClickListener(v -> Dialogos.confirmar(requireContext(),
                getString(R.string.dlg_eliminar_usuario_titulo, usuario.nombre),
                getString(R.string.dlg_eliminar_usuario_texto), getString(R.string.dlg_eliminar_ok), true, () -> {
                    com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.eliminarUsuario(requireContext(), usuario.id), () -> {
                        DatosPruebaAdmin.USUARIOS.remove(usuario);
                        Avisos.mostrar(requireActivity().findViewById(android.R.id.content),
                                getString(R.string.adm_usuario_eliminado));
                        Navigation.findNavController(requireView()).navigateUp();
                    });
                }));
        pintarEstado();
    }

    private void llenarInformacion() {
        Context ctx = requireContext();
        FilasDatos.agregar(binding.contenedorInfo, getString(R.string.adm_fecha_registro), usuario.registro);
        ItemDatoBinding foto = FilasDatos.agregar(binding.contenedorInfo, getString(R.string.adm_foto_verificada),
                getString(usuario.fotoVerificada ? R.string.adm_si : R.string.adm_no));
        FilasDatos.color(foto, ContextCompat.getColor(ctx, usuario.fotoVerificada ? R.color.colorSuccess : R.color.colorWarning));
        FilasDatos.agregar(binding.contenedorInfo, getString(R.string.adm_ultimo_acceso), usuario.ultimoAcceso);

        List<Grupo> grupos = DatosPruebaAdmin.gruposDe(usuario);
        ItemDatoBinding fila = FilasDatos.agregar(binding.contenedorInfo, getString(R.string.adm_grupos_participa),
                String.valueOf(grupos.size()));
        if (!grupos.isEmpty()) FilasDatos.tocable(fila, v -> elegirGrupo(grupos));
    }

    // Hoja con los grupos del usuario; al elegir uno se abre su detalle
    private void elegirGrupo(List<Grupo> grupos) {
        List<HojaOpciones.Opcion> opciones = new ArrayList<>();
        for (Grupo g : grupos) opciones.add(new HojaOpciones.Opcion(R.drawable.ic_school, g.nombre));
        HojaOpciones.mostrar(requireContext(), getString(R.string.adm_grupos_participa), opciones, -1, i -> {
            Bundle args = new Bundle();
            args.putInt("grupoId", grupos.get(i).id);
            Navigation.findNavController(requireView()).navigate(R.id.action_usuario_detalle_to_grupo, args);
        });
    }

    // Desactivar pide confirmación; activar solo muestra el Snackbar (UX-A7)
    private void alternarCuenta() {
        if (!usuario.activo) {
            com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.activarUsuario(requireContext(), usuario.id, true), () -> {
                usuario.activo = true;
                pintarEstado();
                Avisos.mostrar(binding.getRoot(), getString(R.string.adm_cuenta_activada));
            });
            return;
        }
        Dialogos.confirmar(requireContext(), getString(R.string.dlg_desactivar_cuenta_titulo, usuario.nombre),
                getString(R.string.dlg_desactivar_cuenta_texto), getString(R.string.dlg_desactivar_ok), true, () -> {
                    com.conectatec.ui.common.Envio.enviar(this, null, () -> AdminDatos.activarUsuario(requireContext(), usuario.id, false), () -> {
                        usuario.activo = false;
                        pintarEstado();
                        Avisos.mostrar(binding.getRoot(), getString(R.string.adm_cuenta_desactivada));
                    });
                });
    }

    private void pintarEstado() {
        EstilosChip.rol(binding.chipRol, usuario.rol);
        EstilosChip.estado(binding.chipEstado, usuario.activo ? "ACTIVO" : "INACTIVO");
        BotonActivar.pintar(binding.btnDesactivar, usuario.activo);
    }

    private void copiarCorreo() {
        ClipboardManager portapapeles = requireContext().getSystemService(ClipboardManager.class);
        if (portapapeles != null) portapapeles.setPrimaryClip(ClipData.newPlainText("correo", usuario.correo));
        Avisos.mostrar(binding.getRoot(), getString(R.string.adm_correo_copiado));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
