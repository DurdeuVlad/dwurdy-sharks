package com.dwurdy.sharks.item;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.client.renderer.TranslucentItemRenderer;
import com.dwurdy.sharks.effect.Wounds;
import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager.ControllerRegistrar;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A long spear. Its stab is in {@link Wounds#stabWithSpetum}. Held back for half a second and let go, it lunges at
 * everyone in front, or dashes like a trident if it has Riptide and the bearer is wet.
 */
public class SpetumItem extends Item implements GeoItem {
   private static final int ENCHANTABILITY = 15;
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("1");
   private static final int USE_DURATION_TICKS = 72_000;
   private static final int WINDUP_TICKS = 10;
   private static final int SPIN_TICKS = 20;
   private static final double LUNGE_SPEED = 0.8;
   private static final float LUNGE_DAMAGE_FACTOR = 1.25F;
   private static final double EXTRA_REACH = 2.5;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public SpetumItem(Properties properties) {
      super(properties.durability(750).enchantable(ENCHANTABILITY).component(DataComponents.WEAPON, new Weapon(1)).rarity(Rarity.UNCOMMON).attributes(ItemAttributeModifiers.builder()
         .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 8.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, "spetum_reach"),
            EXTRA_REACH, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
         .build()));
   }

   @Override
   public void hurtEnemy(ItemStack stack, LivingEntity victim, LivingEntity attacker) {
      Wounds.stabWithSpetum(victim, attacker);
   }

   @Override
   public int getUseDuration(ItemStack stack, LivingEntity user) {
      return USE_DURATION_TICKS;
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack spetum = player.getItemInHand(hand);
      if (isAboutToBreak(spetum)) {
         return InteractionResult.FAIL;
      }
      player.startUsingItem(hand);
      return InteractionResult.CONSUME;
   }

   /** Like a trident, it does not lunge or dash itself to pieces. */
   private static boolean isAboutToBreak(ItemStack spetum) {
      return spetum.getDamageValue() >= spetum.getMaxDamage() - 1;
   }

   @Override
   public boolean releaseUsing(ItemStack spetum, Level level, LivingEntity user, int ticksLeft) {
      // The server knows the settings, and tells the player's client how it moves.
      if (!(user instanceof ServerPlayer player) || USE_DURATION_TICKS - ticksLeft < WINDUP_TICKS || isAboutToBreak(spetum)
         || !DwurdySharksConfig.SPETUM_LUNGE_ENABLED.get()) {
         return false;
      }
      float riptide = EnchantmentHelper.getTridentSpinAttackStrength(spetum, player);
      if (riptide > 0.0F && player.isInWaterOrRain()) {
         dash(player, spetum, riptide);
      } else {
         lunge(player, spetum);
      }
      player.hurtMarked = true;
      spetum.hurtAndBreak(1, player, player.getUsedItemHand());
      player.awardStat(Stats.ITEM_USED.get(this));
      player.getCooldowns().addCooldown(spetum, DwurdySharksConfig.SPETUM_COOLDOWN_TICKS.get());
      return true;
   }

   private static void dash(ServerPlayer player, ItemStack spetum, float strength) {
      Vec3 push = player.getLookAngle().scale(strength);
      player.push(push.x, push.y, push.z);
      player.startAutoSpinAttack(SPIN_TICKS, 8.0F, spetum);
      if (player.onGround()) {
         player.move(MoverType.SELF, new Vec3(0.0, 1.2, 0.0));
      }
      Holder<SoundEvent> sound = EnchantmentHelper.pickHighestLevel(spetum, EnchantmentEffectComponents.TRIDENT_SOUND).orElse(SoundEvents.TRIDENT_THROW);
      player.level().playSound(null, player.getX(), player.getY(), player.getZ(), sound.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   private static void lunge(ServerPlayer player, ItemStack spetum) {
      ServerLevel level = player.level();
      Vec3 look = player.getLookAngle();
      player.push(look.x * LUNGE_SPEED, 0.1, look.z * LUNGE_SPEED);
      level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.0F);
      level.sendParticles(ParticleTypes.SWEEP_ATTACK, player.getX() + look.x, player.getY(0.5), player.getZ() + look.z, 1, 0.0, 0.0, 0.0, 0.0);
      int sweeping = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SWEEPING_EDGE).map(spetum::getEnchantmentLevel).orElse(0);
      double range = 1.5 + 0.5 * sweeping;
      Vec3 centre = player.position().add(look.scale(1.5));
      DamageSource source = level.damageSources().playerAttack(player);
      float damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE) * LUNGE_DAMAGE_FACTOR;
      for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(centre, centre).inflate(range, 1.0 + player.getBbHeight() / 2.0, range),
         other -> isEnemy(player, other))) {
         if (victim.hurtServer(level, source, EnchantmentHelper.modifyDamage(level, spetum, victim, source, damage))) {
            victim.knockback(0.4, Mth.sin(player.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(player.getYRot() * Mth.DEG_TO_RAD));
            EnchantmentHelper.doPostAttackEffects(level, victim, source);
            Wounds.stabWithSpetum(victim, player);
         }
      }
      player.resetAttackStrengthTicker();
   }

   /** A sweep must not cost anyone their pets, their armour stands or their friends. */
   private static boolean isEnemy(Player player, LivingEntity other) {
      return other != player && other.isAlive() && !(other instanceof ArmorStand) && !other.isAlliedTo(player) && !player.isPassengerOfSameVehicle(other)
         && !(other instanceof OwnableEntity pet && pet.getOwnerReference() != null && pet.getOwnerReference().matches(player))
         && !(other instanceof Player rival && !player.canHarmPlayer(rival)) && player.hasLineOfSight(other);
   }

   @Override
   public ItemUseAnimation getUseAnimation(ItemStack stack) {
      return ItemUseAnimation.TRIDENT;
   }

   /** Of the trident's enchantments it takes the two that mean something to it. The ones of swords are in the item tags. */
   @Override
   public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.is(Enchantments.RIPTIDE) || enchantment.is(Enchantments.IMPALING) || super.supportsEnchantment(stack, enchantment);
   }

   @Override
   public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
      return enchantment.is(Enchantments.RIPTIDE) || enchantment.is(Enchantments.IMPALING) || super.isPrimaryItemFor(stack, enchantment);
   }

   @Override
   public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
      return false;
   }

   @Override
   public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
      consumer.accept(TranslucentItemRenderer.provider("spetum", "item/spetum"));
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>("idleController", 0, state -> state.setAndContinue(IDLE)));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
