# Review Peliculas

Backend Spring Boot de comentarios sobre peliculas, con una almacen de peliculas y usuarios.

- [Tecnologías](#tecnologías)
- [Colecciones](#colecciones-del-sistema)
- [Repositorios](#repositorios)
- [Service](#service)
- [DTOs](#dtos)
- [Controllers](#controllers)
- [Estructura](#estructura-del-proyecto)

## Tecnologías

- **Java 21**
- **Spring Boot 4.0.3**
    - Spring Web
    - Spring Boot Start Validation
- **MongoDB**(Base de datos: `redPeliculas`)
- **Lombok**

## Colecciones del Sistema

### 1. Usuario

```java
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
```

### 2. Pelicula

```java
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
```

## Clases en Embebidas

### 1. PeliculasFavoritas

```java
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
```

-> Embebida en clase Usuario

```java
public class Usuario {
    /// Se encuentra la clase embebida dentro de List<PeliculasFavoritas> peliculasFavoritas;
    private List<PeliculasFavoritas> peliculasFavoritas;
}
```

### 2. Comentarios

```java
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Comentarios {
    @Id
    @Builder.Default
    private String id = new ObjectId().toString();
    private String comentario;
    private String valoracion;
    @Builder.Default
    private LocalDate fechaCreacion = LocalDate.now();
    private String userName;
}
```

-> Embebida en clase Peliculas

```java
public class Pelicula {
    // Se encuentra la clase embebida dentro de List<Comentarios> comentarios;
    private List<Comentarios> comentarios;
}
```

#### **BSON**

Es un formato de serialización de datos que se usa normalmente cuando se implementan bases de datos con MongoDB.
Para utilizar un id y que este fuera unico, aleatorio y de creación automatica, investigué como poder resolver este dilema para utilizar la clase Comentario con id sin que fuese un Document. Me tope con el uso de BSON para estos casos en donde puedo crear un id unico y aleatorio sin hacer falta de la etiqueta @Document.

Documentación de [BSON](https://www.mongodb.com/es/docs/v7.0/reference/bson-types/)

```java
import org.bson.types.ObjectId;
```

## Repositorios

### 1. PeliculasRepository

```java
public interface PeliculasRepository extends MongoRepository<Pelicula, String> {
}
```

### 2. UsuarioRepository

```java
public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByEmail(String email);
    Optional<Usuario> findByUserName(String email);
}
```

## Service

### 1. PeliculaService

```java
@Service
public class PeliculaService {

    @Autowired
    private PeliculasRepository peliculasRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public List<PeliculaDTO> findAll() {
        return peliculasRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public Optional<PeliculaDTO> findById(String id) {
        return peliculasRepository.findById(id)
                .map(pelicula -> convertToDTO(pelicula));
    }

    public PeliculaDTO save(PeliculaDTO createPelicula) {
        Pelicula pelicula = new Pelicula();
        pelicula.setTitulo(createPelicula.getTitulo());
        pelicula.setDirector(createPelicula.getDirector());
        pelicula.setGenero(createPelicula.getGenero());
        pelicula.setFechaPublicacion(createPelicula.getFechaPublicacion());
        pelicula.setComentarios(createPelicula.getComentarios());

        Pelicula saved = peliculasRepository.save(pelicula);
        return convertToDTO(saved);
    }
    public void deleteById(String id){
        peliculasRepository.deleteById(id);
    }

    public PeliculaDTO update(String id, PeliculaUpdateDTO peliculaUpdateDTO){

        Optional<Pelicula> peliculaOpt = peliculasRepository.findById(id);

        if(peliculaOpt.isPresent()){

            Pelicula pelicula = peliculaOpt.get();

            pelicula.setTitulo(peliculaUpdateDTO.getTitulo());
            pelicula.setDirector(peliculaUpdateDTO.getDirector());
            pelicula.setGenero(peliculaUpdateDTO.getGenero());
            pelicula.setFechaPublicacion(peliculaUpdateDTO.getFechaPublicacion());

            Pelicula saved = peliculasRepository.save(pelicula);

            return convertToDTO(saved);
        }

        return null;
    }

    public PeliculaDTO createComentario(String peliculaId, CreateComentarioDTO dto) {

        Optional<Usuario> usuarioOpt = usuarioRepository.findByUserName(dto.getUserName());
        Optional<Pelicula> peliculaOpt = peliculasRepository.findById(peliculaId);

        if(usuarioOpt.isPresent() && peliculaOpt.isPresent()){

            Pelicula pelicula = peliculaOpt.get();

            Comentarios comentario = Comentarios.builder()
                    .comentario(dto.getComentario())
                    .valoracion(dto.getValoracion())
                    .userName(dto.getUserName())
                    .fechaCreacion(LocalDate.now())
                    .build();

            if(pelicula.getComentarios() == null){
                pelicula.setComentarios(new ArrayList<>());
            }

            pelicula.getComentarios().add(comentario);

            Pelicula saved = peliculasRepository.save(pelicula);

            return convertToDTO(saved);
        }

        return null;
    }

    public PeliculaDTO deleteComentario(String peliculaId, String comentarioId) {
        Pelicula pelicula = peliculasRepository.findById(peliculaId)
                .orElseThrow(() -> new RuntimeException("Pelicula no encontrada"));
        pelicula.getComentarios().removeIf(comentario -> comentario.getId().equals(comentarioId));

        Pelicula saved = peliculasRepository.save(pelicula);
        return convertToDTO(saved);
    }

    public PeliculaDTO convertToDTO(Pelicula pelicula){
        PeliculaDTO dto = new PeliculaDTO();
        dto.setId(pelicula.getId());
        dto.setTitulo(pelicula.getTitulo());
        dto.setDirector(pelicula.getDirector());
        dto.setGenero(pelicula.getGenero());
        dto.setFechaPublicacion(pelicula.getFechaPublicacion());

        if(pelicula.getComentarios() !=null){
            dto.setComentarios(pelicula.getComentarios());
        }
        return dto;
    }
}
```

### 2. UsuarioService

```java
@Service
public class UsuarioService {
    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PeliculasRepository peliculasRepository;

    public List<Usuario> findAll() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> findById(String id) {
        return usuarioRepository.findById(id);
    }

    public Optional<Usuario> findByEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    public Usuario save(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    public void deleteById(String id){
        usuarioRepository.deleteById(id);
    }

    public UsuarioDTO update(String id, UsuarioUpdateDTO usuarioUpdateDTO){
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(id);

        if(usuarioOptional.isPresent()){

            Usuario usuario = usuarioOptional.get();

            usuario.setNombre(usuarioUpdateDTO.getNombre());
            usuario.setApellidos(usuarioUpdateDTO.getApellidos());
            usuario.setUserName(usuarioUpdateDTO.getUserName());
            usuario.setEmail(usuarioUpdateDTO.getEmail());
            usuario.setPassword(usuarioUpdateDTO.getPassword());

            Usuario saved = usuarioRepository.save(usuario);
            return convertToDTO(saved);
        }

        return null;
    }



    // Selecciono el ususario y la pelicula y lo guardo en el ArrayList y en Usuario
    public boolean addFavoritos(String idUsuario, String idPelicula) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(idUsuario);
        Optional<Pelicula> peliculaOptional = peliculasRepository.findById(idPelicula);

        if (usuarioOptional.isPresent() && peliculaOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();
            Pelicula pelicula = peliculaOptional.get();

            if (usuario.getPeliculasFavoritas() == null) {
                usuario.setPeliculasFavoritas(new ArrayList<>());
            }

            boolean yaExiste = usuario.getPeliculasFavoritas().stream()
                    .anyMatch(f -> f.getId().equals(idPelicula));

            if (!yaExiste) {
                PeliculasFavoritas favorita = PeliculasFavoritas.builder()
                        .id(pelicula.getId())
                        .nombrePeli(pelicula.getTitulo())
                        .director(pelicula.getDirector())
                        .genero(pelicula.getGenero())
                        .fechaPublicacion(pelicula.getFechaPublicacion())
                        .build();

                usuario.getPeliculasFavoritas().add(favorita);
                usuarioRepository.save(usuario);
            }
            return true;
        }
        return false;
    }

    public boolean removePeliculaFavorita(String usuarioId, String peliculaFavorita) {
        Optional<Usuario> usuarioOptional = usuarioRepository.findById(usuarioId);

        if (usuarioOptional.isPresent()) {
            Usuario usuario = usuarioOptional.get();

            if (usuario.getPeliculasFavoritas() != null) {
                boolean removed = usuario.getPeliculasFavoritas().removeIf(t -> t.getNombrePeli().equals(peliculaFavorita));

                if (removed) {
                    usuarioRepository.save(usuario);
                    return true;
                }
            }
        }

        return false;
    }

    public UsuarioDTO convertToDTO(Usuario usuario){
        UsuarioDTO dto = new UsuarioDTO();
        dto.setId(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellidos(usuario.getApellidos());
        dto.setUserName(usuario.getUserName());
        dto.setEmail(usuario.getEmail());

        if(usuario.getPeliculasFavoritas() !=null){
            dto.setPeliculasFavoritas(usuario.getPeliculasFavoritas());
        }
        return dto;
    }
}
```

## DTOs

### CreateComentarioDTO

```java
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
```

### PeliculaDTO

```java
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
```

### PeliculaUpdateDTO

```java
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
```

### UsuarioDTO

```java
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
```

### UsuarioUpdateDTO

```java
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
```

## Controllers

### 1. PeliculasController

### Endpoints

| Método | Endpoint                                                  | Descripción                             |
| ------ | --------------------------------------------------------- | --------------------------------------- |
| GET    | `/api/peliculas`                                          | Listar todas las peliculas              |
| GET    | `/api/peliculas/{id}`                                     | Mostrar datos de una pelicula por su id |
| POST   | `/api/peliculas`                                          | Añadir una nueva pelicula               |
| DELETE | `/api/peliculas/{id}`                                     | Eliminar una pelicula por su id         |
| PUT    | `/api/peliculas/{id}`                                     | Modificar una pelicula por su id        |
| POST   | `/api/peliculas/{peliculasId}/comentarios`                | Añadir comentario a pelicula            |
| DELETE | `/api/peliculas/{peliculasId}/cometarios/{comentariosID}` | Eliminar un comentario por su id        |

---

#### @RequestMapping("/api/peliculas")

1. **GET**

- **Request:**
  Ninguno

- **Response:** `200 OK`

```json
[
  {
    "id": "69a9d4a93ec9c9d43aa7dfae",
    "titulo": "Titanic",
    "director": "James Cameron",
    "genero": "Horror",
    "fechaPublicacion": "1998-01-08",
    "comentarios": [
      {
        "id": "69aab1d11cf7fb79d8682669",
        "comentario": "Bua",
        "valoracion": "3",
        "fechaCreacion": "2026-03-06",
        "userName": "Motos01"
      }
    ]
  },
  {
    "id": "69aab56a35d148dde3432446",
    "titulo": "La Infiltrada",
    "director": "Arantxa Echevarria",
    "genero": "Biografica",
    "fechaPublicacion": "2024-09-30",
    "comentarios": null
  }
]
```

- Code:

```java
    // Mostrar todas las peliculas
    @GetMapping
    public ResponseEntity<List<PeliculaDTO>> getAllPeliculas() {
        List<PeliculaDTO> peliculas = peliculaService.findAll();
        return ResponseEntity.ok(peliculas);
    }
```

2. **GET /id**

- **Request:** `/api/peliculas/id`

- **Response:** `200 OK`

```json
{
  "id": "69a9d4a93ec9c9d43aa7dfae",
  "titulo": "Titanic",
  "director": "James Cameron",
  "genero": "Horror",
  "fechaPublicacion": "1998-01-08",
  "comentarios": [
    {
      "id": "69aab1d11cf7fb79d8682669",
      "comentario": "Bua",
      "valoracion": "3",
      "fechaCreacion": "2026-03-06",
      "userName": "Motos01"
    }
  ]
}
```

- Code:

```java
    // Mostrar una pelicula
    @GetMapping("/{id}")
    public ResponseEntity<PeliculaDTO> getPeliculaById(@PathVariable String id) {
        Optional<PeliculaDTO> peliculaOptional = peliculaService.findById(id);

        return peliculaOptional
                .map(pelicula -> ResponseEntity.ok(pelicula))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

```

3. **Post**

- **Request:**

```json
{
  "titulo": "Ghost",
  "director": "Jerry Zucker",
  "genero": "Romance",
  "fechaPublicacion": "1990-12-04"
}
```

- **Response:** `201 Created`

```json
{
  "id": "69b444e44b843e45c971c089",
  "titulo": "Ghost",
  "director": "Jerry Zucker",
  "genero": "Romance",
  "fechaPublicacion": "1990-12-04",
  "comentarios": null
}
```

- Code:

```java
    // Crear una pelicula
    @PostMapping
    public ResponseEntity<PeliculaDTO> createPelicula(@RequestBody PeliculaDTO dto) {
        PeliculaDTO pelicula = peliculaService.save(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pelicula);
    }
```

4. **DELETE /id**

- **Request:** `/api/peliculas/id`

- **Response:** `204 No Content`
  Si realizamos de nuevo GET ya no aparecerá.

```json
[
  {
    "id": "69a9d4a93ec9c9d43aa7dfae",
    "titulo": "Titanic",
    "director": "James Cameron",
    "genero": "Horror",
    "fechaPublicacion": "1998-01-08",
    "comentarios": [
      {
        "id": "69aab1d11cf7fb79d8682669",
        "comentario": "Bua",
        "valoracion": "3",
        "fechaCreacion": "2026-03-06",
        "userName": "Motos01"
      },
      {
        "id": "69aab3ac7a931113b4b6b091",
        "comentario": "Muy buena pelicula",
        "valoracion": "5",
        "fechaCreacion": "2026-03-06",
        "userName": "Motos01"
      }
    ]
  },
  {
    "id": "69b444e44b843e45c971c089",
    "titulo": "Ghost",
    "director": "Jerry Zucker",
    "genero": "Romance",
    "fechaPublicacion": "1990-12-04",
    "comentarios": null
  }
]
```

- Code:

```java
    // Eliminar una pelicula
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePelicula(@PathVariable String id) {
        Optional<PeliculaDTO> peliculaOptional = peliculaService.findById(id);

        if (peliculaOptional.isPresent()) {
            peliculaService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
```

5. **PUT /id**

- **Request:** `/api/peliculas/id`

```json
{
  "titulo": "Titanic",
  "director": "James Cameron",
  "genero": "Tragedia",
  "fechaPublicacion": "1998-01-08"
}
```

- **Response:** `200 OK`

```json
{
  "id": "69a9d4a93ec9c9d43aa7dfae",
  "titulo": "Titanic",
  "director": "James Cameron",
  "genero": "Tragedia",
  "fechaPublicacion": "1998-01-08",
  "comentarios": [
    {
      "id": "69aab1d11cf7fb79d8682669",
      "comentario": "Bua",
      "valoracion": "3",
      "fechaCreacion": "2026-03-06",
      "userName": "Motos01"
    },
    {
      "id": "69aab3ac7a931113b4b6b091",
      "comentario": "Muy buena pelicula",
      "valoracion": "5",
      "fechaCreacion": "2026-03-06",
      "userName": "Motos01"
    }
  ]
}
```

- Code:

```java
    // Modificar una pelicula
    @PutMapping("/{id}")
    public ResponseEntity<PeliculaDTO> updatePelicula(@PathVariable String id, @RequestBody PeliculaUpdateDTO dto) {
        PeliculaDTO updated = peliculaService.update(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }

        return ResponseEntity.notFound().build();
    }
```

6. **Post /api/peliculas/peliculaId/cometarios**

- **Request:** `/api/peliculas/peliculaId/cometarios`

```json
{
  "comentario": "Me hizo llorar",
  "valoracion": "5",
  "userName": "Motos01"
}
```

- **Response** `200 OK`

```json
{
  "id": "69b444e44b843e45c971c089",
  "titulo": "Ghost",
  "director": "Jerry Zucker",
  "genero": "Romance",
  "fechaPublicacion": "1990-12-04",
  "comentarios": [
    {
      "id": "69b4475a4b843e45c971c08e",
      "comentario": "Me hizo llorar",
      "valoracion": "5",
      "fechaCreacion": "2026-03-13",
      "userName": "Motos01"
    }
  ]
}
```

- Code:

```java
    // Añadir comentario
    @PostMapping("/{peliculaId}/comentarios")
    public ResponseEntity<PeliculaDTO> createComentario(
            @PathVariable String peliculaId,
            @RequestBody CreateComentarioDTO createComentarioDTO) {
        PeliculaDTO peliculaDTO = peliculaService.createComentario(peliculaId, createComentarioDTO);

        if (peliculaDTO != null) {
            return ResponseEntity.ok(peliculaDTO);
        } else {
            return ResponseEntity.notFound().build();
        }

    }
```

7. **DELETE /peliculas/peliculaId/comentarios/comentarioId**

- **Request:** `/peliculas/peliculaId/comentarios/comentarioId`
  Ninguno
- **Response:** `204 No Content`
  Si realizamos un Get de nuevo vemos que ya no hay comentario

```json
{
  "id": "69b444e44b843e45c971c089",
  "titulo": "Ghost",
  "director": "Jerry Zucker",
  "genero": "Romance",
  "fechaPublicacion": "1990-12-04",
  "comentarios": []
}
```

- Code:

```java
    // Eliminar comentario
    @DeleteMapping("/{peliculaId}/comentarios/{comentarioId}")
    public ResponseEntity<PeliculaDTO> deleteComentario(
            @PathVariable String peliculaId,
            @PathVariable String comentarioId) {
        peliculaService.deleteComentario(peliculaId, comentarioId);
        return ResponseEntity.noContent().build();
    }
```

### 2. UsuarioController

### Endpoints

| Método | Endpoint                                                  | Descripción                                       |
| ------ | --------------------------------------------------------- | ------------------------------------------------- |
| GET    | `/api/usuarios`                                           | Listar todos los usuarios                         |
| GET    | `/api/usuarios/{id}`                                      | Mostrar datos de un usuario por su id             |
| POST   | `/api/usuarios`                                           | Añadir un nuevo usuario                           |
| DELETE | `/api/usuarios/{id}`                                      | Eliminar un usuario por su id                     |
| PUT    | `/api/usuarios/{id}`                                      | Modificar un usuario por su id                    |
| POST   | `/api/usuarios//{idUsuario}/peliculas/{idPelicula}`       | Añadir pelicula a lista de favoritos              |
| DELETE | `/api/usuarios//{idUsuario}/peliculas/{peliculaFavorita}` | Eliminar pelicula en la lista de peliculaFavorita |

---

### @RequestMapping("/api/usuarios")

1. **GET**

- **Request:**
  Ninguno

- **Response:** `200 OK`

```json
[
  {
    "id": "69aab77eb775f4d6b1755784",
    "nombre": "Pablo",
    "apellidos": "Motos",
    "userName": "Motos01",
    "email": "motos01@gmail.com",
    "peliculasFavoritas": [
      {
        "id": "69b444e44b843e45c971c089",
        "nombrePeli": "Ghost",
        "director": "Jerry Zucker",
        "genero": "Romance",
        "fechaPublicacion": "1990-12-04"
      }
    ]
  },
  {
    "id": "69b44df44b843e45c971c092",
    "nombre": "Celia",
    "apellidos": "Camara",
    "userName": "Camara01",
    "email": "camara01@gmail.com",
    "peliculasFavoritas": null
  }
]
```

- Code:

```java
    // Mostrar todos los usuarios @GetMapping
    @GetMapping
    public ResponseEntity<List<UsuarioDTO>> getAllUsuarios() {
        List<UsuarioDTO> usuarios = new ArrayList<>();

        usuarioService.findAll().forEach(usuario -> {
            UsuarioDTO dto = usuarioService.convertToDTO(usuario);
            usuarios.add(dto);
        });
        return ResponseEntity.ok(usuarios);
    }
```

2. **GET /id**

- **Request:** `/id`
  Ninguno

- **Response:** `200 OK`

```json
{
  "id": "69aab77eb775f4d6b1755784",
  "nombre": "Pablo",
  "apellidos": "Motos",
  "userName": "Motos01",
  "email": "motos01@gmail.com",
  "peliculasFavoritas": [
    {
      "id": "69b444e44b843e45c971c089",
      "nombrePeli": "Ghost",
      "director": "Jerry Zucker",
      "genero": "Romance",
      "fechaPublicacion": "1990-12-04"
    }
  ]
}
```

- Code:

```java
    // Mostar un usuario @GetMapping(/"{id}")
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioDTO> getUsuarioById(@PathVariable String id) {
        Optional<Usuario> usuarioOptional = usuarioService.findById(id);

        if (usuarioOptional.isPresent()) {
            UsuarioDTO dto = usuarioService.convertToDTO(usuarioOptional.get());
            return ResponseEntity.ok(dto);
        }
        return ResponseEntity.notFound().build();
    }
```

3. **POST**

- **Request**

```json
{
  "nombre": "Celia",
  "apellidos": "Camara",
  "userName": "Camara01",
  "email": "camara01@gmail.com",
  "password": "123823"
}
```

- **Response** `201 Created`

```json
{
  "id": "69b44df44b843e45c971c092",
  "nombre": "Celia",
  "apellidos": "Camara",
  "userName": "Camara01",
  "email": "camara01@gmail.com",
  "peliculasFavoritas": null
}
```

- Code:

```java
    // Crear un nuevo usuario @PostMapping
    @PostMapping
    public ResponseEntity<UsuarioDTO> createUsuario(@RequestBody Usuario usuario) {
        Usuario savedUsuario = usuarioService.save(usuario);
        UsuarioDTO dto = usuarioService.convertToDTO(savedUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }
```

4. **DELETE /id**

- **Request:** `/id`
  Ninguno

- **Response:** `204 No Content`
  Si realizamos un GET ya solo se muestra un solo usuario

```json
[
  {
    "id": "69aab77eb775f4d6b1755784",
    "nombre": "Pablo",
    "apellidos": "Motos",
    "userName": "Motos01",
    "email": "motos01@gmail.com",
    "peliculasFavoritas": [
      {
        "id": "69b444e44b843e45c971c089",
        "nombrePeli": "Ghost",
        "director": "Jerry Zucker",
        "genero": "Romance",
        "fechaPublicacion": "1990-12-04"
      }
    ]
  }
]
```

- Code:

```java
    // Eliminar un nuevo usuario @DeleteMapping("/{id}")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuario(@PathVariable String id) {
        Optional<Usuario> usuarioOptional = usuarioService.findById(id);

        if (usuarioOptional.isPresent()) {
            usuarioService.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
```

5. **PUT /id**

- **Request:** `/id`

```json
{
  "nombre": "Pablo",
  "apellidos": "Gutierrez",
  "userName": "Motos01",
  "email": "motos01@gmail.com",
  "password": "123823"
}
```

- **Response:** `200 OK`

```json
{
  "id": "69aab77eb775f4d6b1755784",
  "nombre": "Pablo",
  "apellidos": "Gutierrez",
  "userName": "Motos01",
  "email": "motos01@gmail.com",
  "peliculasFavoritas": [
    {
      "id": "69b444e44b843e45c971c089",
      "nombrePeli": "Ghost",
      "director": "Jerry Zucker",
      "genero": "Romance",
      "fechaPublicacion": "1990-12-04"
    }
  ]
}
```

- Code:

```java
    // Modificar usuario @PutMapping("/{id}")
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDTO> updatePelicula(@PathVariable String id, @RequestBody UsuarioUpdateDTO dto) {
        UsuarioDTO updated = usuarioService.update(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }

        return ResponseEntity.notFound().build();
    }
```

6. **POST /idUsuario/peliculas/idPelicula**

- **Request:** `/idUsuario/peliculas/idPeliculas`
  Ninguno

- **Response:** `200 OK`
  Pelicula añadida a favoritos

Si hacemos Get en el usuario

```json
{
  "id": "69aab77eb775f4d6b1755784",
  "nombre": "Pablo",
  "apellidos": "Gutierrez",
  "userName": "Motos01",
  "email": "motos01@gmail.com",
  "peliculasFavoritas": [
    {
      "id": "69b444e44b843e45c971c089",
      "nombrePeli": "Ghost",
      "director": "Jerry Zucker",
      "genero": "Romance",
      "fechaPublicacion": "1990-12-04"
    },
    {
      "id": "69a9d4a93ec9c9d43aa7dfae",
      "nombrePeli": "Titanic",
      "director": "James Cameron",
      "genero": "Tragedia",
      "fechaPublicacion": "1998-01-08"
    }
  ]
}
```

- Code:

```java
    // Añadir una peliculafavorita en los usuarios @PostMapping("/{usuarioId}/peliculas/{peliculaId}")
    @PostMapping("/{idUsuario}/peliculas/{idPelicula}")
    public ResponseEntity<?> addFavorito(@PathVariable String idUsuario, @PathVariable String idPelicula) {
        boolean added = usuarioService.addFavoritos(idUsuario, idPelicula);
        if (added) {
            return ResponseEntity.ok("Película añadida a favoritos");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
```

7. **DELETE /idUsuario/peliculas/peliculaFavorita**

- **Request:** `/idUsuario/peliculas/Ghost`

- **Response:** `200 OK`
  Pelicula eliminada correctamente
  Si volvemos ha hacer un GET

```json
{
  "id": "69aab77eb775f4d6b1755784",
  "nombre": "Pablo",
  "apellidos": "Gutierrez",
  "userName": "Motos01",
  "email": "motos01@gmail.com",
  "peliculasFavoritas": [
    {
      "id": "69a9d4a93ec9c9d43aa7dfae",
      "nombrePeli": "Titanic",
      "director": "James Cameron",
      "genero": "Tragedia",
      "fechaPublicacion": "1998-01-08"
    }
  ]
}
```

- Code:

```java
    // Eliminar una peliculaFavorita en los usuarios @DeleteMapping("/{usuarioId}/peliculas/{peliculaFavorita}")
    @DeleteMapping("/{idUsuario}/peliculas/{peliculaFavorita}")
    public ResponseEntity<?> removeFavorito(@PathVariable String idUsuario, @PathVariable String peliculaFavorita) {
        boolean added = usuarioService.removePeliculaFavorita(idUsuario, peliculaFavorita);
        if (added) {
            return ResponseEntity.ok("Película eliminada de favoritos");
        } else {
            return ResponseEntity.notFound().build();
        }
    }
```

## Estructura del Proyecto

```
src/main/java/com/example/apipeliculas/
├── controllers/
│   ├── PeliculasController.java
│   └── UsuarioController.java
├── DTO/
│   ├── CreateComentarioDTO.java
│   ├── PeliculaDTO.java
│   ├── PeliculaUpdateDTO.java
│   ├── UsuarioDTO.java
│   └── UsuarioUpdateDTO.java
├── models/
│   ├── Comentarios.java
│   ├── Pelicula.java
│   ├── PeliculasFavoritas.java
│   └── Usuario.java
├── repositories/
│   ├── PeliculasRepository.java
│   └── UsuarioRepository.java
├── services/
│   ├── PeliculaService.java
│   └── UsuarioService.java
└── ApiPeliculasApplication.java
```
