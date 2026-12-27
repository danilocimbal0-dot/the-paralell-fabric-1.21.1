package com.fan.parallel.entity;

import com.fan.parallel.ParallelMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class ModEntities {
    private static final List<Item> EGGS = new ArrayList<>();

    public static final EntityType<StalkerEntity> STALKER = register("stalker",
            EntityType.Builder.create(StalkerEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 2.3f).eyeHeight(2.05f).maxTrackingRange(10));

    public static final EntityType<CrawlerEntity> CRAWLER = register("quadrupedal_stalker",
            EntityType.Builder.create(CrawlerEntity::new, SpawnGroup.MONSTER)
                    .dimensions(1.2f, 1.3f).eyeHeight(1.0f).maxTrackingRange(10));

    public static final EntityType<TormentorEntity> TORMENTOR = register("tormentor",
            EntityType.Builder.create(TormentorEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.9f, 3.7f).eyeHeight(3.3f).maxTrackingRange(10));

    public static final EntityType<InfluenceEntity> INFLUENCE = register("entity_of_influence",
            EntityType.Builder.create(InfluenceEntity::new, SpawnGroup.MONSTER)
                    .dimensions(2.0f, 10.0f).eyeHeight(9.2f).maxTrackingRange(12));

    public static final EntityType<CullerEntity> CULLER = register("despair_culler",
            EntityType.Builder.create(CullerEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.7f, 2.6f).eyeHeight(2.3f).maxTrackingRange(10));

    public static final EntityType<AnguishEntity> ANGUISH = register("anguish",
            EntityType.Builder.create(AnguishEntity::new, SpawnGroup.MONSTER)
                    .dimensions(0.6f, 2.2f).eyeHeight(1.95f).maxTrackingRange(10));

    private static <T extends MobEntity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        return Registry.register(Registries.ENTITY_TYPE, ParallelMod.id(name), builder.build(name));
    }

    private static void egg(String name, EntityType<? extends MobEntity> type, int base, int spots) {
        Item item = Registry.register(Registries.ITEM, ParallelMod.id(name + "_spawn_egg"),
                new SpawnEggItem(type, base, spots, new Item.Settings()));
        EGGS.add(item);
    }

    private static void attributes(EntityType<? extends MobEntity> type, DefaultAttributeContainer.Builder builder) {
        FabricDefaultAttributeRegistry.register(type, builder);
    }

    public static void register() {
        attributes(STALKER, ParallelEntity.attributes(40, 0.30, 7, 64));
        attributes(CRAWLER, ParallelEntity.attributes(50, 0.37, 9, 64));
        attributes(TORMENTOR, ParallelEntity.attributes(200, 0.36, 10, 80));
        attributes(INFLUENCE, ParallelEntity.attributes(500, 0.15, 1, 80));
        attributes(CULLER, ParallelEntity.attributes(80, 0.28, 9, 64));
        attributes(ANGUISH, ParallelEntity.attributes(20, 0.18, 1, 48));

        egg("stalker", STALKER, 0x050505, 0xD2B48C);
        egg("quadrupedal_stalker", CRAWLER, 0x0A0A0A, 0xA88B66);
        egg("tormentor", TORMENTOR, 0x000000, 0xE8E8E8);
        egg("entity_of_influence", INFLUENCE, 0x140A1E, 0x8A2BE2);
        egg("despair_culler", CULLER, 0x6B5B4B, 0xFFE9A8);
        egg("anguish", ANGUISH, 0x7A0C0C, 0xFF5A5A);

        ItemGroup group = FabricItemGroup.builder()
                .icon(() -> new ItemStack(EGGS.get(0)))
                .displayName(Text.translatable("itemGroup.parallel"))
                .entries((context, entries) -> EGGS.forEach(entries::add))
                .build();
        Registry.register(Registries.ITEM_GROUP, ParallelMod.id("main"), group);
    }
}
