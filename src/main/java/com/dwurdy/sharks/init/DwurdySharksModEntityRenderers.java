package com.dwurdy.sharks.init;

import com.dwurdy.sharks.client.model.ModelShapes;
import com.dwurdy.sharks.client.renderer.AnimalRenderer;
import com.dwurdy.sharks.client.renderer.AnimatedBlockRenderer;
import com.dwurdy.sharks.client.renderer.HomingProjectileRenderer;
import com.dwurdy.sharks.entity.OceanAnimal;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Which renderer draws what. */
@EventBusSubscriber(modid = "dwurdysharks", value = Dist.CLIENT)
public final class DwurdySharksModEntityRenderers {
   private DwurdySharksModEntityRenderers() {
   }

   @SubscribeEvent
   public static void registerShapes(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(ModelShapes.SEEKING_ARROW, ModelShapes::seekingArrow);
      event.registerLayerDefinition(ModelShapes.SEEKER_SHARK, ModelShapes::seekerShark);
      event.registerLayerDefinition(ModelShapes.JAGGED_HELMET, ModelShapes::jaggedHelmet);
      event.registerLayerDefinition(ModelShapes.JAGGED_CHESTPLATE, ModelShapes::jaggedChestplate);
   }

   @SubscribeEvent
   public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerBlockEntityRenderer(DwurdySharksModBlockEntities.LAND_MINE.get(), context -> new AnimatedBlockRenderer(context, "landmine", "landminedefault"));
      event.registerBlockEntityRenderer(DwurdySharksModBlockEntities.LAND_MINE_PRIMED.get(), context -> new AnimatedBlockRenderer(context, "landmineprimed", "landminedefault"));
      event.registerBlockEntityRenderer(DwurdySharksModBlockEntities.SHARK_PLUSH_BLOCK.get(), context -> new AnimatedBlockRenderer(context, "blahaj", "blahaj"));

      event.registerEntityRenderer(DwurdySharksModEntities.SEEKER_SHARK_PROJECTILE.get(), context -> new HomingProjectileRenderer(context, ModelShapes.SEEKER_SHARK, "seekershark"));
      event.registerEntityRenderer(DwurdySharksModEntities.SEEKING_ARROW.get(), context -> new HomingProjectileRenderer(context, ModelShapes.SEEKING_ARROW, "seekingarrow"));

      animal(event, DwurdySharksModEntities.GREATWHITESHARK, "greatwhite", renderer -> renderer.famous("Deep Blue", 1.33F, "deepblue"));
      animal(event, DwurdySharksModEntities.NURSE_SHARK, "nurse_shark", renderer -> renderer.young("nurse_baby"));
      animal(event, DwurdySharksModEntities.REMORA, "remora");
      animal(event, DwurdySharksModEntities.TIGER_SHARK, "tiger_shark", renderer -> renderer.famous("Kamakai", 1.2F));
      animal(event, DwurdySharksModEntities.AXODILE, "axodile", renderer -> renderer.head("Head"));
      animal(event, DwurdySharksModEntities.BLUE_SHARK, "blueshark");
      animal(event, DwurdySharksModEntities.BONNETHEAD_SHARK, "bonnethead_shark", renderer -> renderer.young("bonnethead_baby"));
      animal(event, DwurdySharksModEntities.MAKO_SHARK, "makoshark");
      animal(event, DwurdySharksModEntities.COOKIECUTTER_SHARK, "cookiecutter", renderer -> renderer.glow("cookiering"));
      animal(event, DwurdySharksModEntities.BLACKTIP_REEF_SHARK, "blacktip_reef_shark", renderer -> renderer.young("blacktip_baby"));
      animal(event, DwurdySharksModEntities.BASKING_SHARK, "baskingshark");
      animal(event, DwurdySharksModEntities.BULL_SHARK, "bull_shark");
      animal(event, DwurdySharksModEntities.MEGALODON, "megalodon", renderer -> renderer.shadow(3.0F).staysUprightInDeath());
      animal(event, DwurdySharksModEntities.LAND_SHARK, "land_shark", renderer -> renderer.head("Head"));
      animal(event, DwurdySharksModEntities.LEMON_SHARK, "lemon", renderer -> renderer.young("lemonshark_baby"));
      animal(event, DwurdySharksModEntities.THALASSOGER, "thalassoger", renderer -> renderer.head("head").scale(0.93F));
      animal(event, DwurdySharksModEntities.KRILL, "krill", renderer -> renderer.shadow(0.25F));
      animal(event, DwurdySharksModEntities.WHALE_SHARK, "whaleshark", renderer -> renderer.young("whaleshark_baby"));
      animal(event, DwurdySharksModEntities.PILOT_FISH, "pilot_fish", renderer -> renderer.shadow(0.25F));
      animal(event, DwurdySharksModEntities.GREATER_AXODILE, "greateraxodile", renderer -> renderer.head("Head").shadow(1.0F));
      animal(event, DwurdySharksModEntities.ROLL_PARTICLE, "roll_particle", renderer -> renderer.head("Head").shadow(0.1F).scale(0.1F).glow("rollparticle"));
      animal(event, DwurdySharksModEntities.GREENLAND_SHARK, "greenlandshark");
      animal(event, DwurdySharksModEntities.WHITETIP_SHARK, "whitetip");
      animal(event, DwurdySharksModEntities.BARRACUDA, "barracuda");
      animal(event, DwurdySharksModEntities.ANGELSHARK, "angelshark");
      animal(event, DwurdySharksModEntities.GOBLIN_SHARK, "goblin_shark");
      animal(event, DwurdySharksModEntities.LEOPARD_SHARK, "leopard_shark", renderer -> renderer.young("leopardshark_baby"));
      animal(event, DwurdySharksModEntities.SAWSHARK, "sawshark");
      animal(event, DwurdySharksModEntities.MEGAMOUTH_SHARK, "megamouth_shark");
      animal(event, DwurdySharksModEntities.THRESHER_SHARK, "threshershark");
      animal(event, DwurdySharksModEntities.SEA_LION, "sea_lion", renderer -> renderer.head("Head").young("sea_lion_baby", 0.65F));
      animal(event, DwurdySharksModEntities.SARDINE, "sardine", renderer -> renderer.shadow(0.25F));
      animal(event, DwurdySharksModEntities.SHARK_MINION, "shark_minion");
      event.registerEntityRenderer(DwurdySharksModEntities.SHOAL.get(), NoopRenderer::new);
      event.registerEntityRenderer(DwurdySharksModEntities.MUTATED_EGG_PROJECTILE.get(), ThrownItemRenderer::new);
   }

   private static <T extends LivingEntity & OceanAnimal> void animal(EntityRenderersEvent.RegisterRenderers event, Supplier<EntityType<T>> type, String model) {
      animal(event, type, model, renderer -> renderer);
   }

   private static <T extends LivingEntity & OceanAnimal> void animal(EntityRenderersEvent.RegisterRenderers event, Supplier<EntityType<T>> type, String model,
      UnaryOperator<AnimalRenderer<T>> look) {
      event.registerEntityRenderer(type.get(), context -> look.apply(new AnimalRenderer<>(context, model)));
   }
}
