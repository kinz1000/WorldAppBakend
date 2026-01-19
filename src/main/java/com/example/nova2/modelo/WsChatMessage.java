package com.example.nova2.modelo;

import com.google.cloud.firestore.annotation.DocumentId;
public class WsChatMessage {
    @DocumentId
    private String id;
    private String senderId;
    private String receiverId;
    private String content;
    private String timestamp; 
    private String idPubli;
    private WsChatMessageType type;
    private boolean isRead = false; 
  

    // Constructor sin argumentos (equivalente a @NoArgsConstructor)
    public WsChatMessage() {
    }

  
    public WsChatMessage(String senderId, String content, String receiverId, String timestamp, WsChatMessageType type,String idPubli) {
        this.senderId = senderId;
        this.content = content;
        this.receiverId = receiverId;
        this.timestamp = timestamp;
        this.type = type;
        this.isRead=false;
        this.idPubli=idPubli;
    }


	// Método estático para construir un objeto de tipo WsChatMessage (equivalente a @Builder)
    public static WsChatMessageBuilder builder() {
        return new WsChatMessageBuilder();
    }

    public String getIdPubli() {
		return idPubli;
	}


	public void setIdPubli(String idPubli) {
		this.idPubli = idPubli;
	}


	// Getter y setters
    public String getId() {
        return id;
    }

    public boolean isRead() {
		return isRead;
	}


	public void setRead(boolean isRead) {
		this.isRead = isRead;
	}


	public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public WsChatMessageType getType() {
        return type;
    }

    public void setType(WsChatMessageType type) {
        this.type = type;
    }

    public String getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(String timestamp) {
		this.timestamp = timestamp;
	}

	// Builder para WsChatMessage
    public static class WsChatMessageBuilder {
        private String senderId;
        private String receiverId;
        private String content;
        private String timestamp; 
        private WsChatMessageType type;
        private String idPubli;

        public WsChatMessageBuilder senderId(String senderId) {
            this.senderId = senderId;
            return this;
        }

        public WsChatMessageBuilder receiverId(String receiverId) {
            this.receiverId = receiverId;
            return this;
        }

        public WsChatMessageBuilder content(String content) {
            this.content = content;
            return this;
        }

        public WsChatMessageBuilder type(WsChatMessageType type) {
            this.type = type;
            return this;
        }

        public WsChatMessage build() {
            return new WsChatMessage(senderId, receiverId, content,timestamp , type,idPubli);
        }
    }
}