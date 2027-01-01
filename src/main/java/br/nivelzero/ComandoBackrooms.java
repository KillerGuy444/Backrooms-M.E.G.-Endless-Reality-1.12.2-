package br.nivelzero;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

public class ComandoBackrooms extends CommandBase {
    @Override public String getName() { return "backrooms"; }
    @Override public String getUsage(ICommandSender s) { return "/backrooms <entrar|sair|memoria louise|julius|alternar>"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer srv, ICommandSender s) { return true; }

    @Override
    public void execute(MinecraftServer srv, ICommandSender s, String[] a) throws CommandException {
        EntityPlayerMP p = getCommandSenderAsPlayer(s);
        if (a.length == 1 && a[0].equals("entrar") && s.canUseCommand(2, getName())) {
            Viagem.entrar(p);
        } else if (a.length == 1 && a[0].equals("sair") && s.canUseCommand(2, getName())) {
            Viagem.irParaOverworld(p);
        } else if (a.length == 2 && a[0].equals("memoria")) {
            int v = a[1].equals("louise") ? 1 : a[1].equals("julius") ? 2 : 0;
            p.getEntityData().setInteger("nz_memoria", v);
        } else {
            throw new WrongUsageException(getUsage(s));
        }
    }
}
