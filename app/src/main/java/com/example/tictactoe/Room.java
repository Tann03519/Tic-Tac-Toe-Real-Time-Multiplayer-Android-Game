package com.example.tictactoe;

public class Room {
    private String roomId;
    private String host;

    public Room(){
    }

    public Room(String roomId, String host) {
        this.roomId = roomId;
        this.host = host;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getHost() {
        return host;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public void setHost(String host) {
        this.host = host;
    }
}
