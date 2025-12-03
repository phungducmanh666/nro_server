package game.server.application.handler;

import game.server.application.io.message.Message;

public interface IMessageHandler {
    public void onMessage(Message message);
}
