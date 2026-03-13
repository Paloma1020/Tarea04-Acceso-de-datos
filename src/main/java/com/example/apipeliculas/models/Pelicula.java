package com.example.apipeliculas.models;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "peliculas")
public class Pelicula {
    @Id
    private String id;
    private String titulo;
    private String director;
    private String genero;
    private LocalDate fechaPublicacion;

    private List<Comentarios> comentarios;

    public Pelicula(String titulo, String director, String genero, LocalDate fechaPublicacion){
        this.titulo = titulo;
        this.director = director;
        this.genero = genero;
        this.fechaPublicacion = fechaPublicacion;
    }

}
