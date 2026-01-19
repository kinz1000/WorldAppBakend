package com.example.nova2;




import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import com.example.nova2.modelo.WsChatMessage;
import com.example.nova2.service.ChatServicio;



@Controller
public class WebSocketController {

	   private final ChatServicio cS;

	  
	    public WebSocketController(ChatServicio chatService) {
	        this.cS = chatService;
	    }



    @MessageMapping("chat.sendMessage")  // Maps messages sent to "chat.sendMessage" WebSocket destination
    @SendTo("/topic/public")  // Specifies that the return message will be sent to "/topic/public"
    public WsChatMessage sendMessage(
            @Payload WsChatMessage msg)
          {
        // Log the sender and content of the message for debugging
        System.out.println("Message received from " + msg.getSenderId() + ": " +msg.getIdPubli()+ ": " + msg.getContent()+ "--- " +msg.getReceiverId()+ ": " +msg.getTimestamp());
    
     
//buscamos el chat que tenga los dos ids reciverid y sender
   String chatId=     cS.validarChatId( msg.getSenderId(),msg.getReceiverId(),msg.getIdPubli());
        
        
        
      
        
        
        cS.enviarMensaje(chatId, msg.getSenderId(), msg.getReceiverId(), msg.getContent(),msg.getTimestamp(),msg.getIdPubli());
        
        // Broadcast the message to all subscribers on the "/topic/public" topic
        return msg;
    }

    @MessageMapping("chat.addUser")  // Maps messages sent to "chat.addUser" WebSocket destination
    @SendTo("/topic/chat")  // Specifies that the return message will be sent to "/topic/chat"
    public WsChatMessage addUser(@Payload WsChatMessage msg, SimpMessageHeaderAccessor headerAccessor) {
    	 System.out.println("Mensaje recibido: " + msg);
    	    System.out.println("SenderId: " + msg.getSenderId());
        try {
        	
            // Verificar si el senderId es nulo o vacío antes de proceder
            if (msg.getSenderId() == null || msg.getSenderId().trim().isEmpty()) {
                throw new IllegalArgumentException("El senderId no puede ser nulo o vacío ");
            }

            // Almacenar el username en las sesiones de WebSocket
            headerAccessor.getSessionAttributes().put("username", msg.getSenderId());

            // Registrar cuando un usuario se une al chat
            System.out.println("User joined: " + msg.getSenderId());

            // Enviar el mensaje a todos los suscriptores del tema "/topic/chat"
            return msg;
        } catch (IllegalArgumentException e) {
            // Captura errores relacionados con la validación de datos
            System.err.println("Error al procesar el usuario: " + e.getMessage());
            // Se podría devolver un mensaje de error al cliente o realizar alguna otra acción
            return msg;
        } catch (Exception e) {
            // Captura cualquier otro tipo de excepción no esperada
            System.err.println("Error inesperado al procesar la solicitud: " + e.getMessage());
            e.printStackTrace(); // Muestra el seguimiento de la pila para depuración

            // Retorna un mensaje genérico de error si ocurrió un problema
          return msg;
        }
    }

}