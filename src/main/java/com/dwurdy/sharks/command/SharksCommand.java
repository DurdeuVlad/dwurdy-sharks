package com.dwurdy.sharks.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

/** {@code /dwurdysharks config}: read and change every setting of the mod while the server runs. */
@EventBusSubscriber
public final class SharksCommand {
   private static final String ROOT = "/dwurdysharks config ";
   private static final String TEXT = "commands.dwurdysharks.config.";
   private static final DynamicCommandExceptionType UNKNOWN_KEY = new DynamicCommandExceptionType(
      name -> Component.translatable(TEXT + "unknown_key", name));
   private static final DynamicCommandExceptionType UNKNOWN_GROUP = new DynamicCommandExceptionType(
      name -> Component.translatable(TEXT + "unknown_group", name));
   private static final DynamicCommandExceptionType NOT_A_LIST = new DynamicCommandExceptionType(
      key -> Component.translatable(TEXT + "not_a_list", key));
   private static final Dynamic3CommandExceptionType BAD_VALUE = new Dynamic3CommandExceptionType(
      (value, key, allowed) -> Component.translatable(TEXT + "bad_value", value, key, allowed));
   private static final Dynamic2CommandExceptionType ALREADY_LISTED = new Dynamic2CommandExceptionType(
      (entry, key) -> Component.translatable(TEXT + "already_listed", entry, key));
   private static final Dynamic2CommandExceptionType NOT_LISTED = new Dynamic2CommandExceptionType(
      (entry, key) -> Component.translatable(TEXT + "not_listed", entry, key));

   private static final SuggestionProvider<CommandSourceStack> KEYS = (context, builder) ->
      SharedSuggestionProvider.suggest(ConfigKeys.all().stream().map(ConfigKeys.Key::path), builder);
   private static final SuggestionProvider<CommandSourceStack> LISTS = (context, builder) ->
      SharedSuggestionProvider.suggest(ConfigKeys.all().stream().filter(ConfigKeys.Key::isList).map(ConfigKeys.Key::path), builder);
   private static final SuggestionProvider<CommandSourceStack> CHANGED = (context, builder) ->
      SharedSuggestionProvider.suggest(ConfigKeys.all().stream().filter(ConfigKeys.Key::isChanged).map(ConfigKeys.Key::path), builder);
   private static final SuggestionProvider<CommandSourceStack> VALUES = (context, builder) -> {
      ConfigKeys.Key key = ConfigKeys.find(StringArgumentType.getString(context, "key"));
      if (key == null) {
         return builder.buildFuture();
      }
      return !key.choices().isEmpty()
         ? SharedSuggestionProvider.suggest(key.choices(), builder)
         : SharedSuggestionProvider.suggest(List.of(ConfigKeys.show(key.value()), ConfigKeys.show(key.spec().getDefault())), builder);
   };
   private static final SuggestionProvider<CommandSourceStack> DIMENSIONS = (context, builder) ->
      SharedSuggestionProvider.suggest(context.getSource().getServer().levelKeys().stream().map(key -> key.location().toString()), builder);
   private static final SuggestionProvider<CommandSourceStack> ENTRIES = (context, builder) -> {
      ConfigKeys.Key key = ConfigKeys.find(StringArgumentType.getString(context, "key"));
      return key != null && key.isList()
         ? SharedSuggestionProvider.suggest(entries(key), builder)
         : builder.buildFuture();
   };

   private SharksCommand() {
   }

   @SubscribeEvent
   public static void register(RegisterCommandsEvent event) {
      event.getDispatcher().register(Commands.literal("dwurdysharks")
         .requires(SharksCommandPermissions::mayConfigure)
         .then(Commands.literal("config")
            .executes(SharksCommand::overview)
            .then(Commands.literal("list")
               .executes(SharksCommand::overview)
               .then(Commands.argument("group", StringArgumentType.word())
                  .suggests((context, builder) -> SharedSuggestionProvider.suggest(ConfigKeys.groups(), builder))
                  .executes(SharksCommand::listGroup)))
            .then(Commands.literal("get")
               .then(Commands.argument("key", StringArgumentType.word()).suggests(KEYS).executes(SharksCommand::get)))
            .then(Commands.literal("set")
               .then(Commands.argument("key", StringArgumentType.word()).suggests(KEYS)
                  .then(Commands.argument("value", StringArgumentType.greedyString()).suggests(VALUES).executes(SharksCommand::set))))
            .then(Commands.literal("reset")
               .then(Commands.argument("key", StringArgumentType.word()).suggests(CHANGED).executes(SharksCommand::reset)))
            .then(Commands.literal("add")
               .then(Commands.argument("key", StringArgumentType.word()).suggests(LISTS)
                  .then(Commands.argument("entry", StringArgumentType.greedyString()).suggests(DIMENSIONS).executes(SharksCommand::add))))
            .then(Commands.literal("remove")
               .then(Commands.argument("key", StringArgumentType.word()).suggests(LISTS)
                  .then(Commands.argument("entry", StringArgumentType.greedyString()).suggests(ENTRIES).executes(SharksCommand::remove))))));
   }

   /** Every group with its size, and below it only what differs from the default. */
   private static int overview(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = context.getSource();
      long changed = ConfigKeys.all().stream().filter(ConfigKeys.Key::isChanged).count();
      reply(source, Component.translatable(TEXT + "title", ConfigKeys.all().size(), changed).withStyle(ChatFormatting.AQUA));
      for (String group : ConfigKeys.groups()) {
         List<ConfigKeys.Key> keys = inGroup(group);
         MutableComponent name = Component.literal("[" + group + "]").withStyle(style -> style.withColor(ChatFormatting.GOLD)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, ROOT + "list " + group)));
         reply(source, Component.translatable(TEXT + "group", name, keys.size()));
         keys.stream().filter(ConfigKeys.Key::isChanged).forEach(key -> reply(source, line(key)));
      }
      reply(source, Component.translatable(TEXT + "hint").withStyle(ChatFormatting.GRAY));
      return (int)changed;
   }

   private static int listGroup(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      String wanted = StringArgumentType.getString(context, "group");
      String group = ConfigKeys.groups().stream().filter(wanted::equalsIgnoreCase).findFirst()
         .orElseThrow(() -> UNKNOWN_GROUP.create(wanted));
      List<ConfigKeys.Key> keys = inGroup(group);
      reply(context.getSource(), Component.literal("[" + group + "]").withStyle(ChatFormatting.GOLD));
      keys.forEach(key -> reply(context.getSource(), line(key)));
      return keys.size();
   }

   private static int get(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ConfigKeys.Key key = key(context);
      reply(context.getSource(), line(key));
      String comment = key.spec().getComment();
      if (comment != null && !comment.isBlank()) {
         reply(context.getSource(), Component.literal(comment.strip()).withStyle(ChatFormatting.GRAY));
      }
      return result(key);
   }

   private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ConfigKeys.Key key = key(context);
      String text = StringArgumentType.getString(context, "value");
      Object value = key.parse(text);
      if (value == null) {
         throw BAD_VALUE.create(text, key.path(), allowed(key));
      }
      return change(context, key, value);
   }

   private static int reset(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ConfigKeys.Key key = key(context);
      return change(context, key, key.spec().getDefault());
   }

   private static int add(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ConfigKeys.Key key = listKey(context);
      String entry = StringArgumentType.getString(context, "entry").trim();
      List<String> entries = entries(key);
      if (entries.contains(entry)) {
         throw ALREADY_LISTED.create(entry, key.path());
      }
      entries.add(entry);
      if (!key.spec().test(entries)) {
         throw BAD_VALUE.create(entry, key.path(), allowed(key));
      }
      return change(context, key, entries);
   }

   private static int remove(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ConfigKeys.Key key = listKey(context);
      String entry = StringArgumentType.getString(context, "entry").trim();
      List<String> entries = entries(key);
      if (!entries.remove(entry)) {
         throw NOT_LISTED.create(entry, key.path());
      }
      return change(context, key, entries);
   }

   private static int change(CommandContext<CommandSourceStack> context, ConfigKeys.Key key, Object value) {
      String before = ConfigKeys.show(key.value());
      ConfigEdits.set(key.setting(), value);
      context.getSource().sendSuccess(() -> Component.translatable(TEXT + "changed", keyName(key),
         Component.literal(ConfigKeys.show(value)).withStyle(ChatFormatting.GREEN), before, when(key)), true);
      return 1;
   }

   private static Component when(ConfigKeys.Key key) {
      return Component.translatable(TEXT + "when." + switch (key.group()) {
         case "spawning", "population" -> "spawn";
         case "sharkPlushTrade" -> "trade";
         default -> "now";
      });
   }

   private static ConfigKeys.Key key(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      String name = StringArgumentType.getString(context, "key");
      ConfigKeys.Key key = ConfigKeys.find(name);
      if (key == null) {
         throw UNKNOWN_KEY.create(name);
      }
      return key;
   }

   private static ConfigKeys.Key listKey(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
      ConfigKeys.Key key = key(context);
      if (!key.isList()) {
         throw NOT_A_LIST.create(key.path());
      }
      return key;
   }

   private static List<String> entries(ConfigKeys.Key key) {
      List<String> entries = new ArrayList<>();
      ((List<?>)key.value()).forEach(entry -> entries.add(String.valueOf(entry)));
      return entries;
   }

   private static List<ConfigKeys.Key> inGroup(String group) {
      return ConfigKeys.all().stream().filter(key -> key.group().equals(group)).toList();
   }

   private static Component allowed(ConfigKeys.Key key) {
      if (!key.choices().isEmpty()) {
         return Component.literal(String.join(", ", key.choices()));
      }
      if (key.isList()) {
         return Component.translatable(TEXT + "allowed_ids");
      }
      return Component.literal(String.valueOf(key.spec().<Integer>getRange()));
   }

   private static MutableComponent keyName(ConfigKeys.Key key) {
      return Component.literal(key.path()).withStyle(style -> style
         .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, ROOT + "set " + key.path() + " "))
         .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
            Component.literal(key.spec().getComment() == null ? key.path() : key.spec().getComment().strip()))));
   }

   private static Component line(ConfigKeys.Key key) {
      String value = ConfigKeys.show(key.value());
      return key.isChanged()
         ? Component.translatable(TEXT + "line_changed", keyName(key), Component.literal(value).withStyle(ChatFormatting.YELLOW),
            ConfigKeys.show(key.spec().getDefault()))
         : Component.translatable(TEXT + "line", keyName(key), value);
   }

   /** Lets {@code /execute store result} and {@code /execute if} work with a setting, as they do with a game rule. */
   private static int result(ConfigKeys.Key key) {
      Object value = key.value();
      return value instanceof Boolean flag ? flag ? 1 : 0
         : value instanceof Number number ? number.intValue()
         : value instanceof List<?> entries ? entries.size()
         : key.choices().indexOf(value);
   }

   private static void reply(CommandSourceStack source, Component text) {
      source.sendSuccess(() -> text, false);
   }
}
