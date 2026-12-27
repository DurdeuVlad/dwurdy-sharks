package com.dwurdy.sharks.client;

import com.dwurdy.sharks.DwurdySharksMod;
import com.dwurdy.sharks.network.RiptideChargesPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** The thresher charges, to the right of the hotbar: nine in a row, with a number once there are more. */
@EventBusSubscriber(modid = DwurdySharksMod.MODID, value = Dist.CLIENT)
public final class RiptideChargesOverlay {
   private static final Identifier ROW = texture("thresher_charge_icon5");
   private static final Identifier FIRST = texture("thresher_charge_icon");
   private static final Identifier MIDDLE = texture("thresher_charge_icon2");
   private static final Identifier LAST = texture("thresher_charge_icon3");
   private static final int PER_ROW = 9;
   private static final int STEP = 10;
   private static final int ICON = 16;
   private static final int ROW_TEXTURE_WIDTH = 198;
   private static final int BESIDE_HOTBAR = 102;

   private RiptideChargesOverlay() {
   }

   private static Identifier texture(String name) {
      return Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, "textures/screens/" + name + ".png");
   }

   @SubscribeEvent
   public static void register(RegisterGuiLayersEvent event) {
      event.registerAbove(VanillaGuiLayers.HOTBAR, Identifier.fromNamespaceAndPath(DwurdySharksMod.MODID, "riptide_charges"),
         (graphics, partialTick) -> draw(graphics));
   }

   private static void draw(GuiGraphicsExtractor graphics) {
      Minecraft game = Minecraft.getInstance();
      int charges = RiptideChargesPayload.shown();
      if (charges <= 0 || game.options.hideGui || game.player == null || game.player.isSpectator()) {
         return;
      }
      int left = graphics.guiWidth() / 2 + BESIDE_HOTBAR;
      int top = graphics.guiHeight() - ICON;
      graphics.blit(RenderPipelines.GUI_TEXTURED, ROW, left, top, 0, 0, ROW_TEXTURE_WIDTH, ICON, ROW_TEXTURE_WIDTH, ICON);
      for (int i = 0; i < Math.min(charges, PER_ROW); i++) {
         Identifier icon = i == 0 ? FIRST : i == PER_ROW - 1 ? LAST : MIDDLE;
         graphics.blit(RenderPipelines.GUI_TEXTURED, icon, left + 5 + i * STEP, top, 0, 0, ICON, ICON, ICON, ICON);
      }
      if (charges > PER_ROW) {
         graphics.text(game.font, "x" + charges, left + 5 + PER_ROW * STEP + 8, top + 4, 0xFFFFFFFF);
      }
   }
}
