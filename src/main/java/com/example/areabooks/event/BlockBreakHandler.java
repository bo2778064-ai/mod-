package com.example.areabooks.event;

import com.example.areabooks.AreaBooksMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AreaBooksMod.MOD_ID)
public class BlockBreakHandler {
    private static boolean internalBreak = false;

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (internalBreak) {
            return;
        }

        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }

        Level level = player.level();
        if (level.isClientSide()) {
            return;
        }

        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) {
            return;
        }

        try {
            internalBreak = true;

            int excavationLevel = EnchantmentHelper.getItemEnchantmentLevel(AreaBooksMod.EXCAVATION.get(), tool);
            if (excavationLevel > 0 && !player.isShiftKeyDown()) {
                mineArea((ServerLevel) level, player, event.getPos(), tool, excavationLevel);
            }

            int spawnerTouchLevel = EnchantmentHelper.getItemEnchantmentLevel(AreaBooksMod.SPAWNER_TOUCH.get(), tool);
            if (spawnerTouchLevel > 0 && level.getBlockState(event.getPos()).is(Blocks.SPAWNER)) {
                dropSpawner((ServerLevel) level, event.getPos());
                breakToolOnSpawner(player, tool);
            }
        } finally {
            internalBreak = false;
        }
    }

    private static void mineArea(ServerLevel level, ServerPlayer player, BlockPos center, ItemStack tool, int levelValue) {
        int radius = levelValue; // 1,2,3 => 3,5,7 cube side

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos target = center.offset(x, y, z);
                    if (target.equals(center) || level.isEmptyBlock(target)) {
                        continue;
                    }

                    var state = level.getBlockState(target);
                    if (!player.hasCorrectToolForDrops(state)) {
                        continue;
                    }

                    if (tool.isCorrectToolForDrops(state)) {
                        level.destroyBlock(target, true, player);
                        tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
                        if (tool.isEmpty()) {
                            return;
                        }
                    }
                }
            }
        }
    }

    private static void breakToolOnSpawner(ServerPlayer player, ItemStack tool) {
        if (!tool.isDamageableItem()) {
            return;
        }

        tool.hurtAndBreak(tool.getMaxDamage(), player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }

    private static void dropSpawner(ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SpawnerBlockEntity)) {
            return;
        }

        ItemEntity item = new ItemEntity(
                level,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                new ItemStack(AreaBooksMod.SPAWNER_ITEM.get())
        );
        level.addFreshEntity(item);
    }
}
