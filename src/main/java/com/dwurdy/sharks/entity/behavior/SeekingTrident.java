package com.dwurdy.sharks.entity.behavior;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModEnchantments;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/**
 * The Seeking enchantment. A thrown trident steers itself from one monster to the next until it has hit its number of
 * victims or finds no more, then it falls or, with Loyalty, comes back.
 */
@EventBusSubscriber(modid = DwurdySharksMod.MODID)
public final class SeekingTrident {
   private static final String LEVEL_TAG = "dwurdysharks_seeking_level";
   private static final String HITS_TAG = "dwurdysharks_seeking_hits";
   private static final String SPEED_TAG = "dwurdysharks_seeking_speed";
   private static final String DONE_TAG = "dwurdysharks_seeking_done";
   private static final double MAX_DISTANCE_TO_OWNER = 128.0;
   private static final double SURE_HIT_DISTANCE = 5.0;

   /** The tridents in flight. Minecraft 1.20.1 has no event for the tick of an entity that is no animal. */
   private static final Set<ThrownTrident> FLYING = Collections.newSetFromMap(new WeakHashMap<>());

   private SeekingTrident() {
   }

   private static ItemStack item(ThrownTrident trident) {
      // The field with the item is private, but it is saved with the trident.
      CompoundTag data = new CompoundTag();
      trident.addAdditionalSaveData(data);
      return ItemStack.of(data.getCompound("Trident"));
   }

   private static int level(ThrownTrident trident) {
      CompoundTag data = trident.getPersistentData();
      if (!data.contains(LEVEL_TAG)) {
         // Not getEnchantmentLevel: it compares names, and a trident from a world of Ben's Sharks keeps the old name.
         data.putInt(LEVEL_TAG, item(trident).getAllEnchantments().getOrDefault(DwurdySharksModEnchantments.SEEKING.get(), 0));
      }
      return data.getInt(LEVEL_TAG);
   }

   private static int maxVictims(int level) {
      return level * 2 + 1;
   }

   @SubscribeEvent
   public static void onEntityJoin(EntityJoinLevelEvent event) {
      if (event.getEntity() instanceof ThrownTrident trident && !event.getLevel().isClientSide()
         && !trident.getPersistentData().getBoolean(DONE_TAG) && level(trident) > 0) {
         FLYING.add(trident);
      }
   }

   @SubscribeEvent
   public static void onTick(TickEvent.LevelTickEvent event) {
      if (event.phase != TickEvent.Phase.END || FLYING.isEmpty() || !(event.level instanceof ServerLevel world)) {
         return;
      }
      FLYING.removeIf(trident -> trident.isRemoved() || trident.getPersistentData().getBoolean(DONE_TAG));
      for (ThrownTrident trident : List.copyOf(FLYING)) {
         if (trident.level() == world && world.isPositionEntityTicking(trident.blockPosition())) {
            fly(world, trident, level(trident));
         }
      }
   }

   private static void fly(ServerLevel world, ThrownTrident trident, int level) {
      Entity owner = trident.getOwner();
      if (trident.onGround() || trident.isNoPhysics() || owner != null && !trident.closerThan(owner, MAX_DISTANCE_TO_OWNER)) {
         finish(trident);
         return;
      }
      LivingEntity target = nextVictim(trident, level);
      if (target == null) {
         if (hits(trident).length > 0) {
            finish(trident);
         }
         return;
      }
      CompoundTag data = trident.getPersistentData();
      if (!data.contains(SPEED_TAG)) {
         data.putDouble(SPEED_TAG, Math.max(1.0, trident.getDeltaMovement().length()));
      }
      double speed = data.getDouble(SPEED_TAG);
      double turn = trident.closerThan(target, SURE_HIT_DISTANCE) ? 1.0 : Math.min(0.08 + 0.05 * level, 0.5);
      Vec3 way = target.getBoundingBox().getCenter().subtract(trident.position());
      if (way.lengthSqr() > 1.0E-4) {
         Vec3 motion = trident.getDeltaMovement().scale(1.0 - turn).add(way.normalize().scale(speed * turn));
         trident.setDeltaMovement(motion.normalize().scale(speed));
         trident.hasImpulse = true;
      }
      world.sendParticles(ParticleTypes.GLOW_SQUID_INK, trident.getX(), trident.getY(), trident.getZ(), 1, 0.01, 0.01, 0.01, 0.0);
   }

   /** The first hit with a seeking trident is ours: Minecraft's would end the flight. */
   @SubscribeEvent
   public static void onImpact(ProjectileImpactEvent event) {
      if (!(event.getProjectile() instanceof ThrownTrident trident) || !(trident.level() instanceof ServerLevel world)
         || !(event.getRayTraceResult() instanceof EntityHitResult hit)) {
         return;
      }
      int level = level(trident);
      if (level <= 0) {
         return;
      }
      if (trident.getPersistentData().getBoolean(DONE_TAG)) {
         // It has done its work and only falls or flies home; its owner may still catch it.
         event.setCanceled(hits(trident).length > 0 && hit.getEntity() != trident.getOwner());
         return;
      }
      if (hit.getEntity() instanceof LivingEntity victim && victim != trident.getOwner()) {
         event.setCanceled(true);
         // On its way to a monster it passes everyone else by. Without one it hits what it was thrown at.
         boolean inTheWay = !(victim instanceof Enemy) && nextVictim(trident, level) != null;
         if (!inTheWay && !wasHit(trident, victim) && !isOwnPet(victim, trident.getOwner())) {
            strike(world, trident, victim, level);
         }
      }
   }

   private static void strike(ServerLevel world, ThrownTrident trident, LivingEntity victim, int level) {
      DamageSource source = world.damageSources().trident(trident, trident.getOwner() == null ? trident : trident.getOwner());
      float damage = 8.0F + 1.5F * level + EnchantmentHelper.getDamageBonus(item(trident), victim.getMobType());
      boolean hurt = victim.hurt(source, damage);
      addHit(trident, victim);
      if (hurt && trident.getOwner() instanceof LivingEntity thrower) {
         EnchantmentHelper.doPostHurtEffects(victim, thrower);
         EnchantmentHelper.doPostDamageEffects(thrower, victim);
      }
      if (hurt && trident.isChanneling() && world.isThundering() && world.canSeeSky(victim.blockPosition())) {
         LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world);
         if (lightning != null) {
            lightning.moveTo(Vec3.atBottomCenterOf(victim.blockPosition()));
            lightning.setCause(trident.getOwner() instanceof ServerPlayer player ? player : null);
            world.addFreshEntity(lightning);
            trident.playSound(SoundEvents.TRIDENT_THUNDER, 5.0F, 1.0F);
         }
      }
      trident.playSound(hurt ? SoundEvents.TRIDENT_HIT : SoundEvents.SHIELD_BLOCK, 1.0F, 1.0F);
      if (hits(trident).length >= maxVictims(level) || nextVictim(trident, level) == null) {
         finish(trident);
      } else if (!hurt) {
         trident.setDeltaMovement(trident.getDeltaMovement().scale(-0.4).add(0.0, 0.3, 0.0));
      }
   }

   /** The nearest monster that this throw has not hit yet. Animals, villagers and players are never sought out. */
   @Nullable
   private static LivingEntity nextVictim(ThrownTrident trident, int level) {
      double range = 8.0 + 2.0 * level;
      LivingEntity best = null;
      double bestDistance = Double.MAX_VALUE;
      for (LivingEntity candidate : trident.level().getEntitiesOfClass(LivingEntity.class, trident.getBoundingBox().inflate(range),
         other -> other instanceof Enemy && other.isAlive() && !other.isInvulnerable() && !wasHit(trident, other) && !isOwnPet(other, trident.getOwner()))) {
         double distance = candidate.distanceToSqr(trident);
         if (distance < bestDistance) {
            best = candidate;
            bestDistance = distance;
         }
      }
      return best;
   }

   private static boolean isOwnPet(LivingEntity candidate, @Nullable Entity owner) {
      return owner != null && (candidate instanceof OwnableEntity pet && owner.getUUID().equals(pet.getOwnerUUID()) || candidate.isAlliedTo(owner));
   }

   /** From here on it behaves like any trident that hit something: it falls, or returns if it is loyal. */
   private static void finish(ThrownTrident trident) {
      boolean flying = !trident.onGround() && !trident.isNoPhysics();
      trident.getPersistentData().putBoolean(DONE_TAG, true);
      if (flying && hits(trident).length > 0) {
         trident.setDeltaMovement(trident.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
         if (!trident.level().isClientSide()
            && EnchantmentHelper.getLoyalty(item(trident)) > 0) {
            trident.setNoPhysics(true);
         }
      }
   }

   // ---- who was hit already ----

   private static int[] hits(ThrownTrident trident) {
      return trident.getPersistentData().getIntArray(HITS_TAG);
   }

   private static boolean wasHit(ThrownTrident trident, Entity victim) {
      return IntStream.of(hits(trident)).anyMatch(id -> id == victim.getId());
   }

   private static void addHit(ThrownTrident trident, Entity victim) {
      trident.getPersistentData().putIntArray(HITS_TAG, IntStream.concat(IntStream.of(hits(trident)), IntStream.of(victim.getId())).toArray());
   }
}
