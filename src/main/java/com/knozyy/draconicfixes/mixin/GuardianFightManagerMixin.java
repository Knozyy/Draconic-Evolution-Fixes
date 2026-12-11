package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.entity.guardian.DraconicGuardianEntity;
import com.brandon3055.draconicevolution.entity.guardian.GuardianFightManager;
import com.brandon3055.draconicevolution.init.DEContent;
import com.knozyy.draconicfixes.altar.GuardianDrops;
import com.knozyy.draconicfixes.config.DraconicFixesConfig;
import com.knozyy.draconicfixes.registry.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(value = GuardianFightManager.class, remap = false)
public abstract class GuardianFightManagerMixin {

    /**
     * DE spawns exactly one entity in processDragonDeath: the Dragon Heart floating above the arena center
     * (no gravity, invulnerable, never despawns). Instead, spawn the configured drops [guardianDrops] the same way at
     * the same spot. The default config is just that Dragon Heart, so nothing changes unless the list is edited.
     */
    @Redirect(method = "processDragonDeath", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean draconicfixes$configuredDrops(Level level, Entity heart) {
        if (!(heart instanceof ItemEntity template)) {
            return level.addFreshEntity(heart);
        }
        Random random = new Random(level.getRandom().nextLong());
        for (String text : DraconicFixesConfig.GUARDIAN_DROPS.get()) {
            GuardianDrops.Entry entry = GuardianDrops.parse(text);
            if (entry == null) {
                continue; // the config validator already removes these; just in case
            }
            ResourceLocation itemId = ResourceLocation.tryParse(entry.itemId());
            Item item = itemId == null ? null : BuiltInRegistries.ITEM.getOptional(itemId).orElse(null);
            if (item == null || item == Items.AIR) {
                LoggerFactory.getLogger("draconicfixes").warn("[draconicfixes] guardianDrops: unknown item '{}', skipped", entry.itemId());
                continue;
            }
            int count = GuardianDrops.roll(entry, random);
            while (count > 0) {
                ItemStack stack = new ItemStack(item, Math.min(count, item.getDefaultMaxStackSize()));
                count -= stack.getCount();
                draconicfixes$spawnFloating(level, template, stack);
            }
        }
        return true;
    }

    @Unique
    private static void draconicfixes$spawnFloating(Level level, ItemEntity template, ItemStack stack) {
        ItemEntity drop = EntityType.ITEM.create(level);
        if (drop == null) {
            return;
        }
        drop.setItem(stack);
        drop.moveTo(template.getX(), template.getY(), template.getZ(), 0, 0);
        drop.setDeltaMovement(0, 0, 0);
        drop.setUnlimitedLifetime(); // DE uses age = -32767 (its own access transformer); same effect
        drop.setInvulnerable(true);
        drop.setNoGravity(true);
        if (stack.is(DEContent.DRAGON_HEART.get())) {
            drop.getPersistentData().putBoolean("guardian_heart", true); // DE marks its heart this way for other mods
        }
        level.addFreshEntity(drop);
    }

    /**
     * After the Chaos Guardian dies, place a Chaos Altar one block below where DE floats the dragon heart
     * (DE uses origin.above(20)), so the island can be fought again.
     */
    @Inject(method = "processDragonDeath", at = @At("TAIL"))
    private void draconicfixes$placeAltar(DraconicGuardianEntity guardian, CallbackInfo ci) {
        if (!DraconicFixesConfig.ALTAR_ENABLED.get()) {
            return;
        }
        Level level = guardian.level();
        if (level.isClientSide) {
            return;
        }
        BlockPos altarPos = ((GuardianFightManager) (Object) this).getArenaOrigin().above(19);
        if (level.isEmptyBlock(altarPos)) {
            level.setBlock(altarPos, ModContent.CHAOS_ALTAR.get().defaultBlockState(), 3);
        }
    }
}
