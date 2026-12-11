package com.knozyy.draconicfixes;

import com.knozyy.draconicfixes.config.DraconicFixesConfig;
import com.knozyy.draconicfixes.registry.ModContent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Crash fixes live in the mixins (see draconicfixes.mixins.json); the Chaos Altar lives in the altar package.
 * Draconic Evolution 1.21.1 already has the insta-kill (MAX_VALUE / 100), Chaos Crystal shape and module host fixes
 * that the 1.20.1 build backports, so only the fixes it still needs are here.
 */
@Mod(DraconicFixes.MOD_ID)
public class DraconicFixes {
    public static final String MOD_ID = "draconicfixes";

    public DraconicFixes(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, DraconicFixesConfig.SPEC);
        ModContent.register(modBus);
    }
}
