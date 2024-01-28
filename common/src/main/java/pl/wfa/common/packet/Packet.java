package pl.wfa.common.packet;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.wfa.common.exception.PacketNotFullyReadException;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public abstract class Packet {

    private UUID clientUniqueId;
    private UUID callbackUniqueId;
    private boolean handled;
    protected boolean systemPacket;

    public abstract void write(final ByteBuf byteBuf);

    public abstract void read(final ByteBuf byteBuf);

    public void preWrite(final ByteBuf byteBuf) {
        final boolean withServerID = getClientUniqueId() != null;
        byteBuf.writeBoolean(withServerID);

        if (withServerID) {
            byteBuf.writeLong(getClientUniqueId().getMostSignificantBits());
            byteBuf.writeLong(getClientUniqueId().getLeastSignificantBits());
        }

        byteBuf.writeBoolean(getCallbackUniqueId() != null);
        if (getCallbackUniqueId() != null) {
            byteBuf.writeLong(getCallbackUniqueId().getMostSignificantBits());
            byteBuf.writeLong(getCallbackUniqueId().getLeastSignificantBits());
        }
    }

    public void preRead(final ByteBuf byteBuf) throws PacketNotFullyReadException {
        final boolean withClientId = byteBuf.readBoolean();

        final UUID clientUUID;
        if (withClientId) clientUUID = new UUID(byteBuf.readLong(), byteBuf.readLong());
        else clientUUID = null;
        final boolean isCallback = byteBuf.readBoolean();

            if (withClientId) setClientUniqueId(clientUUID);
            if (isCallback) setCallbackUniqueId(new UUID(byteBuf.readLong(), byteBuf.readLong()));
    }

    public boolean isCallback() {
        return this.callbackUniqueId != null;
    }

    public Packet setCallbackUniqueId(UUID callbackUniqueId) {
        this.callbackUniqueId = callbackUniqueId;
        return this;
    }

    protected String readString(final ByteBuf byteBuf) {
        byte[] sb = new byte[byteBuf.readShort()];
        byteBuf.readBytes(sb);
        if (new String(sb, StandardCharsets.UTF_8).equalsIgnoreCase(" ")) return null;
        return new String(sb, StandardCharsets.UTF_8);
    }

    protected void writeString(final ByteBuf byteBuf, String string) {
        if (string == null) string = " ";
        byteBuf.writeShort(string.getBytes(StandardCharsets.UTF_8).length);
        byteBuf.writeBytes(string.getBytes(StandardCharsets.UTF_8));
    }

    protected UUID readUUID(final ByteBuf byteBuf) {
        UUID uuid = new UUID(byteBuf.readLong(), byteBuf.readLong());
        if (uuid.toString().equals(UUID.nameUUIDFromBytes(" ".getBytes(StandardCharsets.UTF_8)).toString()))
            return null;
        return uuid;
    }

    protected void writeUUID(final ByteBuf byteBuf, UUID uuid) {
        if (uuid == null) uuid = UUID.nameUUIDFromBytes(" ".getBytes(StandardCharsets.UTF_8));
        byteBuf.writeLong(uuid.getMostSignificantBits());
        byteBuf.writeLong(uuid.getLeastSignificantBits());
    }

    protected void writeByteArray(final ByteBuf byteBuf, final byte[] array) {
        byteBuf.writeInt(array.length);
        byteBuf.writeBytes(array, 0, array.length);
    }

    protected byte[] readByteArray(final ByteBuf byteBuf) {
        int arrayLength = byteBuf.readInt();
        byte[] abyte = new byte[arrayLength];
        byteBuf.readBytes(abyte);
        return abyte;
    }

    protected void writeVarInt(ByteBuf byteBuf, int value) {
        while ((value & 0xFFFFFF80) != 0L) {
            byteBuf.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        byteBuf.writeByte(value & 0x7F);
    }

    protected int readVarInt(ByteBuf byteBuf) {
        int value = 0;
        int shift = 0;
        int b;
        do {
            b = byteBuf.readByte();
            value |= (b & 0x7F) << shift;
            if (shift > 28 && (b & 0x80) != 0) {
                throw new IllegalArgumentException("Invalid varint format");
            }
            shift += 7;
        } while ((b & 0x80) != 0);
        return value;
    }

    protected void writeVarLong(ByteBuf byteBuf, long value) {
        while ((value & 0xFFFFFFFFFFFFFF80L) != 0L) {
            byteBuf.writeByte((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        byteBuf.writeByte((int) (value & 0x7F));
    }

    protected long readVarLong(ByteBuf byteBuf) {
        long value = 0L;
        int shift = 0;
        long b;
        do {
            b = byteBuf.readByte();
            value |= (b & 0x7FL) << shift;
            if (shift > 63 && (b & 0x80L) != 0L) {
                throw new IllegalArgumentException("Invalid varlong format");
            }
            shift += 7;
        } while ((b & 0x80L) != 0L);
        return value;
    }

    protected <T extends Enum<T>> void writeEnum(ByteBuf byteBuf, T enumClass) {
        writeVarInt(byteBuf, enumClass.ordinal());
    }

    protected <T extends Enum<T>> T readEnum(ByteBuf byteBuf, Class<T> enumClass) {
        return enumClass.getEnumConstants()[readVarInt(byteBuf)];
    }
}
