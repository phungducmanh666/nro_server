package game.server.application.data.client;

import game.server.application.util.GeneratorUtil;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ClientKey {
    private byte currentRead;
    private byte currentWrite;
    private boolean isSendKey;
    private byte[] key;

    public ClientKey() {
        this.currentRead = 0;
        this.currentWrite = 0;
        this.isSendKey = false;
        this.key = GeneratorUtil.GenerateRandomBytes(10);
    }

    public byte readKey(byte b) {
        byte currKey = this.key[currentRead];
        this.currentRead = (byte) ((currentRead + 1) % this.key.length);
        return decode(b, currKey);
    }

    private byte decode(byte data, byte k) {
        return (byte) (byteToUnsignedInt(data) ^ byteToUnsignedInt(k));
    }

    private int byteToUnsignedInt(byte b) {
        return b & 0xFF;
    }

    public byte writeKey(byte b) {
        byte currKey = this.key[currentWrite];
        this.currentWrite = (byte) ((currentWrite + 1) % this.key.length);
        return encode(b, currKey);
    }

    private byte encode(byte data, byte k) {
        return (byte) (byteToUnsignedInt(data) ^ byteToUnsignedInt(k));
    }
}
