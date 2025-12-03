package game.server.infrastructure.java.io;

import java.io.IOException;
import java.net.ServerSocket;

public class MyServerSocket extends ServerSocket {

    public MyServerSocket() throws IOException {
        super();
    }

    public MyServerSocket(int port) throws IOException {
        super(port);
    }

    public MyServerSocket(int port, int backlog) throws IOException {
        super(port, backlog);
    }

    @Override
    public void close() throws IOException {
        super.close();
    }
    
}
