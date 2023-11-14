package me.bifu.common.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;

import javax.crypto.*;
import java.security.*;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;

@RequiredArgsConstructor
public class CryptManager {


    private final Cipher cipher;
    private byte[] decryptedArray = new byte[0];
    private byte[] encryptedArray = new byte[0];

    public static RSAPublicKey createRSAPublicKey(byte[] serverPublicKeyBytes) throws NoSuchAlgorithmException, InvalidKeySpecException {
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(serverPublicKeyBytes);
        return (RSAPublicKey) keyFactory.generatePublic(keySpec);
    }

    // TODO: ADD Possibility to change key size
    public static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(1024);
            return keyPairGenerator.generateKeyPair();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private byte[] prepareArrays(ByteBuf buf) {
        int i = buf.readableBytes();

        if (this.decryptedArray.length < i) {
            this.decryptedArray = new byte[i];
        }

        buf.readBytes(this.decryptedArray, 0, i);
        return this.decryptedArray;
    }

    // TODO: ADD Possibility to change key size
    public static SecretKey generateAESSharedKey() {
        try {
            KeyGenerator keygenerator = KeyGenerator.getInstance("AES");
            keygenerator.init(128);
            return keygenerator.generateKey();
        } catch (NoSuchAlgorithmException exception) {
            throw new RuntimeException(exception);
        }
    }

    public void encryptByteArray(ByteBuf bufferPre, ByteBuf bufferPost) throws ShortBufferException {
        int i = bufferPre.readableBytes();
        byte[] abyte = this.prepareArrays(bufferPre);
        int j = this.cipher.getOutputSize(i);

        if (this.encryptedArray.length < j) {
            this.encryptedArray = new byte[j];
        }

        bufferPost.writeBytes(this.encryptedArray, 0, this.cipher.update(abyte, 0, i, this.encryptedArray));
    }

    public ByteBuf decryptByteArray(ChannelHandlerContext ctx, ByteBuf buffer) throws ShortBufferException {
        int i = buffer.readableBytes();
        byte[] abyte = this.prepareArrays(buffer);
        ByteBuf bytebuf = ctx.alloc().heapBuffer(this.cipher.getOutputSize(i));
        bytebuf.writerIndex(this.cipher.update(abyte, 0, i, bytebuf.array(), bytebuf.arrayOffset()));
        return bytebuf;
    }

    public static byte[] encryptData(Key key, byte[] data) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static byte[] decryptData(Key key, byte[] data) {
        try {
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, key);
            return cipher.doFinal(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
