package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import me.bifu.common.encryption.CryptManager;
import me.bifu.common.packet.Packet;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.PrivateKey;
import java.security.PublicKey;

@AllArgsConstructor
@NoArgsConstructor
public class EncryptionResponsePacket extends Packet {

    private byte[] secretKeyEncrypted;

    public EncryptionResponsePacket(SecretKey secretKey, PublicKey publicKey) {
        this.secretKeyEncrypted = CryptManager.encryptByteArray(publicKey, secretKey.getEncoded());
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
        if(this.secretKeyEncrypted == null) {
            throw new RuntimeException("Secret key received from server is null!");
        }
        return new SecretKeySpec(CryptManager.decryptByteArray(privateKey, this.secretKeyEncrypted), "AES");
    }
}
