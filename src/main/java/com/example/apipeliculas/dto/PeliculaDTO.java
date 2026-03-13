package com.example.apipeliculas.dto;

import com.example.apipeliculas.models.Comentarios;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PeliculaDTO {
    private String id;
    private String titulo;
    private String director;
    private String genero;
    private LocalDate fechaPublicacion;
    private List<Comentarios> comentarios;
}
