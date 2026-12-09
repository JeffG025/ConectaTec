package com.conectatec.ui.docente.chat;

import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.conectatec.R;
import com.conectatec.data.model.Mensaje;
import com.conectatec.data.model.Sala;
import com.conectatec.data.repository.ChatRepository;
import com.conectatec.databinding.FragmentDocenteConversacionBinding;
import com.conectatec.ui.common.UiState;
import com.conectatec.ui.common.componentes.Avisos;
import com.conectatec.ui.common.componentes.Encabezado;
import com.conectatec.ui.common.componentes.EstadoVacio;
import com.conectatec.ui.common.componentes.Formulario;
import com.conectatec.ui.common.componentes.ListaMensajes;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.inject.Inject;

import dagger.hilt.android.AndroidEntryPoint;

// DOC-16 Conversación de una sala de grupo o privada (UX-B8, UX-C3, UX-F2).
@AndroidEntryPoint
public class DocenteConversacionFragment extends Fragment {

    // En el chat se adjunta un archivo por mensaje: JPG, PNG, PDF o DOCX de hasta 10 MB (UX-C3)
    private static final List<String> FORMATOS = Arrays.asList("jpg", "jpeg", "png", "pdf", "docx");
    private static final long PESO_MAXIMO = 4L * 1024 * 1024;

    @Inject ChatRepository chatRepository;

    private FragmentDocenteConversacionBinding binding;
    @Inject com.conectatec.data.repository.ArchivosRepository archivosRepo;
    private com.conectatec.ui.common.ChatEnVivo enVivo;
    private ListaMensajes lista;

    private final ActivityResultLauncher<String> elegirArchivo =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::adjuntar);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDocenteConversacionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Bundle args = getArguments() == null ? new Bundle() : getArguments();
        int salaId = args.getInt("salaId");
        Sala sala = chatRepository.getSala(salaId);
        String nombre = sala != null ? sala.nombre : args.getString("nombreSala", "");
        boolean grupo = sala != null && "GRUPO".equals(sala.tipo);

        Encabezado.interno(binding.encabezado, nombre,
                grupo ? getString(R.string.doc_n_miembros, sala.miembros) : null,
                v -> Navigation.findNavController(v).navigateUp());

        lista = new ListaMensajes(grupo, getString(R.string.doc_hoy));
        LinearLayoutManager manager = new LinearLayoutManager(requireContext());
        manager.setStackFromEnd(true);
        binding.listaMensajes.setLayoutManager(manager);
        binding.listaMensajes.setAdapter(lista);
        lista.setAlTocarArchivo(a -> com.conectatec.ui.common.Descargas.abrir(this, archivosRepo, a));
        enVivo = new com.conectatec.ui.common.ChatEnVivo(this, chatRepository, archivosRepo, salaId, lista, () -> {
            vacio(false);
            binding.listaMensajes.scrollToPosition(lista.getItemCount() - 1);
        });

        binding.barra.btnEnviar.setOnClickListener(v -> enviar(Formulario.texto(binding.barra.etMensaje)));
        binding.barra.btnAdjuntar.setOnClickListener(v -> elegirArchivo.launch("*/*"));

        DocenteConversacionViewModel viewModel = new ViewModelProvider(this).get(DocenteConversacionViewModel.class);
        viewModel.getState().observe(getViewLifecycleOwner(), s -> {
            if (!(s instanceof UiState.Success)) return;
            List<Mensaje> mensajes = ((UiState.Success<List<Mensaje>>) s).data;
            lista.setMensajes(mensajes);
            vacio(mensajes.isEmpty());
            binding.listaMensajes.scrollToPosition(Math.max(lista.getItemCount() - 1, 0));
            enVivo.iniciar(mensajes);
        });
        viewModel.cargarMensajes(salaId);
    }

    private void enviar(String texto) {
        if (texto.isEmpty()) return;
        enVivo.enviar(texto, null);
        binding.barra.etMensaje.setText("");
    }

    private void adjuntar(@Nullable Uri uri) {
        if (uri == null) return;
        String nombre = null;
        long peso = 0;
        try (Cursor c = requireContext().getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                nombre = c.getString(0);
                if (!c.isNull(1)) peso = c.getLong(1);
            }
        } catch (Exception ignorada) {
            nombre = null;
        }
        String extension = nombre == null || !nombre.contains(".") ? ""
                : nombre.substring(nombre.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        if (!FORMATOS.contains(extension)) {
            Avisos.mostrar(binding.getRoot(), getString(R.string.doc_archivo_formato));
        } else if (peso > PESO_MAXIMO) {
            Avisos.mostrar(binding.getRoot(), getString(R.string.doc_archivo_pesado));
        } else {
            enVivo.enviar(Formulario.texto(binding.barra.etMensaje), uri);
            binding.barra.etMensaje.setText("");
        }
    }

    private void vacio(boolean sinMensajes) {
        if (sinMensajes) {
            EstadoVacio.mostrar(binding.estadoVacio, R.drawable.ic_empty_chat, getString(R.string.vacio_conversacion),
                    null, null, null);
        } else {
            EstadoVacio.ocultar(binding.estadoVacio);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
