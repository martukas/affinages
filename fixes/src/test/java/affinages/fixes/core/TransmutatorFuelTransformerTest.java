package affinages.fixes.core;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the patch on the real class of the AbyssalCraft jar that the pack ships. */
class TransmutatorFuelTransformerTest {
    private static final String MACHINE = "com.shinoow.abyssalcraft.common.blocks.tile.TileEntityTransmutator";

    @Test
    void changesOnlyTheBucketComparison() throws IOException {
        byte[] before = bytes();
        List<String> a = calls(before), b = calls(patch(before));
        List<String> gone = new ArrayList<>(a), added = new ArrayList<>(b);
        b.forEach(gone::remove);
        a.forEach(added::remove);
        assertEquals(Arrays.asList("getItemBurnTime: ItemStack.func_77989_b", "getItemBurnTime: APIUtils.areItemStackTagsEqual"), gone);
        assertEquals(Arrays.asList("getItemBurnTime: BucketFuel.sameBucket"), added);
    }

    @Test
    void theJvmAcceptsIt() throws Exception {
        byte[] b = patch(bytes());
        Class<?> c = new ClassLoader(getClass().getClassLoader()) {
            Class<?> define() { return defineClass(MACHINE, b, 0, b.length); }
        }.define();
        assertTrue(c.getDeclaredConstructors().length > 0);   // makes the JVM check the code
    }

    private static byte[] patch(byte[] b) { return new TransmutatorFuelTransformer().transform(MACHINE, MACHINE, b); }

    private static List<String> calls(byte[] b) {
        ClassNode n = new ClassNode();
        new ClassReader(b).accept(n, 0);
        List<String> out = new ArrayList<>();
        for (MethodNode m : n.methods)
            for (AbstractInsnNode i : m.instructions.toArray())
                if (i instanceof MethodInsnNode) {
                    MethodInsnNode c = (MethodInsnNode) i;
                    out.add(m.name + ": " + c.owner.substring(c.owner.lastIndexOf('/') + 1) + "." + c.name);
                }
        return out;
    }

    private static byte[] bytes() throws IOException {
        try (InputStream in = TransmutatorFuelTransformerTest.class.getClassLoader().getResourceAsStream(MACHINE.replace('.', '/') + ".class")) {
            assertNotNull(in, "AbyssalCraft is not among the test's jars");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }
}
