package com.example.areabooks;

import com.example.areabooks.enchant.ExcavationEnchantment;
import com.example.areabooks.enchant.SpawnerTouchEnchantment;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(AreaBooksMod.MOD_ID)
public class AreaBooksMod {
    public static final String MOD_ID = "areabooks";

    public static final DeferredRegister<Enchantment> ENCHANTMENTS =
            DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, MOD_ID);

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Enchantment> EXCAVATION =
            ENCHANTMENTS.register("excavation", ExcavationEnchantment::new);

    public static final RegistryObject<Enchantment> SPAWNER_TOUCH =
            ENCHANTMENTS.register("spawner_touch", SpawnerTouchEnchantment::new);

    public static final RegistryObject<Item> SPAWNER_ITEM =
            ITEMS.register("spawner", () -> new BlockItem(Blocks.SPAWNER, new Item.Properties()));

    public AreaBooksMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ENCHANTMENTS.register(modBus);
        ITEMS.register(modBus);
    }
}
