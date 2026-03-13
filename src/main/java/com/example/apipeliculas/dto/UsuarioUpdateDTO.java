package com.example.apipeliculas.dto;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioUpdateDTO {
    private String id;
    private String nombre;
    private String apellidos;
    private String userName;
    private String email;
    private String password;
}
