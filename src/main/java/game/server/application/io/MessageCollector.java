package game.server.application.io;

import java.io.DataInputStream;
import java.io.IOException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import game.server.application.constant.MessageCmdConstant;
import game.server.application.handler.ClientHandler;
import game.server.application.io.message.Message;
import game.server.application.util.ThreadUtil;

public class MessageCollector {
    private Thread handleMessageThread;
    private ClientHandler clientHandler;

    private static final Logger LOGGER = LogManager.getLogger(MessageCollector.class);

    public MessageCollector(ClientHandler clientHandler) {
        init(clientHandler);
    }

    private void init(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
        this.handleMessageThread = new Thread(getRunable(), "MessageCollectorThread-" + clientHandler.getId());
    }

    private Runnable getRunable() {
        return () -> {
            while (clientHandler.getNet().isConnected()) {
                Message message = readMessage(clientHandler);
                if (message == null) {
                    clientHandler.stop();
                    break;
                }
                clientHandler.handleMessage(message);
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

    private Message readMessage(ClientHandler clientHandler) {
        try {

            LOGGER.info("ĐANG ĐỌC MESSAGE");

            byte cmd = readMessageCmd();

            LOGGER.info("MESSAGE CMD: [" + cmd + "]");

            int size = readMessageSize(cmd);

            LOGGER.info("MESSAGE SIZE: [" + size + "]");

            byte[] data = readMessageData(size);

            if (cmd == MessageCmdConstant.GET_KEY) {
                LOGGER.info(String.format("Nhận message: [%d]", cmd));
                return new Message(cmd, data);

            }

            for (int i = 0; i < data.length; i++) {
                data[i] = clientHandler.getKey().readKey(data[i]);
            }

            LOGGER.info(String.format("Nhận message: [%d]", cmd));

            return new Message(cmd, data);
        } catch (Exception e) {
            return null;
        }
    }

    private byte readMessageCmd() throws IOException {
        DataInputStream dis = clientHandler.getNet().getDis();
        byte cmd = dis.readByte();
        if (cmd != MessageCmdConstant.GET_KEY) {
            cmd = clientHandler.getKey().readKey(cmd);
        }
        return cmd;
    }

    private int readMessageSize(byte cmd) throws IOException {
        DataInputStream dis = clientHandler.getNet().getDis();
        int size = 0;
        if (cmd != MessageCmdConstant.GET_KEY) {
            byte byte1 = dis.readByte();
            byte byte2 = dis.readByte();
            size = (clientHandler.getKey().readKey(byte1) & 0xFF) << 8
                    | (clientHandler.getKey().readKey(byte2) & 0xFF);
        } else {
            size = dis.readUnsignedShort();
        }
        return size;
    }

    private byte[] readMessageData(int size) throws IOException {
        DataInputStream dis = clientHandler.getNet().getDis();
        byte[] data = new byte[size];
        dis.readFully(data);
        return data;
    }
}