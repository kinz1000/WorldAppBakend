package com.example.nova2.modelo;



import java.util.ArrayList;
import java.util.List;

import com.google.cloud.firestore.annotation.DocumentId;



public class Usuario {


    private String id;
    private String nombre;
    private String nick;
    private String correo;
    private String password;
    private String descripcionUsuario;
    private List<Publicacion> publicacion; 
    private List<Comentarios> comentarios; //esto dejarlo asi
    private Float Calificacion; 
    private List<String> favoritos;
    private String foto;
    
    
    public String getFoto() {
		return foto;
	}

	public String getDescripcionUsuario() {
		return descripcionUsuario;
	}

	public void setDescripcionUsuario(String descripcionUsuario) {
		this.descripcionUsuario = descripcionUsuario;
	}

	public void setFoto(String foto) {
		this.foto = foto;
	}

	// Nueva lista de IDs de publicaciones favoritas
    // Constructor vacío necesario para Firebase
    public Usuario() {
    }

    // Constructor con parámetros
    public Usuario(String nombre, String nick, String correo, String password, List<Publicacion> p, List<Comentarios> comentarios) {
        this.nombre = nombre;
        this.nick = nick;
        this.correo = correo;
        this.password = password;
        this.setPublicacion(p);
        this.descripcionUsuario = "";
        this.setComentarios(comentarios);
        this.Calificacion=(float) 0;
        this.favoritos = new ArrayList<>(); 
        this.foto="";        // Asignación de la lista de imágenes
    }

    public List<Comentarios> getComentarios() {
		return comentarios;
	}

	
    public List<String> getFavoritos() {
        return favoritos;
    }

    public void setFavoritos(List<String> favoritos) {
        this.favoritos = favoritos;
    }


	public Float getCalificacion() {
		return Calificacion;
	}

	public void setCalificacion(Float calificacion) {
		Calificacion = calificacion;
	}

	public void setComentarios(List<Comentarios> comentarios) {
		this.comentarios = comentarios;
	}

	// Métodos getter y setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getNick() {
        return nick;
    }

    public void setNick(String nick) {
        this.nick = nick;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

	public List<Publicacion> getPublicacion() {
		return publicacion;
	}

	public void setPublicacion(List<Publicacion> publicacion) {
		this.publicacion = publicacion;
	}

	public String getDescripcion() {
		return descripcionUsuario;
	}

	public void setDescripcion(String descripcion) {
		this.descripcionUsuario = descripcion;
	}

  

	
}