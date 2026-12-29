package affinages.fixes.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Astral Sorcery draws the specks around a mantle's wearer in two methods. Each gets one line at its start:
 * "if this player's specks are hidden, return". Nothing else in Astral is changed.
 */
public class MantleSpecksTransformer implements IClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Affinages Fixes");

    private static final String CAPES = "hellfirepvp.astralsorcery.common.constellation.cape.";
    private static final String PLAYER = "Lnet/minecraft/entity/player/EntityPlayer;";
    private static final String HOOKS = "affinages/fixes/mantle/MantleSpecks";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null) return null;
        // the few specks, shared by every mantle
        if ((CAPES + "CapeArmorEffect").equals(transformedName)) return skipWhen(bytes, "playConstellationCapeSparkles", "walkingHidden");
        // the thick cloud of the Vicio mantle while flying or gliding
        if ((CAPES + "impl.CapeEffectVicio").equals(transformedName)) return skipWhen(bytes, "playVicioElytraSparkles", "flyingHidden");
        return bytes;
    }

    private static byte[] skipWhen(byte[] bytes, String method, String hook) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        for (MethodNode m : node.methods) {
            if (!m.name.equals(method) || !m.desc.equals("(" + PLAYER + "F)V")) continue;
            LabelNode draw = new LabelNode();
            InsnList start = new InsnList();
            start.add(new VarInsnNode(Opcodes.ALOAD, 1));
            start.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, hook, "(" + PLAYER + ")Z", false));
            start.add(new JumpInsnNode(Opcodes.IFEQ, draw));
            start.add(new InsnNode(Opcodes.RETURN));
            start.add(draw);
            start.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
            m.instructions.insert(start);
            ClassWriter out = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            node.accept(out);
            LOG.info("{}.{} now follows /mantle", node.name, method);
            return out.toByteArray();
        }
        LOG.error("{} has no {}: this is not the Astral Sorcery version we know, so /mantle has no effect on it", node.name, method);
        return bytes;
    }
}
