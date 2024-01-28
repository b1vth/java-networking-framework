package pl.wfa.common.netty.handler.encryption;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import lombok.RequiredArgsConstructor;
import pl.wfa.common.encryption.CryptManager;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import java.security.Key;
import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class DecryptionHandler extends MessageToMessageDecoder<ByteBuf> {

    private final Key secretKey;
    private CryptManager cryptManager;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> out) throws Exception {
        try {
            if (this.cryptManager == null) {
                Cipher cipher = Cipher.getInstance("AES/CFB8/NoPadding");
                cipher.init(Cipher.DECRYPT_MODE, secretKey, new IvParameterSpec(Arrays.copyOfRange(secretKey.getEncoded(), 0, 16)));
                cryptManager = new CryptManager(cipher);
            }

            out.add(cryptManager.decryptByteArray(ctx, msg));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
