package com.knozyy.draconicfixes.config;

import com.knozyy.draconicfixes.altar.GuardianDrops;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Common config: config/draconicfixes-common.toml (one file for the whole instance/server, every world uses it).
 * It used to be a per-world server config, so worlds created before kept their own old copy.
 */
public final class DraconicFixesConfig {

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ALTAR_ENABLED;
    public static final ModConfigSpec.ConfigValue<String> ALTAR_COST_ITEM;
    public static final ModConfigSpec.IntValue ALTAR_COST_COUNT;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> GUARDIAN_DROPS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("chaosAltar");
        ALTAR_ENABLED = builder
                .comment("Enables the Chaos Altar: it appears when the Chaos Guardian dies and can respawn the island's",
                        "Chaos Crystal and Guardian for a cost. When false, the altar does nothing and is not auto-placed.")
                .define("enabled", true);
        ALTAR_COST_ITEM = builder
                .comment("Item id, e.g. minecraft:end_crystal. An unknown id disables the altar.")
                .define("costItem", "minecraft:end_crystal");
        ALTAR_COST_COUNT = builder
                .comment("How many cost items one respawn uses (taken from the hand used to click).")
                .defineInRange("costCount", 4, 1, 64);
        builder.pop();

        builder.push("guardianDrops");
        GUARDIAN_DROPS = builder
                .comment("Everything the Chaos Guardian drops when it dies (replaces Draconic Evolution's own Dragon Heart drop;",
                        "XP and the Chaos Crystal's shards are not affected). The drops float where DE puts the Dragon Heart,",
                        "above the arena center, and don't despawn. One entry per drop: \"item;count;chance\"",
                        "  count:  a number (3) or a range (2-5)",
                        "  chance: 0.0 to 1.0, rolled separately for every entry (0.25 = 25%). Optional, default 1.0",
                        "Example: [\"draconicevolution:dragon_heart;1;1.0\", \"draconicevolution:chaos_shard;2-5;0.5\", \"minecraft:nether_star;1;0.1\"]",
                        "Remove the dragon_heart entry to stop the heart from dropping. Unknown items are skipped (see the log).")
                .defineListAllowEmpty(List.of("drops"), () -> List.of("draconicevolution:dragon_heart;1;1.0"),
                        () -> "draconicevolution:dragon_heart;1;1.0",
                        entry -> entry instanceof String text && GuardianDrops.parse(text) != null);
        builder.pop();
        SPEC = builder.build();
    }

    private DraconicFixesConfig() {}
}
