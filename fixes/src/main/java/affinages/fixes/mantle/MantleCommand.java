package affinages.fixes.mantle;

import affinages.fixes.mantle.MantleSpecks.Show;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/** /mantle [walk|fly on|off-me|off-all]: runs in the player's own game and never reaches the server. */
public class MantleCommand extends CommandBase {
    @Override public String getName() { return "mantle"; }
    @Override public String getUsage(ICommandSender sender) { return "/mantle <walk|fly> <on|off-me|off-all>"; }
    @Override public int getRequiredPermissionLevel() { return 0; }
    @Override public boolean checkPermission(MinecraftServer server, ICommandSender sender) { return true; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 0) {
            Show show = args.length == 2 ? Show.parse(args[1]) : null;
            if (show == null) throw new WrongUsageException(getUsage(sender));
            if ("walk".equals(args[0])) MantleSpecks.setWalking(show);
            else if ("fly".equals(args[0])) MantleSpecks.setFlying(show);
            else throw new WrongUsageException(getUsage(sender));
        }
        sender.sendMessage(new TextComponentString("Mantle specks: walk " + MantleSpecks.walking().text() + ", fly " + MantleSpecks.flying().text()));
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos target) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "walk", "fly");
        if (args.length == 2) return getListOfStringsMatchingLastWord(args, "on", "off-me", "off-all");
        return Collections.emptyList();
    }
}
