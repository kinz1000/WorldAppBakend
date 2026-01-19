package com.example.nova2;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.nova2.modelo.Chat;
import com.example.nova2.modelo.WsChatMessage;
import com.example.nova2.service.ChatServicio;


@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatServicio cS;

    public ChatController(ChatServicio chatService) {
        this.cS = chatService;
    }

 

    @GetMapping("/getMessages")
    public ResponseEntity<List<WsChatMessage>> obtenerMensajes(@RequestParam String chatId) {
        try {
            List<WsChatMessage> messages = cS.obtenerMensajesPorChatId(chatId);
            if (messages.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT); // No se encontraron mensajes
            }
            return new ResponseEntity<>(messages, HttpStatus.OK); // Devuelve los mensajes encontrados
        } catch (Exception e) {
            return null;// Error al procesar la solicitud
        }
    }
    
    
    
    
    
    
    
    @GetMapping("/getChats")
    public ResponseEntity<List<Chat>> obtenerChats(@RequestParam String partialId) {
        try {
            List<Chat> chats = cS.obtenerChatsPorId(partialId);
            if (chats.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT); // No se encontraron chats
            }
            return new ResponseEntity<>(chats, HttpStatus.OK); // Devuelve los chats encontrados
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR); // Error al procesar la solicitud
        }
    }
    
    @PostMapping("/createChat")
    public ResponseEntity<Void> crearChat(@RequestParam String senderId, @RequestParam String receiverId, @RequestParam String publicacionId, @RequestParam String urlImagen, @RequestParam String titulo) {
        try {
        	 
            cS.crearChat(senderId, receiverId, publicacionId,urlImagen,titulo);
         
            return ResponseEntity.status(HttpStatus.CREATED).build(); // Devuelve un 201 (Creado)
        }catch (Exception e) {
                e.printStackTrace();  // Esto imprimirá la traza de la excepción
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null); // Devuelve un 500 si hay un error en el servidor
            }
    }
    
    @PostMapping("/sendMessage")
    public ResponseEntity<Map<String, String>> enviarMensaje(
            @RequestParam String chatId,
            @RequestParam String senderId,
            @RequestParam String receiverId,
            @RequestParam String content) {
        try {
        
         //   cS.enviarMensaje(chatId, senderId, receiverId, content);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Mensaje enviado correctamente");
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            Map<String, String> response = new HashMap<>();
            response.put("message", "Error al enviar el mensaje");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
}