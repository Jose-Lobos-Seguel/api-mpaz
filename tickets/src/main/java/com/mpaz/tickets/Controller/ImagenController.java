package com.mpaz.tickets.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mpaz.tickets.DTO.ImagenDTO;
import com.mpaz.tickets.Service.ImagenService;

import java.util.List;

@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final ImagenService imagenService;

    @GetMapping
    public ResponseEntity<List<ImagenDTO>> listar() {
        return ResponseEntity.ok(imagenService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImagenDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(imagenService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ImagenDTO> crear(@Valid @RequestBody ImagenDTO dto) {
        ImagenDTO creada = imagenService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ImagenDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody ImagenDTO dto) {
        return ResponseEntity.ok(imagenService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        imagenService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}