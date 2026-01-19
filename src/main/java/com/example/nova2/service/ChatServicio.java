package com.example.nova2.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.springframework.stereotype.Service;

import com.example.nova2.modelo.Chat;


import com.example.nova2.modelo.WsChatMessage;
import com.example.nova2.modelo.WsChatMessageType;
import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.DocumentReference;
import com.google.cloud.firestore.DocumentSnapshot;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import com.google.cloud.firestore.WriteResult;

@Service
public class ChatServicio {
	
	  private final Firestore fireStore;

	  private final StorageServicio sS;
	  

	  public void markMessagesAsRead(String receiverId) {
		    try {
		        // Obtén los mensajes que no han sido leídos por el receptor
		        ApiFuture<QuerySnapshot> future = fireStore.collection("Chats")
		                .whereEqualTo("receiverId", receiverId)
		                .whereEqualTo("read", false)
		                .get();

		        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

		        // Itera sobre los mensajes y marca como leídos
		        for (QueryDocumentSnapshot document : documents) {
		            String messageId = document.getId();  // Obtener el ID del mensaje
		            DocumentReference messageRef = fireStore.collection("Chats")
		                    .document(document.getReference().getId())
		                    .collection("messages") // Subcolección de mensajes
		                    .document(messageId);

		            // Actualizar el estado 'read' del mensaje a true
		            ApiFuture<WriteResult> updateFuture = messageRef.update("read", true);
		            
		            // Bloquea el hilo y espera que se complete la actualización
		            updateFuture.get();  // Este es el paso sincrónico

		         
		        }
		    } catch (InterruptedException | ExecutionException e) {
		        e.printStackTrace();
		        throw new RuntimeException("Error al marcar los mensajes como leídos", e);
		    }
		}
	  
	  
	  
	  
	  
	  
	  
	  
	  
	  
	  
	  
	  public String validarChatId(String senderId, String receiverId,String idPubli) {
		    try {
		        // Buscar todos los chats
		        ApiFuture<QuerySnapshot> future = fireStore.collection("Chats").get(); 
		        List<QueryDocumentSnapshot> documents = future.get().getDocuments();

		        // Recorrer los documentos de chats
		        for (QueryDocumentSnapshot document : documents) {
		            String chatId = document.getId(); // Obtener el chatId de la colección principal
		            Chat chat = document.toObject(Chat.class); 
		            System.out.println("==========================delchat==========================="+chat.getIdPubli());
		            System.out.println("==========================la que se pasa==========================="+idPubli);/// Convertir el documento a un objeto Chat
		            String idPublichat=chat.getIdPubli();
		            
		            // Verificar si el chat contiene tanto el senderId como el receiverId en cualquier orden
		            // y si el idPubli es correcto
		            if (chatId.contains(senderId) && chatId.contains(receiverId) &&(idPublichat.equals(idPubli))) {
		                return chatId; // Retornar el chatId si todo es válido
		            }
		        }
		    } catch (InterruptedException | ExecutionException e) {
		        e.printStackTrace();
		        throw new RuntimeException("Error al obtener el chatId", e);
		    }

		    // Si no se encuentra el chat, lanzar una excepción o manejar el caso según sea necesario
		    throw new IllegalArgumentException("No se encontró un chat válido para los IDs proporcionados");
		}
	
	  
	   public List<WsChatMessage> obtenerMensajesPorChatId(String chatId) {
	        List<WsChatMessage> messages = new ArrayList<>();

	        try {
	            // Obtener los mensajes de la subcolección "messages" del chat específico
	            ApiFuture<QuerySnapshot> future = fireStore.collection("Chats")
	                    .document(chatId)
	                    .collection("messages") // Subcolección "messages"
	                    .get(); // Obtener los documentos (mensajes)

	            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
	            for (QueryDocumentSnapshot document : documents) {
	                // Convertir cada documento a un objeto Message
	            	WsChatMessage message = document.toObject(WsChatMessage.class);
	                messages.add(message);
	            }
	        } catch (InterruptedException | ExecutionException e) {
	            e.printStackTrace();
	            throw new RuntimeException("Error al obtener los mensajes", e);
	        }

	        return messages; // Retornar la lista de mensajes encontrados
	    }

	  
	  
	  
	  
	  
	  
	  
	  
	  

	    // Constructor donde StorageServicio se inyecta correctamente
	    public ChatServicio(Firestore fireStore, StorageServicio sS) {
	        this.fireStore = fireStore;
	        this.sS = sS;  // Asegúrate de que no se esté asignando 'null'
	    }
	    
	    public List<Chat> obtenerChatsPorId(String partialId) {
	        List<Chat> chats = new ArrayList<>();

	        try {
	            // Buscar todos los chats
	            ApiFuture<QuerySnapshot> future = fireStore.collection("Chats").get(); 

	            List<QueryDocumentSnapshot> documents = future.get().getDocuments();
	            for (QueryDocumentSnapshot document : documents) {
	                String chatId = document.getId(); // El chatId de la colección principal
	                
	                // Verificamos si el chatId contiene el partialId
	                if (chatId.contains(partialId)) {
	                    // Si el chatId coincide, obtenemos los mensajes
	                    Chat chat = document.toObject(Chat.class);
	                    chat.setId(chatId); // Establecer el ID del chat

	                    // Recuperar mensajes del chat
	                    ApiFuture<QuerySnapshot> messagesFuture = fireStore.collection("Chats")
	                            .document(chatId)
	                            .collection("messages") // Subcolección "messages"
	                            .get();

	                    List<QueryDocumentSnapshot> messagesDocuments = messagesFuture.get().getDocuments();
	                    List<WsChatMessage> messages = new ArrayList<>();
	                    
	                    // Recorrer los mensajes y añadirlos a la lista de mensajes
	                    for (QueryDocumentSnapshot messageDoc : messagesDocuments) {
	                    	WsChatMessage message = messageDoc.toObject(WsChatMessage.class);
	                        messages.add(message);
	                    }

	                    // Establecer los mensajes al chat
	                    chat.setMessages(messages); // Aquí asignamos los mensajes al chat

	                    // Agregar el chat con sus mensajes a la lista
	                    chats.add(chat);
	                }
	            }
	        } catch (InterruptedException | ExecutionException e) {
	            e.printStackTrace();
	            throw new RuntimeException("Error al obtener los chats y sus mensajes", e);
	        }

	        return chats; // Retornamos los chats encontrados
	    }
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    public void crearChat(String usuarioId, String usuario2Id, String publicacionId, String urlImagen, String titulo) throws InterruptedException, ExecutionException {
	        // Paso 1: Verificar el estado de la publicación
	        String estadoPublicacion = obtenerEstadoPublicacion(publicacionId);
	        
	        // Paso 2: Si la publicación está vendida o finalizada, no crear el chat
	        if ("VENDIDO".equalsIgnoreCase(estadoPublicacion) || "FINALIZADO".equalsIgnoreCase(estadoPublicacion)) {
	            System.out.println("No se puede crear el chat. La publicación ya está vendida o finalizada.");
	            return; // Sale del método sin crear el chat
	        }

	        // Paso 3: Si la publicación está disponible, continuar con la creación del chat
	        String chatId = generarChatId(usuarioId, usuario2Id, publicacionId); // Genera un ID único para el chat

	        // Obtener la URL de la imagen de la publicación
	        String urlIamgenPublica = sS.obtenerURL(extraerNombreImagen(urlImagen));

	        // Crear un nuevo objeto chat (sin mensajes por ahora)
	        Chat nuevoChat = new Chat(chatId, publicacionId, urlIamgenPublica, titulo);

	        // Guardar el chat en Firestore
	        ApiFuture<WriteResult> future = fireStore.collection("Chats")
	                .document(chatId) // Usar el ID generado como el documento del chat
	                .set(nuevoChat);   // Guardar el chat

	        try {
	            future.get(); // Esperar que el chat se guarde correctamente
	            System.out.println("Chat creado correctamente.");
	        } catch (InterruptedException | ExecutionException e) {
	            e.printStackTrace();
	            throw new RuntimeException("Error al guardar el chat", e); // Lanza una excepción si hay un error
	        }
	    }

	    // Método para obtener el estado de una publicación
	    private String obtenerEstadoPublicacion(String publicacionId) throws InterruptedException, ExecutionException {
	        // Aquí debes consultar la base de datos (por ejemplo, Firestore) para obtener el estado de la publicación
	        // Suponiendo que tienes una colección de publicaciones y cada documento tiene un campo "estado"
	        DocumentSnapshot docSnapshot = fireStore.collection("Publicaciones")
	                .document(publicacionId)
	                .get()
	                .get();

	        if (docSnapshot.exists()) {
	            return docSnapshot.getString("estadoPubli"); // Obtener el estado de la publicación
	        } else {
	            System.out.println("La publicación no existe.");
	            return "desconocido"; // Retorna un estado por defecto si la publicación no existe
	        }
	    }
	    public String extraerNombreImagen(String urlImagen) {
	        // Verifica si la URL comienza con "gs://"
	    	   if (urlImagen != null && urlImagen.startsWith("gs://")) {
	    	        // Eliminar "gs://" de la URL
	    	        String path = urlImagen.substring(5); // Elimina "gs://"
	    	        
	    	        // Obtener el nombre del archivo (la última parte después del "/")
	    	        int lastSlashIndex = path.lastIndexOf('/');
	    	        if (lastSlashIndex != -1) {
	    	            return path.substring(lastSlashIndex + 1); // Extrae el nombre de la imagen
	    	        } else {
	    	            // Si no hay '/', la URL solo contiene el nombre del archivo
	    	            return path;
	    	        }
	    	    }
	        // Si la URL no es válida o no empieza con "gs://", devolver un valor predeterminado o null
	        return urlImagen;
	    }
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    public void enviarMensaje(String chatId, String senderId, String receiverId, String content,String tiempohora,String idPubli) {
	        // Crear el nuevo mensaje con el orden correcto de los parámetros
	        WsChatMessage nuevoMensaje = new WsChatMessage(senderId, content, receiverId,tiempohora, WsChatMessageType.CHAT,idPubli);

	        // Guardar el mensaje en Firestore
	        ApiFuture<DocumentReference> future = fireStore.collection("Chats")
	                .document(chatId)
	                .collection("messages") // Subcolección de mensajes
	                .add(nuevoMensaje); // Agregar el mensaje a la subcolección

	        try {
	            // Aquí puedes manejar cualquier lógica adicional si es necesario
	            future.get(); // Esperar que el mensaje se guarde correctamente
	        } catch (InterruptedException | ExecutionException e) {
	            e.printStackTrace(); // Manejo de excepciones
	            throw new RuntimeException("Error al guardar el mensaje", e);
	        }
	    }

	  
	    
	    
	    
	    
	    
	    
	    
	    public void ObtenerChatsPorId(String id) {
	    	
	    	
	    }
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    
	    private String generarChatId(String usuarioId, String usuario2Id,String idpubli) {
	        // Lógica para generar un ID único para el chat (puede ser un hash de los dos IDs, por ejemplo)
	        return usuarioId + "-" + usuario2Id+"-"+idpubli;
	    }
	    
	    
	    
	    
	    
	    
	    

	}



