package me.bifu.common.packet;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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

    public abstract void write(final ByteBuf byteBuf);

    public abstract void read(final ByteBuf byteBuf);

    public boolean isCallback() {
        return this.callbackUniqueId != null;
    }

    public Packet setCallbackUniqueId(UUID callbackUniqueId) {
        this.callbackUniqueId = callbackUniqueId;
        return this;
    }

    protected String readString(final ByteBuf buf) {
        byte[] sb = new byte[buf.readShort()];
        buf.readBytes(sb);
        if (new String(sb, StandardCharsets.UTF_8).equalsIgnoreCase(" ")) return null;
        return new String(sb, StandardCharsets.UTF_8);
    }

    protected void writeString(final ByteBuf buf, String s) {
        if (s == null) s = " ";
        buf.writeShort(s.getBytes(StandardCharsets.UTF_8).length);
        buf.writeBytes(s.getBytes(StandardCharsets.UTF_8));
    }

    protected UUID readUUID(final ByteBuf buf) {
        UUID uuid = new UUID(buf.readLong(), buf.readLong());
        if (uuid.toString().equals(UUID.nameUUIDFromBytes(" ".getBytes(StandardCharsets.UTF_8)).toString()))
            return null;
        return uuid;
    }

    protected void writeUUID(final ByteBuf buf, UUID uuid) {
        if (uuid == null) uuid = UUID.nameUUIDFromBytes(" ".getBytes(StandardCharsets.UTF_8));
        buf.writeLong(uuid.getMostSignificantBits());
        buf.writeLong(uuid.getLeastSignificantBits());
    }

    protected void writeByteArray(final ByteBuf buf, final byte[] array) {
        buf.writeInt(array.length);
        buf.writeBytes(array, 0, array.length);
    }

    protected byte[] readByteArray(final ByteBuf buf) {
        int arrayLength = buf.readInt();
        byte[] abyte = new byte[arrayLength];
        buf.readBytes(abyte);
        return abyte;
    }

    protected void writeVarInt(ByteBuf buffer, int value) {
        while ((value & 0xFFFFFF80) != 0L) {
            buffer.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buffer.writeByte(value & 0x7F);
    }

    protected int readVarInt(ByteBuf buffer) {
        int value = 0;
        int shift = 0;
        int b;
        do {
            b = buffer.readByte();
            value |= (b & 0x7F) << shift;
            if (shift > 28 && (b & 0x80) != 0) {
                throw new IllegalArgumentException("Invalid varint format");
            }
            shift += 7;
        } while ((b & 0x80) != 0);
        return value;
    }

    protected void writeVarLong(ByteBuf buffer, long value) {
        while ((value & 0xFFFFFFFFFFFFFF80L) != 0L) {
            buffer.writeByte((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        buffer.writeByte((int) (value & 0x7F));
    }

    protected long readVarLong(ByteBuf buffer) {
        long value = 0L;
        int shift = 0;
        long b;
        do {
            b = buffer.readByte();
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
