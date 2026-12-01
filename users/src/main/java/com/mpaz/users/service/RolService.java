package com.mpaz.users.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mpaz.users.DTO.RolDTO;
import com.mpaz.users.model.Rol;
import com.mpaz.users.model.Usuario;
import com.mpaz.users.repository.RolRepository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository rolRepository;

    public RolDTO toDTO(Rol rol) {
        if (rol == null) {
            return null;
        }

        List<Integer> usuariosId = rol.getUsuarios() != null
                ? rol.getUsuarios().stream()
                        .map(Usuario::getUsuario_id)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        RolDTO dto = new RolDTO();
        dto.setRol_id(rol.getRol_id());
        dto.setRol_nombre(rol.getRol_nombre());
        dto.setUsuarios_id(usuariosId);
        return dto;
    }

    public Rol toEntity(RolDTO dto) {
        if (dto == null) {
            return null;
        }

        Rol rol = new Rol();
        rol.setRol_id(dto.getRol_id());
        rol.setRol_nombre(dto.getRol_nombre());
        return rol;
    }

    @Transactional(readOnly = true)
    public List<RolDTO> listar() {
        return rolRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RolDTO crear(RolDTO dto) {
        Rol rol = toEntity(dto);
        rol.setRol_id(null);
        Rol guardado = rolRepository.save(rol);
        return toDTO(guardado);
    }

    @Transactional(readOnly = true)
    public RolDTO obtenerPorId(Integer id) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id));
        return toDTO(rol);
    }

    @Transactional
    public RolDTO actualizar(Integer id, RolDTO dto) {
        Rol rolExistente = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con id: " + id));

        rolExistente.setRol_nombre(dto.getRol_nombre());

        Rol actualizado = rolRepository.save(rolExistente);
        return toDTO(actualizado);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!rolRepository.existsById(id)) {
            throw new RuntimeException("Rol no encontrado con id: " + id);
        }
        rolRepository.deleteById(id);
    }
}