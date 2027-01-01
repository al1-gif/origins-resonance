package net.shuuphe.originsresonance.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.shuuphe.originsresonance.impl.Illusions;

import java.util.UUID;

public class Illusion extends PathfinderMob {
    private static final double SPEED = 1.3;
    private static final int REMEMBER = 30 * 20;

    private UUID owner;

    public Illusion(EntityType<? extends Illusion> type, Level level) {
        super(type, level);
        setInvisible(true);
    }

    public void setOwner(ServerPlayer player) {
        owner = player.getUUID();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new MeleeAttackGoal(this, SPEED, true));
        goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        targetSelector.addGoal(1, new HurtByTargetGoal(this, Illusion.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true,
                (target, level) -> !isFriend(level, target)));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;

        ServerPlayer player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        if (player == null || !player.isAlive() || player.level() != level || !Illusions.isActive(player)) {
            discard();
            return;
        }

        chooseTarget(player);
        if (getTarget() == null) follow(player);
    }

    private void chooseTarget(ServerPlayer player) {
        LivingEntity attacker = player.getLastHurtByMob();
        LivingEntity hit = player.tickCount - player.getLastHurtMobTimestamp() < REMEMBER
                ? player.getLastHurtMob() : null;

        LivingEntity target = hit;
        if (attacker != null && (hit == null
                || player.getLastHurtByMobTimestamp() > player.getLastHurtMobTimestamp())) {
            target = attacker;
        }

        if (target != null && valid(player, target)) setTarget(target);
        else if (getTarget() != null && !valid(player, getTarget())) setTarget(null);
    }

    private boolean isFriend(ServerLevel level, LivingEntity other) {
        if (other.getUUID().equals(owner)) return true;
        ServerPlayer player = owner == null ? null : level.getServer().getPlayerList().getPlayer(owner);
        return player != null && player.isAlliedTo(other);
    }

    private boolean valid(ServerPlayer player, LivingEntity target) {
        if (target == player || target instanceof Illusion || !target.isAlive()) return false;
        if (target.level() != level()) return false;
        return !(target instanceof Player other && (other.isCreative() || other.isSpectator()));
    }

    private void follow(ServerPlayer player) {
        double distance = distanceToSqr(player);
        if (distance > 20 * 20) snapTo(player.getX(), player.getY(), player.getZ());
        else if (distance > 5 * 5) getNavigation().moveTo(player, SPEED);
        else if (distance < 3 * 3) getNavigation().stop();
    }

    @Override
    public void aiStep() {
        updateSwingTime();
        super.aiStep();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (source.getEntity() != null && source.getEntity().getUUID().equals(owner)) return false;
        return super.hurtServer(level, source, damage);
    }

    @Override
    protected void updateInvisibilityStatus() {
        super.updateInvisibilityStatus();
        setInvisible(true);
    }

    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource source) {
    }
}