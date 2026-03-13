package com.example.apipeliculas.models;

import lombok.*;

import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PeliculasFavoritas {
    private String id;
    private String nombrePeli;
    private String director;
    private String genero;
    private LocalDate fechaPublicacion;
}
