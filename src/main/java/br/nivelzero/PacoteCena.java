package br.nivelzero;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacoteCena implements IMessage {
    @Override public void fromBytes(ByteBuf b) {}
    @Override public void toBytes(ByteBuf b) {}

    public static class Receptor implements IMessageHandler<PacoteCena, IMessage> {
        @Override
        public IMessage onMessage(PacoteCena m, MessageContext c) {
            Alucinacoes.iniciarCena();
            return null;
        }
    }
}
