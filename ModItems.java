package dev.standoff;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {
    // Settings: макс. прочность = размер магазина
    //                                                       урон  задержка авто  разброс дальность
    public static final Item PISTOL = reg("pistol",
            new GunItem(new Item.Settings().maxCount(1).maxDamage(12), 6f, 8, false, 0.015f, 60));
    public static final Item RIFLE = reg("rifle",
            new GunItem(new Item.Settings().maxCount(1).maxDamage(30), 5f, 3, true, 0.03f, 80));
    public static final Item SNIPER = reg("sniper",
            new GunItem(new Item.Settings().maxCount(1).maxDamage(5), 18f, 40, false, 0.0f, 200));
    public static final Item MAGAZINE = reg("magazine", new Item(new Item.Settings().maxCount(16)));

    private static Item reg(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(StandoffMod.MOD_ID, name), item);
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(PISTOL);
            e.add(RIFLE);
            e.add(SNIPER);
            e.add(MAGAZINE);
        });
    }
}
