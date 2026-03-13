package com.example.apipeliculas.repositories;

import com.example.apipeliculas.models.Pelicula;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface PeliculasRepository extends MongoRepository<Pelicula, String> {
}
