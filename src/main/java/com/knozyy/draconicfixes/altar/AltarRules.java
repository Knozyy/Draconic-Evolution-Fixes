package com.knozyy.draconicfixes.altar;

/**
 * Pure rules for the Chaos Altar (no Minecraft classes, so they can be unit tested).
 */
public final class AltarRules {

    public enum Result { OK, DISABLED, NOT_ISLAND, ALREADY_AWAKE, CRYSTAL_PRESENT, MISCONFIGURED, MISSING_COST }

    private AltarRules() {}

    /**
     * Order matters: an active fight and a still-standing Chaos Crystal are reported before the cost is even looked at,
     * so a refused click never eats items, and a broken cost config is reported even to creative players so it gets
     * noticed. The crystal has to be broken (for its shards) before the altar spawns a new one with a new Guardian.
     */
    public static Result evaluate(boolean enabled, boolean onIsland, boolean fightActive, boolean crystalPresent,
                                  boolean costValid, boolean creative, int heldCount, int costCount) {
        if (!enabled) return Result.DISABLED;
        if (!onIsland) return Result.NOT_ISLAND;
        if (fightActive) return Result.ALREADY_AWAKE;
        if (crystalPresent) return Result.CRYSTAL_PRESENT;
        if (!costValid) return Result.MISCONFIGURED;
        if (!creative && heldCount < costCount) return Result.MISSING_COST;
        return Result.OK;
    }

    /**
     * Minecraft offers the click to the main hand first, and the altar always consumes it, so the off-hand is never
     * asked on its own. The altar therefore picks the paying hand itself: main hand if it covers the cost, otherwise the
     * off-hand if that does. Stacks are not combined across hands.
     */
    public static boolean payFromOffHand(int mainCount, int offCount, int costCount) {
        return mainCount < costCount && offCount >= costCount;
    }

    /** DE only generates island blocks within chaosIslandSize * 5 of the origin. */
    public static boolean withinIsland(int originX, int originZ, int x, int z, int islandSize) {
        long dx = x - originX;
        long dz = z - originZ;
        long radius = (long) islandSize * 5;
        return dx * dx + dz * dz <= radius * radius;
    }

    /** DE skips the island whose nearest spawn is chunk (0, 0). */
    public static boolean isGeneratedIsland(int originChunkX, int originChunkZ) {
        return originChunkX != 0 || originChunkZ != 0;
    }
}
