package affinages.fixes.core;

import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Forge runs this before the other mods load, so that their classes can be changed as they come in. */
@IFMLLoadingPlugin.Name("Affinages Fixes")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.TransformerExclusions("affinages.fixes.core")
@IFMLLoadingPlugin.SortingIndex(1001)
public class LoadingPlugin implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        List<String> fixes = new ArrayList<>();
        fixes.add("affinages.fixes.core.TransmutatorFuelTransformer");
        fixes.add("affinages.fixes.core.RequestTableTransformer");
        // The specks are only drawn in a player's game. On a server Forge has already removed that code from Astral.
        if (FMLLaunchHandler.side() == Side.CLIENT) fixes.add("affinages.fixes.core.MantleSpecksTransformer");
        return fixes.toArray(new String[0]);
    }

    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public void injectData(Map<String, Object> data) { }
    @Override public String getAccessTransformerClass() { return null; }
}
