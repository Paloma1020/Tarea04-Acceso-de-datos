package com.example.apipeliculas.models;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.IndexDirection;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "usuarios")
public class Usuario {
    @Id
    private String id;
    @Indexed(direction = IndexDirection.ASCENDING)
    private String nombre;
    private String apellidos;
    private String userName;
    @Indexed(unique = true)
    private String email;
    private String password;
    private List<PeliculasFavoritas> peliculasFavoritas;
}
