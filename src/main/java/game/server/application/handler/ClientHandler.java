package game.server.application.handler;

import java.io.IOException;
import java.net.Socket;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import game.server.application.data.client.ClientDeviceInfo;
import game.server.application.data.client.ClientKey;
import game.server.application.data.client.ClientNet;
import game.server.application.io.client.ClientIO;
import game.server.application.io.message.Message;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientHandler {

    private static final Logger LOGGER = LogManager.getLogger(ClientHandler.class);

    public static int baseId = 0;

    private int id;
    private ClientKey key;
    private ClientNet net;
    private IMessageHandler messageHandler;
    private ClientIO io;
    private ClientDeviceInfo deviceInfo;

    public ClientHandler(Socket clientSocket, String ipv4) throws IOException {
        init(clientSocket, ipv4);
        start();
    }

    private void init(Socket clientSocket, String ipv4) throws IOException {
        this.id = baseId++;
        this.net = new ClientNet(clientSocket, ipv4);
        this.key = new ClientKey();
        this.io = new ClientIO(this);
        this.messageHandler = new Controller(this);
    }

    private void start() {
        this.io.start();
        LOGGER.info(String.format("Đã kết nối với client: [%s]", this.getNet().getIpv4()));
    }

    public void stop() {
        this.io.stop();
        try {
            this.net.close();
        } catch (Exception e) {
            LOGGER.error(String.format("Lỗi khi đóng kết nối: %s", e.getMessage()), e);
        }
        LOGGER.info(String.format("Đóng kết nối với client: [%s]", this.getNet().getIpv4()));
    }

    public void handleMessage(Message message) {
        this.messageHandler.onMessage(message);
    }
}
