package com.example.apipeliculas.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeliculaUpdateDTO {
    private String id;
    private String titulo;
    private String director;
    private String genero;
    private LocalDate fechaPublicacion;
}
