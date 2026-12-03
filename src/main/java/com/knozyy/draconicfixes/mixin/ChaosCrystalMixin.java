package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.blocks.ChaosCrystal;
import com.brandon3055.draconicevolution.blocks.tileentity.TileChaosCrystal;
import com.knozyy.draconicfixes.DraconicFixes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * DE 1.20.1 is compiled against SRG names, so the vanilla overrides are targeted by SRG name with remap = false:
 * m_5940_ = getShape, m_6402_ = setPlacedBy.
 */
@Mixin(value = ChaosCrystal.class, remap = false)
public abstract class ChaosCrystalMixin {

    @Shadow
    private static VoxelShape SHAPE;

    /**
     * Upstream issue #1994 (1.20.1), fixed for 1.21 in 8ec180ab.
     * A crystal part whose parent position has not reached the client yet threw an NPE from
     * {@code parentPos.get().subtract(pos)} as soon as the player looked at it (block pick ray / AIOT outline),
     * which is exactly the moment the top or bottom part is broken.
     */
    @Inject(method = "m_5940_", at = @At("HEAD"), cancellable = true)
    private void draconicfixes$shapeWithoutParent(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
                                                 CallbackInfoReturnable<VoxelShape> cir) {
        if (level.getBlockEntity(pos) instanceof TileChaosCrystal tile && tile.parentPos.get() == null) {
            cir.setReturnValue(SHAPE);
        }
    }

    /** Part of the insta-kill backport (4683a54): non-creative placer damage. */
    @ModifyConstant(method = "m_6402_", constant = @Constant(floatValue = Float.MAX_VALUE))
    private float draconicfixes$placeDamage(float original) {
        return DraconicFixes.INSTA_KILL_DAMAGE;
    }
}
