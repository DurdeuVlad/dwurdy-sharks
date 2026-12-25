package net.mcreator.sharks.init;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.renderer.GeoBlockRenderer;
import net.mcreator.sharks.client.renderer.SeekerSharkProjectileRenderer;
import net.mcreator.sharks.client.renderer.SeekingArrowRenderer;
import net.mcreator.sharks.client.renderer.SharkGeoModel;
import net.mcreator.sharks.client.renderer.SharkRenderer;
import net.mcreator.sharks.entity.AxodileEntity;
import net.mcreator.sharks.entity.BarracudaEntity;
import net.mcreator.sharks.entity.BaskingSharkEntity;
import net.mcreator.sharks.entity.BlacktipReefSharkEntity;
import net.mcreator.sharks.entity.BlueSharkEntity;
import net.mcreator.sharks.entity.BonnetheadSharkEntity;
import net.mcreator.sharks.entity.BullSharkEntity;
import net.mcreator.sharks.entity.CookiecutterSharkEntity;
import net.mcreator.sharks.entity.GreaterAxodileEntity;
import net.mcreator.sharks.entity.GreenlandSharkEntity;
import net.mcreator.sharks.entity.KrillEntity;
import net.mcreator.sharks.entity.LandSharkEntity;
import net.mcreator.sharks.entity.LemonSharkEntity;
import net.mcreator.sharks.entity.MakoSharkEntity;
import net.mcreator.sharks.entity.MegalodonEntity;
import net.mcreator.sharks.entity.NurseSharkEntity;
import net.mcreator.sharks.entity.PilotFishEntity;
import net.mcreator.sharks.entity.RemoraEntity;
import net.mcreator.sharks.entity.RollParticleEntity;
import net.mcreator.sharks.entity.ShrakEntity;
import net.mcreator.sharks.entity.ThalassogerEntity;
import net.mcreator.sharks.entity.TigerSharkEntity;
import net.mcreator.sharks.entity.WhaleSharkEntity;
import net.mcreator.sharks.entity.WhitetipSharkEntity;
import net.mcreator.sharks.procedures.BlacktipReefSharkEntityVisualScaleProcedure;
import net.mcreator.sharks.procedures.BonnetheadSharkEntityVisualScaleProcedure;
import net.mcreator.sharks.procedures.LandSharkEntityVisualScaleProcedure;
import net.mcreator.sharks.procedures.LemonSharkEntityVisualScaleProcedure;
import net.mcreator.sharks.procedures.NurseSharkEntityVisualScaleProcedure;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;

@EventBusSubscriber(value = Dist.CLIENT)
public class DwurdySharksModEntityRenderers {
   @SubscribeEvent
   public static void registerEntityRenderers(RegisterRenderers event) {
      event.registerEntityRenderer(DwurdySharksModEntities.GREATWHITESHARK.get(), context -> new SharkRenderer<>(context, "greatwhite", ShrakEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.NURSE_SHARK.get(), context -> new SharkRenderer<>(context, "nurse_shark", NurseSharkEntity::getTexture).visualScale(NurseSharkEntityVisualScaleProcedure::execute));
      event.registerEntityRenderer(DwurdySharksModEntities.REMORA.get(), context -> new SharkRenderer<>(context, "remora", RemoraEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.TIGER_SHARK.get(), context -> new SharkRenderer<>(context, "tiger_shark", TigerSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.AXODILE.get(), context -> new SharkRenderer<>(context, "axodile", AxodileEntity::getTexture).turnsHead("Head"));
      event.registerEntityRenderer(DwurdySharksModEntities.BLUE_SHARK.get(), context -> new SharkRenderer<>(context, "blueshark", BlueSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.BONNETHEAD_SHARK.get(), context -> new SharkRenderer<>(context, "bonnethead_shark", BonnetheadSharkEntity::getTexture).visualScale(BonnetheadSharkEntityVisualScaleProcedure::execute));
      event.registerEntityRenderer(DwurdySharksModEntities.MAKO_SHARK.get(), context -> new SharkRenderer<>(context, "makoshark", MakoSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.COOKIECUTTER_SHARK.get(), context -> new SharkRenderer<>(context, "cookiecutter", CookiecutterSharkEntity::getTexture).glows("cookiering"));
      event.registerEntityRenderer(DwurdySharksModEntities.BLACKTIP_REEF_SHARK.get(), context -> new SharkRenderer<>(context, "blacktip_reef_shark", BlacktipReefSharkEntity::getTexture).visualScale(BlacktipReefSharkEntityVisualScaleProcedure::execute));
      event.registerEntityRenderer(DwurdySharksModEntities.BASKING_SHARK.get(), context -> new SharkRenderer<>(context, "baskingshark", BaskingSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.BULL_SHARK.get(), context -> new SharkRenderer<>(context, "bull_shark", BullSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.MEGALODON.get(), context -> new SharkRenderer<>(context, "megalodon", MegalodonEntity::getTexture).shadow(3.0F).staysUprightOnDeath());
      event.registerEntityRenderer(DwurdySharksModEntities.LAND_SHARK.get(), context -> new SharkRenderer<>(context, "land_shark", LandSharkEntity::getTexture).visualScale(LandSharkEntityVisualScaleProcedure::execute).turnsHead("Head"));
      event.registerEntityRenderer(DwurdySharksModEntities.LEMON_SHARK.get(), context -> new SharkRenderer<>(context, "lemon", LemonSharkEntity::getTexture).visualScale(LemonSharkEntityVisualScaleProcedure::execute));
      event.registerEntityRenderer(DwurdySharksModEntities.THALASSOGER.get(), context -> new SharkRenderer<>(context, "thalassoger", ThalassogerEntity::getTexture).visualScale(entity -> 0.93).turnsHead("head"));
      event.registerEntityRenderer(DwurdySharksModEntities.KRILL.get(), context -> new SharkRenderer<>(context, "krill", KrillEntity::getTexture).shadow(0.25F));
      event.registerEntityRenderer(DwurdySharksModEntities.WHALE_SHARK.get(), context -> new SharkRenderer<>(context, "whaleshark", WhaleSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.PILOT_FISH.get(), context -> new SharkRenderer<>(context, "pilot_fish", PilotFishEntity::getTexture).shadow(0.25F));
      event.registerEntityRenderer(DwurdySharksModEntities.GREATER_AXODILE.get(), context -> new SharkRenderer<>(context, "greateraxodile", GreaterAxodileEntity::getTexture).shadow(1.0F).turnsHead("Head"));
      event.registerEntityRenderer(DwurdySharksModEntities.ROLL_PARTICLE.get(), context -> new SharkRenderer<>(context, "roll_particle", RollParticleEntity::getTexture).shadow(0.1F).visualScale(entity -> 0.1).glows("rollparticle").turnsHead("Head"));
      event.registerEntityRenderer(DwurdySharksModEntities.GREENLAND_SHARK.get(), context -> new SharkRenderer<>(context, "greenlandshark", GreenlandSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.WHITETIP_SHARK.get(), context -> new SharkRenderer<>(context, "whitetip", WhitetipSharkEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.BARRACUDA.get(), context -> new SharkRenderer<>(context, "barracuda", BarracudaEntity::getTexture));
      event.registerEntityRenderer(DwurdySharksModEntities.SEEKER_SHARK_PROJECTILE.get(), SeekerSharkProjectileRenderer::new);
      event.registerEntityRenderer(DwurdySharksModEntities.SEEKING_ARROW.get(), SeekingArrowRenderer::new);
      event.registerBlockEntityRenderer(DwurdySharksModBlockEntities.LAND_MINE.get(), context -> block(context, "landmine", "landminedefault"));
      event.registerBlockEntityRenderer(DwurdySharksModBlockEntities.LAND_MINE_PRIMED.get(), context -> block(context, "landmineprimed", "landminedefault"));
      event.registerBlockEntityRenderer(DwurdySharksModBlockEntities.SHARK_PLUSH_BLOCK.get(), context -> block(context, "blahaj", "blahaj"));
   }

   private static <T extends BlockEntity & GeoAnimatable> GeoBlockRenderer<T, BlockEntityRenderState> block(
      BlockEntityRendererProvider.Context context, String asset, String texture
   ) {
      return new GeoBlockRenderer<>(context, SharkGeoModel.<T>fixed(asset, "block/" + texture)) {
         @Override
         public RenderType getRenderType(BlockEntityRenderState renderState, Identifier texturePath) {
            return RenderTypes.entityTranslucent(texturePath);
         }
      };
   }
}
