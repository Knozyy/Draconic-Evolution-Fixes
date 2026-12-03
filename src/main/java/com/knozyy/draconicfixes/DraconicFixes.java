package com.knozyy.draconicfixes;

import com.knozyy.draconicfixes.config.DraconicFixesConfig;
import com.knozyy.draconicfixes.registry.ModContent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Crash fixes live in the mixins (see draconicfixes.mixins.json); the Chaos Altar lives in the altar package.
 */
@Mod(DraconicFixes.MOD_ID)
public class DraconicFixes {
    public static final String MOD_ID = "draconicfixes";

    /** Upstream 1.21 (commit 4683a54) divides by 100 instead of 5 / not at all. */
    public static final float INSTA_KILL_DAMAGE = Float.MAX_VALUE / 100F;

    public DraconicFixes() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DraconicFixesConfig.SPEC);
        ModContent.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
