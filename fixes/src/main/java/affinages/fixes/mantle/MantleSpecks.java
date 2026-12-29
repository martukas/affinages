package affinages.fixes.mantle;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.Locale;

/** Whose mantle specks this game draws. Each player's own choice; the server is not involved. */
public final class MantleSpecks {
    public enum Show {
        ON, OFF_ME, OFF_ALL;

        /** As typed in the command and written in the config: on, off-me, off-all. */
        public String text() { return name().toLowerCase(Locale.ROOT).replace('_', '-'); }

        /** Null if it is none of the three. */
        public static Show parse(String text) {
            for (Show s : values()) if (s.text().equals(text)) return s;
            return null;
        }

        public boolean hides(boolean me) { return this == OFF_ALL || this == OFF_ME && me; }
    }

    // Astral's own look, until the player chooses otherwise
    private static Show walking = Show.ON;
    private static Show flying = Show.ON;
    private static Configuration config;

    private MantleSpecks() { }

    // Called from Astral Sorcery's code, see MantleSpecksTransformer.
    public static boolean walkingHidden(EntityPlayer wearer) { return hidden(walking, wearer); }
    public static boolean flyingHidden(EntityPlayer wearer) { return hidden(flying, wearer); }

    private static boolean hidden(Show show, EntityPlayer wearer) {
        return show != Show.ON && show.hides(show == Show.OFF_ME && wearer == Minecraft.getMinecraft().player);
    }

    public static Show walking() { return walking; }
    public static Show flying() { return flying; }

    public static void setWalking(Show show) { walking = show; save(); }
    public static void setFlying(Show show) { flying = show; save(); }

    public static void load(File file) {
        config = new Configuration(file);
        walking = read("walk", "The few specks around the wearer of any mantle: on, off-me or off-all");
        flying = read("fly", "The thick cloud of specks while flying or gliding with the Vicio mantle: on, off-me or off-all");
        if (config.hasChanged()) config.save();
    }

    private static Show read(String key, String comment) {
        Show show = Show.parse(config.get("mantle", key, Show.ON.text(), comment).getString());
        return show == null ? Show.ON : show;
    }

    private static void save() {
        if (config == null) return;
        config.get("mantle", "walk", Show.ON.text()).set(walking.text());
        config.get("mantle", "fly", Show.ON.text()).set(flying.text());
        config.save();
    }
}
