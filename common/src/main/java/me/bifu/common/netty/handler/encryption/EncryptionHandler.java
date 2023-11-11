package me.bifu.common.netty.handler.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.RequiredArgsConstructor;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;

@RequiredArgsConstructor
public class EncryptionHandler extends MessageToByteEncoder<ByteBuf> {

    private final SecretKey secretKey;
    private Cipher cipher;

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) throws Exception {
        try {
            if (this.cipher == null) {
                cipher = Cipher.getInstance("AES/CFB8/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, generateIvParameter());
            }

            out.writeBytes(encryptData(cipher, msg));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static byte[] encryptData(Cipher cipher, ByteBuf data) throws IllegalBlockSizeException, BadPaddingException {
        int outputSize = cipher.getOutputSize(data.readableBytes());
        byte[] encryptedData = new byte[outputSize];
        data.readBytes(encryptedData);
        return cipher.doFinal(encryptedData);
    }

    public static IvParameterSpec generateIvParameter() {
        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);
        return new IvParameterSpec(iv);
    }
}
