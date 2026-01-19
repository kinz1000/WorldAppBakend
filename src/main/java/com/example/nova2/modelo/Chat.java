package com.example.nova2.modelo;

import java.util.List;

import com.google.cloud.firestore.annotation.DocumentId;

public class Chat {

    @DocumentId
    private String id; // El ID del chat (puede ser generado a partir de los IDs de los dos usuarios)
    private String idPubli;
    private String urlImagen;
    private String titulo;
   // private Integer unreadMessages; 
    private List<WsChatMessage> messages; // Lista de mensajes dentro del chat

    // Constructor vacío necesario para Firebase
    public Chat() {
    }

   

    public Chat(String id, String idPubli,String urlImagen,String titulo) {
		super();
		this.id = id;
		this.idPubli = idPubli;
		this.urlImagen= urlImagen;
		this.titulo=titulo;
		//this.unreadMessages=0;
	}



/*	public Integer getUnreadMessages() {
		return unreadMessages;
	}
*/


    /*	public void setUnreadMessages(Integer unreadMessages) {
		this.unreadMessages = unreadMessages;
	}
*/



	public String getTitulo() {
		return titulo;
	}



	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}



	public String getUrlImagen() {
		return urlImagen;
	}



	public void setUrlImagen(String urlImagen) {
		this.urlImagen = urlImagen;
	}



	public String getIdPubli() {
		return idPubli;
	}



	public void setIdPubli(String idPubli) {
		this.idPubli = idPubli;
	}



	// Métodos getter y setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<WsChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<WsChatMessage> messages) {
        this.messages = messages;
    }

    // Otros métodos si son necesarios
}