package affinages.fixes.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * AbyssalCraft's Transmutator asks "is this exactly my stored bucket, and are its tags the same?". The first question becomes
 * "is it the same kind of bucket with the same liquid?", the second is always answered with yes.
 */
public class TransmutatorFuelTransformer implements IClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Affinages Fixes");
    private static final String STACK = "Lnet/minecraft/item/ItemStack;";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !"com.shinoow.abyssalcraft.common.blocks.tile.TileEntityTransmutator".equals(transformedName)) return bytes;
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        for (MethodNode m : node.methods) {
            if (!m.name.equals("getItemBurnTime")) continue;
            MethodInsnNode whole = null, tags = null;
            for (AbstractInsnNode i : m.instructions.toArray()) {
                if (i.getOpcode() != Opcodes.INVOKESTATIC) continue;
                MethodInsnNode call = (MethodInsnNode) i;
                if (call.owner.equals("net/minecraft/item/ItemStack") && call.desc.equals("(" + STACK + STACK + ")Z")) whole = call;
                if (call.name.equals("areItemStackTagsEqual") && call.desc.equals("(" + STACK + STACK + "I)Z")) tags = call;
            }
            if (whole == null || tags == null) break;
            m.instructions.set(whole, new MethodInsnNode(Opcodes.INVOKESTATIC, "affinages/fixes/transmutator/BucketFuel", "sameBucket", whole.desc, false));
            m.instructions.insertBefore(tags, new InsnNode(Opcodes.POP));
            m.instructions.insertBefore(tags, new InsnNode(Opcodes.POP2));
            m.instructions.set(tags, new InsnNode(Opcodes.ICONST_1));
            ClassWriter out = new ClassWriter(0);
            node.accept(out);
            LOG.info("The Transmutator now burns buckets of liquid coralium");
            return out.toByteArray();
        }
        LOG.error("{} is not the version we know: buckets of liquid coralium stay useless as fuel", node.name);
        return bytes;
    }
}
