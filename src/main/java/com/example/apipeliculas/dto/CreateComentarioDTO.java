package com.example.apipeliculas.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateComentarioDTO {
    private String id;
    private String userName;
    private String comentario;
    private String valoracion;
}
