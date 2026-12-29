package affinages.fixes.core;

import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Map;

/** Forge runs this before the other mods load, so that their classes can be changed as they come in. */
@IFMLLoadingPlugin.Name("Affinages Fixes")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions("affinages.fixes.core")
@IFMLLoadingPlugin.SortingIndex(1001)
public class LoadingPlugin implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        // The specks are only drawn in a player's game. On a server Forge has already removed that code from Astral.
        if (FMLLaunchHandler.side() != Side.CLIENT) return new String[0];
        return new String[] {"affinages.fixes.core.MantleSpecksTransformer"};
    }

    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public void injectData(Map<String, Object> data) { }
    @Override public String getAccessTransformerClass() { return null; }
}
