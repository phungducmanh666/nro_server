package game.server.application.manager;

import java.util.concurrent.ConcurrentHashMap;

import game.server.application.handler.ClientHandler;

public class ClientManager {

    private static ClientManager instance;
    private ConcurrentHashMap<Integer, ClientHandler> clients;

    public static ClientManager getInstance() {
        if (instance == null)
            instance = new ClientManager();
        return instance;
    }

    private ClientManager() {
        clients = new ConcurrentHashMap<>();
    }

    public void addClient(ClientHandler client) {
        clients.put(client.getId(), client);
    }

    public void kickClient(int id) {
        clients.remove(id);
    }
}
