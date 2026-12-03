package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.blocks.tileentity.TileGrinder;
import com.knozyy.draconicfixes.DraconicFixes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Insta-kill backport (upstream 4683a54, Bolt's PR #2019): the Mob Grinder's kill hit was Float.MAX_VALUE / 5.
 * javac folds that into a single float constant (6.805647E37), which is what we match here.
 */
@Mixin(value = TileGrinder.class, remap = false)
public abstract class TileGrinderMixin {

    @ModifyConstant(method = "attackTarget", constant = @Constant(floatValue = Float.MAX_VALUE / 5F))
    private float draconicfixes$killDamage(float original) {
        return DraconicFixes.INSTA_KILL_DAMAGE;
    }
}
