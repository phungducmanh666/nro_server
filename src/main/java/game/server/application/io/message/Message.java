package game.server.application.io.message;

import game.server.application.constant.MessageCmdConstant;
import lombok.Getter;

@Getter
public class Message {

    private byte cmd;

    private MyWriter myWriter;
    private MyReader myReader;

    public Message() {
    }

    public Message(byte cmd, byte[] data) {
        this.cmd = cmd;
        this.myReader = new MyReader(data);
    }

    public Message(byte cmd) {
        this.cmd = cmd;
        this.myWriter = new MyWriter();
    }

    public Message(int cmd) {
        this.cmd = (byte) cmd;
        this.myWriter = new MyWriter();
    }

    public byte[] getData() {
        return myWriter.getData();
    }

    public boolean isBigSizeMessage() {
        for (byte cmd : MessageCmdConstant.BULK_MESSAGE) {
            if (this.cmd == cmd) {
                return true;
            }
        }
        return false;
    }
}
