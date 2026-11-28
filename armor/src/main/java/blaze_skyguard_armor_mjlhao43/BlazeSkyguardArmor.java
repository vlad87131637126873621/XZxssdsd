package blaze_skyguard_armor_mjlhao43;

import com.mojang.logging.LogUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Mod(BlazeSkyguardArmor.MOD_ID)
public class BlazeSkyguardArmor {
    public static final String MOD_ID = "blaze_skyguard_armor_mjlhao43";
    public static final Logger LOGGER = LogUtils.getLogger();

    // Базовая прочность материала (как в оригинале: 34)
    private static final int DURABILITY_FACTOR = 34;

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SKYGUARD_MATERIAL =
            ARMOR_MATERIALS.register(MOD_ID, () -> {
                Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
                defense.put(ArmorItem.Type.HELMET, 3);
                defense.put(ArmorItem.Type.CHESTPLATE, 8);
                defense.put(ArmorItem.Type.LEGGINGS, 6);
                defense.put(ArmorItem.Type.BOOTS, 3);
                return new ArmorMaterial(
                        defense,
                        18,                                         // enchantability
                        SoundEvents.ARMOR_EQUIP_NETHERITE,          // звук надевания
                        () -> Ingredient.EMPTY,                     // ремонт материалом отключён (как no_repair)
                        List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MOD_ID, MOD_ID))),
                        2.5f,                                       // toughness
                        0.1f                                        // knockback resistance
                );
            });

    public static final DeferredItem<ArmorItem> HELMET = ITEMS.registerItem(
            MOD_ID + "_helmet",
            props -> new ArmorItem(SKYGUARD_MATERIAL, ArmorItem.Type.HELMET,
                    props.durability(ArmorItem.Type.HELMET.getDurability(DURABILITY_FACTOR))));

    public static final DeferredItem<ArmorItem> CHESTPLATE = ITEMS.registerItem(
            MOD_ID + "_chestplate",
            props -> new ArmorItem(SKYGUARD_MATERIAL, ArmorItem.Type.CHESTPLATE,
                    props.durability(ArmorItem.Type.CHESTPLATE.getDurability(DURABILITY_FACTOR))));

    public static final DeferredItem<ArmorItem> LEGGINGS = ITEMS.registerItem(
            MOD_ID + "_leggings",
            props -> new ArmorItem(SKYGUARD_MATERIAL, ArmorItem.Type.LEGGINGS,
                    props.durability(ArmorItem.Type.LEGGINGS.getDurability(DURABILITY_FACTOR))));

    public static final DeferredItem<ArmorItem> BOOTS = ITEMS.registerItem(
            MOD_ID + "_boots",
            props -> new ArmorItem(SKYGUARD_MATERIAL, ArmorItem.Type.BOOTS,
                    props.durability(ArmorItem.Type.BOOTS.getDurability(DURABILITY_FACTOR))));

    public BlazeSkyguardArmor(IEventBus modEventBus) {
        LOGGER.info("Initializing Blaze Skyguard Armor Armor Set Mod!");
        ARMOR_MATERIALS.register(modEventBus);
        ITEMS.register(modEventBus);
        modEventBus.addListener(BlazeSkyguardArmor::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(HELMET);
            event.accept(CHESTPLATE);
            event.accept(LEGGINGS);
            event.accept(BOOTS);
        }
    }
}
