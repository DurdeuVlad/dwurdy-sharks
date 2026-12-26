package net.mcreator.sharks.procedures;

import javax.annotation.Nullable;
import net.mcreator.sharks.entity.CookiecutterSharkEntity;
import net.mcreator.sharks.init.DwurdySharksConfig;
import net.mcreator.sharks.init.DwurdySharksModItems;
import net.mcreator.sharks.init.DwurdySharksModMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

@EventBusSubscriber
public class ParasiteApplyProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      if (event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity(), event.getSource().getEntity());
      }
   }

   public static void execute(LevelAccessor world, Entity entity, Entity sourceentity) {
      execute(null, world, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null && DwurdySharksConfig.PARASITE_ENABLED.get()) {
         if (!(entity instanceof CookiecutterSharkEntity)) {
            if ((sourceentity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem()
                  != DwurdySharksModItems.COOKIECUTTER_SHARK_LIVE.get()
               || entity instanceof LivingEntity _livEnt3 && _livEnt3.hasEffect(DwurdySharksModMobEffects.PARASITE.get())
               || entity instanceof LivingEntity _livEnt4 && _livEnt4.hasEffect(DwurdySharksModMobEffects.SEALING.get())) {
               if ((sourceentity instanceof LivingEntity _livEntx ? _livEntx.getOffhandItem() : ItemStack.EMPTY).getItem()
                     == DwurdySharksModItems.COOKIECUTTER_SHARK_LIVE.get()
                  && !(entity instanceof LivingEntity _livEnt13 && _livEnt13.hasEffect(DwurdySharksModMobEffects.PARASITE.get()))
                  && !(entity instanceof LivingEntity _livEnt14 && _livEnt14.hasEffect(DwurdySharksModMobEffects.SEALING.get()))) {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound(
                           null,
                           BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("block.beehive.enter")),
                           SoundSource.NEUTRAL,
                           1.0F,
                           1.0F
                        );
                     } else {
                        _level.playLocalSound(
                           entity.getX(),
                           entity.getY(),
                           entity.getZ(),
                           (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("block.beehive.enter")),
                           SoundSource.NEUTRAL,
                           1.0F,
                           1.0F,
                           false
                        );
                     }
                  }

                  if (sourceentity instanceof LivingEntity _entity) {
                     ItemStack _setstack = new ItemStack(Blocks.AIR).copy();
                     _setstack.setCount(1);
                     _entity.setItemInHand(InteractionHand.OFF_HAND, _setstack);
                     if (_entity instanceof Player _player) {
                        _player.getInventory().setChanged();
                     }
                  }

                  if (entity instanceof LivingEntity _entityx && !_entityx.level().isClientSide()) {
                     _entityx.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.PARASITE.get(),
                     DwurdySharksConfig.ticks(DwurdySharksConfig.PARASITE_ATTACHED_SECONDS), 0, true, false));
                  }
               }
            } else {
               if (world instanceof Level _levelx) {
                  if (!_levelx.isClientSide()) {
                     _levelx.playSound(
                        null,
                        BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("block.beehive.enter")),
                        SoundSource.NEUTRAL,
                        1.0F,
                        1.0F
                     );
                  } else {
                     _levelx.playLocalSound(
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(new ResourceLocation("block.beehive.enter")),
                        SoundSource.NEUTRAL,
                        1.0F,
                        1.0F,
                        false
                     );
                  }
               }

               if (sourceentity instanceof LivingEntity _entityx) {
                  ItemStack _setstack = new ItemStack(Blocks.AIR).copy();
                  _setstack.setCount(1);
                  _entityx.setItemInHand(InteractionHand.MAIN_HAND, _setstack);
                  if (_entityx instanceof Player _player) {
                     _player.getInventory().setChanged();
                  }
               }

               if (entity instanceof LivingEntity _entityxx && !_entityxx.level().isClientSide()) {
                  _entityxx.addEffect(new MobEffectInstance(DwurdySharksModMobEffects.PARASITE.get(),
                     DwurdySharksConfig.ticks(DwurdySharksConfig.PARASITE_ATTACHED_SECONDS), 0, true, false));
               }
            }
         }
      }
   }
}
