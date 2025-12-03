package game.server.application.handler.login;

import game.server.application.data.client.ClientDeviceInfo;
import game.server.application.handler.ClientHandler;
import game.server.application.io.message.Message;

public class LoginHandler {
    public static final int SET_CLIENT_TPYE = 2;
    public static final int LOGIN = 0;
    public static final int REGISTER = 1;

    private ClientHandler clientHandler;

    public LoginHandler(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }

    public void handleMessage(Message message) {
        byte scmd = message.getMyReader().readByte();
        switch (scmd) {
            case SET_CLIENT_TPYE: {
                handleMessageSetClientType(message);
                break;
            }
            case LOGIN: {
                handleMessageLogin(message);
                break;
            }
            case REGISTER: {
                handleMessageRegister(message);
                break;
            }

            default:
                break;
        }
    }

    public void handleMessageSetClientType(Message message) {
        ClientDeviceInfo clientDeviceInfo = ClientDeviceInfo.builder()
                .clientType(message.getMyReader().readByte())
                .zoomLevel(message.getMyReader().readByte())
                .isGps(message.getMyReader().readBool())
                .width(message.getMyReader().readInt())
                .height(message.getMyReader().readInt())
                .isQwerty(message.getMyReader().readBool())
                .isTouch(message.getMyReader().readBool())
                .platform(message.getMyReader().readUTF())
                .build();

        clientHandler.setDeviceInfo(clientDeviceInfo);
    }

    public void handleMessageLogin(Message message) {

    }

    public void handleMessageRegister(Message message) {

    }

}
