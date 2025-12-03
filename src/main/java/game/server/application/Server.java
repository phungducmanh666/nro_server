package game.server.application;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import game.server.application.constant.ThreadNameConstant;
import game.server.application.handler.ClientHandler;
import game.server.application.manager.ClientManager;

public class Server {

    private static final Logger LOGGER = LogManager.getLogger(Server.class);

    private static Server instance;
    private Thread serverThread;
    private boolean isRunning;
    private ServerSocket serverSocket;
    private int serverPort = 14443;

    public static Server getInstance() {
        if (instance == null) {
            instance = new Server();
        }
        return instance;
    }

    private Server() {
    }

    public void start() throws IOException {
        if (isRunning)
            return;
        serverSocket = new ServerSocket(serverPort);
        isRunning = true;
        serverThread = new Thread(getServerRunable());
        serverThread.setName(ThreadNameConstant.SERVER_THREAD);
        serverThread.start();
    }

    private Runnable getServerRunable() {
        return () -> {
            LOGGER.info("Server đang được khởi động...");
            while (isRunning) {
                try {
                    LOGGER.info("Đang chờ kết nối mới...");
                    Socket clientSocket = serverSocket.accept();
                    ClientHandler clientHandler = new ClientHandler(clientSocket,
                            clientSocket.getInetAddress().getHostAddress());
                    ClientManager.getInstance().addClient(clientHandler);
                    LOGGER.info(
                            String.format("Đã nhận kết nối từ: %s...", clientSocket.getInetAddress().getHostAddress()));

                } catch (IOException e) {
                    LOGGER.error(String.format("Lỗi khi kết nối tới client: %s", e.getMessage()), e);
                }
            }
        };
    }

    public void stop() throws IOException, InterruptedException {
        isRunning = false;
        serverSocket.close();
        serverSocket = null;
        serverThread.join();
        serverThread = null;
    }

    public void restart() {
    }

    public void loadData() {
    }

    public void saveData() {
    }
}
