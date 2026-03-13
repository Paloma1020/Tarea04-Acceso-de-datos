package com.example.apipeliculas.services;


import com.example.apipeliculas.dto.CreateComentarioDTO;
import com.example.apipeliculas.dto.PeliculaDTO;
import com.example.apipeliculas.dto.PeliculaUpdateDTO;
import com.example.apipeliculas.models.Comentarios;
import com.example.apipeliculas.models.Pelicula;
import com.example.apipeliculas.models.Usuario;
import com.example.apipeliculas.repositories.PeliculasRepository;
import com.example.apipeliculas.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class PeliculaService {

    @Autowired
    private PeliculasRepository peliculasRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<PeliculaDTO> findAll() {
        return peliculasRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<PeliculaDTO> findById(String id) {
        return peliculasRepository.findById(id)
                .map(pelicula -> convertToDTO(pelicula));
    }

    public PeliculaDTO save(PeliculaDTO createPelicula) {
        Pelicula pelicula = new Pelicula();
        pelicula.setTitulo(createPelicula.getTitulo());
        pelicula.setDirector(createPelicula.getDirector());
        pelicula.setGenero(createPelicula.getGenero());
        pelicula.setFechaPublicacion(createPelicula.getFechaPublicacion());
        pelicula.setComentarios(createPelicula.getComentarios());

        Pelicula saved = peliculasRepository.save(pelicula);
        return convertToDTO(saved);
    }
    public void deleteById(String id){
        peliculasRepository.deleteById(id);
    }

    public PeliculaDTO update(String id, PeliculaUpdateDTO peliculaUpdateDTO){

        Optional<Pelicula> peliculaOpt = peliculasRepository.findById(id);

        if(peliculaOpt.isPresent()){

            Pelicula pelicula = peliculaOpt.get();

            pelicula.setTitulo(peliculaUpdateDTO.getTitulo());
            pelicula.setDirector(peliculaUpdateDTO.getDirector());
            pelicula.setGenero(peliculaUpdateDTO.getGenero());
            pelicula.setFechaPublicacion(peliculaUpdateDTO.getFechaPublicacion());

            Pelicula saved = peliculasRepository.save(pelicula);

            return convertToDTO(saved);
        }

        return null;
    }





    public PeliculaDTO createComentario(String peliculaId, CreateComentarioDTO dto) {

        Optional<Usuario> usuarioOpt = usuarioRepository.findByUserName(dto.getUserName());
        Optional<Pelicula> peliculaOpt = peliculasRepository.findById(peliculaId);

        System.out.println("Usuario encontrado: " + usuarioOpt.isPresent());
        System.out.println("Pelicula encontrada: " + peliculaOpt.isPresent());

        if(usuarioOpt.isPresent() && peliculaOpt.isPresent()){

            Pelicula pelicula = peliculaOpt.get();

            Comentarios comentario = Comentarios.builder()
                    .comentario(dto.getComentario())
                    .valoracion(dto.getValoracion())
                    .userName(dto.getUserName())
                    .fechaCreacion(LocalDate.now())
                    .build();

            if(pelicula.getComentarios() == null){
                pelicula.setComentarios(new ArrayList<>());
            }

            pelicula.getComentarios().add(comentario);

            Pelicula saved = peliculasRepository.save(pelicula);

            return convertToDTO(saved);
        }

        return null;
    }

    public PeliculaDTO deleteComentario(String peliculaId, String comentarioId) {
        Pelicula pelicula = peliculasRepository.findById(peliculaId)
                .orElseThrow(() -> new RuntimeException("Pelicula no encontrada"));
        pelicula.getComentarios().removeIf(comentario -> comentario.getId().equals(comentarioId));

        Pelicula saved = peliculasRepository.save(pelicula);
        return convertToDTO(saved);
    }


    public PeliculaDTO convertToDTO(Pelicula pelicula){
        PeliculaDTO dto = new PeliculaDTO();
        dto.setId(pelicula.getId());
        dto.setTitulo(pelicula.getTitulo());
        dto.setDirector(pelicula.getDirector());
        dto.setGenero(pelicula.getGenero());
        dto.setFechaPublicacion(pelicula.getFechaPublicacion());

        if(pelicula.getComentarios() !=null){
            dto.setComentarios(pelicula.getComentarios());
        }
        return dto;
    }




}
