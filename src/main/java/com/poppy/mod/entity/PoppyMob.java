package com.poppy.mod.entity;

import com.poppy.mod.creature.AttackSpec;
import com.poppy.mod.creature.CreatureDef;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.HashSet;
import java.util.Set;

/** The one entity class behind every Poppy Playtime creature; behaviour comes from CreatureDef. */
public class PoppyMob extends Monster {
    public static final EntityDataAccessor<Integer> ATK = SynchedEntityData.defineId(PoppyMob.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> ATK_T = SynchedEntityData.defineId(PoppyMob.class, EntityDataSerializers.INT);

    public final CreatureDef def;
    public final int[] cd;
    public LivingEntity grabbed;
    public int holdTicks, atkT, gcd;
    /** Client only: client.Motion state of this creature. */
    public Object clientMotion;
    public final Set<Integer> hitOnce = new HashSet<>();
    private final ServerBossEvent bossBar;

    public PoppyMob(EntityType<? extends PoppyMob> t, Level l, CreatureDef def) {
        super(t, l);
        this.def = def; this.cd = new int[def.attacks.size()]; this.xpReward = (int) (def.hp / 4);
        bossBar = def.boss ? new ServerBossEvent(Component.literal(def.name), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10) : null;
        if (def.boss) setPersistenceRequired();
        setMaxUpStep(def.h >= 4.5f ? 1.6f : def.h >= 2.2f ? 1.1f : 0.6f); // long legs simply step over blocks
    }

    public static AttributeSupplier.Builder attrs(CreatureDef d) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, d.hp).add(Attributes.MOVEMENT_SPEED, d.speed).add(Attributes.ATTACK_DAMAGE, d.dmg)
                .add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, d.kbRes).add(Attributes.ARMOR, d.armor);
    }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(ATK, -1); entityData.define(ATK_T, 0); }
    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new PoppyAttackGoal(this));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, PoppyMob.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, e -> Fx.isFoe(this, e)));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false, e -> Fx.isFoe(this, e)));
    }

    @Override public Component getName() { return Component.literal(def.name); }
    @Override public boolean fireImmune() { return def.fireImmune || super.fireImmune(); }
    @Override public boolean removeWhenFarAway(double d) { return !def.boss && super.removeWhenFarAway(d); }

    // Voices: pick a vanilla voice by size and pitch it so small toys squeak and bosses rumble.
    private int voice() { return def.h >= 3.5f ? 2 : def.h >= 2f ? 1 : 0; }
    @Override public float getVoicePitch() { return Mth.clamp(1.7f - def.h * 0.3f, 0.55f, 1.6f) + (random.nextFloat() - 0.5f) * 0.1f; }
    @Override protected net.minecraft.sounds.SoundEvent getAmbientSound() { return switch (voice()) { case 2 -> net.minecraft.sounds.SoundEvents.RAVAGER_AMBIENT; case 1 -> net.minecraft.sounds.SoundEvents.HOGLIN_AMBIENT; default -> net.minecraft.sounds.SoundEvents.CAT_AMBIENT; }; }
    @Override protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource d) { return switch (voice()) { case 2 -> net.minecraft.sounds.SoundEvents.RAVAGER_HURT; case 1 -> net.minecraft.sounds.SoundEvents.HOGLIN_HURT; default -> net.minecraft.sounds.SoundEvents.CAT_HURT; }; }
    @Override protected net.minecraft.sounds.SoundEvent getDeathSound() { return switch (voice()) { case 2 -> net.minecraft.sounds.SoundEvents.RAVAGER_DEATH; case 1 -> net.minecraft.sounds.SoundEvents.HOGLIN_DEATH; default -> net.minecraft.sounds.SoundEvents.CAT_DEATH; }; }
    @Override protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState st) {
        super.playStepSound(pos, st); // heavy footfalls are played by client.Motion, in time with the feet
    }

    // Drops: stuffing-themed loot (wool nearest the egg colour, string, nuggets); bosses add rarer items.
    private static final int[] WOOL_RGB = {0xf9fffe, 0xf9801d, 0xc74ebd, 0x3ab3da, 0xfed83d, 0x80c71f, 0xf38baa, 0x474f52, 0x9d9d97, 0x169c9c, 0x8932b8, 0x3c44aa, 0x835432, 0x5e7c16, 0xb02e26, 0x1d1d21};
    private static final net.minecraft.world.item.Item[] WOOLS = {net.minecraft.world.item.Items.WHITE_WOOL, net.minecraft.world.item.Items.ORANGE_WOOL, net.minecraft.world.item.Items.MAGENTA_WOOL, net.minecraft.world.item.Items.LIGHT_BLUE_WOOL,
        net.minecraft.world.item.Items.YELLOW_WOOL, net.minecraft.world.item.Items.LIME_WOOL, net.minecraft.world.item.Items.PINK_WOOL, net.minecraft.world.item.Items.GRAY_WOOL, net.minecraft.world.item.Items.LIGHT_GRAY_WOOL, net.minecraft.world.item.Items.CYAN_WOOL,
        net.minecraft.world.item.Items.PURPLE_WOOL, net.minecraft.world.item.Items.BLUE_WOOL, net.minecraft.world.item.Items.BROWN_WOOL, net.minecraft.world.item.Items.GREEN_WOOL, net.minecraft.world.item.Items.RED_WOOL, net.minecraft.world.item.Items.BLACK_WOOL};
    @Override protected void dropCustomDeathLoot(DamageSource src, int looting, boolean hit) {
        super.dropCustomDeathLoot(src, looting, hit);
        if (!hit) return;
        var r = getRandom(); int best = 0; long bd = Long.MAX_VALUE;
        for (int i = 0; i < 16; i++) { int c = WOOL_RGB[i]; long dr = ((c >> 16) & 255) - ((def.eggA >> 16) & 255), dg = ((c >> 8) & 255) - ((def.eggA >> 8) & 255), db = (c & 255) - (def.eggA & 255); long dd = dr * dr + dg * dg + db * db; if (dd < bd) { bd = dd; best = i; } }
        spawnAtLocation(new net.minecraft.world.item.ItemStack(WOOLS[best], r.nextInt(2 + looting + (def.h >= 2f ? 2 : 0))));
        if (r.nextInt(3) == 0) spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STRING, 1 + r.nextInt(2)));
        if (def.h >= 2f && r.nextInt(4) == 0) spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_NUGGET, 1 + r.nextInt(4)));
        if (getType().toString().contains("nightmare") && r.nextInt(4) == 0) spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.REDSTONE, 1 + r.nextInt(3)));
        if (def.boss) { spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 1 + r.nextInt(3 + looting))); if (r.nextInt(3) == 0) spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SCRAP)); }
    }

    public int atk() { return entityData.get(ATK); }
    public int atkTick() { return entityData.get(ATK_T); }
    public boolean attacking() { return atk() >= 0; }

    /** ATK value of a creature standing dead still because it is being watched. */
    private static final int STATUE = -2;
    public boolean statue() { return atk() == STATUE; }
    public void freeze(boolean on) { if (!attacking() && statue() != on) entityData.set(ATK, on ? STATUE : -1); }
    /** Client: ticks spent as a statue, taken out of every animation clock. */
    public int held;
    /** Miss Delight only moves while the player looks away (glass in between does not count, as in the game). A fresh wound or arm's reach breaks it, or she would be a free kill. */
    public boolean watchedBy(LivingEntity t) {
        if (!def.id.endsWith("miss_delight") || !(t instanceof Player) || attacking() || distanceTo(t) < 3.5 || getLastHurtByMob() != null && tickCount - getLastHurtByMobTimestamp() < 60) return false;
        return t.getViewVector(1).dot(getEyePosition().subtract(t.getEyePosition()).normalize()) > 0.5 && t.hasLineOfSight(this);
    }

    public void startAttack(int i) {
        entityData.set(ATK, i); atkT = 0; entityData.set(ATK_T, 0); hitOnce.clear(); holdTicks = 0; grabbed = null;
        AttackSpec s = def.attacks.get(i); cd[i] = s.cd(); s.kind().tick(this, s, 0);
    }
    public void endAttack() { entityData.set(ATK, -1); entityData.set(ATK_T, 0); grabbed = null; holdTicks = 0; gcd = 12; }

    /** Switch hostility: if a nearer foe (or whoever is hitting us) threatens us while the current target is far, turn on them. */
    private void retarget() {
        if (attacking() || tickCount % 10 != 0) return;
        LivingEntity cur = getTarget(), best = null;
        double curD = cur == null || !cur.isAlive() ? Double.MAX_VALUE : distanceTo(cur);
        LivingEntity hurt = getLastHurtByMob();
        if (hurt != null && hurt.isAlive() && tickCount - getLastHurtByMobTimestamp() < 100 && Fx.isFoe(this, hurt) && distanceTo(hurt) < 24 && hurt != cur && (curD > 6 || distanceTo(hurt) < curD)) best = hurt;
        if (best == null && curD > 8)
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(6), e -> e != this && e.isAlive() && Fx.isFoe(this, e) && hasLineOfSight(e)))
                if (distanceTo(e) + 3 < curD && (best == null || distanceTo(e) < distanceTo(best))) best = e;
        if (best != null) setTarget(best);
    }

    /** Bosses below half health: faster, attacks recharge sooner. */
    public boolean enraged() { return def.boss && getHealth() < getMaxHealth() * 0.5f; }

    /** Longer than vanilla's 20 ticks so the buckle-topple-settle animation can play out. */
    @Override protected void tickDeath() {
        if (++deathTime >= 38 && !level().isClientSide && !isRemoved()) { level().broadcastEntityEvent(this, (byte) 60); remove(RemovalReason.KILLED); }
    }

    private boolean roared;
    @Override public void aiStep() {
        super.aiStep();
        if (!level().isClientSide) retarget();
        if (!level().isClientSide && isAlive()) {
            setAggressive(getTarget() != null);
            if (enraged()) {
                if (!roared) { roared = true; playSound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 3f, 0.7f); if (bossBar != null) bossBar.setColor(BossEvent.BossBarColor.PURPLE); }
                for (int i = 0; i < cd.length; i++) if (cd[i] > 0 && tickCount % 2 == 0) cd[i]--;
                if (tickCount % 6 == 0) ((net.minecraft.server.level.ServerLevel) level()).sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, getX(), getY() + getBbHeight() * 0.7, getZ(), 2, getBbWidth() * 0.3, getBbHeight() * 0.15, getBbWidth() * 0.3, 0.01);
            }
        }
        if (level().isClientSide) { if (statue()) held++; return; }
        for (int i = 0; i < cd.length; i++) if (cd[i] > 0) cd[i]--;
        if (gcd > 0) gcd--;
        int a = atk();
        if (a >= 0) {
            AttackSpec s = def.attacks.get(a);
            atkT++; s.kind().tick(this, s, atkT); entityData.set(ATK_T, grabbed != null ? s.wind() + s.strike() : atkT);
            if (atkT >= s.total() && grabbed == null) endAttack();
        }
        if (bossBar != null) bossBar.setProgress(getHealth() / getMaxHealth());
    }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (bossBar != null) bossBar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); if (bossBar != null) bossBar.removePlayer(p); }
    @Override public void die(DamageSource s) { super.die(s); endAttack(); }
}
