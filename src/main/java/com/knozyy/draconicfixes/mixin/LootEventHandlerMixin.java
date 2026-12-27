package com.knozyy.draconicfixes.mixin;

import com.brandon3055.draconicevolution.DEConfig;
import com.brandon3055.draconicevolution.handlers.LootEventHandler;
import com.brandon3055.draconicevolution.init.DEContent;
import com.knozyy.draconicfixes.loot.RecentIds;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;

/**
 * DE keeps the UUID of every dead Ender Dragon in a static LinkedList to cancel repeated drop events. The list is never
 * cleared and is searched for every mob that drops loot, dragon or not.
 */
@Mixin(value = LootEventHandler.class, remap = false)
public abstract class LootEventHandlerMixin {

    /** Repeated events for one dragon come close together; this covers several ticks of heavily accelerated farms. */
    @Unique
    private static final RecentIds draconicfixes$deadDragons = new RecentIds(8192);

    /** Only Ender Dragons are ever added, so nothing else needs the lookup. */
    @Redirect(method = "handleDragonDrops", at = @At(value = "INVOKE",
            target = "Ljava/util/List;contains(Ljava/lang/Object;)Z"))
    private static boolean draconicfixes$isDeadDragon(List<?> list, Object id, LivingEntity entity, LivingDropsEvent event) {
        return entity instanceof EnderDragon && draconicfixes$deadDragons.contains((UUID) id);
    }

    @Redirect(method = "handleDragonDrops", at = @At(value = "INVOKE",
            target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
    private static boolean draconicfixes$rememberDragon(List<?> list, Object id) {
        return draconicfixes$deadDragons.add((UUID) id);
    }

    /**
     * DE spawns one ItemEntity per Draconium Dust. Drop the same amount (dragonDustLootModifier +/- 10%) as full stacks.
     * The dust loop is the last thing in the method, so cancelling here skips nothing else.
     */
    @Inject(method = "handleDragonDrops", cancellable = true, at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC, ordinal = 0,
            target = "Lcom/brandon3055/draconicevolution/DEConfig;dragonDustLootModifier:I"))
    private static void draconicfixes$stackDust(LivingEntity entity, LivingDropsEvent event, CallbackInfo ci) {
        Level level = entity.level();
        RandomSource random = level.random;
        int modifier = DEConfig.dragonDustLootModifier;
        int count = (int) (modifier * 0.9D + random.nextDouble() * (modifier * 0.2D));
        while (count > 0) {
            ItemStack stack = new ItemStack(DEContent.DUST_DRACONIUM.get());
            stack.setCount(Math.min(count, stack.getMaxStackSize()));
            count -= stack.getCount();
            ItemEntity dust = new ItemEntity(level,
                    entity.getX() - 2 + random.nextInt(4),
                    entity.getY() - 2 + random.nextInt(4),
                    entity.getZ() - 2 + random.nextInt(4), stack);
            dust.setDeltaMovement(draconicfixes$scatter(random), draconicfixes$scatter(random), draconicfixes$scatter(random));
            level.addFreshEntity(dust);
        }
        ci.cancel();
    }

    @Unique
    private static double draconicfixes$scatter(RandomSource random) {
        return 0.3D * (random.nextInt(100) / 100D - 0.5D);
    }
}
