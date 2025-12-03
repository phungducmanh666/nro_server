package game.server;

import java.io.IOException;

import game.server.application.Server;

public class Main {
    public static void main(String[] args) throws IOException {
        Server.getInstance().start();
    }
}