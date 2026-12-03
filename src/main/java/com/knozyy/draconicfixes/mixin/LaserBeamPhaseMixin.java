package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.entity.guardian.control.LaserBeamPhase;
import com.knozyy.draconicfixes.DraconicFixes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Insta-kill backport (4683a54): the Chaos Guardian's fully charged secondary beam. */
@Mixin(value = LaserBeamPhase.class, remap = false)
public abstract class LaserBeamPhaseMixin {

    @ModifyConstant(method = "serverTick", constant = @Constant(floatValue = Float.MAX_VALUE / 5F))
    private float draconicfixes$beamMultiplier(float original) {
        return DraconicFixes.INSTA_KILL_DAMAGE;
    }
}
