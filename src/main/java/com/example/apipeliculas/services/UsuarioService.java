package com.example.apipeliculas.services;


import com.example.apipeliculas.dto.UsuarioDTO;
import com.example.apipeliculas.dto.UsuarioUpdateDTO;
import com.example.apipeliculas.models.Pelicula;
import com.example.apipeliculas.models.PeliculasFavoritas;
import com.example.apipeliculas.models.Usuario;
import com.example.apipeliculas.repositories.PeliculasRepository;
import com.example.apipeliculas.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PeliculasRepository peliculasRepository;

    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> findById(String id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario save(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public void deleteById(String id) {
        usuarioRepository.deleteById(id);
    }

    public UsuarioDTO update(String id, UsuarioUpdateDTO usuarioUpdateDTO) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(id);

        if (usuarioOptional.isPresent()) {

            Usuario usuario = usuarioOptional.get();

            usuario.setNombre(usuarioUpdateDTO.getNombre());
            usuario.setApellidos(usuarioUpdateDTO.getApellidos());
            usuario.setUserName(usuarioUpdateDTO.getUserName());
            usuario.setEmail(usuarioUpdateDTO.getEmail());
            usuario.setPassword(usuarioUpdateDTO.getPassword());

            Usuario saved = usuarioRepository.save(usuario);
            return convertToDTO(saved);
        }

        return null;
    }

    // Selecciono el ususario y la pelicula y lo guardo en el ArrayList y en Usuario
    public boolean addFavoritos(String idUsuario, String idPelicula) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(idUsuario);
        Optional<Pelicula> peliculaOptional = peliculasRepository.findById(idPelicula);

        if (usuarioOptional.isPresent() && peliculaOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();
            Pelicula pelicula = peliculaOptional.get();

            if (usuario.getPeliculasFavoritas() == null) {
                usuario.setPeliculasFavoritas(new ArrayList<>());
            }

            boolean yaExiste = usuario.getPeliculasFavoritas().stream()
                    .anyMatch(f -> f.getId().equals(idPelicula));

            if (!yaExiste) {
                PeliculasFavoritas favorita = PeliculasFavoritas.builder()
                        .id(pelicula.getId())
                        .nombrePeli(pelicula.getTitulo())
                        .director(pelicula.getDirector())
                        .genero(pelicula.getGenero())
                        .fechaPublicacion(pelicula.getFechaPublicacion())
                        .build();

                usuario.getPeliculasFavoritas().add(favorita);
                usuarioRepository.save(usuario);
            }
            return true;
        }
        return false;
    }

    public boolean removePeliculaFavorita(String usuarioId, String peliculaFavorita) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(usuarioId);

        if (usuarioOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();

            if (usuario.getPeliculasFavoritas() != null) {
                boolean removed = usuario.getPeliculasFavoritas().removeIf(t -> t.getNombrePeli().equals(peliculaFavorita));

                if (removed) {
                    usuarioRepository.save(usuario);
                    return true;
                }
            }
        }

        return false;
    }

    public UsuarioDTO convertToDTO(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellidos(usuario.getApellidos());
        dto.setUserName(usuario.getUserName());
        dto.setEmail(usuario.getEmail());

        if (usuario.getPeliculasFavoritas() != null) {
            dto.setPeliculasFavoritas(usuario.getPeliculasFavoritas());
        }
        return dto;
    }
}
