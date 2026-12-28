package com.silverknight;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.item.Item;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetCountLootFunction;
import net.minecraft.loot.provider.number.UniformLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import java.util.Set;

/** The new gear has no recipes: it is treasure in village chests. */
public final class VillageLoot {
    private static final Set<RegistryKey<LootTable>> SMITHS = Set.of(
            LootTables.VILLAGE_WEAPONSMITH_CHEST, LootTables.VILLAGE_ARMORER_CHEST,
            LootTables.VILLAGE_TOOLSMITH_CHEST);
    private static final Set<RegistryKey<LootTable>> HOMES = Set.of(
            LootTables.VILLAGE_PLAINS_CHEST, LootTables.VILLAGE_DESERT_HOUSE_CHEST,
            LootTables.VILLAGE_SAVANNA_HOUSE_CHEST, LootTables.VILLAGE_SNOWY_HOUSE_CHEST,
            LootTables.VILLAGE_TAIGA_HOUSE_CHEST, LootTables.VILLAGE_TEMPLE_CHEST,
            LootTables.VILLAGE_CARTOGRAPHER_CHEST);

    public static void init() {
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            float chance;
            if (SMITHS.contains(key)) chance = 0.30f;
            else if (HOMES.contains(key)) chance = 0.07f;
            else return;
            for (Item item : new Item[]{Weapons.GREATSWORD, Weapons.LONGSWORD, Weapons.RAPIER, Weapons.DAGGER,
                    Weapons.RIFLE, Weapons.PISTOL, Weapons.SWORD_BELT, Weapons.GUN_SLING}) {
                table.pool(LootPool.builder()
                        .conditionally(RandomChanceLootCondition.builder(chance))
                        .with(ItemEntry.builder(item)));
            }
            table.pool(LootPool.builder()
                    .conditionally(RandomChanceLootCondition.builder(0.4f))
                    .with(ItemEntry.builder(Weapons.GOLD_BULLET)
                            .apply(SetCountLootFunction.builder(UniformLootNumberProvider.create(8, 32)))));
        });
    }

    private VillageLoot() {
    }
}
