package me.bifu.common.netty.handler.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import lombok.RequiredArgsConstructor;
import me.bifu.common.encryption.CryptManager;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import java.security.Key;
import java.util.Arrays;

@RequiredArgsConstructor
public class EncryptionHandler extends MessageToByteEncoder<ByteBuf> {

    private final Key secretKey;
    private CryptManager cryptManager;

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) throws Exception {
        try {
            if (this.cryptManager == null) {
                Cipher cipher = Cipher.getInstance("AES/CFB8/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, secretKey, new IvParameterSpec(Arrays.copyOfRange(secretKey.getEncoded(), 0, 16)));
                cryptManager = new CryptManager(cipher);
            }

            cryptManager.encryptByteArray(msg, out);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
