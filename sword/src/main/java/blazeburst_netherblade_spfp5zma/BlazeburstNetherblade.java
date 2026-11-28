package blazeburst_netherblade_spfp5zma;

import blazeburst_netherblade_spfp5zma.item.BlazeburstNetherbladeItem;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(BlazeburstNetherblade.MOD_ID)
public class BlazeburstNetherblade {
    public static final String MOD_ID = "blazeburst_netherblade_spfp5zma";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredItem<BlazeburstNetherbladeItem> NETHERBLADE =
            ITEMS.registerItem(MOD_ID, BlazeburstNetherbladeItem::new);

    public BlazeburstNetherblade(IEventBus modEventBus) {
        LOGGER.info("Initializing Blazeburst Netherblade Mod!");
        ITEMS.register(modEventBus);
        modEventBus.addListener(BlazeburstNetherblade::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(NETHERBLADE);
        }
    }
}
