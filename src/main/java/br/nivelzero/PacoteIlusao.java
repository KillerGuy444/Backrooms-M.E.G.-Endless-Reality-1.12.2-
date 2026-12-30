package br.nivelzero;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacoteIlusao implements IMessage {
    int ticks;
    int tipo;

    public PacoteIlusao() {}
    public PacoteIlusao(int ticks, int tipo) { this.ticks = ticks; this.tipo = tipo; }

    @Override public void fromBytes(ByteBuf b) { ticks = b.readInt(); tipo = b.readInt(); }
    @Override public void toBytes(ByteBuf b) { b.writeInt(ticks); b.writeInt(tipo); }

    public static class Receptor implements IMessageHandler<PacoteIlusao, IMessage> {
        @Override
        public IMessage onMessage(PacoteIlusao m, MessageContext c) {
            Cliente.receber(m.ticks, m.tipo);
            return null;
        }
    }
}
