package com.example.apipeliculas.models;


import lombok.*;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;


import java.time.LocalDate;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Comentarios {
    @Id
    @Builder.Default
    private String id = new ObjectId().toString(); // Nos ofrece tener un id sin que la clase sea de tipo Document
    private String comentario;
    private String valoracion;
    @Builder.Default
    private LocalDate fechaCreacion = LocalDate.now();
    private String userName;




}
