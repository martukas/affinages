package affinages.fixes.core;

import net.minecraft.launchwrapper.IClassTransformer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * The Request Table's window asks every tick whether it may stay open. In the version for Fast Workbench, "the network has no master
 * right now" means no. It now skips the refresh of the item list and goes on to the usual question, whether the player is near enough.
 */
public class RequestTableTransformer implements IClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Affinages Fixes");

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || !"mrriegel.storagenetwork.gui.fb.ContainerFastRequest".equals(transformedName)) return bytes;
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, 0);
        for (MethodNode m : node.methods) {
            // canInteractWith
            if (!m.name.equals("func_75145_c") || !m.desc.equals("(Lnet/minecraft/entity/player/EntityPlayer;)Z")) continue;
            // if (master == null) { log; return false; }  if (!isRemote && ...) { refresh; }  return near enough;
            AbstractInsnNode hasMaster = next(m.instructions.getFirst(), Opcodes.IFNONNULL);
            AbstractInsnNode close = next(hasMaster, Opcodes.IRETURN);
            AbstractInsnNode noRefresh = next(close, Opcodes.IFNE);
            if (noRefresh == null || close.getPrevious().getOpcode() != Opcodes.ICONST_0) break;
            LabelNode nearEnough = ((JumpInsnNode) noRefresh).label;
            for (AbstractInsnNode i = hasMaster.getNext(); i != close; i = hasMaster.getNext()) m.instructions.remove(i);
            m.instructions.set(close, new JumpInsnNode(Opcodes.GOTO, nearEnough));
            ClassWriter out = new ClassWriter(0);
            node.accept(out);
            LOG.info("The Storage Request Table now stays open while its network looks for its master");
            return out.toByteArray();
        }
        LOG.error("{} is not the version we know: the Storage Request Table can still close by itself", node.name);
        return bytes;
    }

    private static AbstractInsnNode next(AbstractInsnNode from, int opcode) {
        while (from != null && from.getOpcode() != opcode) from = from.getNext();
        return from;
    }
}
