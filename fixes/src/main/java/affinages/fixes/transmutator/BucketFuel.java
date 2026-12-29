package affinages.fixes.transmutator;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

/** Which bucket the Transmutator burns. */
public final class BucketFuel {
    private BucketFuel() { }

    /** Called from AbyssalCraft's code, see TransmutatorFuelTransformer: the same kind of bucket with the same liquid, whatever hidden data it carries. */
    public static boolean sameBucket(ItemStack stack, ItemStack bucket) {
        if (stack.isEmpty() || stack.getItem() != bucket.getItem()) return false;
        FluidStack in = FluidUtil.getFluidContained(stack), wanted = FluidUtil.getFluidContained(bucket);
        return in != null && wanted != null && in.getFluid() == wanted.getFluid();
    }
}
