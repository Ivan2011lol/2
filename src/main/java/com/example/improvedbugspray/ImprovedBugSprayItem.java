package com.example.improvedbugspray;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ImprovedBugSprayItem extends Item {

    public static final double RANGE = 9.0;
    public static final float DAMAGE = 7.0F;
    public static final int SLOWNESS_TICKS = 80;    // Замедление V, 4 сек
    public static final int WEAKNESS_TICKS = 80;    // Слабость II, 4 сек
    public static final int NECRO_TICKS = 100;      // Necrosis II, 5 сек
    public static final String ARPHEX_NAMESPACE = "arphex";
    private static final String NECROSIS_ID = "necrosis";

    public ImprovedBugSprayItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BREEZE_SHOOT, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

       @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        if (level.getGameTime() % 5 != 0) {
            return;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(RANGE * 0.4);
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, searchBox,
                e -> e != player && e.isAlive());
        for (LivingEntity target : candidates) {
            Vec3 toTarget = target.getEyePosition().subtract(eye);
            double dist = toTarget.length();
            if (dist > RANGE) {
                continue;
            }
            if (toTarget.normalize().dot(look) < 0.8) {
                continue;
            }
            if (!isArthropod(target)) {
                continue;
            }
            target.hurt(player.damageSources().playerAttack(player), DAMAGE);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOWNESS_TICKS, 4));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, WEAKNESS_TICKS, 1));
            Holder<MobEffect> necrosis = necrosisEffect();
            if (necrosis != null) {
                target.addEffect(new MobEffectInstance(necrosis, NECRO_TICKS, 1));
            }
        }
    }

    private static boolean isArthropod(LivingEntity entity) {
        if (entity.getType().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return id != null && ARPHEX_NAMESPACE.equals(id.getNamespace());
    }

    private static Holder<MobEffect> necrosisEffect() {
        return BuiltInRegistries.MOB_EFFECT
                .getHolder(ResourceLocation.fromNamespaceAndPath(ARPHEX_NAMESPACE, NECROSIS_ID))
                .orElse(null);
    }
}
