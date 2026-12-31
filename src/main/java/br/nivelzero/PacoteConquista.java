package br.nivelzero;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacoteConquista implements IMessage {
    String nome;

    public PacoteConquista() {}
    public PacoteConquista(String nome) { this.nome = nome; }

    @Override public void fromBytes(ByteBuf b) { nome = ByteBufUtils.readUTF8String(b); }
    @Override public void toBytes(ByteBuf b) { ByteBufUtils.writeUTF8String(b, nome); }

    public static class Receptor implements IMessageHandler<PacoteConquista, IMessage> {
        @Override
        public IMessage onMessage(PacoteConquista m, MessageContext c) {
            ToastBackrooms.mostrar(m.nome);
            return null;
        }
    }
}
