package com.example.improvedbugspray;

import java.util.List;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ImprovedBugSprayItem extends Item {

    private static final double RANGE = 9.0;      // blocks (original is shorter)
    private static final double CONE = 0.80;      // cos of half-angle of the spray cone
    private static final float DAMAGE = 7.0F;     // per hit (original: 4)
    private static final int HIT_INTERVAL = 5;    // ticks between hits (4 hits/sec)
    private static final int SLOW_TICKS = 80;     // Slowdown V
    private static final int WEAK_TICKS = 80;     // Weakness II
    private static final int NECRO_TICKS = 100;   // Necrosis II (ArPhEx)

    public ImprovedBugSprayItem(Properties props) {
        super(props);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingTicks) {
        // client side: particles + spray sound
        if (level.isClientSide) {
            if (level.tickCount % 2 == 0 && user instanceof Player) {
                Vec3 eye = user.getEyePosition();
                Vec3 look = user.getLookAngle();
                for (int i = 1; i <= 6; i++) {
                    Vec3 p = eye.add(look.scale(0.8 * i));
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z,
                            look.x * 0.1, look.y * 0.1, look.z * 0.1);
                    level.addParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, 0, 0, 0);
                }
                level.playLocalSound(user.blockPosition(), SoundEvents.GENERIC_DRINK,
                        SoundSource.PLAYERS, 0.5F, 1.4F, false);
            }
            return;
        }

        // server side: damage + effects, every HIT_INTERVAL ticks
        int ticksUsed = getUseDuration(stack, user) - remainingTicks;
        if (ticksUsed % HIT_INTERVAL != 0) {
            return;
        }

        Vec3 eye = user.getEyePosition();
        Vec3 look = user.getLookAngle();

        MobEffect necrosis = BuiltInRegistries.MOB_EFFECT
                .get(ResourceLocation.fromNamespaceAndPath("arphex", "necrosis"));

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                user.getBoundingBox().inflate(RANGE))) {
            if (target == user || target.isSpectator() || !target.isAlive()) {
                continue;
            }
            if (target.getMobType() != MobType.ARTHROPOD) {
                continue; // harmless to non-arthropods, like the original
            }
            Vec3 to = target.getEyePosition().subtract(eye).normalize();
            if (to.dot(look) < CONE) {
                continue; // must be roughly in front of the player
            }

            if (user instanceof Player player) {
                target.hurt(level.damageSources().playerAttack(player), DAMAGE);
            } else {
                target.hurt(level.damageSources().indirectMagic(user, user), DAMAGE);
            }

            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW_TICKS, 4));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, WEAK_TICKS, 1));
            if (necrosis != null) {
                target.addEffect(new MobEffectInstance(necrosis, NECRO_TICKS, 1));
            }

            ((ServerLevel) level).sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    target.getX(), target.getEyeY(), target.getZ(), 6, 0.3, 0.3, 0.3, 0.02);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context,
            List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.improvedbugspray.improved_bug_spray.desc1"));
        tooltip.add(Component.translatable("item.improvedbugspray.improved_bug_spray.desc2"));
        tooltip.add(Component.translatable("item.improvedbugspray.improved_bug_spray.desc3"));
    }
}
