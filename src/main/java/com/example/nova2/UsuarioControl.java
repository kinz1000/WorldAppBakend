package com.example.nova2;
import org.springframework.http.HttpStatus;

import java.io.IOException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.nova2.modelo.Comentarios;
import com.example.nova2.modelo.Publicacion;
import com.example.nova2.modelo.Usuario;
import com.example.nova2.service.StorageServicio;
import com.example.nova2.service.UsuarioServicio;
@RestController
@RequestMapping("/api")  
public class UsuarioControl {
	@Autowired
	private UsuarioServicio us;
	
	@Autowired
	private StorageServicio sS;
	
	
	@PutMapping("/uploadImage")
	public ResponseEntity<?> uploadImage(@RequestParam String userId, @RequestParam String imageUrl) {

	    try {
	    	System.err.print(userId);
	        // Llama al servicio para actualizar la foto del usuario
	        us.actualizarFotoUsuario(userId, imageUrl);

	        // Respuesta exitosa
	        Map<String, String> response = new HashMap<>();
	        response.put("message", "Foto actualizada exitosamente.");
	        return ResponseEntity.ok(response); // Responde con el estado 200
	    } catch (InterruptedException | ExecutionException e) {
	        // Manejo de errores
	        Map<String, String> errorResponse = new HashMap<>();
	        errorResponse.put("error", "Error al actualizar la foto: " + e.getMessage());
	        return ResponseEntity.status(500).body(errorResponse); // Error 500
	    }
	}
	
	@GetMapping("/obtenerFoto")  // El método que obtiene solo la foto de un usuario específico por su ID
	public ResponseEntity<Map<String, String>> obtenerFoto(@RequestParam String userId) {
	    try {
	        // Llamamos al método obtenerFoto que buscará el campo foto del usuario por ID
	        String foto = us.obtenerFoto(userId);

	        // Si no se encuentra el usuario, retornamos una respuesta vacía
	        if (foto == null) {
	            return ResponseEntity.notFound().build();  // No se encontró el usuario
	        }

	        // Creamos un Map para devolver el campo foto
	        Map<String, String> response = new HashMap<>();
	        response.put("foto", foto);  // Asignamos el valor de la foto al campo 'foto'

	        // Devolvemos el Map como JSON con la foto
	        return ResponseEntity.ok(response);  // Retorna el objeto JSON con la foto
	        
	    } catch (Exception e) {
	        // Si ocurre un error, lo manejamos y retornamos un error interno
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                             .body(null);
	    }
	}

	
	
	
	@GetMapping("/obtenerFavoritos/{usuarioId}")
	public ResponseEntity<List<String>> obtenerFavoritos(@PathVariable String usuarioId) {
	    try {
	        // Llamar al servicio para obtener la lista de favoritos del usuario
	        List<String> favoritos = us.obtenerFavoritosPorUsuarioId(usuarioId);
	        
	        // Retornar la lista de favoritos con un código de respuesta 200 OK
	        return ResponseEntity.ok(favoritos);
	    } catch (Exception e) {
	        // En caso de error, retornar una respuesta con el mensaje de error
	        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}
	 @DeleteMapping("/eliminarDeFavoritos")
	public ResponseEntity<String> eliminarDeFavoritos(@RequestParam String usuarioId, @RequestParam String publicacionId) {
	    try {
	        // Verificar si los parámetros son válidos
	        if (usuarioId == null || usuarioId.isEmpty() || publicacionId == null || publicacionId.isEmpty()) {
	            return new ResponseEntity<>("Usuario o publicación no válidos", HttpStatus.BAD_REQUEST);
	        }

	        // Llamada al servicio para eliminar la publicación de favoritos
	        us.eliminarPublicacionDeFavoritos(usuarioId, publicacionId);
	        
	        // Si todo va bien, se responde con un código 204 (sin contenido)
	        return ResponseEntity.noContent().build();
	    } catch (Exception e) {
	        // Imprimir la traza de la excepción para diagnosticar el error en los logs
	        e.printStackTrace();
	        
	        // Enviar un mensaje de error detallado en la respuesta
	        return new ResponseEntity<>("Error al eliminar la publicación de favoritos.", HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}
	
	@PutMapping("/agregarAFavoritos")
	public ResponseEntity<String> agregarAFavoritos(@RequestParam String usuarioId, @RequestParam String publicacionId) {
	    try {
	        // Verificar si los parámetros son válidos
	        if (usuarioId == null || usuarioId.isEmpty() || publicacionId == null || publicacionId.isEmpty()) {
	            return new ResponseEntity<>("Usuario o publicación no válidos", HttpStatus.BAD_REQUEST);
	        }

	        // Llamada al servicio para agregar la publicación a favoritos
	        us.agregarPublicacionAFavoritos(usuarioId, publicacionId);
	        
	        // Si todo va bien, se responde con un código 204 (sin contenido)
	        return ResponseEntity.noContent().build();
	    } catch (Exception e) {
	        // Imprimir la traza de la excepción para diagnosticar el error en los logs
	        e.printStackTrace();
	        
	        // Enviar un mensaje de error detallado en la respuesta
	        return new ResponseEntity<>("Error al añadir la publicación a favoritos.", HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}
	@GetMapping("/getUserByPublicacionId")
	public ResponseEntity<Usuario> getUserByPublicacionId(@RequestParam String publicacionId) {
	    try {
	        // Llamamos al servicio para obtener el usuario por la publicación
	        Usuario usuario = us.obtenerUsuarioPorPublicacionId(publicacionId);
	        
	        if (usuario == null) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();  // Si no se encuentra el usuario, devolver 404
	        }
	        
	        return ResponseEntity.ok(usuario);  // Si se encuentra el usuario, devolverlo con código 200
	    } catch (InterruptedException | ExecutionException e) {
	        e.printStackTrace();
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);  // Manejo de errores
	    }
	}
	
	
    @DeleteMapping("/eliminarComentario")
    public ResponseEntity<Void> eliminarComentario(@RequestParam String userId, @RequestParam String comentarioId) {
        try {
            // Lógica para eliminar el comentario
            boolean comentarioEliminado = us.eliminarComentario(userId, comentarioId);

            if (comentarioEliminado) {
                // Si se eliminó correctamente, se devuelve un 204 No Content sin ningún cuerpo
                return ResponseEntity.noContent().build();
            } else {
                // Si no se encontró el comentario, también devolvemos un 204 No Content
                return ResponseEntity.noContent().build();
            }
        } catch (Exception e) {
            // Registra el error internamente, pero no lo expone al frontend
         
            // No se devuelve ningún contenido, pero tampoco se expone el error
            return ResponseEntity.noContent().build();
        }
    }
	
	@PutMapping("/establecerValoracion")
	public ResponseEntity<String> establecerValoracion(
	 
	        @RequestParam String usuarioId,
	      @RequestParam Float calificacionTotal) {

	    try {
	        System.err.printf("ha llegado al back");
	        
	        us.establecerValoracion(usuarioId,calificacionTotal);
	        return ResponseEntity.ok("");
	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ResponseEntity<>("Error al agregar el comentario", HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}

	
	
	
	
	@PutMapping("/anadirComentarios")
	public ResponseEntity<String> agregarComentario(
	        @RequestParam String nombreUUsuarioNombre,
	        @RequestParam String comentarioTexto,
	        @RequestParam String usuarioId,
	        @RequestParam String date, @RequestParam String calificacion) {

	    try {
	        System.err.printf("ha llegado al back");
	        
	        us.agregarComentario(nombreUUsuarioNombre, comentarioTexto, usuarioId, date,calificacion);
	        return ResponseEntity.ok("");
	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ResponseEntity<>("Error al agregar el comentario", HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}

	
	
	
	
	
	
	
	   @GetMapping("/getComentarios")
	    public ResponseEntity<List<Comentarios>> obtenerComentariosPorUsuario(@RequestParam String userId) {
	        try {
	            List<Comentarios> comentarios = us.obtenerComentariosPorUsuario(userId);
	            if (comentarios.isEmpty()) {
	                return ResponseEntity.noContent().build(); // No hay comentarios, se devuelve 204 No Content
	            }
	            return ResponseEntity.ok(comentarios); // Devuelve los comentarios con un 200 OK
	        } catch (InterruptedException | ExecutionException e) {
	            e.printStackTrace();
	            return ResponseEntity.status(500).body(null); // Error interno del servidor
	        }
	    }
	
	@PutMapping("/updatepublicacionEstado")
	public ResponseEntity<String> updatePublicacionEstado(
	        @RequestParam String userId, 
	        @RequestParam String publicacionId, 
	        @RequestParam String estadoPubli) {  // Accept estadoPubli as a parameter
	    try {
	    	
	        us.actualizarEstadoPublicacion(userId, publicacionId, estadoPubli);  // Pass estadoPubli to the service
	        return ResponseEntity.ok("Publicación actualizada a " + estadoPubli + ".");
	    } catch (InterruptedException | ExecutionException e) {
	        // Handle errors
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(null);
	    }
	}
	
	@GetMapping("/getAllPublis")
	public ResponseEntity<List<Publicacion>> getAllPublis() {
	    try {
	        // Llama al servicio para obtener todas las publicaciones
	        List<Publicacion> publicaciones = us.obtenerTodasLasPublicaciones();
	        return ResponseEntity.ok(publicaciones); // Devuelve la lista en formato JSON con código 200
	    } catch (InterruptedException | ExecutionException e) {
	        // Manejo de errores
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(null); // En caso de error interno
	    }
	}
	
	
	
	
	@GetMapping("/getUserById")
	public ResponseEntity<Usuario> getUserById(@RequestParam String userId) {
	    try {
	   
	        // Llama al servicio para obtener el usuario por su ID
	        Usuario usuario = us.obtenerUsuarioPorId(userId);
	        
	        // Si el usuario no se encuentra, devuelve un 404
	        if (usuario == null) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	        }
	        
	        // Devuelve el usuario en formato JSON con código HTTP 200 OK
	        return ResponseEntity.ok(usuario);
	    } catch (InterruptedException | ExecutionException e) {
	        // Manejo de errores
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(null); // En caso de error interno
	    }
	}
	
	
	
	
	@GetMapping("/getUidByEmail")
	public ResponseEntity<Map<String, String>> getUidByEmail(@RequestParam String correo) {
	    try {
	        // Llama al servicio para obtener el ID del usuario basado en el correo
	        String userId = us.obtenerIdPorCorreo(correo);
	        
	        // Si no se encuentra el usuario, devuelve un mensaje apropiado
	        if ("Usuario no encontrado".equals(userId)) {
	            return ResponseEntity.status(HttpStatus.NOT_FOUND)
	                    .body(Map.of("message", "Usuario no encontrado"));
	        }
	        
	        // Si el usuario se encuentra, devuelve el UID en formato JSON
	        return ResponseEntity.ok(Map.of("uid", userId));
	    } catch (InterruptedException | ExecutionException e) {
	        // Manejo de errores
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body(Map.of("error", "Error al obtener UID: " + e.getMessage()));
	    }
	}
	
	
	
	@PostMapping("/uploadImage")
	public ResponseEntity<Map<String, String>> uploadImage(@RequestParam MultipartFile file) {
	    try {
	        // Generar un nombre único para el archivo
	        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
	        // Subir la imagen y obtener la URL
	        String imageUrl = sS.uploadImage2(file, fileName);

	        // Crear un Map con la respuesta JSON
	        Map<String, String> response = new HashMap<>();
	        response.put("imageUrl", imageUrl);  // URL de la imagen subida

	        // Devolver la respuesta en formato JSON con código HTTP 200 OK
	        return ResponseEntity.ok(response);
	    } catch (IOException e) {
	        // Manejo de errores, en caso de que ocurra un problema al subir la imagen
	        Map<String, String> errorResponse = new HashMap<>();
	        errorResponse.put("message", "Error al subir la imagen: " + e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
	    }
	}
	   

	
	@PutMapping("/createPubli/{userId}")
	public ResponseEntity<Map<String, String>> updateUser(@PathVariable String userId, @RequestBody Usuario usuario) {
	    try {
	        // Llamada al servicio para actualizar las publicaciones del usuario en Firestore
	        us.actualizarPublicacion(userId, usuario);
	        // Devolver mensaje de éxito en formato JSON
	        Map<String, String> response = new HashMap<>();
	        response.put("message", "Publicación actualizada exitosamente.");
	        return ResponseEntity.ok(response);
	    } catch (InterruptedException | ExecutionException e) {
	        // Devolver error en formato JSON
	        Map<String, String> response = new HashMap<>();
	        response.put("error", "Error al actualizar las publicaciones: " + e.getMessage());
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	    }
	}
	
	
	
	
	 @GetMapping("/obtenerUsuarios")//el metodo que obtiene todos los usuarios
	    public ResponseEntity<List<Usuario>> obtenerUsuarios() throws InterruptedException, ExecutionException {
	        List<Usuario> usuarios = us.obtenerUsuarios();
	        return ResponseEntity.ok(usuarios);
	    }
	 
	
	@GetMapping("/getImageUrl")
	public ResponseEntity<Map<String, String>> obtenerUrlImagen(@RequestParam String fileName) {
	    String url = sS.obtenerURL(fileName);
	    if (url != null) {
	        Map<String, String> response = new HashMap<>();
	        response.put("url", url);
	        return ResponseEntity.ok(response);
	    } else {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Imagen no encontrada"));
	    }
	}
	
	
	
	
	@PostMapping("/create/User")
	   public ResponseEntity<Void> crearUsuario(@RequestBody Usuario usuario, @RequestParam String uid) {
        try {
            us.crearUsuario(usuario, uid); // Usamos el uid para guardar el usuario en Firestore
            return ResponseEntity.status(HttpStatus.CREATED).build(); // Devuelve un 201 (Creado)
        } catch (InterruptedException | ExecutionException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(null); // Maneja los errores si ocurren
        }
    }
	
	 @GetMapping("/test")//un metodo de testeo para ver sie sta bien conectado el back con el front y bd
	 public ResponseEntity<String> test() {
	     return ResponseEntity.ok("El servidor está funcionando correctamente");
	 }
	
}