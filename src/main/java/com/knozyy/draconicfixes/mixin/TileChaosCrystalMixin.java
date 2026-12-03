package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.blocks.tileentity.TileChaosCrystal;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TileChaosCrystal overrides TileBCore.tick() without calling super, so its synced data (parent_pos, guardian_defeated)
 * is never sent to clients after the chunk was loaded. When the crystal is placed during play (DE re-placing it after
 * it is broken before the Guardian is defeated, or the Chaos Altar restoring it), the clients see its top/bottom parts
 * with no parent: the renderer then draws a whole extra crystal in every part, and getShape hits a null parent
 * (upstream #1994). Doing the sync BCore would have done fixes both; it only sends values that changed.
 */
@Mixin(value = TileChaosCrystal.class, remap = false)
public abstract class TileChaosCrystalMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void draconicfixes$syncChanges(CallbackInfo ci) {
        TileChaosCrystal self = (TileChaosCrystal) (Object) this;
        Level level = self.getLevel();
        if (level != null && !level.isClientSide) {
            self.detectAndSendChanges(false);
        }
    }
}
