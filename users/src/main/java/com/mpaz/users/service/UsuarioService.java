package com.mpaz.users.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mpaz.users.DTO.UsuarioDTO;
import com.mpaz.users.model.Rol;
import com.mpaz.users.model.Usuario;
import com.mpaz.users.repository.RolRepository;
import com.mpaz.users.repository.UsuarioRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;

    public UsuarioDTO toDTO(Usuario usuario) {
        if (usuario == null) {
            return null;
        }

        UsuarioDTO dto = new UsuarioDTO();
        dto.setUsuario_id(usuario.getUsuario_id());
        dto.setUsuario_nombre(usuario.getUsuario_nombre());
        dto.setUsuario_correo(usuario.getUsuario_correo());
        dto.setUsuario_password(usuario.getUsuario_password());
        dto.setRol_Id(usuario.getRol() != null ? usuario.getRol().getRol_id() : null);
        return dto;
    }

    public Usuario toEntity(UsuarioDTO dto) {
        if (dto == null) {
            return null;
        }

        Usuario usuario = new Usuario();
        usuario.setUsuario_id(dto.getUsuario_id());
        usuario.setUsuario_nombre(dto.getUsuario_nombre());
        usuario.setUsuario_correo(dto.getUsuario_correo());
        usuario.setUsuario_password(dto.getUsuario_password());

        if (dto.getRol_Id() != null) {
            Rol rol = rolRepository.findById(dto.getRol_Id())
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + dto.getRol_Id()));
            usuario.setRol(rol);
        }

        return usuario;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UsuarioDTO crear(UsuarioDTO dto) {
        Usuario usuario = toEntity(dto);
        usuario.setUsuario_id(null);
        Usuario guardado = usuarioRepository.save(usuario);
        return toDTO(guardado);
    }

    @Transactional(readOnly = true)
    public UsuarioDTO obtenerPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
        return toDTO(usuario);
    }

    @Transactional
    public UsuarioDTO actualizar(Integer id, UsuarioDTO dto) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));

        usuarioExistente.setUsuario_nombre(dto.getUsuario_nombre());
        usuarioExistente.setUsuario_correo(dto.getUsuario_correo());
        usuarioExistente.setUsuario_password(dto.getUsuario_password());

        if (dto.getRol_Id() != null) {
            Rol rol = rolRepository.findById(dto.getRol_Id())
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + dto.getRol_Id()));
            usuarioExistente.setRol(rol);
        }

        Usuario actualizado = usuarioRepository.save(usuarioExistente);
        return toDTO(actualizado);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado con id: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}