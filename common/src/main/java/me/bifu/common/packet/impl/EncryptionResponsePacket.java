package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import me.bifu.common.encryption.CryptManager;
import me.bifu.common.packet.Packet;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.PrivateKey;
import java.security.PublicKey;

public class EncryptionResponsePacket extends Packet {

    private byte[] secretKeyEncrypted;

    public EncryptionResponsePacket(SecretKey secretKey, PublicKey publicKey) {
        super.systemPacket = true;
        this.secretKeyEncrypted = CryptManager.encryptData(publicKey, secretKey.getEncoded());
    }

    public EncryptionResponsePacket() {
        super.systemPacket = true;
    }

    @Override
    public void write(ByteBuf byteBuf) {
        this.writeByteArray(byteBuf, secretKeyEncrypted);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.secretKeyEncrypted = readByteArray(byteBuf);
    }

    public SecretKey getSecretKeyFromEncryptedByteArray(PrivateKey privateKey) {
        if (this.secretKeyEncrypted == null || privateKey == null) {
            throw new RuntimeException("Secret key received from server is null!");
        }

        return new SecretKeySpec(CryptManager.decryptData(privateKey, this.secretKeyEncrypted), "AES");
    }
}
