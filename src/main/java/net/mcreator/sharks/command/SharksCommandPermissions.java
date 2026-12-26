package net.mcreator.sharks.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

/** Permission nodes for LuckPerms and the like. Without such a mod the operator level decides. */
@EventBusSubscriber
public final class SharksCommandPermissions {
   /** The level {@code /gamerule} asks for. */
   private static final PermissionCheck OPERATOR = Commands.LEVEL_GAMEMASTERS;

   /** {@code dwurdysharks.config}: read and change the settings of this mod. */
   public static final PermissionNode<Boolean> CONFIG = new PermissionNode<>(
      Identifier.fromNamespaceAndPath("dwurdysharks", "config"), PermissionTypes.BOOLEAN,
      (player, id, context) -> player != null && isOperator(player));

   private SharksCommandPermissions() {
   }

   @SubscribeEvent
   public static void onGatherNodes(PermissionGatherEvent.Nodes event) {
      event.addNodes(CONFIG);
   }

   /**
    * The list of commands a joining player gets first is built before permission mods are certain to know the player.
    * Until then only the operator level counts, so whoever has a different answer by permission gets the list again.
    */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && PermissionAPI.getPermission(player, CONFIG) != isOperator(player)) {
         player.level().getServer().getCommands().sendCommands(player);
      }
   }

   static boolean mayConfigure(CommandSourceStack source) {
      if (source.getEntity() instanceof ServerPlayer player && isOnline(player)) {
         // The second half is a command block or the console acting "as" a player who is no operator.
         return PermissionAPI.getPermission(player, CONFIG) || OPERATOR.check(source.permissions()) && !isOperator(player);
      }
      return OPERATOR.check(source.permissions());
   }

   private static boolean isOnline(ServerPlayer player) {
      return player.level().getServer().getPlayerList().getPlayer(player.getUUID()) != null;
   }

   private static boolean isOperator(ServerPlayer player) {
      return OPERATOR.check(player.permissions());
   }
}
