package affinages.fixes.core;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Runs the patch on the real class of the Simple Storage Network jar that the pack ships. */
class RequestTableTransformerTest {
    private static final String TABLE = "mrriegel.storagenetwork.gui.fb.ContainerFastRequest";

    @Test
    void onlyTheClosingIsReplaced() throws IOException {
        byte[] before = bytes();
        List<Integer> a = code(before, true), b = code(patch(before), true);
        // [log "Container closing", return false] becomes [go on to the distance check]
        int at = a.indexOf(Opcodes.IFNONNULL) + 1;
        assertEquals(Arrays.asList(Opcodes.LDC, Opcodes.INVOKESTATIC, Opcodes.ICONST_0, Opcodes.IRETURN), a.subList(at, at + 4));
        List<Integer> expected = new ArrayList<>(a.subList(0, at));
        expected.add(Opcodes.GOTO);
        expected.addAll(a.subList(at + 4, a.size()));
        assertEquals(expected, b);
        assertEquals(code(before, false), code(patch(before), false), "the other methods stay as they are");
    }

    @Test
    void theJvmAcceptsIt() throws Exception {
        byte[] b = patch(bytes());
        Class<?> c = new ClassLoader(getClass().getClassLoader()) {
            Class<?> define() { return defineClass(TABLE, b, 0, b.length); }
        }.define();
        assertTrue(c.getDeclaredConstructors().length > 0);   // makes the JVM check the code
    }

    private static byte[] patch(byte[] b) { return new RequestTableTransformer().transform(TABLE, TABLE, b); }

    private static List<Integer> code(byte[] b, boolean canInteractWith) {
        ClassNode n = new ClassNode();
        new ClassReader(b).accept(n, 0);
        List<Integer> out = new ArrayList<>();
        for (MethodNode m : n.methods)
            if (m.name.equals("func_75145_c") == canInteractWith)
                for (AbstractInsnNode i : m.instructions.toArray()) if (i.getOpcode() >= 0) out.add(i.getOpcode());
        return out;
    }

    private static byte[] bytes() throws IOException {
        try (InputStream in = RequestTableTransformerTest.class.getClassLoader().getResourceAsStream(TABLE.replace('.', '/') + ".class")) {
            assertNotNull(in, "Simple Storage Network is not among the test's jars");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }
}
