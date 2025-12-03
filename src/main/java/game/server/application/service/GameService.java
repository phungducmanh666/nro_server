package game.server.application.service;

import game.server.application.io.message.Message;

public class GameService {
    public static Message DialogMessage(String alert) {
        Message message = new Message(-26);
        message.getMyWriter().writeUTF(alert);
        return message;
    }
}
