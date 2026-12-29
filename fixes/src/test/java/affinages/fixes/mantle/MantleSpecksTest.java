package affinages.fixes.mantle;

import affinages.fixes.core.MantleSpecksTransformer;
import affinages.fixes.mantle.MantleSpecks.Show;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.FMLInjectionData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the patch on the real classes of the Astral Sorcery jar that the pack ships. */
class MantleSpecksTest {
    private static final String CAPES = "hellfirepvp.astralsorcery.common.constellation.cape.";
    private static final String SHARED = CAPES + "CapeArmorEffect", VICIO = CAPES + "impl.CapeEffectVicio";

    @AfterEach
    void reset() { MantleSpecks.setWalking(Show.ON); MantleSpecks.setFlying(Show.ON); }

    @Test
    void walkingFollowsOnlyItsOwnSetting() throws Exception {
        assertTrue(draws(SHARED, "playConstellationCapeSparkles"));
        MantleSpecks.setFlying(Show.OFF_ALL);
        assertTrue(draws(SHARED, "playConstellationCapeSparkles"));
        MantleSpecks.setWalking(Show.OFF_ALL);
        assertFalse(draws(SHARED, "playConstellationCapeSparkles"));
    }

    @Test
    void flyingFollowsOnlyItsOwnSetting() throws Exception {
        assertTrue(draws(VICIO, "playVicioElytraSparkles"));
        MantleSpecks.setWalking(Show.OFF_ALL);
        assertTrue(draws(VICIO, "playVicioElytraSparkles"));
        MantleSpecks.setFlying(Show.OFF_ALL);
        assertFalse(draws(VICIO, "playVicioElytraSparkles"));
    }

    @Test
    void whoIsHidden() {
        assertFalse(Show.ON.hides(true));      assertFalse(Show.ON.hides(false));
        assertTrue(Show.OFF_ME.hides(true));   assertFalse(Show.OFF_ME.hides(false));
        assertTrue(Show.OFF_ALL.hides(true));  assertTrue(Show.OFF_ALL.hides(false));
    }

    @Test
    void startsAsAstralAndRemembers(@TempDir Path dir) throws Exception {
        // Forge's config needs the game folder, which only exists in a running game
        Field home = FMLInjectionData.class.getDeclaredField("minecraftHome");
        home.setAccessible(true);
        home.set(null, dir.toFile());

        File file = dir.resolve("affinages_fixes.cfg").toFile();
        MantleSpecks.load(file);
        assertEquals(Show.ON, MantleSpecks.walking());
        assertEquals(Show.ON, MantleSpecks.flying());
        MantleSpecks.setFlying(Show.OFF_ME);
        MantleSpecks.load(file);
        assertEquals(Show.ON, MantleSpecks.walking());
        assertEquals(Show.OFF_ME, MantleSpecks.flying());
    }

    @Test
    void otherClassesAreLeftAlone() throws IOException {
        byte[] ring = bytes(CAPES + "impl.CapeEffectAevitas");
        assertSame(ring, new MantleSpecksTransformer().transform("", CAPES + "impl.CapeEffectAevitas", ring));
    }

    /** Calls the patched method without a player: if it gets as far as drawing, it needs one and fails. */
    private static boolean draws(String cls, String method) throws Exception {
        Class<?> vicio = new Patched().loadClass(VICIO);
        Class<?> owner = cls.equals(VICIO) ? vicio : vicio.getSuperclass();
        assertEquals(cls, owner.getName());
        Method m = owner.getDeclaredMethod(method, EntityPlayer.class, float.class);
        m.setAccessible(true);
        Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Object cape = ((sun.misc.Unsafe) f.get(null)).allocateInstance(vicio);
        try {
            m.invoke(cape, null, 2F);   // 2 = always draw
            return false;
        } catch (InvocationTargetException e) {
            // it must be the missing player, in Astral's own method, and not some other failure
            assertTrue(e.getCause() instanceof NullPointerException, () -> "unexpected: " + e.getCause());
            assertEquals(method, e.getCause().getStackTrace()[0].getMethodName());
            return true;
        }
    }

    /** Loads Astral's capes through the patch; the JVM checks the changed code as it would in the game. */
    private static class Patched extends ClassLoader {
        Patched() { super(MantleSpecksTest.class.getClassLoader()); }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (!name.startsWith(CAPES)) return super.loadClass(name, resolve);
            Class<?> done = findLoadedClass(name);
            if (done != null) return done;
            try {
                byte[] b = new MantleSpecksTransformer().transform(name, name, bytes(name));
                return defineClass(name, b, 0, b.length);
            } catch (IOException e) {
                throw new ClassNotFoundException(name, e);
            }
        }
    }

    private static byte[] bytes(String cls) throws IOException {
        try (InputStream in = MantleSpecksTest.class.getClassLoader().getResourceAsStream(cls.replace('.', '/') + ".class")) {
            assertNotNull(in, cls + " is not in the test's Astral Sorcery jar");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }
}
