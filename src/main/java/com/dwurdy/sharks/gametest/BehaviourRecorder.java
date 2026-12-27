package com.dwurdy.sharks.gametest;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.init.DwurdySharksModGameRules;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;
import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.locks.LockSupport;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;

/**
 * Writes down everything about the mod that a player, a world or another mod can notice, as plain text: ids, numbers,
 * AI goals, saved and synced data, and what happens when each animal is hurt, fed, touched or left on land.
 *
 * <p>Names of the mod's own classes never appear in the text, so the code can be rewritten and moved while the text
 * has to stay the same. Goals are listed under the first Minecraft class they extend.
 */
final class BehaviourRecorder {
   private static final String OWN_CODE = DwurdySharksMod.class.getPackageName();
   private static final long SEED = 42L;
   private static final int FIRST_ID = 1_000_000_000;
   private static final long TIME = 100_000L;
   private static final long NOON = 6_000L;

   private final ServerLevel level;
   private final Vec3 water;
   private final Vec3 land;
   private final List<String> lines = new ArrayList<>();
   private final List<String> sounds = new ArrayList<>();
   private final Map<Class<?>, String> animalClasses = new IdentityHashMap<>();
   private int placed;
   private final List<ServerPlayer> players = new ArrayList<>();
   private boolean listening;
   @Nullable
   private String offered;

   BehaviourRecorder(ServerLevel level, BlockPos water, BlockPos land) {
      this.level = level;
      this.water = water.getBottomCenter();
      this.land = land.getBottomCenter();
   }

   List<String> record() {
      Consumer<PlayLevelSoundEvent.AtPosition> atPosition = this::heard;
      Consumer<PlayLevelSoundEvent.AtEntity> atEntity = this::heard;
      this.level.getServer().setDifficulty(Difficulty.NORMAL, true);
      // Sharks flee from others up to 256 blocks away, so nothing may be left over from the tests before.
      List<Entity> leftovers = new ArrayList<>();
      this.level.getAllEntities().forEach(leftovers::add);
      leftovers.forEach(Entity::discard);
      // Every loot table has dice of its own, which the tests before may have thrown.
      this.level.getServer().getRandomSequences().clear();
      // Some things happen every so many ticks of the world, and cooldowns are saved as a time.
      long time = this.level.getGameTime();
      ((ServerLevelData)this.level.getLevelData()).setGameTime(TIME);
      // Sharks swim to the brightest spot they find, so they choose another way at night.
      long dayTime = this.level.getOverworldClockTime();
      this.setDayTime(NOON);
      NeoForge.EVENT_BUS.addListener(PlayLevelSoundEvent.AtPosition.class, atPosition);
      NeoForge.EVENT_BUS.addListener(PlayLevelSoundEvent.AtEntity.class, atEntity);
      try {
         for (EntityType<?> type : own(BuiltInRegistries.ENTITY_TYPE)) {
            Entity entity = type.create(this.level, EntitySpawnReason.EVENT);
            this.animalClasses.put(entity.getClass(), id(type));
            entity.discard();
         }
         this.registries();
         this.items();
         this.blocks();
         this.effects();
         this.brewing();
         this.wounds();
         this.parasites();
         this.armor();
         this.shots();
         this.usedBlocks();
         for (EntityType<?> type : own(BuiltInRegistries.ENTITY_TYPE)) {
            this.entityType(type);
            if (this.isAnimal(type)) {
               this.animal(castMob(type));
            }
         }
         return this.lines;
      } finally {
         NeoForge.EVENT_BUS.unregister(atPosition);
         NeoForge.EVENT_BUS.unregister(atEntity);
         this.clear();
         ((ServerLevelData)this.level.getLevelData()).setGameTime(time);
         this.setDayTime(dayTime);
      }
   }

   private void setDayTime(long time) {
      this.level.clockManager().setTotalTicks(this.level.registryAccess().getOrThrow(WorldClocks.OVERWORLD), time);
      this.level.updateSkyBrightness();
   }

   /** Light is worked out on another thread. Blocks placed by the situation before may still be waiting for it. */
   private void settleLight() {
      ThreadedLevelLightEngine light = this.level.getChunkSource().getLightEngine();
      CompletableFuture<?> done = light.waitForPendingTasks(BlockPos.containing(this.water).getX() >> 4, BlockPos.containing(this.water).getZ() >> 4);
      while (!done.isDone()) {
         // A wake-up that arrives while the light thread finishes its last round is lost, so this asks until it answers.
         light.tryScheduleUpdate();
         LockSupport.parkNanos(20_000L);
      }
   }

   // ---- ids and numbers ----

   private void registries() {
      this.section("registries");
      for (Registry<?> registry : BuiltInRegistries.REGISTRY.stream().sorted(Comparator.comparing(r -> r.key().identifier().toString())).toList()) {
         List<?> entries = own(registry);
         if (!entries.isEmpty() && registry != BuiltInRegistries.TEST_FUNCTION) {
            this.put(registry.key().identifier().toString(), entries.stream().map(e -> idOf(registry, e).getPath()).collect(Collectors.joining(" ")));
         }
      }
      for (SoundEvent sound : own(BuiltInRegistries.SOUND_EVENT)) {
         this.put("sound " + sound.location(), "range " + number(sound.getRange(1.0F)) + " / " + number(sound.getRange(2.0F)));
      }
      Map<String, String> rules = new TreeMap<>();
      for (GameRule<?> rule : own(BuiltInRegistries.GAME_RULE)) {
         rules.put(rule.id(), rule.category() + " " + rule.defaultValue());
      }
      rules.forEach((name, value) -> this.put("game rule " + name, value));
      CreativeModeTab.ItemDisplayParameters parameters = new CreativeModeTab.ItemDisplayParameters(
         this.level.enabledFeatures(), false, this.level.registryAccess()
      );
      for (CreativeModeTab tab : own(BuiltInRegistries.CREATIVE_MODE_TAB)) {
         tab.buildContents(parameters);
         this.put("tab " + idOf(BuiltInRegistries.CREATIVE_MODE_TAB, tab), tab.getDisplayName().getString() + " icon " + stack(tab.getIconItem()));
         this.put("tab items", tab.getDisplayItems().stream().map(BehaviourRecorder::stack).collect(Collectors.joining(", ")));
      }
   }

   private void items() {
      for (Item item : own(BuiltInRegistries.ITEM)) {
         ItemStack stack = item.getDefaultInstance();
         this.section("item " + id(item));
         this.put("kind", vanillaClass(item.getClass()).getSimpleName());
         for (TypedDataComponent<?> component : item.components().stream()
            .sorted(Comparator.comparing(c -> String.valueOf(BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(c.type())))).toList()) {
            this.put("component " + BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(component.type()),
               component.value() instanceof FoodProperties food ? food(food) : clean(String.valueOf(component.value())));
         }
         this.put("attributes", clean(stack.getAttributeModifiers().modifiers().toString()));
         this.put("use", stack.getUseAnimation() + " " + stack.getUseDuration(this.survivalPlayer()) + " ticks");
         this.put("enchantability", (stack.has(DataComponents.ENCHANTABLE) ? stack.get(DataComponents.ENCHANTABLE).value() : 0) + (item.isFoil(stack) ? " foil" : ""));
         this.put("remainder", stack(stack.getCraftingRemainder() == null ? null : stack.getCraftingRemainder().create()));
         this.put("burn time", stack.getBurnTime(null, this.level.fuelValues()));
         this.put("tooltip", stack.getTooltipLines(Item.TooltipContext.of(this.level), null, TooltipFlag.NORMAL).stream()
            .map(line -> line.getString()).collect(Collectors.joining(" | ")));
         this.put("mining", number(stack.getDestroySpeed(Blocks.STONE.defaultBlockState())) + " " + number(stack.getDestroySpeed(Blocks.COBWEB.defaultBlockState())));
         if (stack.isDamageableItem()) {
            this.put("repaired by", BuiltInRegistries.ITEM.stream().filter(other -> stack.isValidRepairItem(other.getDefaultInstance()))
               .map(BehaviourRecorder::id).collect(Collectors.joining(" ")));
         }
         this.itemInHand(item);
      }
   }

   private void itemInHand(Item item) {
      for (boolean ammunition : new boolean[]{false, true}) {
         this.happens(ammunition ? "used with ammunition" : "used in the air", report -> {
            ServerPlayer player = this.survivalPlayer();
            player.getFoodData().setFoodLevel(6);
            ItemStack stack = item.getDefaultInstance();
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            if (ammunition) {
               player.getInventory().add(new ItemStack(Items.ARROW, 16));
               player.getInventory().add(new ItemStack(Items.PRISMARINE_SHARD, 16));
               player.getInventory().add(new ItemStack(BuiltInRegistries.ITEM.getValue(own("shark_tooth")), 16));
            }
            InteractionResult result = stack.use(this.level, player, InteractionHand.MAIN_HAND);
            report.add("result " + result(result));
            if (result instanceof InteractionResult.Success success && success.heldItemTransformedTo() != null) {
               player.setItemInHand(InteractionHand.MAIN_HAND, success.heldItemTransformedTo());
            }
            if (player.isUsingItem()) {
               int duration = stack.getUseDuration(player);
               report.add("using");
               if (duration < 1000) {
                  player.setItemInHand(InteractionHand.MAIN_HAND, stack.finishUsingItem(this.level, player));
               } else {
                  stack.releaseUsing(this.level, player, duration - 20);
               }
               player.stopUsingItem();
            }
            report.add("food " + player.getFoodData().getFoodLevel() + " saturation " + number(player.getFoodData().getSaturationLevel()));
            report.add("cooldown " + player.getCooldowns().isOnCooldown(item.getDefaultInstance()));
            this.describe(player, report);
         });
         if (!stackNeedsAmmunition(item)) {
            break;
         }
      }
      this.happens("used on stone", report -> {
         ServerPlayer player = this.survivalPlayer();
         ItemStack stack = item.getDefaultInstance();
         player.setItemInHand(InteractionHand.MAIN_HAND, stack);
         BlockPos floor = BlockPos.containing(this.land).below();
         this.level.setBlockAndUpdate(floor, Blocks.STONE.defaultBlockState());
         player.snapTo(this.land.add(0, 0, 1.0));
         InteractionResult result = stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
            new BlockHitResult(this.land, Direction.UP, floor, false)));
         report.add("result " + result(result));
         report.add("block " + clean(this.level.getBlockState(floor.above()).toString()));
         this.describe(player, report);
         this.level.setBlockAndUpdate(floor.above(), Blocks.AIR.defaultBlockState());
      });
      this.happens("hits a golem", report -> {
         ServerPlayer player = this.survivalPlayer();
         ItemStack stack = item.getDefaultInstance();
         player.setItemInHand(InteractionHand.MAIN_HAND, stack);
         call(player, "detectEquipmentUpdates");
         Mob golem = this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0));
         resetAttackStrength(player);
         player.attack(golem);
         report.add("golem lost " + number(golem.getMaxHealth() - golem.getHealth()) + effects(golem));
         this.describe(player, report);
      });
      this.happens("carried by a wet and a dry player", report -> {
         ServerPlayer player = this.survivalPlayer();
         ItemStack stack = item.getDefaultInstance();
         EquipmentSlot slot = player.getEquipmentSlotForItem(stack);
         player.setItemSlot(slot, stack);
         for (Vec3 place : new Vec3[]{this.water, this.land}) {
            player.snapTo(place);
            touchWater(player);
            for (int i = 0; i < 3; i++) {
               player.doTick();
            }
            report.add(slot + effects(player));
            player.removeAllEffects();
         }
      });
   }

   private void blocks() {
      for (Block block : own(BuiltInRegistries.BLOCK)) {
         this.section("block " + idOf(BuiltInRegistries.BLOCK, block));
         BlockState initial = block.defaultBlockState();
         this.put("default", clean(initial.toString()));
         this.put("states", block.getStateDefinition().getPossibleStates().size() + " " + block.getStateDefinition().getProperties().stream()
            .map(p -> p.getName() + p.getPossibleValues()).sorted().toList());
         this.put("strength", number(block.defaultDestroyTime()) + " / " + number(block.getExplosionResistance()));
         this.put("sound", BuiltInRegistries.SOUND_EVENT.getKey(initial.getSoundType().getPlaceSound()));
         this.put("push", initial.getPistonPushReaction() + " tool " + initial.requiresCorrectToolForDrops() + " flammable " + initial.ignitedByLava());
         BlockPos pos = BlockPos.containing(this.land);
         this.level.setBlockAndUpdate(pos, initial);
         for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            this.put("state " + clean(state.toString()), "light " + state.getLightEmission() + " shape " + state.getShape(this.level, pos).toAabbs()
               + " collision " + state.getCollisionShape(this.level, pos).toAabbs() + " solid " + state.canOcclude() + " " + state.getRenderShape()
               + " fluid " + clean(state.getFluidState().getType().toString().replaceAll("@.*", "")) + " signal " + state.isSignalSource());
         }
         if (this.level.getBlockEntity(pos) != null) {
            this.put("saved", clean(this.level.getBlockEntity(pos).saveWithFullMetadata(this.level.registryAccess()).toString().replaceAll(",?[xyz]:-?\\d+", "")));
         }
         this.put("picked", stack(initial.getCloneItemStack(pos, this.level, true, this.survivalPlayer())));
         this.level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
         this.clear();
      }
   }

   private void effects() {
      for (MobEffect effect : own(BuiltInRegistries.MOB_EFFECT)) {
         Holder<MobEffect> holder = BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
         this.section("effect " + holder.getRegisteredName());
         this.put("look", effect.getCategory() + " color " + Integer.toHexString(effect.getColor()) + " instant " + effect.isInstantenous());
         for (EntityType<? extends LivingEntity> type : List.<EntityType<? extends LivingEntity>>of(EntityType.ZOMBIE, EntityType.IRON_GOLEM)) {
            for (int amplifier = 0; amplifier < 3; amplifier++) {
               int strength = amplifier;
               this.happens(id(type) + " amplifier " + amplifier, report -> {
                  LivingEntity victim = this.place(type, this.land);
                  Map<String, String> before = attributes(victim);
                  victim.addEffect(new MobEffectInstance(holder, 100, strength));
                  Map<String, String> during = attributes(victim);
                  during.forEach((name, value) -> {
                     if (!value.equals(before.get(name))) {
                        report.add(name + " " + before.get(name) + " -> " + value);
                     }
                  });
                  float health = victim.getHealth();
                  this.passEffectTime(victim, 99);
                  report.add("lost " + number(health - victim.getHealth()) + effects(victim));
                  report.add("heard " + this.sounds.stream().distinct().count() + " sounds, first " + this.sounds.stream().limit(3).toList());
                  this.sounds.clear();
                  // Minecraft keeps effects in no fixed order, so how two of them share the last tick is left to chance.
                  this.passEffectTime(victim, 6);
                  report.add("then " + effectNames(victim));
                  report.add("restored " + attributes(victim).equals(before));
                  this.sounds.clear();
                  victim.addEffect(new MobEffectInstance(holder, 100, strength));
                  victim.removeEffect(holder);
                  report.add("after removal " + effectNames(victim) + " " + attributes(victim).equals(before));
               });
            }
         }
      }
   }

   private void passEffectTime(LivingEntity entity, int ticks) {
      for (int i = 0; i < ticks; i++) {
         entity.invulnerableTime = 0;
         entity.tickCount++;
         call(entity, "tickEffects");
      }
   }

   /** What hands, weapons and other effects do to someone who bleeds. */
   private void wounds() {
      this.section("wounds");
      for (boolean onOther : new boolean[]{false, true}) {
         for (InteractionHand hand : InteractionHand.values()) {
            for (boolean bleeding : new boolean[]{true, false}) {
               this.happens("sucker in " + hand + " for " + (onOther ? "a golem" : "the player") + (bleeding ? " bleeding" : ""), report -> {
                  ServerPlayer player = this.survivalPlayer();
                  LivingEntity patient = onOther ? this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0)) : player;
                  if (bleeding) {
                     patient.addEffect(effect("bleeding", 200, 0));
                  }
                  player.setItemInHand(hand, new ItemStack(BuiltInRegistries.ITEM.getValue(own("sucker")), 3));
                  report.add("result " + this.useHand(player, hand, onOther ? patient : null));
                  report.add("patient" + effects(patient));
                  this.describe(player, report);
               });
            }
         }
      }
      for (String weapon : List.of("spetum", "shark_tooth_club", "shark_tooth")) {
         for (String before : List.of("nothing", "bleeding", "sealing")) {
            this.happens(weapon + " on a golem with " + before, report -> {
               Mob golem = this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0));
               if (!before.equals("nothing")) {
                  golem.addEffect(effect(before, 200, 0));
               }
               ServerPlayer player = this.survivalPlayer();
               player.setItemInHand(InteractionHand.MAIN_HAND, own(BuiltInRegistries.ITEM).stream().filter(i -> id(i).endsWith(":" + weapon)).findFirst().orElseThrow().getDefaultInstance());
               call(player, "detectEquipmentUpdates");
               resetAttackStrength(player);
               player.attack(golem);
               report.add("lost " + number(golem.getMaxHealth() - golem.getHealth()) + effects(golem));
               this.describe(player, report);
            });
         }
      }
      this.happens("a player with jaws hits a golem", report -> {
         ServerPlayer player = this.survivalPlayer();
         player.addEffect(effect("jaws", 200, 0));
         Mob golem = this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0));
         resetAttackStrength(player);
         player.attack(golem);
         report.add("golem" + effects(golem));
      });
      this.happens("jaws under water", report -> {
         LivingEntity zombie = this.place(EntityType.ZOMBIE, this.water);
         // Being under water is remembered from the update before.
         call(zombie, "updateFluidInteraction");
         call(zombie, "updateFluidInteraction");
         zombie.setAirSupply(100);
         zombie.addEffect(effect("jaws", 200, 0));
         this.passEffectTime(zombie, 1);
         report.add("air " + zombie.getAirSupply());
      });
      this.happens("sealing ends other effects", report -> {
         // 195 ticks: none of these effects is due in the next tick. Whether it came before the sealing would be luck.
         LivingEntity cow = this.place(EntityType.COW, this.land);
         for (String effect : List.of("bleeding", "prey", "frenzy")) {
            cow.addEffect(effect(effect, 195, 0));
         }
         cow.addEffect(new MobEffectInstance(MobEffects.POISON, 195));
         cow.addEffect(new MobEffectInstance(MobEffects.WITHER, 195));
         cow.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 195));
         cow.addEffect(effect("sealing", 195, 0));
         this.passEffectTime(cow, 1);
         report.add("left " + effectNames(cow));
      });
      // Minecraft keeps effects in no fixed order, so the wound the leaving shark adds may hurt once before the sealing closes it.
      this.happens("sealing takes a parasite off", report -> {
         LivingEntity cow = this.place(EntityType.COW, this.land);
         cow.setInvulnerable(true);
         cow.addEffect(effect("parasite", 195, 0));
         cow.addEffect(effect("sealing", 195, 0));
         this.passEffectTime(cow, 2);
         report.add("parasite left " + effectNames(cow).contains("dwurdysharks:parasite"));
      });
      for (EntityType<?> hunter : own(BuiltInRegistries.ENTITY_TYPE).stream().filter(this::isAnimal).toList()) {
         this.happens(id(hunter) + " near a player who smells of prey", report -> {
            Mob mob = this.place(castMob(hunter), this.water);
            mob.setNoAi(true);
            for (double distance : new double[]{6.0, 2.0}) {
               ServerPlayer player = this.survivalPlayer();
               player.snapTo(this.water.add(0, 0, distance));
               player.addEffect(effect("prey", 60, 0));
               this.passEffectTime(player, 2);
               report.add(distance + " " + (mob.getTarget() == null ? "calm" : "hunting"));
            }
         });
      }
   }

   private void parasites() {
      this.section("parasites");
      for (InteractionHand hand : InteractionHand.values()) {
         for (String before : List.of("nothing", "parasite", "sealing")) {
            this.happens("a live cookiecutter shark in " + hand + " hits a golem with " + before, report -> {
               Mob golem = this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0));
               if (!before.equals("nothing")) {
                  golem.addEffect(effect(before, 200, 0));
               }
               ServerPlayer player = this.survivalPlayer();
               player.setItemInHand(hand, new ItemStack(BuiltInRegistries.ITEM.getValue(own("cookiecutter_shark_live"))));
               resetAttackStrength(player);
               player.attack(golem);
               report.add("golem" + effects(golem));
               this.describe(player, report);
            });
         }
         for (Item other : List.of(Items.AIR, Items.STICK, BuiltInRegistries.ITEM.getValue(own("cookiecutter_shark_live")))) {
            this.happens("the free hand " + hand + " takes a parasite off a golem, " + id(other) + " in the other hand", report -> {
               Mob golem = this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0));
               golem.addEffect(effect("parasite", 200, 0));
               ServerPlayer player = this.survivalPlayer();
               player.setItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, new ItemStack(other));
               this.sounds.clear();
               report.add("result " + this.useHand(player, InteractionHand.MAIN_HAND, golem));
               report.add("golem" + effects(golem));
               this.describe(player, report);
            });
         }
      }
      for (List<String> effects : List.of(List.of("parasite"), List.of("parasite", "bleeding"), List.of("sealing"), List.of("fertilized"))) {
         this.happens("a cow dies with " + effects, report -> {
            LivingEntity cow = this.place(EntityType.COW, this.land);
            effects.forEach(effect -> cow.addEffect(effect(effect, 200, 0)));
            this.sounds.clear();
            cow.hurt(this.level.damageSources().generic(), 1000.0F);
            report.add("cow" + effects(cow));
         });
      }
      for (EntityType<? extends LivingEntity> victim : List.<EntityType<? extends LivingEntity>>of(EntityType.COW, EntityType.PLAYER)) {
         this.happens("a parasite lets go of " + id(victim), report -> {
            LivingEntity cow = victim == EntityType.PLAYER ? this.survivalPlayer() : this.place(victim, this.land);
            cow.addEffect(effect("parasite", 3, 0));
            this.passEffectTime(cow, 3);
            report.add("left " + effectNames(cow));
         });
      }
   }

   /** Armour that does more than protect. */
   private void armor() {
      this.section("armor");
      Map<String, List<Item>> suits = new TreeMap<>(Map.of(
         "chainmail", List.of(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS),
         "half chainmail", List.of(Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE),
         "jagged", List.of("jagged_helmet", "jagged_chestplate", "jagged_leggings", "jagged_boots").stream().map(name -> BuiltInRegistries.ITEM.getValue(own(name))).toList(),
         "half jagged", List.of(BuiltInRegistries.ITEM.getValue(own("jagged_helmet"))),
         "leather", List.of(Items.LEATHER_CHESTPLATE), "iron", List.of(Items.IRON_BOOTS), "gold", List.of(Items.GOLDEN_HELMET),
         "diamond", List.of(Items.DIAMOND_LEGGINGS), "netherite", List.of(Items.NETHERITE_CHESTPLATE), "turtle", List.of(Items.TURTLE_HELMET)));
      suits.forEach((name, suit) -> {
         this.happens("a bleeding zombie in " + name, report -> {
            Mob zombie = this.wearing(suit, this.land);
            zombie.addEffect(effect("bleeding", 100, 0));
            this.level.tickNonPassenger(zombie);
            this.level.tickNonPassenger(zombie);
            report.add("left " + effectNames(zombie));
         });
         this.happens("a zombie hits a zombie in " + name, report -> {
            Mob zombie = this.wearing(suit, this.land);
            Mob attacker = this.place(EntityType.ZOMBIE, this.land.add(1.0, 0, 0));
            zombie.hurt(this.level.damageSources().mobAttack(attacker), 1.0F);
            report.add("attacker " + effectNames(attacker) + " victim " + effectNames(zombie));
         });
         this.happens("a barracuda next to a wet zombie in " + name, report -> {
            Mob zombie = this.wearing(suit, this.water.add(1.0, 0, 0));
            Mob barracuda = this.place(castMob(BuiltInRegistries.ENTITY_TYPE.getValue(own("barracuda"))), this.water);
            for (int i = 0; i < 11; i++) {
               zombie.snapTo(this.water.add(1.0, 0, 0));
               barracuda.setNoAi(true);
               this.level.tickNonPassenger(zombie);
               this.level.tickNonPassenger(barracuda);
            }
            report.add(barracuda.getTarget() == null ? "calm" : "hunting");
         });
      });
   }

   private Mob wearing(List<Item> suit, Vec3 place) {
      Mob zombie = this.place(EntityType.ZOMBIE, place);
      zombie.setNoAi(true);
      for (Item piece : suit) {
         zombie.setItemSlot(piece.components().get(DataComponents.EQUIPPABLE).slot(), new ItemStack(piece));
      }
      return zombie;
   }

   /** Hits of the two homing projectiles. */
   private void shots() {
      this.section("shots");
      for (String shot : List.of("seeking_arrow", "seeker_shark_projectile")) {
         for (String victim : List.of("a golem", "a player", "a player with a raised shield", "stone")) {
            this.happens(shot + " hits " + victim, report -> {
               AbstractArrow arrow = (AbstractArrow)BuiltInRegistries.ENTITY_TYPE.getValue(own(shot)).create(this.level, EntitySpawnReason.EVENT);
               Mob shooter = this.place(EntityType.ZOMBIE, this.land.add(-2.0, 0, 0));
               arrow.setOwner(shooter);
               arrow.setPos(this.land.add(0, 1.0, 0));
               arrow.setDeltaMovement(1.0, 0, 0);
               this.level.addFreshEntity(arrow);
               if (victim.equals("stone")) {
                  call(arrow, "onHitBlock", BlockHitResult.class, new BlockHitResult(this.land, Direction.UP, BlockPos.containing(this.land).below(), false));
               } else {
                  LivingEntity target = victim.equals("a golem") ? this.place(EntityType.IRON_GOLEM, this.land.add(1.0, 0, 0)) : this.survivalPlayer();
                  if (victim.endsWith("shield")) {
                     target.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
                     target.startUsingItem(InteractionHand.OFF_HAND);
                     set(target, "useItemRemaining", 71_000);
                     target.setYRot(90.0F);
                     target.setYHeadRot(90.0F);
                  }
                  call(arrow, "onHitEntity", net.minecraft.world.phys.EntityHitResult.class, new net.minecraft.world.phys.EntityHitResult(target));
                  report.add("lost " + number(target.getMaxHealth() - target.getHealth()) + effects(target) + " shield " + target.getOffhandItem().getDamageValue()
                     + " arrows " + target.getArrowCount());
               }
               report.add("shot " + (arrow.isRemoved() ? "gone" : "there"));
            });
         }
         this.happens(shot + " turns to a victim", report -> {
            AbstractArrow arrow = (AbstractArrow)BuiltInRegistries.ENTITY_TYPE.getValue(own(shot)).create(this.level, EntitySpawnReason.EVENT);
            arrow.setOwner(this.place(EntityType.ZOMBIE, this.land.add(-2.0, 0, 0)));
            this.place(EntityType.IRON_GOLEM, this.land.add(4.0, 0, 3.0));
            arrow.setPos(this.land.add(0, 1.0, 0));
            arrow.setDeltaMovement(0.5, 0, 0);
            this.level.addFreshEntity(arrow);
            arrow.tick();
            report.add("flies " + vector(arrow.getDeltaMovement()) + " silent " + arrow.isSilent());
         });
      }
   }

   /** Every way to set off a block. */
   private void usedBlocks() {
      this.section("used blocks");
      BlockPos pos = BlockPos.containing(this.land);
      for (Block block : own(BuiltInRegistries.BLOCK)) {
         Map<String, Consumer<List<String>>> ways = new TreeMap<>();
         ways.put("right click", report -> report.add("result " + result(this.level.getBlockState(pos).useWithoutItem(this.level, this.survivalPlayer(),
            new BlockHitResult(this.land, Direction.UP, pos, false)))));
         ways.put("step of a cow", report -> block.stepOn(this.level, pos, this.level.getBlockState(pos), this.place(EntityType.COW, this.land.add(3.0, 0, 0))));
         ways.put("touch of a cow", report -> this.level.getBlockState(pos).entityInside(this.level, pos, this.place(EntityType.COW, this.land.add(3.0, 0, 0)), InsideBlockEffectApplier.NOOP, true));
         ways.put("touch of an item", report -> this.level.getBlockState(pos).entityInside(this.level, pos, new ItemEntity(this.level, 0, 0, 0, new ItemStack(Items.COD)), InsideBlockEffectApplier.NOOP, true));
         ways.put("arrow", report -> this.level.getBlockState(pos).onProjectileHit(this.level, this.level.getBlockState(pos),
            new BlockHitResult(this.land, Direction.UP, pos, false), EntityType.ARROW.create(this.level, EntitySpawnReason.EVENT)));
         ways.put("redstone", report -> this.level.setBlockAndUpdate(pos.east(), Blocks.REDSTONE_BLOCK.defaultBlockState()));
         ways.put("scheduled tick", report -> this.level.getBlockState(pos).tick(this.level, pos, this.level.getRandom()));
         ways.put("missing ground", report -> {
            this.level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
            this.level.getBlockState(pos).tick(this.level, pos, this.level.getRandom());
         });
         ways.put("mining", report -> report.add("drops " + Block.getDrops(this.level.getBlockState(pos), this.level, pos, this.level.getBlockEntity(pos),
            this.survivalPlayer(), new ItemStack(Items.IRON_PICKAXE)).stream().map(BehaviourRecorder::stack).toList()));
         ways.forEach((name, way) -> this.happens(id(block.asItem()) + " " + idOf(BuiltInRegistries.BLOCK, block).getPath() + ": " + name, report -> {
            // An exploding mine takes the tank below with it, so everything around is put back.
            Map<BlockPos, BlockState> before = new java.util.LinkedHashMap<>();
            BlockPos.betweenClosed(pos.offset(-6, -8, -6), pos.offset(6, 6, 6)).forEach(p -> before.put(p.immutable(), this.level.getBlockState(p)));
            this.level.setBlock(pos, block.defaultBlockState(), 2);
            this.sounds.clear();
            way.accept(report);
            report.add("block " + clean(this.level.getBlockState(pos).toString()) + " fuse " + this.level.getBlockTicks().hasScheduledTick(pos, this.level.getBlockState(pos).getBlock()));
            this.level.getBlockTicks().clearArea(new net.minecraft.world.level.levelgen.structure.BoundingBox(pos));
            before.forEach((p, state) -> this.level.setBlock(p, state, 2));
         }));
      }
   }

   private String useHand(ServerPlayer player, InteractionHand hand, @Nullable LivingEntity target) {
      return result(target == null ? player.gameMode.useItem(player, this.level, player.getItemInHand(hand), hand) : player.interactOn(target, hand, Vec3.ZERO));
   }

   private static MobEffectInstance effect(String name, int ticks, int amplifier) {
      return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(BuiltInRegistries.MOB_EFFECT.getValue(own(name))), ticks, amplifier);
   }

   private void brewing() {
      this.section("brewing");
      for (Potion potion : own(BuiltInRegistries.POTION)) {
         this.put("potion " + idOf(BuiltInRegistries.POTION, potion), clean(potion.getEffects().toString()));
      }
      Set<String> recipes = new TreeSet<>();
      List<ItemStack> bottles = new ArrayList<>();
      for (Item bottle : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
         BuiltInRegistries.POTION.listElements().forEach(potion -> bottles.add(PotionContents.createItemStack(bottle, potion)));
      }
      for (Item item : BuiltInRegistries.ITEM) {
         ItemStack ingredient = item.getDefaultInstance();
         if (!this.level.potionBrewing().isIngredient(ingredient)) {
            continue;
         }
         for (ItemStack bottle : bottles) {
            String result = potion(this.level.potionBrewing().mix(ingredient, bottle));
            String recipe = potion(bottle) + " + " + id(item) + " = " + result;
            if (recipe.contains(DwurdySharksMod.MODID) && !result.equals(potion(bottle))) {
               recipes.add(recipe);
            }
         }
      }
      recipes.forEach(this.lines::add);
   }

   // ---- animals ----

   private void entityType(EntityType<?> type) {
      this.section("entity " + id(type));
      this.put("size", number(type.getWidth()) + " x " + number(type.getHeight()) + " eyes " + number(type.getDimensions().eyeHeight()));
      this.put("type", type.getCategory() + " range " + type.clientTrackingRange() + " interval " + type.updateInterval() + " velocity " + type.trackDeltas()
         + " fire immune " + type.fireImmune() + " summon " + type.canSummon() + " save " + type.canSerialize() + " far " + type.canSpawnFarFromPlayer());
      Entity entity = type.create(this.level, EntitySpawnReason.EVENT);
      this.put("parent", vanillaClass(entity.getClass()).getSimpleName());
      this.put("synced", synced(entity));
      this.put("saved", saved(entity));
      this.put("placement", SpawnPlacements.getPlacementType(type) == null ? "none" : Placements.placement(type) + " " + SpawnPlacements.getHeightmapType(type));
      if (entity instanceof AbstractArrow arrow) {
         arrow.setPos(this.land);
         this.put("arrow", "damage " + number((Double)get(arrow, "baseDamage")) + " pickup " + arrow.pickup + " " + stack(arrow.getPickupItemStackOrigin()));
      }
      this.animations(entity);
      entity.discard();
   }

   private <T extends Mob> void animal(EntityType<T> type) {
      T mob = type.create(this.level, EntitySpawnReason.EVENT);
      attributes(mob).forEach((name, value) -> this.put("attribute " + name, value));
      this.put("experience", get(mob, "xpReward"));
      this.put("body", "step " + number(mob.maxUpStep()) + " pushable " + mob.isPushable() + " pushed by water " + mob.isPushedByFluid()
         + " breathes water " + mob.canBreatheUnderwater() + " leash " + mob.canBeLeashed() + " persistent " + mob.isPersistenceRequired()
         + " keeps " + mob.requiresCustomPersistence() + " cluster " + mob.getMaxSpawnClusterSize() + " no ai " + mob.isNoAi() + " silent " + mob.isSilent()
         + " fire immune " + mob.fireImmune() + " air " + mob.getMaxAirSupply() + " box " + number(mob.getBbWidth()) + " x " + number(mob.getBbHeight())
         + " eyes " + number(mob.getEyeHeight()) + " group " + mob.isAlliedTo(type.create(this.level, EntitySpawnReason.EVENT)));
      this.put("sounds", "ambient " + sound(call(mob, "getAmbientSound")) + " every " + mob.getAmbientSoundInterval()
         + " hurt " + sound(call(mob, "getHurtSound", DamageSource.class, this.level.damageSources().generic())) + " death " + sound(call(mob, "getDeathSound"))
         + " volume " + call(mob, "getSoundVolume") + " swim " + sound(call(mob, "getSwimSound")) + " splash " + sound(call(mob, "getSwimSplashSound")));
      this.put("control", control(mob.getMoveControl()) + " " + control(mob.getLookControl()) + " " + control(mob.getNavigation()));
      this.put("path costs", Arrays.stream(PathType.values()).filter(p -> mob.getPathfindingMalus(p) != p.getMalus())
         .map(p -> p + " " + number(mob.getPathfindingMalus(p))).toList());
      this.goals("goal", mob.goalSelector);
      this.goals("target", mob.targetSelector);
      if (mob instanceof AgeableMob ageable) {
         ageable.setBaby(true);
         this.put("baby", number(mob.getBbWidth()) + " x " + number(mob.getBbHeight()));
      }
      if (mob instanceof Animal animal) {
         this.put("breeds with", BuiltInRegistries.ITEM.stream().filter(item -> animal.isFood(item.getDefaultInstance())).map(BehaviourRecorder::id).toList());
         AgeableMob child = animal.getBreedOffspring(this.level, (AgeableMob)animal);
         this.put("child", child == null ? "none" : id(child.getType()));
      }
      if (mob instanceof TamableAnimal) {
         this.happens("tamed", report -> {
            TamableAnimal tame = (TamableAnimal)this.place(type, this.water);
            tame.tame(this.survivalPlayer());
            report.add(attributes(tame).toString());
            report.add(saved(tame));
         });
      }
      this.happens("read back an old save", report -> {
         TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, this.level.registryAccess());
         call(type.create(this.level, EntitySpawnReason.EVENT), "addAdditionalSaveData", ValueOutput.class, output);
         CompoundTag save = output.buildResult();
         save.putString("Texture", "saved_texture");
         for (String key : List.copyOf(save.keySet())) {
            if (key.startsWith("Data") && save.get(key) instanceof NumericTag number) {
               save.put(key, number instanceof net.minecraft.nbt.ByteTag ? net.minecraft.nbt.ByteTag.valueOf(true) : net.minecraft.nbt.IntTag.valueOf(3));
            } else if (key.startsWith("Data")) {
               save.putString(key, "saved");
            }
         }
         Mob loaded = type.create(this.level, EntitySpawnReason.EVENT);
         call(loaded, "readAdditionalSaveData", ValueInput.class, TagValueInput.create(ProblemReporter.DISCARDING, this.level.registryAccess(), save));
         report.add(synced(loaded));
      });
      Map<String, List<String>> byReason = new TreeMap<>();
      for (EntitySpawnReason reason : EntitySpawnReason.values()) {
         String spawnResult = this.outcome(report -> {
            Mob spawned = type.create(this.level, EntitySpawnReason.EVENT);
            this.seed(spawned);
            spawned.snapTo(this.water);
            int goals = spawned.goalSelector.getAvailableGoals().size() + spawned.targetSelector.getAvailableGoals().size();
            EventHooks.finalizeMobSpawn(spawned, this.level, this.level.getCurrentDifficultyAt(spawned.blockPosition()), reason, null);
            boolean joined = this.level.addFreshEntity(spawned);
            report.add("joined " + joined + " goals " + (spawned.goalSelector.getAvailableGoals().size() + spawned.targetSelector.getAvailableGoals().size() - goals));
            report.add("rules " + call(spawned, "checkSpawnObstruction", net.minecraft.world.level.LevelReader.class, this.level)
               + " " + spawned.checkSpawnRules(this.level, reason));
            List<String> extra = new ArrayList<>();
            spawned.targetSelector.getAvailableGoals().stream().skip(type.create(this.level, EntitySpawnReason.EVENT).targetSelector.getAvailableGoals().size()).forEach(g -> extra.add(this.goal(g)));
            report.add("extra targets " + extra);
            this.describe(spawned, report);
         });
         byReason.computeIfAbsent(spawnResult, x -> new ArrayList<>()).add(reason.name());
      }
      byReason.forEach((result, reasons) -> this.put("spawned by " + String.join(" ", reasons), result));
      for (int depth = -1; depth <= 4; depth++) {
         BlockPos pos = BlockPos.containing(this.water).above(depth);
         this.put("may spawn at height " + depth, SpawnPlacements.checkSpawnRules(type, this.level, EntitySpawnReason.NATURAL, pos, this.level.getRandom())
            + " " + SpawnPlacements.isSpawnPositionOk(type, this.level, pos));
      }
      this.timePasses(type);
      this.company(type);
      this.lives(type);
      this.hurt(type);
      this.attack(type);
      this.touch(type);
      this.interact(type);
   }

   private void timePasses(EntityType<? extends Mob> type) {
      for (boolean wet : new boolean[]{true, false}) {
         for (int ticks : new int[]{1, 40, 400, 2400}) {
            this.happens((wet ? "in water for " : "on land for ") + ticks + " ticks", report -> {
               Mob mob = this.place(type, wet ? this.water : this.land);
               mob.setNoAi(true);
               this.pass(ticks, mob);
               report.add("air " + mob.getAirSupply());
               this.describe(mob, report);
            });
         }
      }
      for (Holder<MobEffect> effect : BuiltInRegistries.MOB_EFFECT.listElements().filter(e -> e.key().identifier().getNamespace().equals(DwurdySharksMod.MODID)).toList()) {
         for (boolean wet : new boolean[]{true, false}) {
            // Effects tick in no fixed order, so the time left on a second one can differ by a tick.
            this.put("with " + effect.getRegisteredName() + (wet ? " in water" : " on land"), this.outcome(report -> {
               Mob mob = this.place(type, wet ? this.water : this.land);
               mob.setNoAi(true);
               mob.addEffect(new MobEffectInstance(effect, 100, 0));
               this.pass(40, mob);
               this.describe(mob, report);
            }).replaceAll("(dwurdysharks:frenzy|minecraft:dolphins_grace) \\d+/", "$1 /"));
         }
      }
      this.happens("dies", report -> {
         Mob mob = this.place(type, this.water);
         mob.die(this.level.damageSources().generic());
         report.add("animation " + animation(mob));
      });
   }

   /** What an animal does by itself about something next to it, with its goals switched off. */
   private void company(EntityType<? extends Mob> type) {
      Map<String, List<String>> byCompany = new TreeMap<>();
      List<Item> food = new ArrayList<>(List.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH, Items.BEEF, Items.ROTTEN_FLESH, Items.APPLE, Items.STONE));
      own(BuiltInRegistries.ITEM).stream().filter(item -> !id(item).endsWith("_egg")).forEach(food::add);
      for (Item item : food) {
         byCompany.computeIfAbsent(this.outcome(report -> {
            Mob mob = this.place(type, this.water);
            mob.setNoAi(true);
            mob.setHealth(mob.getMaxHealth() / 2.0F);
            ItemEntity dropped = new ItemEntity(this.level, this.water.x + 0.5, this.water.y, this.water.z, new ItemStack(item, 3), 0, 0, 0);
            this.level.addFreshEntity(dropped);
            this.pass(40, mob);
            report.add("left " + (dropped.isRemoved() ? 0 : dropped.getItem().getCount()) + " health " + number(mob.getHealth() / mob.getMaxHealth()));
            this.describe(mob, report);
         }), r -> new ArrayList<>()).add("dropped " + id(item));
      }
      List<EntityType<?>> others = new ArrayList<>(List.of(EntityType.OAK_BOAT, EntityType.OAK_CHEST_BOAT, EntityType.COD, EntityType.SQUID, EntityType.COW, EntityType.ZOMBIE,
         EntityType.IRON_GOLEM, EntityType.GUARDIAN, EntityType.DOLPHIN, EntityType.TURTLE, EntityType.PLAYER));
      others.addAll(own(BuiltInRegistries.ENTITY_TYPE).stream().filter(other -> this.isAnimal(other)).toList());
      for (EntityType<?> other : others) {
         for (int distance : new int[]{1, 3}) {
            byCompany.computeIfAbsent(this.outcome(report -> {
               Mob mob = this.place(type, this.water);
               mob.setNoAi(true);
               Vec3 beside = this.water.add(distance, 0, 0);
               Entity company = other == EntityType.PLAYER ? this.survivalPlayer() : other.create(this.level, EntitySpawnReason.EVENT);
               company.snapTo(beside);
               if (other != EntityType.PLAYER) {
                  this.level.addFreshEntity(company);
               }
               touchWater(company);
               this.pass(40, mob);
               report.add("other " + (company.isRemoved() ? "gone" : "there") + (company instanceof LivingEntity living
                  ? " lost " + number(living.getMaxHealth() - living.getHealth()) + effects(living) : "") + " riding " + mob.isPassenger() + " " + mob.isVehicle());
               this.describe(mob, report);
            }).replace(id(other), "the other"), r -> new ArrayList<>()).add(id(other) + " at " + distance);
         }
      }
      byCompany.forEach((result, companies) -> this.put("next to " + String.join(", ", companies), result));
   }

   /** A few seconds of real life, goals included. The same dice are thrown each time, so the same code moves the same way. */
   private void lives(EntityType<? extends Mob> type) {
      GameRules rules = this.level.getGameRules();
      GameRule<Boolean> aggressive = DwurdySharksModGameRules.AGGRESSIVE_SHARKS.get();
      boolean before = rules.get(aggressive);
      try {
         for (String company : List.of("nobody", "a cow", "a player", "a player with a fish bucket", "a player who may be hunted", "a cod", "a bull shark", "a megalodon")) {
            rules.set(aggressive, company.equals("a player who may be hunted"), this.level.getServer());
            this.happens("lives next to " + company, report -> {
               Mob mob = this.place(type, this.water);
               Vec3 beside = this.water.add(1.5, 0, 1.0);
               LivingEntity other = switch (company) {
                  case "nobody" -> null;
                  case "a cow" -> this.place(EntityType.COW, beside);
                  case "a cod" -> this.place(EntityType.COD, beside);
                  case "a bull shark" -> this.place(castMob(BuiltInRegistries.ENTITY_TYPE.getValue(own("bull_shark"))), beside);
                  case "a megalodon" -> this.place(castMob(BuiltInRegistries.ENTITY_TYPE.getValue(own("megalodon"))), beside);
                  default -> this.survivalPlayer();
               };
               if (other instanceof ServerPlayer player) {
                  player.snapTo(beside);
                  touchWater(player);
                  if (company.endsWith("bucket")) {
                     player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BuiltInRegistries.ITEM.getValue(own("fish_bucket"))));
                  }
               } else if (other instanceof Mob still) {
                  still.setNoAi(true);
               }
               for (int second = 1; second <= 5; second++) {
                  this.pass(20, mob);
                  report.add(vector(mob.position().subtract(this.water)) + " " + animation(mob) + " " + (mob.getTarget() == null ? "calm" : "hunting")
                     + (other == null ? "" : " " + number(other.getMaxHealth() - other.getHealth())));
               }
            });
         }
      } finally {
         rules.set(aggressive, before, this.level.getServer());
      }
   }

   private void pass(int ticks, Mob mob) {
      for (int i = 0; i < ticks && mob.isAlive() && !mob.isRemoved(); i++) {
         this.level.tickNonPassenger(mob);
      }
   }

   private boolean isAnimal(EntityType<?> type) {
      Entity entity = type.create(this.level, EntitySpawnReason.EVENT);
      entity.discard();
      return entity instanceof LivingEntity;
   }

   private void hurt(EntityType<? extends Mob> type) {
      Map<String, List<String>> byDamage = new TreeMap<>();
      Registry<DamageType> damageTypes = this.level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
      for (Holder.Reference<DamageType> damage : damageTypes.listElements().sorted(Comparator.comparing(h -> h.key().identifier().toString())).toList()) {
         String result = this.outcome(report -> {
            Mob mob = this.place(type, this.water);
            report.add("hurt " + mob.hurtServer(this.level, new DamageSource(damage), 1.0F) + " lost " + number(mob.getMaxHealth() - mob.getHealth()));
            mob.setDeltaMovement(Vec3.ZERO); // without an attacker Minecraft pushes in a random direction
            this.describe(mob, report);
         });
         byDamage.computeIfAbsent(result, r -> new ArrayList<>()).add(damage.key().identifier().toString());
      }
      byDamage.forEach((result, damages) -> this.put("hurt in water by " + String.join(" ", damages), result));
      for (EntityType<?> source : List.of(EntityType.ZOMBIE, EntityType.ARROW, EntityType.SPLASH_POTION, EntityType.AREA_EFFECT_CLOUD, EntityType.PLAYER)) {
         for (boolean wet : new boolean[]{true, false}) {
            this.happens("hurt " + (wet ? "in water" : "on land") + " by " + id(source), report -> {
               Mob mob = this.place(type, wet ? this.water : this.land);
               Entity attacker = source == EntityType.PLAYER ? this.survivalPlayer() : source.create(this.level, EntitySpawnReason.EVENT);
               attacker.snapTo(mob.position().add(1.0, 0, 0));
               DamageSource damage = attacker instanceof Player player ? this.level.damageSources().playerAttack(player)
                  : attacker instanceof LivingEntity living ? this.level.damageSources().mobAttack(living)
                  : new DamageSource(this.level.damageSources().generic().typeHolder(), attacker, null);
               report.add("hurt " + mob.hurtServer(this.level, damage, 1.0F) + " lost " + number(mob.getMaxHealth() - mob.getHealth()) + " angry " + (mob.getLastHurtByMob() != null));
               this.describe(mob, report);
            });
         }
      }
   }

   private void attack(EntityType<? extends Mob> type) {
      if (!DefaultAttributes.getSupplier(type).hasAttribute(Attributes.ATTACK_DAMAGE)) {
         return;
      }
      for (EntityType<? extends LivingEntity> victimType : List.<EntityType<? extends LivingEntity>>of(EntityType.IRON_GOLEM, EntityType.PLAYER)) {
         for (boolean wet : new boolean[]{true, false}) {
            this.happens("bites " + id(victimType) + (wet ? " in water" : " on land"), report -> {
               Vec3 place = wet ? this.water : this.land;
               Mob mob = this.place(type, place);
               LivingEntity victim = victimType == EntityType.PLAYER ? this.survivalPlayer() : this.place(victimType, place.add(1.0, 0, 0));
               victim.snapTo(place.add(1.0, 0, 0));
               touchWater(victim);
               report.add("hit " + mob.doHurtTarget(this.level, victim) + " lost " + number(victim.getMaxHealth() - victim.getHealth()) + effects(victim));
               this.describe(mob, report);
            });
         }
      }
      this.happens("kills a cow", report -> {
         Mob mob = this.place(type, this.water);
         Mob cow = this.place(EntityType.COW, this.water.add(1.0, 0, 0));
         cow.hurt(this.level.damageSources().mobAttack(mob), 1000.0F);
         report.add("dead " + cow.isDeadOrDying());
         this.describe(mob, report);
      });
   }

   private void touch(EntityType<? extends Mob> type) {
      for (boolean wet : new boolean[]{true, false}) {
         this.happens("touched by a player " + (wet ? "in water" : "on land"), report -> {
            Vec3 place = wet ? this.water : this.land;
            Mob mob = this.place(type, place);
            ServerPlayer player = this.survivalPlayer();
            player.snapTo(place);
            touchWater(player);
            mob.playerTouch(player);
            this.describe(mob, report);
            this.describe(player, report);
         });
      }
   }

   private void interact(EntityType<? extends Mob> type) {
      List<Item> offered = new ArrayList<>(List.of(Items.AIR, Items.BUCKET, Items.WATER_BUCKET, Items.COD, Items.TROPICAL_FISH, Items.BONE, Items.STICK,
         Items.SHEARS, Items.SADDLE, Items.KELP, Items.SEAGRASS, Items.EGG, Items.TURTLE_EGG, Items.LEAD, Items.NAME_TAG));
      offered.addAll(own(BuiltInRegistries.ITEM));
      Map<String, List<String>> wild = null;
      for (String state : List.of("wild", "sneaking", "tamed")) {
         Map<String, List<String>> byOffer = new TreeMap<>();
         for (Item item : offered) {
            this.offered = stack(item.getDefaultInstance());
            String result = this.outcome(report -> {
               Mob mob = this.place(type, this.water);
               ServerPlayer player = this.survivalPlayer();
               player.snapTo(this.water.add(1.0, 0, 0));
               player.setShiftKeyDown(state.equals("sneaking"));
               if (state.equals("tamed") && mob instanceof TamableAnimal tamable) {
                  tamable.tame(player);
               }
               mob.setHealth(mob.getMaxHealth() / 2.0F);
               player.setItemInHand(InteractionHand.MAIN_HAND, item.getDefaultInstance());
               this.sounds.clear();
               this.seed(mob);
               InteractionResult answer = player.interactOn(mob, InteractionHand.MAIN_HAND, Vec3.ZERO);
               // Which of the possible rewards comes out is a loot table and random; that one comes out is not.
               report.add(result(answer) + (mob.isRemoved() ? " gone " + mob.getRemovalReason() : "") + " health " + number(mob.getHealth() / mob.getMaxHealth()));
               if (mob instanceof TamableAnimal tamable) {
                  report.add("tame " + tamable.isTame() + " sitting " + tamable.isOrderedToSit() + " " + tamable.isInSittingPose());
               }
               this.describe(mob, report);
               this.describe(player, report);
               player.setShiftKeyDown(false);
            });
            byOffer.computeIfAbsent(result, r -> new ArrayList<>()).add(id(item));
         }
         this.offered = null;
         if (byOffer.equals(wild)) {
            this.put(state, "the same as wild");
         } else {
            byOffer.forEach((result, items) -> this.put(state + " offered " + String.join(" ", items), result));
         }
         if (wild == null) {
            wild = byOffer;
         }
      }
   }

   private void animations(Entity entity) {
      if (!(entity instanceof GeoAnimatable animatable)) {
         return;
      }
      Map<String, AnimationController<GeoAnimatable>> controllers =
         animatable.getAnimatableInstanceCache().getManagerForId(entity.getId()).getAnimationControllers();
      controllers.values().forEach(c -> this.put("controller " + c.getName(), "blends over " + c.getTransitionTicks()));
      if (!(entity instanceof Mob)) {
         return;
      }
      EntityType<? extends Mob> type = castMob(entity.getType());
      Map<String, Set<String>> states = new TreeMap<>();
      for (int bits = 0; bits < 128; bits++) {
         Mob mob = this.place(type, (bits & 1) != 0 ? this.water : this.land);
         mob.setOnGround((bits & 2) != 0);
         mob.setSprinting((bits & 4) != 0);
         mob.setAggressive((bits & 8) != 0);
         mob.swinging = (bits & 16) != 0;
         mob.setShiftKeyDown((bits & 32) != 0);
         boolean moving = (bits & 64) != 0;
         AnimatableManager<GeoAnimatable> manager = ((GeoAnimatable)mob).getAnimatableInstanceCache().getManagerForId(mob.getId());
         for (AnimationController<GeoAnimatable> controller : manager.getAnimationControllers().values()) {
            if (controller.getName().equals("procedure")) {
               continue;
            }
            Probe probe = new Probe(controller);
            GeoRenderState look = new StillRenderState();
            look.addGeckolibData(DataTickets.IS_MOVING, moving);
            AnimationController.AnimationStateHandler<GeoAnimatable> handler = get(controller, "stateHandler");
            PlayState answer = handler.handle(new AnimationTest<>((GeoAnimatable)mob, look, manager, probe));
            String plays = controller.getName() + (answer == PlayState.STOP ? " stops" : " plays " + probe.chosen);
            states.computeIfAbsent(plays, p -> new TreeSet<>()).add(flags(bits));
         }
         mob.discard();
      }
      states.forEach((plays, when) -> this.put(plays, when.size() + " of 128 states, sum " + Integer.toHexString(when.hashCode()) + ", first " + when.iterator().next()));
   }

   /** GeckoLib asks the game client how far it is between two ticks. There is no client here. */
   private static final class StillRenderState implements GeoRenderState {
      private final Map<DataTicket<?>, Object> data = new HashMap<>();

      @Override
      public Map<DataTicket<?>, Object> getDataMap() {
         return this.data;
      }

      @Override
      public float getPartialTick() {
         return 0.0F;
      }
   }

   /** Notes which animation a controller asks for, without the client model that would play it. */
   private static final class Probe extends AnimationController<GeoAnimatable> {
      private String chosen = "nothing new";

      private Probe(AnimationController<GeoAnimatable> asked) {
         super(asked.getName(), asked.getTransitionTicks(), state -> PlayState.STOP);
      }

      @Override
      public void setAnimation(RawAnimation animation) {
         this.chosen = animation.getAnimationStages().stream().map(s -> s.animationName() + "/" + loop(s)).collect(Collectors.joining(","));
      }

      private static String loop(RawAnimation.Stage stage) {
         Object loop = stage.loopType();
         return loop == LoopType.LOOP ? "loop"
            : loop == LoopType.PLAY_ONCE ? "once"
            : loop == LoopType.HOLD_ON_LAST_FRAME ? "hold" : "default";
      }
   }

   private void goals(String kind, GoalSelector selector) {
      int index = 0;
      for (WrappedGoal goal : selector.getAvailableGoals()) {
         this.put(kind + " " + index++, this.goal(goal));
      }
   }

   private String goal(WrappedGoal wrapped) {
      Object goal = wrapped.getGoal();
      StringBuilder text = new StringBuilder("priority ").append(wrapped.getPriority()).append(' ').append(vanillaClass(goal.getClass()).getSimpleName())
         .append(' ').append(wrapped.getFlags());
      for (Class<?> type = goal.getClass(); type != Object.class; type = type.getSuperclass()) {
         if (isOwn(type)) {
            continue;
         }
         for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
               continue;
            }
            Object value = get(goal, field);
            if (value instanceof Number number) {
               text.append(' ').append(field.getName()).append('=').append(number(number.doubleValue()));
            } else if (value instanceof Boolean || value instanceof Enum<?> || value instanceof String) {
               text.append(' ').append(field.getName()).append('=').append(value);
            } else if (value instanceof Class<?> named) {
               text.append(' ').append(field.getName()).append('=').append(isOwn(named) ? this.animalClasses.get(named) : named.getSimpleName());
            } else if (value instanceof Ingredient ingredient) {
               text.append(' ').append(field.getName()).append('=').append(ingredient.items().map(i -> id(i.value())).sorted().toList());
            } else if (value instanceof TargetingConditions conditions) {
               text.append(' ').append(field.getName()).append("=range ").append(number(((Number)get(conditions, "range")).doubleValue()))
                  .append(" combat ").append(BehaviourRecorder.<Object>get(conditions, "isCombat")).append(" filtered ").append(get(conditions, "selector") != null);
            }
         }
      }
      return text.toString();
   }

   // ---- running one situation ----

   private interface Situation {
      void run(List<String> report);
   }

   private void happens(String name, Situation situation) {
      this.put(name, this.outcome(situation));
   }

   private String outcome(Situation situation) {
      this.clear();
      this.settleLight();
      this.sounds.clear();
      this.placed = 0;
      this.level.getRandom().setSeed(SEED);
      List<String> report = new ArrayList<>();
      this.listening = true;
      try {
         situation.run(report);
      } finally {
         this.listening = false;
      }
      List<String> around = new ArrayList<>();
      for (Entity entity : this.level.getEntities((Entity)null, this.area(), e -> true)) {
         String name = id(entity.getType());
         if (entity.tickCount == 0 && !around.contains(name)) {
            around.add(name);
         }
      }
      around.sort(null);
      report.add("around " + around);
      report.add("heard " + this.sounds);
      this.clear();
      return clean(String.join("; ", report));
   }

   private void heard(PlayLevelSoundEvent event) {
      if (this.listening && event.getSound() != null && !event.getLevel().isClientSide()) {
         Identifier sound = event.getSound().value().location();
         this.sounds.add(sound + " " + event.getSource() + " " + number(event.getNewVolume())
            // Animals call at a random pitch from the moment they exist, before the recorder can fix their dice, and so do shots.
            + (sound.getPath().contains("ambient") || sound.getPath().contains("cast_spell")
               || sound.getPath().equals("entity.arrow.hit") ? "" : " " + number(event.getNewPitch())));
      }
   }

   private void describe(LivingEntity entity, List<String> report) {
      report.add((entity instanceof Player ? "player" : "animal") + effects(entity));
      if (entity instanceof Mob mob) {
         report.add("animation " + animation(mob) + " target " + (mob.getTarget() == null ? "none" : id(mob.getTarget().getType())) + " velocity " + vector(mob.getDeltaMovement())
            + " persistent " + mob.isPersistenceRequired() + " data " + mob.getPersistentData());
      } else if (entity instanceof ServerPlayer player) {
         List<String> carried = new ArrayList<>();
         for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (!player.getInventory().getItem(slot).isEmpty()) {
               String carriedItem = stack(player.getInventory().getItem(slot));
               carried.add(slot + ":" + (carriedItem.equals(this.offered) ? "the offered item" : carriedItem));
            }
         }
         report.add("carries " + carried);
         List<String> advancements = new ArrayList<>();
         for (AdvancementHolder advancement : this.level.getServer().getAdvancements().getAllAdvancements()) {
            if (advancement.value().display().isPresent() && player.getAdvancements().getOrStartProgress(advancement).isDone()) {
               advancements.add(advancement.id().toString());
            }
         }
         advancements.sort(null);
         report.add("earned " + advancements);
      }
   }

   private <T extends Mob> T place(EntityType<? extends LivingEntity> type, Vec3 place) {
      @SuppressWarnings("unchecked")
      T mob = (T)type.create(this.level, EntitySpawnReason.EVENT);
      mob.snapTo(place.x, place.y, place.z, 0.0F, 0.0F);
      this.seed(mob);
      mob.setId(FIRST_ID + this.placed++); // animals take turns by their number
      this.level.addFreshEntity(mob);
      this.seed(mob);
      touchWater(mob);
      this.sounds.clear();
      return mob;
   }

   private void seed(LivingEntity entity) {
      entity.getRandom().setSeed(SEED);
      this.level.getRandom().setSeed(SEED);
   }

   private ServerPlayer survivalPlayer() {
      ServerPlayer player = DwurdySharksGameTests.survivalPlayerAt(this.level, this.land.x, this.land.y, this.land.z);
      this.seed(player);
      this.players.add(player);
      return player;
   }

   private AABB area() {
      return AABB.encapsulatingFullBlocks(BlockPos.containing(this.water), BlockPos.containing(this.land)).inflate(12.0);
   }

   private void clear() {
      this.level.getEntities((Entity)null, this.area(), e -> true).forEach(Entity::discard);
      this.level.players().stream().filter(p -> this.area().contains(p.position())).toList().forEach(Entity::discard);
      // Every test player leaves a full set of advancements behind on the server: thousands of them do not fit in memory.
      for (ServerPlayer player : this.players) {
         player.discard();
         player.getAdvancements().stopListening();
         Map<?, ?> advancements = get(this.level.getServer().getPlayerList(), "advancements");
         advancements.remove(player.getUUID());
         Map<?, ?> stats = get(this.level.getServer().getPlayerList(), "stats");
         stats.remove(player.getUUID());
      }
      this.players.clear();
   }

   // ---- text ----

   private void section(String name) {
      this.lines.add("");
      this.lines.add("[" + name + "]");
   }

   private void put(String key, Object value) {
      this.lines.add(key + ": " + String.valueOf(value).replace("\n", "\\n"));
   }

   private static String clean(String text) {
      return text.replaceAll("[\\w.$]+\\$\\$Lambda[^,;\\]\\s]*", "code").replaceAll("@[0-9a-f]+", "").replaceAll("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}", "uuid")
         .replaceAll("Owner:\\[I;[^]]*]", "Owner");
   }

   private static String number(double value) {
      return String.format(Locale.ROOT, "%.4f", value).replaceAll("\\.?0+$", "");
   }

   private static String vector(Vec3 value) {
      return number(value.x) + " " + number(value.y) + " " + number(value.z);
   }

   private static String flags(int bits) {
      return String.format("%7s", Integer.toBinaryString(bits)).replace(' ', '0');
   }

   private static String stack(@Nullable ItemStack stack) {
      return stack == null || stack.isEmpty() ? "nothing"
         : stack.getCount() + " " + id(stack.getItem()) + (stack.isDamaged() ? " damage " + stack.getDamageValue() : "")
            + (stack.has(DataComponents.CUSTOM_DATA) ? " " + stack.get(DataComponents.CUSTOM_DATA).copyTag() : "");
   }

   private static String potion(ItemStack stack) {
      PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
      return id(stack.getItem()) + (contents == null ? "" : "{" + contents.potion().map(Holder::getRegisteredName).orElse("") + "}");
   }

   private static String food(FoodProperties food) {
      return "nutrition " + food.nutrition() + " saturation " + number(food.saturation()) + " always " + food.canAlwaysEat();
   }

   /** Without the item in the hand, which is described separately. */
   private static String result(InteractionResult result) {
      return result instanceof InteractionResult.Success success ? "success, arm moves on " + success.swingSource() : result.getClass().getSimpleName();
   }

   private static String effects(LivingEntity entity) {
      return " effects " + entity.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName() + " " + e.getDuration() + "/" + e.getAmplifier()
         + (e.isAmbient() ? " ambient" : "") + (e.isVisible() ? "" : " hidden") + (e.showIcon() ? "" : " no icon")).sorted().toList();
   }

   private static List<String> effectNames(LivingEntity entity) {
      return entity.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).sorted().toList();
   }

   private static Map<String, String> attributes(LivingEntity entity) {
      Map<String, String> values = new TreeMap<>();
      for (Attribute attribute : BuiltInRegistries.ATTRIBUTE) {
         Holder<Attribute> holder = BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
         AttributeInstance instance = entity.getAttributes().hasAttribute(holder) ? entity.getAttribute(holder) : null;
         if (instance != null && (instance.getBaseValue() != attribute.getDefaultValue() || instance.getValue() != instance.getBaseValue())) {
            values.put(holder.getRegisteredName(), number(instance.getBaseValue()) + (instance.getValue() == instance.getBaseValue() ? "" : " now " + number(instance.getValue())));
         }
      }
      return values;
   }

   private static String synced(Entity entity) {
      List<String> values = new ArrayList<>();
      for (SynchedEntityData.DataItem<?> item : BehaviourRecorder.<SynchedEntityData.DataItem<?>[]>get(entity.getEntityData(), "itemsById")) {
         EntityDataSerializer<?> serializer = item.getAccessor().serializer();
         values.add(item.getAccessor().id() + ":" + EntityDataSerializers.getSerializedId(serializer) + "=" + clean(String.valueOf(item.getValue())));
      }
      return values.toString();
   }

   private static String saved(Entity entity) {
      TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
      entity.saveWithoutId(output);
      CompoundTag tag = output.buildResult();
      List.of("UUID", "Pos", "Motion", "Rotation").forEach(tag::remove);
      String attributes = tag.getListOrEmpty("attributes").stream().map(Object::toString).sorted().toList().toString();
      tag.remove("attributes");
      return tag + " attributes " + attributes;
   }

   private static String animation(Mob mob) {
      SynchedEntityData.DataItem<?>[] items = get(mob.getEntityData(), "itemsById");
      int vanilla = vanillaDataCount(mob);
      return items.length > vanilla + 1 ? String.valueOf(items[vanilla + 1].getValue()) : "none";
   }

   /** The mod's own values start with the first "undefined" text, the animation, and one switch before it. */
   private static int vanillaDataCount(Mob mob) {
      SynchedEntityData.DataItem<?>[] fresh = get(mob.getType().create(mob.level(), EntitySpawnReason.EVENT).getEntityData(), "itemsById");
      for (int i = 0; i < fresh.length; i++) {
         if ("undefined".equals(fresh[i].getValue())) {
            return i - 1;
         }
      }
      return fresh.length;
   }

   private static String control(Object control) {
      return vanillaClass(control.getClass()).getSimpleName() + (isOwn(control.getClass()) ? " changed" : "");
   }

   private static String sound(@Nullable Object sound) {
      return sound == null ? "none" : String.valueOf(BuiltInRegistries.SOUND_EVENT.getKey((SoundEvent)sound));
   }

   private static boolean stackNeedsAmmunition(Item item) {
      return item.getDefaultInstance().getUseDuration(null) >= 1000;
   }

   // ---- registry and reflection helpers ----

   private static Identifier own(String path) {
      return Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, path);
   }

   private static <T> List<T> own(Registry<T> registry) {
      return registry.stream().filter(e -> registry.getKey(e).getNamespace().equals(DwurdySharksMod.MODID))
         .sorted(Comparator.comparing(e -> registry.getKey(e).toString())).toList();
   }

   @SuppressWarnings("unchecked")
   private static Identifier idOf(Registry<?> registry, Object value) {
      return Objects.requireNonNull(((Registry<Object>)registry).getKey(value));
   }

   private static String id(Item item) {
      return BuiltInRegistries.ITEM.getKey(item).toString();
   }

   private static String id(EntityType<?> type) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
   }

   @SuppressWarnings("unchecked")
   private static EntityType<? extends Mob> castMob(EntityType<?> type) {
      return (EntityType<? extends Mob>)type;
   }

   private static boolean isOwn(Class<?> type) {
      return type.getName().startsWith(OWN_CODE);
   }

   private static Class<?> vanillaClass(Class<?> type) {
      Class<?> vanilla = type;
      while (isOwn(vanilla) || vanilla.isAnonymousClass()) {
         vanilla = vanilla.getSuperclass();
      }
      return vanilla;
   }

   private static void touchWater(Entity entity) {
      call(entity, "updateFluidInteraction");
   }

   private static void resetAttackStrength(Player player) {
      set(player, "attackStrengthTicker", 100);
   }

   private static Object call(Object target, String name) {
      return call(target, name, null, null);
   }

   private static Object call(Object target, String name, @Nullable Class<?> parameter, @Nullable Object argument) {
      for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
         try {
            Method method = parameter == null ? type.getDeclaredMethod(name) : type.getDeclaredMethod(name, parameter);
            method.setAccessible(true);
            return parameter == null ? method.invoke(target) : method.invoke(target, argument);
         } catch (NoSuchMethodException next) {
            // declared further up
         } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException(name, e);
         }
      }
      throw new IllegalStateException("no method " + name + " on " + target.getClass());
   }

   @SuppressWarnings("unchecked")
   private static <T> T get(Object target, String name) {
      for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
         try {
            return (T)get(target, type.getDeclaredField(name));
         } catch (NoSuchFieldException next) {
            // declared further up
         }
      }
      throw new IllegalStateException("no field " + name + " on " + target.getClass());
   }

   @Nullable
   private static Object get(Object target, Field field) {
      try {
         field.setAccessible(true);
         return field.get(target);
      } catch (IllegalAccessException | InaccessibleObjectException e) {
         throw new IllegalStateException(field.getName(), e);
      }
   }

   private static void set(Object target, String name, int value) {
      for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
         try {
            Field field = type.getDeclaredField(name);
            field.setAccessible(true);
            field.setInt(target, value);
            return;
         } catch (NoSuchFieldException next) {
            // declared further up
         } catch (IllegalAccessException e) {
            throw new IllegalStateException(name, e);
         }
      }
   }

   /** Placement types are plain objects without a registry. */
   private static final class Placements {
      private static String placement(EntityType<?> type) {
         Object placement = SpawnPlacements.getPlacementType(type);
         return placement == net.minecraft.world.entity.SpawnPlacementTypes.IN_WATER ? "IN_WATER"
            : placement == net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND ? "ON_GROUND"
            : placement == net.minecraft.world.entity.SpawnPlacementTypes.IN_LAVA ? "IN_LAVA" : "NO_RESTRICTIONS";
      }
   }
}
