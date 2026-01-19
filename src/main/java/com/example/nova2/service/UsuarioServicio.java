package com.example.nova2.service;



import java.util.ArrayList;

import java.util.List;
import java.util.concurrent.ExecutionException;

import org.json.JSONObject;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.nova2.modelo.Comentarios;
import com.example.nova2.modelo.Publicacion;
import com.example.nova2.modelo.Usuario;
import com.google.api.core.ApiFuture;

import com.google.cloud.firestore.CollectionReference;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;


@Service
public class UsuarioServicio {

    private final Firestore fireStore;

    public UsuarioServicio(Firestore fireStore) {
        this.fireStore = fireStore;
    }
    
    public String obtenerFoto(String userId) throws InterruptedException, ExecutionException {
        try {
            CollectionReference usuariosCollection = fireStore.collection("Usuarios_crud");
            ApiFuture<QuerySnapshot> querySnapshot = usuariosCollection.get();

            for (QueryDocumentSnapshot document : querySnapshot.get().getDocuments()) {
                Usuario usuario = document.toObject(Usuario.class);
                usuario.setId(document.getId());  // Asignamos el ID al usuario

                // Si el usuario no coincide con el userId, saltamos al siguiente
                if (!usuario.getId().equals(userId)) {
                    continue;
                }

                // Devolvemos solo el campo foto del usuario
                return usuario.getFoto();  // Devuelve el campo 'foto' del usuario
            }

        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error al obtener usuario: " + e.getMessage());
            throw new RuntimeException("Error al obtener usuario desde Firestore", e);
        }

        // Si no se encuentra el usuario, retornamos null o un valor por defecto
        return null;
    }
    
    public void actualizarFotoUsuario(String userId, String nuevaFoto) throws InterruptedException, ExecutionException {
        try {
            // Referencia al documento del usuario en Firestore
            DocumentReference usuarioDocRef = fireStore.collection("Usuarios_crud").document(userId);
            
            // Actualizamos el campo "foto" con la nueva URL o cadena que se pasó
            ApiFuture<WriteResult> writeResult = usuarioDocRef.update("foto", nuevaFoto);

            // Esperamos a que la actualización sea exitosa
            writeResult.get();
            System.out.println("Foto actualizada exitosamente para el usuario con ID: " + userId);
        } catch (InterruptedException | ExecutionException e) {
            System.err.println("Error al actualizar la foto del usuario: " + e.getMessage());
            throw e;  // Lanza la excepción para que sea manejada en la capa superior
        }
    }
    
    
    
    public List<String> obtenerFavoritosPorUsuarioId(String usuarioId) throws ExecutionException, InterruptedException {
        // Obtener la referencia al documento del usuario
        DocumentReference usuarioRef = fireStore.collection("Usuarios_crud").document(usuarioId);
        
        // Obtener el documento del usuario
        DocumentSnapshot snapshot = usuarioRef.get().get();
        
        // Verificar si el usuario existe
        if (snapshot.exists()) {
            // Obtener el objeto Usuario y sus favoritos
            Usuario usuario = snapshot.toObject(Usuario.class);
            List<String> favoritos = usuario.getFavoritos();
            
            // Si la lista de favoritos no es nula, devolverla; si no, devolver una lista vacía
            return favoritos != null ? favoritos : new ArrayList<>();
        } else {
            // Si el usuario no existe, lanzar una excepción o manejar el error
            throw new RuntimeException("Usuario no encontrado");
        }
    }
    
    
    public void eliminarPublicacionDeFavoritos(String usuarioId, String publicacionId) throws ExecutionException, InterruptedException {
        // Obtener la referencia al documento del usuario
        DocumentReference usuarioRef = fireStore.collection("Usuarios_crud").document(usuarioId);
        
        // Obtener el documento del usuario
        DocumentSnapshot snapshot = usuarioRef.get().get();
        
        // Verificar si el usuario existe
        if (snapshot.exists()) {
            // Obtener la lista actual de favoritos
            Usuario usuario = snapshot.toObject(Usuario.class);
            List<String> favoritos = usuario.getFavoritos();
            
            // Verificar si la lista de favoritos existe y contiene la publicación
            if (favoritos != null && favoritos.contains(publicacionId)) {
                // Eliminar la publicación de la lista de favoritos
                favoritos.remove(publicacionId);
                
                // Actualizar la lista de favoritos en Firestore
                usuarioRef.update("favoritos", favoritos);
                System.out.println("Publicación eliminada de favoritos: " + publicacionId);
            } else {
                // Si la publicación no está en favoritos
                System.out.println("La publicación no está en favoritos.");
            }
        } else {
            // Si el usuario no existe, lanzar una excepción o manejar el error
            throw new RuntimeException("Usuario no encontrado");
        }
    }

    
    public void agregarPublicacionAFavoritos(String usuarioId, String publicacionId) throws ExecutionException, InterruptedException {
        // Obtener la referencia al documento del usuario
        DocumentReference usuarioRef = fireStore.collection("Usuarios_crud").document(usuarioId);
        
        // Obtener el documento del usuario
        DocumentSnapshot snapshot = usuarioRef.get().get();
        
        // Verificar si el usuario existe
        if (snapshot.exists()) {
            // Obtener la lista actual de favoritos
            Usuario usuario = snapshot.toObject(Usuario.class);
            List<String> favoritos = usuario.getFavoritos();
            
            // Si la lista es null, inicializarla como una nueva lista vacía
            if (favoritos == null) {
                favoritos = new ArrayList<>();
            }
            
            // Agregar el ID de la publicación a la lista de favoritos (si no está ya en la lista)
            if (!favoritos.contains(publicacionId)) {
                favoritos.add(publicacionId);
            }
            
            // Actualizar la lista de favoritos en Firestore
            usuarioRef.update("favoritos", favoritos);
            System.out.println("Publicación añadida a favoritos: " + publicacionId);
        } else {
            // Si el usuario no existe, lanzar una excepción o manejar el error
            throw new RuntimeException("Usuario no encontrado");
        }
    }
    public Usuario obtenerUsuarioPorPublicacionId(String publicacionId) throws InterruptedException, ExecutionException {
        Usuario usuarioEncontrado = null;  // Variable para almacenar el usuario encontrado
        
        try {
            // Referencia a la colección de usuarios
            CollectionReference usuariosCollection = fireStore.collection("Usuarios_crud");
            ApiFuture<QuerySnapshot> querySnapshot = usuariosCollection.get();
            
            // Iteramos sobre todos los usuarios
            for (QueryDocumentSnapshot document : querySnapshot.get().getDocuments()) {
                Usuario usuario = document.toObject(Usuario.class);
                usuario.setId(document.getId());  // Asignamos el ID al usuario
                
                // Referencia a la subcolección de publicaciones de este usuario
                CollectionReference publicacionesRef = document.getReference().collection("publicacion");
                ApiFuture<QuerySnapshot> publicacionesSnapshot = publicacionesRef.get();
                
                // Iteramos por todas las publicaciones del usuario
                for (QueryDocumentSnapshot publiDoc : publicacionesSnapshot.get().getDocuments()) {
                    Publicacion publi = publiDoc.toObject(Publicacion.class);
                    publi.setId(publiDoc.getId());  // Asignamos el ID de la publicación
                    
                    // Si encontramos la publicación que buscamos, retornamos el usuario
                    if (publi.getId().equals(publicacionId)) {
                        usuario.setPublicacion(List.of(publi));  // Asignamos la publicación al usuario
                        usuarioEncontrado = usuario;  // Guardamos el usuario encontrado
                        break;  // Salimos del bucle de publicaciones ya que hemos encontrado la publicación
                    }
                }
                
                // Si encontramos el usuario, salimos del bucle de usuarios
                if (usuarioEncontrado != null) {
                    break;
                }
            }
            
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error al obtener usuarios: " + e.getMessage());
            throw new RuntimeException("Error al obtener usuarios desde Firestore", e);
        }
        
        return usuarioEncontrado;  // Retornamos el usuario encontrado (o null si no se encuentra)
    }
    
    
    
    public void establecerValoracion(String usuarioId, float calificacionTotal) throws ExecutionException, InterruptedException {
        // Obtener la referencia al documento del usuario
        DocumentReference usuarioRef = fireStore.collection("Usuarios_crud").document(usuarioId);
        
        // Obtener el documento del usuario
        DocumentSnapshot snapshot = usuarioRef.get().get();
        
        // Verificar si el usuario existe
        if (snapshot.exists()) {
            // Actualizar la calificación en el documento del usuario
            usuarioRef.update("Calificacion", calificacionTotal);
            System.out.println("Calificación establecida correctamente: " + calificacionTotal);
        } else {
            // Si el usuario no existe, puedes lanzar una excepción o manejar el error
            throw new RuntimeException("Usuario no encontrado");
        }
    }
    
    
    
    
    
    public void agregarComentario(String NombreUSer, String comentarioTexto, String usuarioId,String date,String calificacion) throws ExecutionException, InterruptedException {
        // Crear un objeto Comentarios con la información recibida
        Comentarios comentario = new Comentarios();
        comentario.setUsuarioNombre(NombreUSer);  // Usamos el ID del usuario como nombre (o lo puedes buscar por nombre en Firestore)
        comentario.setComentarioTexto(comentarioTexto);
        comentario.setHoraDia(date);  // La hora actual
comentario.setCalificacion(calificacion);
        // Obtener la referencia a la colección "comentarios" de Firestore
        CollectionReference comentariosRef = fireStore.collection("Usuarios_crud")
                .document(usuarioId)  // El ID de la publicación
                .collection("Comentarios");  // Subcolección de comentarios

        // Guardar el comentario en Firestore y obtener el documento recién creado
        DocumentReference comentarioRef = comentariosRef.add(comentario).get();
        
        // Retornar el ID del comentario agregado
        
    }
    
    
    
    
    
    
    
    public boolean eliminarComentario(String usuarioId, String comentarioId) throws ExecutionException, InterruptedException {
        // Lógica para eliminar el comentario
        DocumentReference usuarioRef = fireStore.collection("Usuarios_crud").document(usuarioId);
        CollectionReference comentariosRef = usuarioRef.collection("Comentarios");
        DocumentReference comentarioRef = comentariosRef.document(comentarioId);
        
        if (comentarioRef.get().get().exists()) {
            comentarioRef.delete().get();
            return true;
        } else {
            return false; // Comentario no encontrado
        }
    }
    
    
    // Método para obtener todos los comentarios de un usuario específico por su ID
    public List<Comentarios> obtenerComentariosPorUsuario(String userId) throws InterruptedException, ExecutionException {
        List<Comentarios> comentariosList = new ArrayList<>();
        
        // Referencia al documento del usuario específico
        DocumentReference usuarioDocRef = fireStore.collection("Usuarios_crud").document(userId);
        
        // Referencia a la subcolección de comentarios del usuario
        CollectionReference comentariosRef = usuarioDocRef.collection("Comentarios");
        
        // Obtener todos los comentarios de esa subcolección
        ApiFuture<QuerySnapshot> comentariosSnapshot = comentariosRef.get();

        // Iterar por los comentarios y agregarlos a la lista
        for (QueryDocumentSnapshot comentarioDoc : comentariosSnapshot.get().getDocuments()) {
            Comentarios comentario = comentarioDoc.toObject(Comentarios.class);
            comentario.setId(comentarioDoc.getId()); // Asignar el ID del documento
            comentariosList.add(comentario);
        }
        
        return comentariosList; // Devuelve la lista de comentarios del usuario
    }
    
    
    public void actualizarEstadoPublicacion(String userId, String publicacionId, String estadoPubli) 
            throws InterruptedException, ExecutionException {
        // Get the reference to the user's document
        DocumentReference usuarioDocRef = fireStore.collection("Usuarios_crud").document(userId);
        // Get the reference to the subcollection of publications
        CollectionReference publicacionesRef = usuarioDocRef.collection("publicacion");

        // Find the publication by its ID
        DocumentReference publicacionDocRef = publicacionesRef.document(publicacionId);
        ApiFuture<DocumentSnapshot> documentSnapshot = publicacionDocRef.get();

        // Check if the publication exists
        DocumentSnapshot document = documentSnapshot.get();
        if (document.exists()) {
            // Get the Publicacion object
            Publicacion publicacion = document.toObject(Publicacion.class);

            // Update the publication status with the given estadoPubli
            publicacion.setEstadoPubli(estadoPubli);

            // Update the publication in the database
            ApiFuture<WriteResult> writeResult = publicacionDocRef.update("estadoPubli", estadoPubli);

            // Wait for the update to complete
            writeResult.get();
        } else {
            System.out.println("No se encontró la publicación con ID: " + publicacionId);
        }
    }
    
    
    
    
    
    
    
    
    
    
    public List<Publicacion> obtenerTodasLasPublicaciones() throws InterruptedException, ExecutionException {
        List<Publicacion> publicaciones = new ArrayList<>();
        try {
            // Referencia a la colección de usuarios
            CollectionReference usuariosCollection = fireStore.collection("Usuarios_crud");
            ApiFuture<QuerySnapshot> querySnapshot = usuariosCollection.get();

            // Iterar por cada usuario
            for (QueryDocumentSnapshot usuarioDoc : querySnapshot.get().getDocuments()) {
                // Referencia a la subcolección de publicaciones
                CollectionReference publicacionesRef = usuarioDoc.getReference().collection("publicacion");
                ApiFuture<QuerySnapshot> publicacionesSnapshot = publicacionesRef.get();

                // Agregar las publicaciones a la lista
                for (QueryDocumentSnapshot publiDoc : publicacionesSnapshot.get().getDocuments()) {
                    Publicacion publicacion = publiDoc.toObject(Publicacion.class);
                    publicacion.setId(publiDoc.getId()); // Asignar el ID del documento
                    publicaciones.add(publicacion);
                }
            }
        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error al obtener publicaciones: " + e.getMessage());
            throw new RuntimeException("Error al obtener publicaciones desde Firestore", e);
        }
        return publicaciones; // Devuelve todas las publicaciones
    }
    
    
    
    public Usuario obtenerUsuarioPorId(String userId) throws InterruptedException, ExecutionException {
        DocumentReference usuarioDocRef = fireStore.collection("Usuarios_crud").document(userId);
        
        // Obtener los datos del usuario
        ApiFuture<DocumentSnapshot> future = usuarioDocRef.get();
        
        // Esperar el resultado y obtener el documento
        DocumentSnapshot document = future.get();
        
        // Si el documento no existe, retornar null
        if (!document.exists()) {
            return null;
        }
        
        // Convertir el documento a un objeto Usuario
        Usuario usuario = document.toObject(Usuario.class);
        usuario.setId(document.getId()); // Asignar el ID del documento como el ID del usuario
        
        // Obtener las publicaciones del usuario
        CollectionReference publicacionesRef = usuarioDocRef.collection("publicacion");
        ApiFuture<QuerySnapshot> publicacionesSnapshot = publicacionesRef.get();
        
        List<Publicacion> publicaciones = new ArrayList<>();
        for (QueryDocumentSnapshot publiDoc : publicacionesSnapshot.get().getDocuments()) {
            Publicacion publi = publiDoc.toObject(Publicacion.class);
            publi.setId(publiDoc.getId()); // Asignar el ID de la publicación
            publicaciones.add(publi);
        }
        
        usuario.setPublicacion(publicaciones);  // Asignamos las publicaciones al usuario
        CollectionReference comentariosRef = usuarioDocRef.collection("Comentarios");
        ApiFuture<QuerySnapshot> comentariosSnapshot = comentariosRef.get();
        
        List<Comentarios> comentarios = new ArrayList<>();
        for (QueryDocumentSnapshot comentDoc : comentariosSnapshot.get().getDocuments()) {
            Comentarios comentario = comentDoc.toObject(Comentarios.class);
            comentario.setId(comentDoc.getId()); // Asignar el ID del comentario
            comentarios.add(comentario);
        }
        
        usuario.setComentarios(comentarios);  // Asignamos los comentarios al usuario
        
        return usuario;
      
        }
    
    
    
    
    
    
    
    
    
    public String obtenerIdPorCorreo(String correo) throws InterruptedException, ExecutionException {
        // Referencia a la colección de usuarios
        CollectionReference usuariosCollection = fireStore.collection("Usuarios_crud");
        
        // Consulta para buscar el usuario por correo
        ApiFuture<QuerySnapshot> query = usuariosCollection.whereEqualTo("correo", correo).get();

        // Obtener los documentos que coinciden con el correo
        QuerySnapshot querySnapshot = query.get();
        
        // Si no hay resultados, devolver un valor indicando que no se encontró
        if (querySnapshot.isEmpty()) {
            return "Usuario no encontrado";
        }

        // Si encontramos el usuario, obtenemos el ID del primer documento
        QueryDocumentSnapshot document = querySnapshot.getDocuments().get(0);
        return document.getId();  // Devolvemos el ID del usuario
    }

    
    // Método para actualizar la publicación del usuario
    public void actualizarPublicacion(String userId, Usuario usuario) throws InterruptedException, ExecutionException {
        DocumentReference usuarioDocRef = fireStore.collection("Usuarios_crud").document(userId);
        CollectionReference publicacionesRef = usuarioDocRef.collection("publicacion");

        // Actualizamos las publicaciones en la base de datos
        for (Publicacion publi : usuario.getPublicacion()) {
            // Si tiene latitud y longitud, geocodificamos y actualizamos la ubicación
            if (publi.getUbicacion() != null) {
                String[] coords = publi.getUbicacion().split(","); // Suponiendo que la ubicación está en formato "Lat: ..., Lon: ..."
                if (coords.length == 2) {
                    // Limpiar el texto de latitud y longitud eliminando "Lat:" y "Lon:"
                    String latString = coords[0].replace("Lat:", "").trim();  // Elimina "Lat:" y espacios
                    String lonString = coords[1].replace("Lon:", "").trim();  // Elimina "Lon:" y espacios

                    try {
                        // Convertir las cadenas limpiadas a valores numéricos
                        double lat = Double.parseDouble(latString);
                        double lon = Double.parseDouble(lonString);

                        // Llamar al servicio de geocodificación
                        String readableLocation = geocodeLocation(lat, lon);

                        // Si la geocodificación es exitosa, actualizamos la ubicación
                        publi.setUbicacion(readableLocation != null ? readableLocation : publi.getUbicacion());
                    } catch (NumberFormatException e) {
                        // Si no se puede convertir a número, no actualizamos la ubicación
                        System.err.println("Error al convertir las coordenadas: " + e.getMessage());
                    }
                }
            }
            publicacionesRef.add(publi);
        }
    }
    
    public String geocodeLocation(double lat, double lon) {
        try {
            // Construir la URL de la API de Nominatim
            String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=" + lat + "&lon=" + lon;
            RestTemplate restTemplate = new RestTemplate();
            
            // Hacer la solicitud HTTP GET
            String response = restTemplate.getForObject(url, String.class);
            
            // Parsear la respuesta (suponiendo que se obtiene un JSON válido)
            // Extraemos el 'display_name' de la respuesta JSON (utilizando alguna librería JSON o manualmente)
            JSONObject jsonResponse = new JSONObject(response);
            return jsonResponse.optString("display_name", null);  // Devolver display_name o null si no se encuentra
        } catch (Exception e) {
            System.err.println("Error al geocodificar coordenadas: " + e.getMessage());
            return null;
        }
    }
    
    
    
    
    

    public List<Usuario> obtenerUsuarios() throws InterruptedException, ExecutionException {
        List<Usuario> usuarios = new ArrayList<>();
        try {
            CollectionReference usuariosCollection = fireStore.collection("Usuarios_crud");
            ApiFuture<QuerySnapshot> querySnapshot = usuariosCollection.get();

            for (QueryDocumentSnapshot document : querySnapshot.get().getDocuments()) {
                Usuario usuario = document.toObject(Usuario.class);
                usuario.setId(document.getId());  // Asignamos el ID al usuario

                // Ahora obtenemos las imágenes de la subcolección 'Imagen' para cada usuario
                CollectionReference publisCollection = document.getReference().collection("publicacion");
                ApiFuture<QuerySnapshot> imagenesSnapshot = publisCollection.get();
                
                List<Publicacion> publicaciones = new ArrayList<>();

                for (QueryDocumentSnapshot imagenDoc : imagenesSnapshot.get().getDocuments()) {
                    Publicacion publi = imagenDoc.toObject(Publicacion.class);
                    publi.setId(imagenDoc.getId());

     
                    List<String> imagenUrls = new ArrayList<>();
                    if (publi.getImagen() != null) {
                        imagenUrls.addAll(publi.getImagen()); 
                    }

                    
                    publi.setImagen(imagenUrls);  // Asignamos las URLs a la imagen
                    publicaciones.add(publi);
                }

                usuario.setPublicacion(publicaciones);  // Asignamos las imágenes al usuario
                usuarios.add(usuario);  // Añadimos el usuario completo con sus imágenes a la lista
            }

        } catch (InterruptedException | ExecutionException e) {
            System.out.println("Error al obtener usuarios: " + e.getMessage());
            throw new RuntimeException("Error al obtener usuarios desde Firestore", e);
        }

        return usuarios;
    }






    
    
    
    
    
    
    
    
    
    
    public String crearUsuario(Usuario usuario, String uid) throws InterruptedException, ExecutionException {
        // Asignamos el uid al id del usuario
        usuario.setId(uid);

        // Guardamos el documento de usuario en Firestore con el uid como ID
        ApiFuture<WriteResult> addedDocRef = fireStore.collection("Usuarios_crud")
                                                             .document(uid) // Usamos el uid como ID del documento
                                                             .set(usuario); // Usamos el método set para guardar el documento
        
        return uid; // Devolvemos el uid (ID del usuario creado)
    }
	
	
	
	
   
}