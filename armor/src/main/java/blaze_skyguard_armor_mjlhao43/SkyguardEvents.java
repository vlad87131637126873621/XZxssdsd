package blaze_skyguard_armor_mjlhao43;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = BlazeSkyguardArmor.MOD_ID)
public final class SkyguardEvents {
    private SkyguardEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SkyguardAbilities.tickPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SkyguardAbilities.onDisconnect(event.getEntity());
    }

    /** Вместо миксина из Fabric-версии: -50% урона от падения и взрывов при полном сете. */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player && SkyguardAbilities.hasFullSet(player)) {
            var source = event.getSource();
            if (source.is(DamageTypes.FALL) || source.is(DamageTypeTags.IS_EXPLOSION)) {
                event.setAmount(event.getAmount() * 0.5f);
            }
        }
    }
}
