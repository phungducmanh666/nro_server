package game.server.application.handler;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import game.server.application.constant.MessageCmdConstant;
import game.server.application.handler.login.LoginHandler;
import game.server.application.io.message.Message;

public class Controller implements IMessageHandler {

    private static final Logger LOGGER = LogManager.getLogger(Controller.class);

    private ClientHandler clientHandler;

    public Controller(ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }

    @Override
    public void onMessage(Message message) {
        if (message == null)
            return;
        byte cmd = message.getCmd();
        switch (cmd) {
            case MessageCmdConstant.GET_KEY: {
                clientHandler.getIo().getMessageSender().sendKeyToClient();
                break;
            }
            case MessageCmdConstant.NOT_LOGIN: {
                new LoginHandler(clientHandler).handleMessage(message);
                break;
            }
            default:
                break;
        }
    }

}
