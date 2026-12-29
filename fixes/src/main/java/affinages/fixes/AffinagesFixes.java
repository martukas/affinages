package affinages.fixes;

import affinages.fixes.mantle.MantleCommand;
import affinages.fixes.mantle.MantleSpecks;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Small fixes to other mods, for the Affinages modpack. The changes to their code are in {@code core}. */
@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, acceptableRemoteVersions = "*")
public class AffinagesFixes {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide() == Side.CLIENT) Client.start(event);
    }

    /** Apart, so that a server never loads client classes. */
    private static final class Client {
        static void start(FMLPreInitializationEvent event) {
            MantleSpecks.load(event.getSuggestedConfigurationFile());
            ClientCommandHandler.instance.registerCommand(new MantleCommand());
        }
    }
}
