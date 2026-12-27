package com.dwurdy.sharks.init;

import com.dwurdy.sharks.entity.AxodileEntity;
import com.dwurdy.sharks.entity.BarracudaEntity;
import com.dwurdy.sharks.entity.BaskingSharkEntity;
import com.dwurdy.sharks.entity.BlacktipReefSharkEntity;
import com.dwurdy.sharks.entity.BlueSharkEntity;
import com.dwurdy.sharks.entity.BonnetheadSharkEntity;
import com.dwurdy.sharks.entity.BullSharkEntity;
import com.dwurdy.sharks.entity.CookiecutterSharkEntity;
import com.dwurdy.sharks.entity.GreaterAxodileEntity;
import com.dwurdy.sharks.entity.GreenlandSharkEntity;
import com.dwurdy.sharks.entity.KrillEntity;
import com.dwurdy.sharks.entity.LandSharkEntity;
import com.dwurdy.sharks.entity.LemonSharkEntity;
import com.dwurdy.sharks.entity.MakoSharkEntity;
import com.dwurdy.sharks.entity.MegalodonEntity;
import com.dwurdy.sharks.entity.NurseSharkEntity;
import com.dwurdy.sharks.entity.PilotFishEntity;
import com.dwurdy.sharks.entity.RemoraEntity;
import com.dwurdy.sharks.entity.RollParticleEntity;
import com.dwurdy.sharks.entity.SeekerSharkProjectileEntity;
import com.dwurdy.sharks.entity.SeekingArrowEntity;
import com.dwurdy.sharks.entity.ShrakEntity;
import com.dwurdy.sharks.entity.ThalassogerEntity;
import com.dwurdy.sharks.entity.TigerSharkEntity;
import com.dwurdy.sharks.entity.WhaleSharkEntity;
import com.dwurdy.sharks.entity.WhitetipSharkEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements.SpawnPredicate;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** All animals and projectiles of the mod, with their spawn rules and attributes. */
@EventBusSubscriber
public class DwurdySharksModEntities {
   public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, "dwurdysharks");

   public static final DeferredHolder<EntityType<?>, EntityType<ShrakEntity>> GREATWHITESHARK =
      animal("greatwhiteshark", ShrakEntity::new, 1.0F, 0.6F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<NurseSharkEntity>> NURSE_SHARK =
      animal("nurse_shark", NurseSharkEntity::new, 1.15F, 0.7F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<RemoraEntity>> REMORA =
      animal("remora", RemoraEntity::new, 0.5F, 0.25F, 32, MobCategory.WATER_AMBIENT);
   public static final DeferredHolder<EntityType<?>, EntityType<TigerSharkEntity>> TIGER_SHARK =
      animal("tiger_shark", TigerSharkEntity::new, 1.0F, 0.5F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<AxodileEntity>> AXODILE =
      animal("axodile", AxodileEntity::new, 1.0F, 0.6F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<BlueSharkEntity>> BLUE_SHARK =
      animal("blue_shark", BlueSharkEntity::new, 1.0F, 0.7F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<BonnetheadSharkEntity>> BONNETHEAD_SHARK =
      animal("bonnethead_shark", BonnetheadSharkEntity::new, 1.0F, 0.7F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<MakoSharkEntity>> MAKO_SHARK =
      animal("mako_shark", MakoSharkEntity::new, 1.0F, 0.6F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<CookiecutterSharkEntity>> COOKIECUTTER_SHARK =
      animal("cookiecutter_shark", CookiecutterSharkEntity::new, 0.5F, 0.25F, 32, MobCategory.UNDERGROUND_WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<BlacktipReefSharkEntity>> BLACKTIP_REEF_SHARK =
      animal("blacktip_reef_shark", BlacktipReefSharkEntity::new, 1.0F, 0.7F, 32, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<BaskingSharkEntity>> BASKING_SHARK =
      animal("basking_shark", BaskingSharkEntity::new, 1.0F, 0.7F, 128, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<BullSharkEntity>> BULL_SHARK =
      animal("bull_shark", BullSharkEntity::new, 1.15F, 0.7F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<MegalodonEntity>> MEGALODON =
      animal("megalodon", MegalodonEntity::new, 1.55F, 0.7F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<LandSharkEntity>> LAND_SHARK =
      animal("land_shark", LandSharkEntity::new, 0.6F, 0.85F, 64, MobCategory.CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<LemonSharkEntity>> LEMON_SHARK =
      animal("lemon_shark", LemonSharkEntity::new, 1.15F, 0.7F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<ThalassogerEntity>> THALASSOGER =
      animal("thalassoger", ThalassogerEntity::new, 0.6F, 1.8F, 64, MobCategory.MONSTER);
   public static final DeferredHolder<EntityType<?>, EntityType<SeekerSharkProjectileEntity>> SEEKER_SHARK_PROJECTILE =
      projectile("seeker_shark_projectile", SeekerSharkProjectileEntity::new, 1.0F, 1.0F, 64);
   public static final DeferredHolder<EntityType<?>, EntityType<KrillEntity>> KRILL =
      animal("krill", KrillEntity::new, 0.5F, 0.4F, 64, MobCategory.WATER_AMBIENT);
   public static final DeferredHolder<EntityType<?>, EntityType<WhaleSharkEntity>> WHALE_SHARK =
      animal("whale_shark", WhaleSharkEntity::new, 1.5F, 0.7F, 128, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<SeekingArrowEntity>> SEEKING_ARROW =
      projectile("seeking_arrow", SeekingArrowEntity::new, 0.25F, 0.25F, 64);
   public static final DeferredHolder<EntityType<?>, EntityType<PilotFishEntity>> PILOT_FISH =
      animal("pilot_fish", PilotFishEntity::new, 0.5F, 0.3F, 32, MobCategory.WATER_AMBIENT);
   public static final DeferredHolder<EntityType<?>, EntityType<GreaterAxodileEntity>> GREATER_AXODILE =
      animal("greater_axodile", GreaterAxodileEntity::new, 1.0F, 0.6F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<RollParticleEntity>> ROLL_PARTICLE =
      register("roll_particle", Builder.of(RollParticleEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).setTrackingRange(64).setUpdateInterval(3).fireImmune());
   public static final DeferredHolder<EntityType<?>, EntityType<GreenlandSharkEntity>> GREENLAND_SHARK =
      animal("greenland_shark", GreenlandSharkEntity::new, 1.0F, 0.6F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<WhitetipSharkEntity>> WHITETIP_SHARK =
      animal("whitetip_shark", WhitetipSharkEntity::new, 1.15F, 0.7F, 64, MobCategory.WATER_CREATURE);
   public static final DeferredHolder<EntityType<?>, EntityType<BarracudaEntity>> BARRACUDA =
      animal("barracuda", BarracudaEntity::new, 0.7F, 0.4F, 64, MobCategory.WATER_CREATURE);

   private static final List<Supplier<? extends EntityType<? extends Mob>>> OPEN_WATER_ANIMALS = List.of(
      GREATWHITESHARK, NURSE_SHARK, REMORA, TIGER_SHARK, AXODILE, BLUE_SHARK, BONNETHEAD_SHARK, MAKO_SHARK, BLACKTIP_REEF_SHARK,
      BASKING_SHARK, BULL_SHARK, MEGALODON, LEMON_SHARK, KRILL, WHALE_SHARK, PILOT_FISH, GREATER_AXODILE, GREENLAND_SHARK, WHITETIP_SHARK,
      BARRACUDA);

   private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> animal(
      String id, EntityFactory<T> factory, float width, float height, int trackingRange, MobCategory category
   ) {
      return register(id, Builder.of(factory, category).sized(width, height).setTrackingRange(trackingRange).setUpdateInterval(3));
   }

   private static <T extends Projectile> DeferredHolder<EntityType<?>, EntityType<T>> projectile(
      String id, EntityFactory<T> factory, float width, float height, int trackingRange
   ) {
      return register(id, Builder.of(factory, MobCategory.MISC).sized(width, height).setTrackingRange(trackingRange).setUpdateInterval(1));
   }

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String id, Builder<T> builder) {
      return REGISTRY.register(id, () -> builder.setShouldReceiveVelocityUpdates(true).build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath("dwurdysharks", id))));
   }

   @SubscribeEvent
   public static void registerSpawnPlacements(RegisterSpawnPlacementsEvent event) {
      for (Supplier<? extends EntityType<? extends Mob>> animal : OPEN_WATER_ANIMALS) {
         registerWaterSpawn(event, animal.get(), (type, level, reason, pos, random) -> isWater(level, pos) && isWater(level, pos.above()));
      }
      // Cookiecutter sharks stay near the surface, where their victims are.
      registerWaterSpawn(event, COOKIECUTTER_SHARK.get(), (type, level, reason, pos, random) -> level.getFluidState(pos.below()).is(FluidTags.WATER)
         && isWater(level, pos.above()) && pos.getY() >= level.getSeaLevel() - 13 && pos.getY() <= level.getSeaLevel());
   }

   private static <T extends Mob> void registerWaterSpawn(RegisterSpawnPlacementsEvent event, EntityType<T> type, SpawnPredicate<T> rule) {
      event.register(type, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
         (entityType, level, reason, pos, random) -> rule.test(entityType, level, reason, pos, random)
            && (!DwurdySharksConfig.OCEAN_ONLY.get() || level.getBiome(pos).is(DwurdySharksBiomeTags.SHARK_SPAWNING_OCEANS)),
         RegisterSpawnPlacementsEvent.Operation.REPLACE);
   }

   private static boolean isWater(LevelReader level, BlockPos pos) {
      return level.getBlockState(pos).is(Blocks.WATER);
   }

   @SubscribeEvent
   public static void registerAttributes(EntityAttributeCreationEvent event) {
      event.put(GREATWHITESHARK.get(), ShrakEntity.createAttributes().build());
      event.put(NURSE_SHARK.get(), NurseSharkEntity.createAttributes().build());
      event.put(REMORA.get(), RemoraEntity.createAttributes().build());
      event.put(TIGER_SHARK.get(), TigerSharkEntity.createAttributes().build());
      event.put(AXODILE.get(), AxodileEntity.createAttributes().build());
      event.put(BLUE_SHARK.get(), BlueSharkEntity.createAttributes().build());
      event.put(BONNETHEAD_SHARK.get(), BonnetheadSharkEntity.createAttributes().build());
      event.put(MAKO_SHARK.get(), MakoSharkEntity.createAttributes().build());
      event.put(COOKIECUTTER_SHARK.get(), CookiecutterSharkEntity.createAttributes().build());
      event.put(BLACKTIP_REEF_SHARK.get(), BlacktipReefSharkEntity.createAttributes().build());
      event.put(BASKING_SHARK.get(), BaskingSharkEntity.createAttributes().build());
      event.put(BULL_SHARK.get(), BullSharkEntity.createAttributes().build());
      event.put(MEGALODON.get(), MegalodonEntity.createAttributes().build());
      event.put(LAND_SHARK.get(), LandSharkEntity.createAttributes().build());
      event.put(LEMON_SHARK.get(), LemonSharkEntity.createAttributes().build());
      event.put(THALASSOGER.get(), ThalassogerEntity.createAttributes().build());
      event.put(KRILL.get(), KrillEntity.createAttributes().build());
      event.put(WHALE_SHARK.get(), WhaleSharkEntity.createAttributes().build());
      event.put(PILOT_FISH.get(), PilotFishEntity.createAttributes().build());
      event.put(GREATER_AXODILE.get(), GreaterAxodileEntity.createAttributes().build());
      event.put(ROLL_PARTICLE.get(), RollParticleEntity.createAttributes().build());
      event.put(GREENLAND_SHARK.get(), GreenlandSharkEntity.createAttributes().build());
      event.put(WHITETIP_SHARK.get(), WhitetipSharkEntity.createAttributes().build());
      event.put(BARRACUDA.get(), BarracudaEntity.createAttributes().build());
   }
}
