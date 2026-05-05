package com.example.pawpet;

import java.sql.Timestamp;
import java.util.List;

public class ChatroomModel {
    String sender;
    String receiver;
    String message;

    public ChatroomModel() {
    }

    public ChatroomModel(String sender, String receiver, String message) {
        this.sender = sender;
        this.receiver = receiver;
        this.message = message;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
