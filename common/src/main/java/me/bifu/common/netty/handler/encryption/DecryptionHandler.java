package me.bifu.common.netty.handler.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.RequiredArgsConstructor;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.security.SecureRandom;
import java.util.List;

@RequiredArgsConstructor
public class DecryptionHandler extends MessageToMessageDecoder<ByteBuf> {

    private final SecretKey secretKey;
    private Cipher cipher;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) throws Exception {
        try {
            if (this.cipher == null) {
                this.cipher = Cipher.getInstance("AES/CFB8/NoPadding");
                this.cipher.init(Cipher.DECRYPT_MODE, secretKey, generateIvParameter());
            }

            int outputSize = this.cipher.getOutputSize(msg.readableBytes());
            byte[] decryptedData = new byte[outputSize];

            msg.readBytes(decryptedData);
            decryptedData = this.cipher.doFinal(decryptedData);

            final ByteBuf decryptedBuf = ctx.alloc().buffer(decryptedData.length);
            decryptedBuf.writeBytes(decryptedData);
            out.add(decryptedBuf);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static IvParameterSpec generateIvParameter() {
        byte iv[] = new byte[16];
        new SecureRandom().nextBytes(iv);
        return new IvParameterSpec(iv);
    }
}
