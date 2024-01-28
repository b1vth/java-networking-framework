package pl.wfa.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import pl.wfa.common.encryption.CryptManager;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.Packet;

import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;

@AllArgsConstructor
@Getter
public class EncryptionRequestPacket extends Packet {

    private PublicKey publicKey;

    public EncryptionRequestPacket() {
        super.systemPacket = true;
    }

    @Override
    public void write(ByteBuf byteBuf) {
        writeByteArray(byteBuf, publicKey.getEncoded());
    }

    @Override
    public void read(ByteBuf byteBuf) {
        try {
            this.publicKey = CryptManager.createRSAPublicKey(readByteArray(byteBuf));
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            LogManager.getLogger().error("Error error occurred when creating rsa public key!");
            throw new RuntimeException(e);
        }
    }
}
