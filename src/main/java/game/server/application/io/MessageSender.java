package game.server.application.io;

import java.io.IOException;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import game.server.application.constant.MessageCmdConstant;
import game.server.application.handler.ClientHandler;
import game.server.application.io.message.Message;
import game.server.application.util.LoggingUtil;
import game.server.application.util.ThreadUtil;

public class MessageSender {

    private Thread handleMessageThread;
    private ClientHandler clientHandler;
    private ConcurrentLinkedQueue<Message> listMessages;

    private static final Logger LOGGER = LogManager.getLogger(MessageCollector.class);

    public MessageSender(ClientHandler clientHandler) {
        init(clientHandler);
    }

    private void init(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
        this.handleMessageThread = new Thread(getRunable(), "MessageSenderThread-" + clientHandler.getId());
        this.listMessages = new ConcurrentLinkedQueue<>();
    }

    private Runnable getRunable() {
        return () -> {
            while (clientHandler.getNet().isConnected()) {
                try {
                    if (listMessages.size() > 0)
                        sendMessage(listMessages.poll());
                } catch (Exception e) {
                    LOGGER.error(String.format("Lỗi khi gửi tin nhắn: %s", e.getMessage()), e);
                    break;
                }
                ThreadUtil.Delay(1);
            }
        };
    }

    public void start() {
        handleMessageThread.start();
    }

    public void stop() {
        if (handleMessageThread.isAlive()) {
            handleMessageThread.interrupt();
        }
    }

    public void sendMessage(Message message) {
        try {
            sendCommand(message);
            sendMessageSize(message);
            sendMessageData(message.getData());
            clientHandler.getNet().getDos().flush();
            LoggingUtil.Log(String.format("Gửi message: [%d]", message.getCmd()));

        } catch (Exception e) {
            clientHandler.stop();
        }
    }

    private void sendCommand(Message message) throws IOException {
        byte cmd = message.getCmd();
        byte rCmd = cmd;
        if (clientHandler.getKey().isSendKey()) {
            rCmd = clientHandler.getKey().writeKey(cmd);
        }
        clientHandler.getNet().getDos().writeByte(rCmd);
    }

    private void sendMessageSize(Message message) throws IOException {
        byte[] data = message.getData();
        if (data == null)
            return;
        int size = message.getData().length;
        if (message.isBigSizeMessage()) {
            sendMessageSizeBig(size);
        } else {
            sendMessageSizeSmall(size);
        }
    }

    private void sendMessageSizeBig(int size) throws IOException {
        byte a = (byte) (size & 0xFF); // Byte thấp (bits 0-7)
        byte b = (byte) ((size >> 8) & 0xFF); // Byte giữa (bits 8-15)
        byte c = (byte) ((size >> 16) & 0xFF); // Byte cao (bits 16-23)

        byte byteA = (byte) (a - 128);
        byte byteB = (byte) (b - 128);
        byte byteC = (byte) (c - 128);

        if (clientHandler.getKey().isSendKey()) {
            byteA = clientHandler.getKey().writeKey(byteA);
            byteB = clientHandler.getKey().writeKey(byteB);
            byteC = clientHandler.getKey().writeKey(byteC);
        }

        clientHandler.getNet().getDos().writeByte(byteA);
        clientHandler.getNet().getDos().writeByte(byteB);
        clientHandler.getNet().getDos().writeByte(byteC);
    }

    private void sendMessageSizeSmall(int size) throws IOException {
        if (clientHandler.getKey().isSendKey()) {
            byte hightByte = (byte) (size >> 8);
            byte lowByte = (byte) (size & 0xFF);
            hightByte = clientHandler.getKey().writeKey(hightByte);
            lowByte = clientHandler.getKey().writeKey(lowByte);
            clientHandler.getNet().getDos().writeByte(hightByte);
            clientHandler.getNet().getDos().writeByte(lowByte);
        } else {
            byte hightByte = (byte) (size & 0xFF00);
            byte lowByte = (byte) (size & 0xFF);
            clientHandler.getNet().getDos().writeByte(hightByte);
            clientHandler.getNet().getDos().writeByte(lowByte);
        }

    }

    private void sendMessageData(byte[] data) throws IOException {
        if (clientHandler.getKey().isSendKey()) {
            for (int i = 0; i < data.length; i++) {
                data[i] = clientHandler.getKey().writeKey(data[i]);
            }
        }
        clientHandler.getNet().getDos().write(data);
    }

    public void sendKeyToClient() {
        byte[] key = clientHandler.getKey().getKey();
        Message message = new Message(MessageCmdConstant.GET_KEY);
        message.getMyWriter().writeByte(key.length);
        message.getMyWriter().writeByte(key[0]);
        for (int i = 1; i < key.length; i++) {
            message.getMyWriter().writeByte(key[i] ^ key[i - 1]);
        }
        sendConnect2Info(message);
        sendMessage(message);
        clientHandler.getKey().setSendKey(true);
    }

    private void sendConnect2Info(Message message) {
        message.getMyWriter().writeUTF("");
        message.getMyWriter().writeInt(0);
        message.getMyWriter().writeByte(0);
    }
}
