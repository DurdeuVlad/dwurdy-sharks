package net.mcreator.sharks.effect;

import java.util.Map;
import java.util.function.Supplier;
import net.mcreator.sharks.entity.AxodileEntity;
import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.mcreator.sharks.entity.behavior.Aggro;
import net.mcreator.sharks.entity.behavior.EntityCooldown;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksEntityTypeTags;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Bleeding: what causes it, who can have it and what it does. */
@EventBusSubscriber
public final class Wounds {
   private static final ResourceKey<DamageType> BLEEDING_DAMAGE =
      ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("dwurdysharks", "bleeding"));
   private static final ResourceKey<Enchantment> SERRATED =
      ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("dwurdysharks", "serrated"));
   private static final float SPETUM_EXTRA_DAMAGE = 2.5F;
   private static final String DAMAGE_COOLDOWN_KEY = "dwurdysharks_bleed_until";
   private static final Map<EquipmentSlot, Item> CHAINMAIL = Map.of(EquipmentSlot.HEAD, Items.CHAINMAIL_HELMET, EquipmentSlot.CHEST, Items.CHAINMAIL_CHESTPLATE,
      EquipmentSlot.LEGS, Items.CHAINMAIL_LEGGINGS, EquipmentSlot.FEET, Items.CHAINMAIL_BOOTS);
   private static final Map<EquipmentSlot, Supplier<Item>> JAGGED = Map.of(EquipmentSlot.HEAD, DwurdySharksModItems.JAGGED_HELMET, EquipmentSlot.CHEST, DwurdySharksModItems.JAGGED_CHESTPLATE,
      EquipmentSlot.LEGS, DwurdySharksModItems.JAGGED_LEGGINGS, EquipmentSlot.FEET, DwurdySharksModItems.JAGGED_BOOTS);

   private Wounds() {
   }

   // ---- who bleeds ----

   /** Makes {@code victim} bleed for the configured time; 0 seconds means this source causes no wound. */
   public static void wound(LivingEntity victim, int seconds, int amplifier, boolean ambient, boolean visible) {
      if (seconds > 0) {
         victim.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.BLEEDING, seconds * 20, amplifier, ambient, visible));
      }
   }

   private static void woundQuietly(LivingEntity victim, int seconds) {
      wound(victim, seconds, 0, true, false);
   }

   public static boolean canBleed(LivingEntity entity) {
      return DwurdySharksConfig.BLEEDING_ENABLED.get() && (DwurdySharksConfig.PLAYERS_BLEED.get() || !(entity instanceof Player));
   }

   /** Checked here rather than at every source, so potions and commands can't cause it either. */
   @SubscribeEvent
   public static void onEffectApplicable(MobEffectEvent.Applicable event) {
      if (event.getEffectInstance() != null && event.getEffectInstance().is(DwurdySharksModMobEffects.BLEEDING)
         && (!canBleed(event.getEntity()) || wearsFullChainmail(event.getEntity()))) {
         event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
      }
   }

   /** Putting on the last piece of a chainmail suit stops the bleeding. */
   @SubscribeEvent
   public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
      if (event.getSlot().isArmor() && event.getEntity().hasEffect(DwurdySharksModMobEffects.BLEEDING) && wearsFullChainmail(event.getEntity())) {
         event.getEntity().removeEffect(DwurdySharksModMobEffects.BLEEDING);
      }
   }

   // ---- causes ----

   static void biteOrReflect(LivingEntity victim, LivingEntity attacker, boolean isDirect) {
      if (attacker.getType().is(DwurdySharksEntityTypeTags.CAUSES_BLEEDING) || hasSerratedWeapon(attacker)) {
         woundQuietly(victim, DwurdySharksConfig.BITE_WOUND_SECONDS.get());
      }
      if (isDirect && (victim instanceof AxodileEntity || victim instanceof GreaterAxodileEntity || wearsFullJaggedSet(victim))) {
         woundQuietly(attacker, DwurdySharksConfig.REFLECTED_WOUND_SECONDS.get());
      }
   }

   static void biteWithJaws(LivingEntity victim, LivingEntity attacker) {
      if (attacker.hasEffect(DwurdySharksModMobEffects.JAWS)) {
         woundQuietly(victim, DwurdySharksConfig.JAWS_WOUND_SECONDS.get());
      }
   }

   /** The spetum wounds, and hurts more if the victim is bleeding already. */
   public static void stabWithSpetum(LivingEntity victim, LivingEntity attacker) {
      if (!attacker.getMainHandItem().is(DwurdySharksModItems.SPETUM.get())) {
         return;
      }
      if (victim.hasEffect(DwurdySharksModMobEffects.BLEEDING)) {
         victim.hurt(victim.damageSources().generic(), SPETUM_EXTRA_DAMAGE);
      } else {
         woundQuietly(victim, DwurdySharksConfig.WEAPON_WOUND_SECONDS.get());
      }
   }

   private static boolean hasSerratedWeapon(LivingEntity attacker) {
      ItemStack weapon = attacker.getMainHandItem();
      if (weapon.isEmpty() || !weapon.isEnchanted()) {
         return false;
      }
      // A data pack may remove the enchantment, so its absence must not be an error.
      return attacker.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(SERRATED)
         .filter(serrated -> weapon.getEnchantmentLevel(serrated) > 0)
         .isPresent()
         && (weapon.is(ItemTags.SWORDS) || weapon.is(ItemTags.AXES)
            || weapon.getItem() instanceof SwordItem || weapon.getItem() instanceof AxeItem || weapon.getItem() instanceof TridentItem);
   }

   private static boolean wearsFullJaggedSet(LivingEntity entity) {
      return JAGGED.entrySet().stream().allMatch(piece -> entity.getItemBySlot(piece.getKey()).is(piece.getValue().get()));
   }

   private static boolean wearsFullChainmail(LivingEntity entity) {
      return CHAINMAIL.entrySet().stream().allMatch(piece -> entity.getItemBySlot(piece.getKey()).is(piece.getValue()));
   }

   /** One piece is enough to take the pain away; the whole suit prevents the effect. */
   private static boolean wearsSomeChainmail(LivingEntity entity) {
      return CHAINMAIL.entrySet().stream().anyMatch(piece -> entity.getItemBySlot(piece.getKey()).is(piece.getValue()));
   }

   // ---- what it does ----

   /** Blood in the water draws sharks, and hurts every few seconds. */
   public static void bleed(LivingEntity entity) {
      if (!(entity.level() instanceof ServerLevel level) || !entity.isAlive()
         || entity instanceof Player player && (player.getAbilities().instabuild || player.isSpectator())
         || wearsSomeChainmail(entity) || !canBleed(entity)) {
         return;
      }
      attractSharks(level, entity);
      if (EntityCooldown.tryStart(entity, DAMAGE_COOLDOWN_KEY, DwurdySharksConfig.ticks(DwurdySharksConfig.BLEEDING_INTERVAL_SECONDS))) {
         entity.hurt(damage(level), DwurdySharksConfig.BLEEDING_DAMAGE_PER_HIT.get().floatValue());
      }
   }

   private static void attractSharks(ServerLevel level, LivingEntity bleeding) {
      int range = DwurdySharksConfig.BLOOD_SCENT_RANGE_BLOCKS.get();
      if (range <= 0) {
         return;
      }
      for (Mob shark : level.getEntitiesOfClass(Mob.class, bleeding.getBoundingBox().inflate(range), mob -> mob.getType().is(DwurdySharksEntityTypeTags.SMELLS_BLOOD))) {
         if (!(shark instanceof TamableAnimal pet && pet.isTame())) {
            Aggro.considerTarget(shark, bleeding);
         }
      }
   }

   public static DamageSource damage(ServerLevel level) {
      return new DamageSource(level.holderOrThrow(BLEEDING_DAMAGE));
   }

   // ---- cure ----

   /**
    * A remora's sucker closes a wound. The player may hold it in either hand.
    *
    * @return whether the patient was bleeding and a sucker was used
    */
   public static boolean closeWithSucker(Player player, LivingEntity patient) {
      InteractionHand hand = player.getMainHandItem().is(DwurdySharksModItems.SUCKER.get()) ? InteractionHand.MAIN_HAND
         : player.getOffhandItem().is(DwurdySharksModItems.SUCKER.get()) ? InteractionHand.OFF_HAND : null;
      if (hand == null || !patient.hasEffect(DwurdySharksModMobEffects.BLEEDING)) {
         return false;
      }
      player.swing(hand, true);
      if (!player.level().isClientSide()) {
         player.getInventory().clearOrCountMatchingItems(stack -> stack.is(DwurdySharksModItems.SUCKER.get()), 1, player.inventoryMenu.getCraftSlots());
         player.level().playSound(null, patient.blockPosition(), SoundEvents.PUFFER_FISH_FLOP, SoundSource.NEUTRAL, 1.0F, 1.0F);
         patient.removeEffect(DwurdySharksModMobEffects.BLEEDING);
      }
      return true;
   }

   @SubscribeEvent
   public static void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() == event.getEntity().getUsedItemHand() && event.getTarget() instanceof LivingEntity patient) {
         closeWithSucker(event.getEntity(), patient);
      }
   }
}
