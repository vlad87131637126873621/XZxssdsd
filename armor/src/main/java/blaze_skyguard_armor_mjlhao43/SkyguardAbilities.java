package blaze_skyguard_armor_mjlhao43;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SkyguardAbilities {
    private static final int FLIGHT_DURATION_TICKS = 1200; // 60 секунд

    private record FlightState(int ticksLeft, boolean alreadyAllowedToFly) {}

    private static final Map<UUID, FlightState> FLIGHT_STATES = new HashMap<>();
    private static final Map<UUID, Boolean> WAS_ON_GROUND = new HashMap<>();

    private SkyguardAbilities() {}

    public static boolean hasFullSet(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).is(BlazeSkyguardArmor.HELMET.get())
                && player.getItemBySlot(EquipmentSlot.CHEST).is(BlazeSkyguardArmor.CHESTPLATE.get())
                && player.getItemBySlot(EquipmentSlot.LEGS).is(BlazeSkyguardArmor.LEGGINGS.get())
                && player.getItemBySlot(EquipmentSlot.FEET).is(BlazeSkyguardArmor.BOOTS.get());
    }

    /** Вызывается раз в тик для каждого серверного игрока. */
    public static void tickPlayer(Player player) {
        UUID id = player.getUUID();

        if (!hasFullSet(player)) {
            FlightState old = FLIGHT_STATES.remove(id);
            if (old != null) {
                revokeFlight(player, old);
            }
            WAS_ON_GROUND.remove(id);
            return;
        }

        // Дыхание под водой, пока надет полный сет
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, false, false, true));
        }

        boolean onGround = player.onGround();
        boolean wasOnGround = WAS_ON_GROUND.getOrDefault(id, onGround);
        WAS_ON_GROUND.put(id, onGround);

        FlightState state = FLIGHT_STATES.get(id);

        if (state == null) {
            // Старт полёта: прыжок + зажатый шифт
            boolean trigger = wasOnGround && !onGround
                    && player.isShiftKeyDown()
                    && player.getDeltaMovement().y > 0.1;
            if (trigger) {
                boolean alreadyAllowed = player.getAbilities().mayfly;
                state = new FlightState(FLIGHT_DURATION_TICKS, alreadyAllowed);
                FLIGHT_STATES.put(id, state);
                if (!alreadyAllowed) {
                    player.getAbilities().mayfly = true;
                    player.onUpdateAbilities();
                }
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.45f, 1.25f);
            }
        }

        if (state == null) {
            return;
        }

        if (state.ticksLeft() <= 0) {
            // Время вышло: ждём приземления, чтобы можно было запустить полёт заново
            if (onGround) {
                FLIGHT_STATES.remove(id);
            }
            return;
        }

        int newTicks = state.ticksLeft() - 1;
        FLIGHT_STATES.put(id, new FlightState(newTicks, state.alreadyAllowedToFly()));
        if (newTicks == 0) {
            revokeFlight(player, state);
        }
    }

    private static void revokeFlight(Player player, FlightState state) {
        if (!state.alreadyAllowedToFly()) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            player.onUpdateAbilities();
        }
    }

    public static void onDisconnect(Player player) {
        FlightState state = FLIGHT_STATES.remove(player.getUUID());
        WAS_ON_GROUND.remove(player.getUUID());
        if (state != null) {
            revokeFlight(player, state);
        }
    }
}
