package me.bifu.common.packet;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public abstract class Packet {

    private UUID callbackUUID;

    public abstract void write(final ByteBuf byteBuf);

    public abstract Packet read(final ByteBuf byteBuf);
}
