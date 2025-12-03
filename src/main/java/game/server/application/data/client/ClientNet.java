package game.server.application.data.client;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientNet {

    private DataInputStream dis;
    private DataOutputStream dos;
    private Socket socket;
    private String ipv4;
    private boolean isConnected;

    public ClientNet(Socket socket, String ipv4) throws IOException {
        this.socket = socket;
        this.ipv4 = ipv4;
        this.dis = new DataInputStream(socket.getInputStream());
        this.dos = new DataOutputStream(socket.getOutputStream());
        this.isConnected = true;
    }

    public void close() throws IOException {
        this.dis.close();
        this.dos.close();
        this.socket.close();
        this.isConnected = false;
    }
}
