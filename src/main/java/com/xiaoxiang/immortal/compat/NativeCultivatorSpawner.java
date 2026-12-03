package com.xiaoxiang.immortal.compat;

import com.xiaoxiang.immortal.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;

/**
 * Spawns genuine Xiaoxiang Cultivation WanderingCultivatorEntity NPCs configured with
 * Immortal Dao (人仙~准圣) or Saint Era (圣人~大道圣人) realms and native spells.
 */
public class NativeCultivatorSpawner {
    private static final String[] IMMORTAL_REALMS = {
            "TRUE_IMMORTAL", "EARTH_IMMORTAL", "CELESTIAL_IMMORTAL",
            "PERFECTED_IMMORTAL", "MYSTIC_IMMORTAL", "GOLDEN_IMMORTAL",
            "TAIYI_GOLDEN_IMMORTAL", "DALUO_GOLDEN_IMMORTAL", "QUASI_SAINT"
    };

    private static final String[] SAINT_REALMS = {
            "SAINT", "HUNYUAN_DALUO_GOLDEN_IMMORTAL", "DAO_ANCESTOR",
            "HUNYUAN_WUJI_DALUO_GOLDEN_IMMORTAL", "GREAT_DAO_SAINT"
    };

    public static LivingEntity spawnCultivator(ServerLevel level, BlockPos pos, boolean saintTier, boolean isBoss, String customTitle, String extraTag) {
        EntityType<?> nativeType = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("xiaoxiang_cultivation", "wandering_cultivator"));
        Entity entity = (nativeType != null) ? nativeType.create(level) : EntityType.WITHER_SKELETON.create(level);
        if (!(entity instanceof LivingEntity living)) return null;

        living.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360F, 0F);
        if (extraTag != null && !extraTag.isEmpty()) {
            living.addTag(extraTag);
        }

        // Pick realm matching current world
        RandomSource rand = level.random;
        String chosenRealm = saintTier
                ? (isBoss ? "GREAT_DAO_SAINT" : SAINT_REALMS[rand.nextInt(SAINT_REALMS.length)])
                : (isBoss ? "DALUO_GOLDEN_IMMORTAL" : IMMORTAL_REALMS[rand.nextInt(IMMORTAL_REALMS.length)]);

        applyNativeRealmAndSpells(living, chosenRealm, rand);

        if (customTitle != null && !customTitle.isEmpty()) {
            living.setCustomName(Component.literal(customTitle));
            living.setCustomNameVisible(true);
        }

        // Scale attributes aligned with RealmVitalityCurve
        if (isBoss) {
            var hp = living.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) hp.setBaseValue(saintTier ? 3600.0 : 1400.0);
            living.setHealth(saintTier ? 3600.0F : 1400.0F);
            var atk = living.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) atk.setBaseValue(saintTier ? 65.0 : 32.0);
            living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, saintTier ? 1 : 0, false, false));
            living.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(saintTier ? ModItems.HONGMENG_SAINT_SWORD.get() : ModItems.TAIXU_IMMORTAL_SWORD.get()));
        }

        if (living instanceof Mob mob) {
            mob.setPersistenceRequired();
        }
        level.addFreshEntity(living);
        return living;
    }

    private static void applyNativeRealmAndSpells(LivingEntity entity, String realmEnumName, RandomSource rand) {
        Class<?> realmCls = XiaoxiangCultivationBridge.getRealmClass();
        Object realmEnum = XiaoxiangCultivationBridge.resolveRealmEnum(realmEnumName);
        if (realmCls == null || realmEnum == null) return;

        Class<?> cls = entity.getClass();
        // Try setRealm(Realm)
        try {
            Method setRealm = cls.getMethod("setRealm", realmCls);
            setRealm.invoke(entity, realmEnum);
        } catch (Throwable ignored) {
            try {
                Method setRealmGT = cls.getMethod("setRealmForGameTest", realmCls);
                setRealmGT.invoke(entity, realmEnum);
            } catch (Throwable ignored2) {}
        }

        // Try assignSpells(Realm, RandomSource) or assignSpells(Realm)
        try {
            Method assign2 = cls.getMethod("assignSpells", realmCls, RandomSource.class);
            assign2.invoke(entity, realmEnum, rand);
        } catch (Throwable ignored) {
            try {
                Method assign1 = cls.getMethod("assignSpells", realmCls);
                assign1.invoke(entity, realmEnum);
            } catch (Throwable ignored2) {}
        }
    }
}
