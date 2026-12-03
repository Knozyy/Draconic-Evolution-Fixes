package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.api.capability.DECapabilities;
import com.brandon3055.draconicevolution.handlers.ModularArmorEventHandler;
import com.brandon3055.draconicevolution.items.equipment.IModularItem;
import com.knozyy.draconicfixes.DraconicFixes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ModularArmorEventHandler.class, remap = false)
public abstract class ModularArmorEventHandlerMixin {

    /**
     * Insta-kill backport (4683a54): /kill re-applied as DE kill damage through modular armor.
     * Only the MAX_VALUE / 5 constant is touched; the {@code getAmount() == Float.MAX_VALUE} check stays as it is.
     */
    @ModifyConstant(method = "onEntityAttacked", constant = @Constant(floatValue = Float.MAX_VALUE / 5F))
    private static float draconicfixes$killDamage(float original) {
        return DraconicFixes.INSTA_KILL_DAMAGE;
    }

    /**
     * Upstream issue #1999 (1.20.1): in some packs (reported with Mekanism) a modular item ends up without its module
     * host capability, and IModularItem.handleTick's {@code orElseThrow(IllegalStateException::new)} kills the player
     * tick ("Ticking entity" crash). Without a host there is nothing to tick, so the call is skipped.
     * This is the only caller of handleTick; an interface mixin can't be used because Mixin 0.8.5 rejects private
     * handler methods in interfaces.
     */
    @Redirect(method = "tryTickStack", at = @At(value = "INVOKE",
            target = "Lcom/brandon3055/draconicevolution/items/equipment/IModularItem;handleTick(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;Z)V"))
    private static void draconicfixes$tickOnlyWithHost(IModularItem item, ItemStack stack, LivingEntity entity, EquipmentSlot slot,
                                                       boolean inEquipModSlot) {
        if (stack.getCapability(DECapabilities.MODULE_HOST_CAPABILITY).isPresent()) {
            item.handleTick(stack, entity, slot, inEquipModSlot);
        }
    }
}
