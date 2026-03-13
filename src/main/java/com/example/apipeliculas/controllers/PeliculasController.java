package com.example.apipeliculas.controllers;


import com.example.apipeliculas.dto.CreateComentarioDTO;
import com.example.apipeliculas.dto.PeliculaDTO;
import com.example.apipeliculas.dto.PeliculaUpdateDTO;
import com.example.apipeliculas.services.PeliculaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/peliculas")
public class PeliculasController {

    @Autowired
    private PeliculaService peliculaService;

    // Mostrar todas las peliculas
    @GetMapping
    public ResponseEntity<List<PeliculaDTO>> getAllPeliculas() {
        List<PeliculaDTO> peliculas = peliculaService.findAll();
        return ResponseEntity.ok(peliculas);
    }

    // Mostrar una pelicula
    @GetMapping("/{id}")
    public ResponseEntity<PeliculaDTO> getPeliculaById(@PathVariable String id) {
        Optional<PeliculaDTO> peliculaOptional = peliculaService.findById(id);

        return peliculaOptional
                .map(pelicula -> ResponseEntity.ok(pelicula))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Crear una pelicula
    @PostMapping
    public ResponseEntity<PeliculaDTO> createPelicula(@RequestBody PeliculaDTO dto) {
        PeliculaDTO pelicula = peliculaService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pelicula);
    }

    // Eliminar una pelicula
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePelicula(@PathVariable String id) {
        Optional<PeliculaDTO> peliculaOptional = peliculaService.findById(id);

        if (peliculaOptional.isPresent()) {
            peliculaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Modificar una pelicula
    @PutMapping("/{id}")
    public ResponseEntity<PeliculaDTO> updatePelicula(@PathVariable String id, @RequestBody PeliculaUpdateDTO dto) {
        PeliculaDTO updated = peliculaService.update(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }

        return ResponseEntity.notFound().build();
    }

    // Añadir comentario
    @PostMapping("/{peliculaId}/comentarios")
    public ResponseEntity<PeliculaDTO> createComentario(
            @PathVariable String peliculaId,
            @RequestBody CreateComentarioDTO createComentarioDTO) {
        PeliculaDTO peliculaDTO = peliculaService.createComentario(peliculaId, createComentarioDTO);

        if (peliculaDTO != null) {
            return ResponseEntity.ok(peliculaDTO);
        } else {
            return ResponseEntity.notFound().build();
        }

    }

    // Eliminar comentario
    @DeleteMapping("/{peliculaId}/comentarios/{comentarioId}")
    public ResponseEntity<PeliculaDTO> deleteComentario(
            @PathVariable String peliculaId,
            @PathVariable String comentarioId) {
        peliculaService.deleteComentario(peliculaId, comentarioId);
        return ResponseEntity.noContent().build();
    }


}
