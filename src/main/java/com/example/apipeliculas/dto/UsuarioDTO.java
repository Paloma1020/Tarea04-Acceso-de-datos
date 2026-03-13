package com.example.apipeliculas.dto;


import com.example.apipeliculas.models.PeliculasFavoritas;
import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    private String id;
    private String nombre;
    private String apellidos;
    private String userName;
    private String email;
    private List<PeliculasFavoritas> peliculasFavoritas;
}
