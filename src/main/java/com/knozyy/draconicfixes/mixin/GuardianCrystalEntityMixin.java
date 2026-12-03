package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.entity.GuardianCrystalEntity;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.UUID;

/**
 * Upstream issue #2025 (reported on 1.21.1, same code in 1.20.1): managerId is only known on the server, so any mod
 * that saves a Guardian Crystal on the client (right-click handlers, entity pickers, ...) crashed in putUUID(null).
 * Reading already checks {@code contains("manager_id")}, so leaving the key out is safe.
 * m_7380_ = addAdditionalSaveData, m_128362_ = CompoundTag.putUUID.
 */
@Mixin(value = GuardianCrystalEntity.class, remap = false)
public abstract class GuardianCrystalEntityMixin {

    @Redirect(method = "m_7380_", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;m_128362_(Ljava/lang/String;Ljava/util/UUID;)V"))
    private void draconicfixes$putManagerIdIfKnown(CompoundTag tag, String key, UUID managerId) {
        if (managerId != null) {
            tag.putUUID(key, managerId);
        }
    }
}
