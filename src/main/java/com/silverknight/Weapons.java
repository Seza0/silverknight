package com.silverknight;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class Weapons {
    // total attack damage = 1 (hand) + 4 (netherite) + number below
    public static final Item GREATSWORD = sword("greatsword", 19, -2.9f);
    public static final Item LONGSWORD = sword("longsword", 15, -2.5f);
    public static final Item RAPIER = sword("rapier", 10, -1.8f);
    public static final Item DAGGER = sword("dagger", 7, -1.2f);
    public static final Item RIFLE = item("rifle",
            new GunItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC), 30, 24, 6.0f, 0.0f));
    public static final Item PISTOL = item("pistol",
            new GunItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC), 11, 6, 4.0f, 0.8f));
    public static final Item SWORD_BELT = item("sword_belt",
            new BeltItem(new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    public static final Item GUN_SLING = item("gun_sling",
            new BeltItem(new Item.Settings().maxCount(1).rarity(Rarity.RARE)));
    // render-only items
    public static final Item GOLD_BULLET = item("gold_bullet", new Item(new Item.Settings()));
    public static final Item GREATSWORD_SHEATH = item("greatsword_sheath", new Item(new Item.Settings()));
    public static final Item DAGGER_SCABBARD = item("dagger_scabbard", new Item(new Item.Settings()));

    public static final EntityType<BulletEntity> BULLET_ENTITY = Registry.register(
            Registries.ENTITY_TYPE, Identifier.of(SilverKnight.ID, "gold_bullet"),
            EntityType.Builder.<BulletEntity>create(BulletEntity::new, SpawnGroup.MISC)
                    .dimensions(0.15f, 0.15f).maxTrackingRange(8).trackingTickInterval(2)
                    .build("gold_bullet"));

    private static Item sword(String name, int damage, float speed) {
        return item(name, new SwordItem(ToolMaterials.NETHERITE, new Item.Settings().fireproof()
                .rarity(Rarity.EPIC)
                .attributeModifiers(SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, damage, speed))));
    }

    private static Item item(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(SilverKnight.ID, name), item);
    }

    /** Loads the class so everything above gets registered. */
    public static void init() {
    }

    private Weapons() {
    }
}
