package game.server.application.io.client;

import game.server.application.handler.ClientHandler;
import game.server.application.io.MessageCollector;
import game.server.application.io.MessageSender;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientIO {
    private MessageCollector messageCollector;
    private MessageSender messageSender;

    public ClientIO(ClientHandler clientHandler) {
        this.messageCollector = new MessageCollector(clientHandler);
        this.messageSender = new MessageSender(clientHandler);
    }

    public void start() {
        messageCollector.start();
        messageSender.start();
    }

    public void stop() {
        messageCollector.stop();
        messageSender.stop();
    }
}
