package net.mcreator.sharks.client;

import net.mcreator.sharks.DwurdySharksMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Client entry point: makes the server config editable from the Mods screen while in a world. */
@Mod(value = DwurdySharksMod.MODID, dist = Dist.CLIENT)
public class DwurdySharksClient {
   public DwurdySharksClient(ModContainer container) {
      container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
   }
}
