package com.knozyy.draconicfixes.altar;

import com.knozyy.draconicfixes.config.DraconicFixesConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.Optional;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.jetbrains.annotations.Nullable;

/**
 * Unbreakable altar that respawns a chaos island's Chaos Crystal and Chaos Guardian for a configurable item cost.
 */
public class ChaosAltarBlock extends Block {

    public ChaosAltarBlock() {
        super(Properties.of()
                .mapColor(MapColor.COLOR_BLACK)
                .strength(-1.0F, 3600000.0F)
                .noLootTable()
                .pushReaction(PushReaction.BLOCK)
                .sound(SoundType.STONE)
                .lightLevel(state -> 7)
                .noOcclusion());
    }

    /** Matches the pedestal model: plinth, narrower body, top slab. */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(0, 0, 0, 16, 4, 16),
            Block.box(3, 4, 3, 13, 12, 13),
            Block.box(1, 12, 1, 15, 16, 15));

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    @SuppressWarnings("deprecation")
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        // Called for the main hand first (also when it is empty); consuming here means the off hand is never asked,
        // which is how 1.20.1's use() behaved. The cost may still be paid from the off hand (see AltarRules).
        if (!(level instanceof ServerLevel serverLevel)) {
            return ItemInteractionResult.SUCCESS;
        }

        Optional<BlockPos> origin = IslandLocator.findOrigin(level, pos);
        ResourceLocation costId = ResourceLocation.tryParse(DraconicFixesConfig.ALTAR_COST_ITEM.get());
        Item costItem = costId == null ? null : BuiltInRegistries.ITEM.getOptional(costId).orElse(null);
        boolean costValid = costItem != null && costItem != Items.AIR;
        int costCount = DraconicFixesConfig.ALTAR_COST_COUNT.get();
        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();
        int mainCount = costValid && mainHand.is(costItem) ? mainHand.getCount() : 0;
        int offCount = costValid && offHand.is(costItem) ? offHand.getCount() : 0;
        boolean useOffHand = AltarRules.payFromOffHand(mainCount, offCount, costCount);
        ItemStack held = useOffHand ? offHand : mainHand;
        int heldCount = useOffHand ? offCount : mainCount;
        boolean creative = player.getAbilities().instabuild;
        boolean fightActive = origin.isPresent() && IslandReset.isFightActive(serverLevel, origin.get());
        boolean crystalPresent = origin.isPresent() && IslandReset.hasCrystal(serverLevel, origin.get());

        AltarRules.Result result = AltarRules.evaluate(DraconicFixesConfig.ALTAR_ENABLED.get(), origin.isPresent(),
                fightActive, crystalPresent, costValid, creative, heldCount, costCount);

        switch (result) {
            case DISABLED -> message(player, "disabled");
            case NOT_ISLAND -> message(player, "not_island");
            case ALREADY_AWAKE -> message(player, "awake");
            case CRYSTAL_PRESENT -> message(player, "crystal_present");
            case MISCONFIGURED -> message(player, "misconfigured");
            case MISSING_COST -> message(player, "cost", costCount, costItem.getDescription());
            case OK -> {
                if (!creative) {
                    held.shrink(costCount);
                }
                IslandReset.reset(serverLevel, origin.get());
                level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
                // Its job is done and it would be in the way of the fight; a new one appears when this Guardian dies.
                level.removeBlock(pos, false);
                message(player, "success");
            }
        }
        return ItemInteractionResult.CONSUME;
    }

    private static void message(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message.draconicfixes.altar." + key, args), true);
    }

    /** It can't be broken, so it may only be placed where it can work: on a chaos island in the End. */
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (IslandLocator.findOrigin(context.getLevel(), context.getClickedPos()).isPresent()) {
            return defaultBlockState();
        }
        // Without this the click just silently does nothing.
        if (!context.getLevel().isClientSide && context.getPlayer() != null) {
            message(context.getPlayer(), "not_island");
        }
        return null;
    }
}
