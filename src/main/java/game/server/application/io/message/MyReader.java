package game.server.application.io.message;

import java.nio.charset.StandardCharsets;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MyReader {
    private byte[] buffer;
    private int posRead;
    private int postMark;

    public MyReader() {
    }

    public MyReader(byte[] data) {
        buffer = data;
    }

    public byte readByte() {
        if (posRead < buffer.length) {
            return buffer[posRead++];
        }
        posRead = buffer.length;
        throw new RuntimeException("[MyReader]: Lỗi đọc byte");
    }

    public boolean readBool() {
        return readByte() > 0;
    }

    public int readInt() {
        int num = 0;
        for (int i = 0; i < 4; i++) {
            num <<= 8;
            num |= 0xFF & buffer[posRead++];
        }
        return num;
    }

    public String readUTF() {
        short size = readShort();
        if (size <= 0)
            return "";
        byte[] data = new byte[size];
        for (int i = 0; i < size; i++) {
            data[i] = buffer[i];
        }
        return new String(data, StandardCharsets.UTF_8);
    }

    public short readShort() {
        short num = 0;
        for (int i = 0; i < 2; i++) {
            num <<= 8;
            num |= (short) (0xFF & buffer[posRead++]);
        }
        return num;
    }

}
