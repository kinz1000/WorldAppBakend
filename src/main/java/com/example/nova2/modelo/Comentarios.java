package com.example.nova2.modelo;

import java.util.List;

import com.google.cloud.firestore.annotation.DocumentId;

public class Comentarios {
	  @DocumentId
	    private String id; // Identificador único de la imagen en Firestore
	    private String UsuarioNombre; // Descripción de la imagen
	    private String ComentarioTexto;
	    private String HoraDia;
	    private String Calificacion; // Calificación (1 a 5 estrellas)
	    
		public String getId() {
			return id;
		}
		public void setId(String id) {
			this.id = id;
		}
	
		public String getComentarioTexto() {
			return ComentarioTexto;
		}
		public void setComentarioTexto(String comentarioTexto) {
			ComentarioTexto = comentarioTexto;
		}
		public String getHoraDia() {
			return HoraDia;
		}
		public void setHoraDia(String horaDia) {
			HoraDia = horaDia;
		}
		public String getUsuarioNombre() {
			return UsuarioNombre;
		}
		public void setUsuarioNombre(String usuarioNombre) {
			UsuarioNombre = usuarioNombre;
		}
		public String getCalificacion() {
			return Calificacion;
		}
		public void setCalificacion(String calificacion) {
			Calificacion = calificacion;
		}
	
	    
	    
	    
}
