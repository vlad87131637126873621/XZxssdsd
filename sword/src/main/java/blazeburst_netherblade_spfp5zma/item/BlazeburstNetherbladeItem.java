package blazeburst_netherblade_spfp5zma.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Незеритовый меч: урон 1 + 16 + 4 (бонус незерита), скорость атаки -2.4, ПКМ запускает огненный шар. */
public class BlazeburstNetherbladeItem extends SwordItem {
    private static final int EXTRA_DAMAGE = 16;
    private static final float ATTACK_SPEED = -2.4f;
    private static final int FIREBALL_COOLDOWN_TICKS = 40;

    public BlazeburstNetherbladeItem(Item.Properties properties) {
        super(Tiers.NETHERITE,
                properties.attributes(SwordItem.createAttributes(Tiers.NETHERITE, EXTRA_DAMAGE, ATTACK_SPEED)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            Vec3 look = player.getViewVector(1.0F);

            LargeFireball fireball = new LargeFireball(level, player, look.x, look.y, look.z, 1);
            fireball.moveTo(player.getX(), player.getEyeY() - 0.1, player.getZ(),
                    player.getYRot(), player.getXRot());
            fireball.setDeltaMovement(look.x * 1.5, look.y * 1.5, look.z * 1.5);
            level.addFreshEntity(fireball);

            player.getCooldowns().addCooldown(this, FIREBALL_COOLDOWN_TICKS);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8f, 1.0f);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
