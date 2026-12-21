package net.mcreator.sharks.client;

import java.util.List;
import net.mcreator.sharks.DwurdySharksMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = DwurdySharksMod.MODID, value = Dist.CLIENT)
public class EffectDescriptionTooltipHandler {
   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
      String usage = "item." + id.getNamespace() + "." + id.getPath() + ".usage";
      if (DwurdySharksMod.MODID.equals(id.getNamespace()) && Language.getInstance().has(usage)) {
         event.getToolTip().add(Component.translatable(usage).withStyle(ChatFormatting.GRAY));
      }

      // 1.20.1 has no effect-screen tooltip event (NeoForge's GatherEffectScreenTooltipsEvent),
      // so the description is shown on potion item tooltips only.
      for (MobEffectInstance instance : PotionUtils.getMobEffects(event.getItemStack())) {
         addDescription(instance, event.getToolTip());
      }
   }

   private static void addDescription(MobEffectInstance instance, List<Component> tooltip) {
      String key = instance.getDescriptionId() + ".description";
      if (key.startsWith("effect." + DwurdySharksMod.MODID + ".") && Language.getInstance().has(key)) {
         tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
      }
   }
}
