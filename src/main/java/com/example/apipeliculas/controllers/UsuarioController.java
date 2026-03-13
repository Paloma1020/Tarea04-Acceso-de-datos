package com.example.apipeliculas.controllers;

import com.example.apipeliculas.dto.UsuarioDTO;
import com.example.apipeliculas.dto.UsuarioUpdateDTO;
import com.example.apipeliculas.models.Usuario;
import com.example.apipeliculas.services.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    // Mostrar todos los usuarios @GetMapping
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> getAllUsuarios() {
        List<UsuarioDTO> usuarios = new ArrayList<>();

        usuarioService.findAll().forEach(usuario -> {
            UsuarioDTO dto = usuarioService.convertToDTO(usuario);
            usuarios.add(dto);
        });
        return ResponseEntity.ok(usuarios);
    }

    // Mostar un usuario @GetMapping(/"{id}")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> getUsuarioById(@PathVariable String id) {
        Optional<Usuario> usuarioOptional = usuarioService.findById(id);

        if (usuarioOptional.isPresent()) {
            UsuarioDTO dto = usuarioService.convertToDTO(usuarioOptional.get());
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }

    // Crear un nuevo usuario @PostMapping
    @PostMapping
    public ResponseEntity<UsuarioDTO> createUsuario(@RequestBody Usuario usuario) {
        Usuario savedUsuario = usuarioService.save(usuario);
        UsuarioDTO dto = usuarioService.convertToDTO(savedUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    // Eliminar un nuevo usuario @DeleteMapping("/{id}")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable String id) {
        Optional<Usuario> usuarioOptional = usuarioService.findById(id);

        if (usuarioOptional.isPresent()) {
            usuarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // Modificar usuario @PutMapping("/{id}")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> updatePelicula(@PathVariable String id, @RequestBody UsuarioUpdateDTO dto) {
        UsuarioDTO updated = usuarioService.update(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }

        return ResponseEntity.notFound().build();
    }


    // Añadir una peliculafavorita en los usuarios @PostMapping("/{usuarioId}/peliculas/{peliculaId}")
    @PostMapping("/{idUsuario}/peliculas/{idPelicula}")
    public ResponseEntity<?> addFavorito(@PathVariable String idUsuario, @PathVariable String idPelicula) {
        boolean added = usuarioService.addFavoritos(idUsuario, idPelicula);
        if (added) {
            return ResponseEntity.ok("Película añadida a favoritos");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Eliminar una peliculaFavorita en los usuarios @DeleteMapping("/{usuarioId}/peliculas/{peliculaFavorita}")
    @DeleteMapping("/{idUsuario}/peliculas/{peliculaFavorita}")
    public ResponseEntity<?> removeFavorito(@PathVariable String idUsuario, @PathVariable String peliculaFavorita) {
        boolean added = usuarioService.removePeliculaFavorita(idUsuario, peliculaFavorita);
        if (added) {
            return ResponseEntity.ok("Película eliminada de favoritos");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
