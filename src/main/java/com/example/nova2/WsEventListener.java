package com.example.nova2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import com.example.nova2.modelo.WsChatMessage;
import com.example.nova2.modelo.WsChatMessageType;

@Component
public class WsEventListener {

    // Logger manualmente declarado
    private static final Logger log = LoggerFactory.getLogger(WsEventListener.class);

    // Dependencia inyectada manualmente
    private final SimpMessageSendingOperations messageSendingOperations;
    // Constructor para inyectar SimpMessageSendingOperations
    public WsEventListener(SimpMessageSendingOperations messageSendingOperations) {
        this.messageSendingOperations = messageSendingOperations;
    }

    @EventListener
    public void handleWsDisconnectListener(SessionDisconnectEvent event) {
        // Obtener los detalles del evento de desconexión
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) headerAccessor.getSessionAttributes().get("username");

        // Si el usuario está conectado, manejar la desconexión
        if (username != null) {
            // Usar el logger para registrar que el usuario se desconectó
            log.info("User disconnected: {}", username);

            // Crear un mensaje de salida
            WsChatMessage message = WsChatMessage.builder()
                    .type(WsChatMessageType.LEAVE)
                    .senderId(username)
                    .build();

            // Enviar el mensaje al broker para que todos los suscriptores reciban la actualización
            messageSendingOperations.convertAndSend("/topic/public", message);
        }
    }
}