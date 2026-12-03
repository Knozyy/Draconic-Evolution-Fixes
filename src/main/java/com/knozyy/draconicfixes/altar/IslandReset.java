package com.knozyy.draconicfixes.altar;

import com.brandon3055.brandonscore.worldentity.WorldEntity;
import com.brandon3055.brandonscore.worldentity.WorldEntityHandler;
import com.brandon3055.draconicevolution.blocks.tileentity.TileChaosCrystal;
import com.brandon3055.draconicevolution.entity.guardian.DraconicGuardianEntity;
import com.brandon3055.draconicevolution.entity.guardian.GuardianFightManager;
import com.brandon3055.draconicevolution.init.DEContent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

/**
 * Talks to DE: detects a running fight and restarts one. The fight itself (crystal pillars, Guardian) is DE's own
 * spawn sequence, started the same way DE's /respawn_draconic_guardian command starts it.
 */
public final class IslandReset {

    /** DE tracks players for the fight within 250 blocks of the origin. */
    private static final double GUARDIAN_SEARCH_RADIUS = 250;

    private IslandReset() {}

    public static boolean isFightActive(ServerLevel level, BlockPos origin) {
        for (WorldEntity entity : WorldEntityHandler.getWorldEntities()) {
            if (entity instanceof GuardianFightManager manager && !manager.isRemoved()
                    && manager.getLevel() == level && origin.equals(manager.getArenaOrigin())) {
                return true;
            }
        }
        return !level.getEntitiesOfClass(DraconicGuardianEntity.class, new AABB(origin).inflate(GUARDIAN_SEARCH_RADIUS), Entity::isAlive).isEmpty();
    }

    /** DE's world generation (and its own respawn) puts the Chaos Crystal itself exactly at the island origin. */
    public static boolean hasCrystal(ServerLevel level, BlockPos origin) {
        return level.getBlockState(origin).is(DEContent.CHAOS_CRYSTAL.get());
    }

    /** Only called when {@link #hasCrystal} is false: the old crystal has been broken for its shards. */
    public static void reset(ServerLevel level, BlockPos origin) {
        level.setBlock(origin, DEContent.CHAOS_CRYSTAL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(origin) instanceof TileChaosCrystal tile) {
            tile.onValidPlacement(); // DE adds the top/bottom parts on the next tick
        }
        WorldEntityHandler.addWorldEntity(level, new GuardianFightManager(origin));
    }
}
