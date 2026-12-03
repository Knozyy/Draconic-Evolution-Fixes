package com.knozyy.draconicfixes.altar;

import com.brandon3055.draconicevolution.DEConfig;
import com.brandon3055.draconicevolution.world.ChaosIslandFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Finds the chaos island a position belongs to, using the same math DE's world generation uses.
 */
public final class IslandLocator {

    private IslandLocator() {}

    /** @return the island origin (where the Chaos Crystal sits), or empty if pos is not on a generated chaos island. */
    public static Optional<BlockPos> findOrigin(Level level, BlockPos pos) {
        if (level.dimension() != Level.END || !DEConfig.chaosIslandEnabled) {
            return Optional.empty();
        }
        ChunkPos spawn = ChaosIslandFeature.getClosestSpawn(new ChunkPos(pos));
        if (!AltarRules.isGeneratedIsland(spawn.x, spawn.z)) {
            return Optional.empty();
        }
        BlockPos origin = spawn.getBlockAt(0, DEConfig.chaosIslandYPosition, 0);
        if (!AltarRules.withinIsland(origin.getX(), origin.getZ(), pos.getX(), pos.getZ(), DEConfig.chaosIslandSize)) {
            return Optional.empty();
        }
        return Optional.of(origin);
    }
}
