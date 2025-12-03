package game.server.application.io.message;

import java.nio.charset.StandardCharsets;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MyWriter {
    private byte[] buffer;
    private int posWrite;
    private int length;

    public MyWriter() {
        buffer = new byte[2048];
        length = 2048;
        posWrite = 0;
    }

    public void writeByte(byte value) {
        checkLength(1);
        buffer[posWrite++] = value;
    }

    public void writeByte(int value) {
        checkLength(1);
        buffer[posWrite++] = (byte) value;
    }

    public void writeInt(int value) {
        checkLength(4);
        for (int i = 3; i >= 0; i--) {
            byte data = (byte) (value >> i * 8);
            writeByteUncheck(data);
        }
    }

    public void writeByteUncheck(byte value) {
        buffer[posWrite++] = value;
    }

    public void writeUTF(String value) {
        byte[] array = value.getBytes(StandardCharsets.UTF_8);
        writeShort((short) (array.length));
        checkLength(array.length);
        for (int i = 0; i < array.length; i++) {
            writeByteUncheck(array[i]);
        }
    }

    public void writeShort(short value) {
        checkLength(2);
        for (int i = 1; i >= 0; i--) {
            byte data = (byte) (value >> i * 8);
            writeByteUncheck(data);
        }
    }

    private void checkLength(int size) {
        if (posWrite + size > length) {
            extendBuffer(size);
        }
    }

    private void extendBuffer(int size) {
        byte[] arr = new byte[length + 1024 + size];
        for (int i = 0; i < length; i++) {
            arr[i] = buffer[i];
        }
        buffer = null;
        buffer = arr;
        length += 1024 + size;
    }

    public byte[] getData() {
        if (posWrite <= 0)
            return null;
        byte[] data = new byte[posWrite];
        for (int i = 0; i < posWrite; i++) {
            data[i] = buffer[i];
        }
        return data;
    }
}
