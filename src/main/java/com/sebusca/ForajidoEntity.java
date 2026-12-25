package com.sebusca;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

import javax.annotation.Nullable;

public class ForajidoEntity extends Monster implements RangedAttackMob {
    private static final EntityDataAccessor<Integer> BANDA =
            SynchedEntityData.defineId(ForajidoEntity.class, EntityDataSerializers.INT);

    public ForajidoEntity(EntityType<? extends ForajidoEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0D, 30, 45, 16.0F));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BANDA, 0);
    }

    public Banda getBanda() {
        return Banda.de(entityData.get(BANDA));
    }

    public void setBanda(Banda banda) {
        entityData.set(BANDA, banda.ordinal());
    }

    /** Disparo instantaneo: puede fallar, y falla mas cuanto mas lejos estes. */
    @Override
    public void performRangedAttack(LivingEntity objetivo, float potencia) {
        if (!(level() instanceof ServerLevel mundo)) return;
        playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 2.0F, 0.6F + random.nextFloat() * 0.2F);
        double x = getX() + getLookAngle().x * 0.8D;
        double z = getZ() + getLookAngle().z * 0.8D;
        mundo.sendParticles(ParticleTypes.SMOKE, x, getEyeY() - 0.3D, z, 8, 0.05D, 0.05D, 0.05D, 0.02D);
        double punteria = 0.85D - distanceTo(objetivo) * 0.025D;
        if (hasLineOfSight(objetivo) && random.nextDouble() < punteria) {
            objetivo.hurt(damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        }
    }

    @Override
    @Nullable
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificultad, MobSpawnType razon,
                                        @Nullable SpawnGroupData datos, @Nullable CompoundTag tag) {
        SpawnGroupData resultado = super.finalizeSpawn(level, dificultad, razon, datos, tag);
        setBanda(Banda.de(random.nextInt(Banda.values().length)));
        armar("rhino357");
        return resultado;
    }

    public void armar(String id) {
        setItemSlot(EquipmentSlot.MAINHAND, Armas.arma(id));
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Banda", entityData.get(BANDA));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BANDA, tag.getInt("Banda"));
    }
}
