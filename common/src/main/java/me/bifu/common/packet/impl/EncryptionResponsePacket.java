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
import java.util.Arrays;

@AllArgsConstructor
@NoArgsConstructor
public class EncryptionResponsePacket extends Packet {

    private byte[] secretKeyEncrypted;

    public EncryptionResponsePacket(SecretKey secretKey, PublicKey publicKey) {
        this.secretKeyEncrypted = CryptManager.encryptData(publicKey, secretKey.getEncoded());
        //this.secretKeyEncrypted = secretKey.getEncoded();

        //   System.out.println("1: " + Arrays.toString(secretKeyEncrypted));
        //   System.out.println("3: " + Arrays.toString(CryptManager.decryptData(secretKey, this.secretKeyEncrypted)));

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

        // System.out.println("1: " + Arrays.toString(secretKeyEncrypted));
        // System.out.println("2: " + Arrays.toString(privateKey.getEncoded()) + privateKey.getAlgorithm());
        // System.out.println("3: " + Arrays.toString(CryptManager.decryptData(privateKey, this.secretKeyEncrypted)));
        // return new SecretKeySpec(this.secretKeyEncrypted, "AES");
        return new SecretKeySpec(CryptManager.decryptData(privateKey, this.secretKeyEncrypted), "AES");
    }
}
