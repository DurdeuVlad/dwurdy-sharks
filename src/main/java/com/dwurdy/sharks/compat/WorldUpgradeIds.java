package com.dwurdy.sharks.compat;

import java.util.List;
import net.minecraft.client.Minecraft;

/**
 * Entities and block entities that Minecraft's world upgrade has to know, see {@code WorldUpgradeEntitiesMixin}.
 *
 * <p>Plain text on purpose: the upgrade code is set up before any mod registers its content. A game test compares the
 * lists with the registries.
 */
public final class WorldUpgradeIds {
   public static final List<String> ENTITIES = List.of(
      "dwurdysharks:axodile", "dwurdysharks:barracuda", "dwurdysharks:basking_shark", "dwurdysharks:blacktip_reef_shark",
      "dwurdysharks:blue_shark", "dwurdysharks:bonnethead_shark", "dwurdysharks:bull_shark", "dwurdysharks:cookiecutter_shark",
      "dwurdysharks:greater_axodile", "dwurdysharks:greatwhiteshark", "dwurdysharks:greenland_shark", "dwurdysharks:krill",
      "dwurdysharks:land_shark", "dwurdysharks:lemon_shark", "dwurdysharks:mako_shark", "dwurdysharks:megalodon",
      "dwurdysharks:nurse_shark", "dwurdysharks:pilot_fish", "dwurdysharks:remora", "dwurdysharks:roll_particle",
      "dwurdysharks:seeker_shark_projectile", "dwurdysharks:seeking_arrow", "dwurdysharks:thalassoger", "dwurdysharks:tiger_shark",
      "dwurdysharks:whale_shark", "dwurdysharks:whitetip_shark",
      "dwurdysharks:angelshark", "dwurdysharks:goblin_shark", "dwurdysharks:leopard_shark", "dwurdysharks:megamouth_shark",
      "dwurdysharks:mutated_egg_projectile", "dwurdysharks:sardine", "dwurdysharks:sawshark", "dwurdysharks:sea_lion",
      "dwurdysharks:shark_minion", "dwurdysharks:shoal", "dwurdysharks:thresher_shark"
   );
   /** All of them hold items. */
   public static final List<String> BLOCK_ENTITIES = List.of(
      "dwurdysharks:land_mine", "dwurdysharks:land_mine_primed", "dwurdysharks:shark_plush_block"
   );

   /**
    * The same for worlds of Ben's Sharks, all versions up to 1.3.0.
    */
   public static final List<String> BENS_ENTITIES = List.of(
      "benssharks:angelshark", "benssharks:axodile", "benssharks:barracuda", "benssharks:basking_shark",
      "benssharks:blacktip_reef_shark", "benssharks:blue_shark", "benssharks:bonnethead_shark", "benssharks:bull_shark",
      "benssharks:cookiecutter_shark", "benssharks:goblin_shark", "benssharks:greater_axodile", "benssharks:greatwhite_shark",
      "benssharks:greatwhiteshark", "benssharks:greenland_shark", "benssharks:krill", "benssharks:land_shark",
      "benssharks:lemon_shark", "benssharks:leopard_shark", "benssharks:mako_shark", "benssharks:megalodon",
      "benssharks:megamouth_shark", "benssharks:mutated_egg_projectile", "benssharks:nurse_shark", "benssharks:pilot_fish",
      "benssharks:remora", "benssharks:roll_particle", "benssharks:sardine", "benssharks:sawshark", "benssharks:sea_lion",
      "benssharks:seeker_shark_projectile", "benssharks:seeking_arrow", "benssharks:shark_minion", "benssharks:shoal",
      "benssharks:thalassoger", "benssharks:thresher_shark", "benssharks:tiger_shark", "benssharks:whale_shark",
      "benssharks:whitetip_shark"
   );
   public static final List<String> BENS_BLOCK_ENTITIES = List.of(
      "benssharks:land_mine", "benssharks:land_mine_primed", "benssharks:land_mine_stepped_on", "benssharks:shark_plush_block"
   );

   private WorldUpgradeIds() {
   }
}
