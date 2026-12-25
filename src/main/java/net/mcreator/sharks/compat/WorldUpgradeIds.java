package net.mcreator.sharks.compat;

import java.util.List;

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
      "dwurdysharks:whale_shark", "dwurdysharks:whitetip_shark"
   );
   /** All of them hold items. */
   public static final List<String> BLOCK_ENTITIES = List.of(
      "dwurdysharks:land_mine", "dwurdysharks:land_mine_primed", "dwurdysharks:shark_plush_block"
   );

   private WorldUpgradeIds() {
   }
}
