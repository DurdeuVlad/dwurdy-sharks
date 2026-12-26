package net.mcreator.sharks.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

/** Permission nodes for LuckPerms and the like. Without such a mod the operator level decides. */
@EventBusSubscriber
public final class SharksCommandPermissions {
   /** The level {@code /gamerule} asks for. */
   private static final int OPERATOR = 2;

   /** {@code dwurdysharks.config}: read and change the settings of this mod. */
   public static final PermissionNode<Boolean> CONFIG = new PermissionNode<>(
      ResourceLocation.fromNamespaceAndPath("dwurdysharks", "config"), PermissionTypes.BOOLEAN,
      (player, id, context) -> player != null && player.hasPermissions(OPERATOR));

   private SharksCommandPermissions() {
   }

   @SubscribeEvent
   public static void onGatherNodes(PermissionGatherEvent.Nodes event) {
      event.addNodes(CONFIG);
   }

   static boolean mayConfigure(CommandSourceStack source) {
      if (source.getEntity() instanceof ServerPlayer player) {
         // The second half is a command block or the console acting "as" a player who is no operator.
         return PermissionAPI.getPermission(player, CONFIG) || source.hasPermission(OPERATOR) && !player.hasPermissions(OPERATOR);
      }
      return source.hasPermission(OPERATOR);
   }
}
