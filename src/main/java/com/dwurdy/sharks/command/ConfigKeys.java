package com.dwurdy.sharks.command;

import com.dwurdy.sharks.init.DwurdySharksConfig;
import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * The settings {@code /dwurdysharks config} knows. They are read from the config specification itself, so a new
 * setting shows up in the command without being listed a second time.
 */
public final class ConfigKeys {
   /** Managed by the mod, not a setting. */
   private static final String SCHEMA_VERSION = "configVersion";
   private static final List<Key> ALL = collect();

   private ConfigKeys() {
   }

   public record Key(String path, ForgeConfigSpec.ConfigValue<Object> setting, ForgeConfigSpec.ValueSpec spec) {
      public String group() {
         return this.path.substring(0, this.path.indexOf('.'));
      }

      String shortName() {
         return this.path.substring(this.path.lastIndexOf('.') + 1);
      }

      public Object value() {
         return this.setting.get();
      }

      public boolean isChanged() {
         return !this.value().equals(this.spec.getDefault());
      }

      public boolean isList() {
         return this.spec.getDefault() instanceof List;
      }

      /** The words this setting takes, or an empty list when it is not about words. */
      List<String> choices() {
         return this.spec.getDefault() instanceof Boolean ? List.of("true", "false")
            : this.spec.getDefault() instanceof String ? DwurdySharksConfig.TIMES_OF_DAY : List.of();
      }

      /** The text as this setting's type, or null when it is not one or lies outside the allowed range. */
      @Nullable
      public Object parse(String text) {
         String trimmed = text.trim();
         Object initial = this.spec.getDefault();
         Object parsed;
         try {
            if (initial instanceof Boolean) {
               String lower = trimmed.toLowerCase(Locale.ROOT);
               parsed = lower.equals("true") ? Boolean.TRUE : lower.equals("false") ? Boolean.FALSE : null;
            } else if (initial instanceof Integer) {
               parsed = Integer.valueOf(trimmed);
            } else if (initial instanceof Double) {
               parsed = Double.valueOf(trimmed);
            } else if (initial instanceof List) {
               parsed = parseList(trimmed);
            } else {
               parsed = trimmed;
            }
         } catch (NumberFormatException e) {
            return null;
         }
         return parsed != null && this.spec.test(parsed) ? parsed : null;
      }
   }

   public static List<Key> all() {
      return ALL;
   }

   public static List<String> groups() {
      return ALL.stream().map(Key::group).distinct().toList();
   }

   /** Finds a setting by its full path, or by its last part when only one setting ends that way. */
   @Nullable
   public static Key find(String name) {
      List<Key> byShortName = new ArrayList<>();
      for (Key key : ALL) {
         if (key.path().equalsIgnoreCase(name)) {
            return key;
         }
         if (key.shortName().equalsIgnoreCase(name)) {
            byShortName.add(key);
         }
      }
      return byShortName.size() == 1 ? byShortName.get(0) : null;
   }

   static String show(Object value) {
      if (value instanceof Collection<?> entries) {
         return entries.isEmpty() ? "[]" : entries.stream().map(String::valueOf).collect(Collectors.joining(", "));
      }
      return String.valueOf(value);
   }

   private static List<String> parseList(String text) {
      List<String> entries = new ArrayList<>();
      for (String part : text.replace("[", "").replace("]", "").replace("\"", "").split(",")) {
         String entry = part.trim();
         if (!entry.isEmpty() && !entries.contains(entry)) {
            entries.add(entry);
         }
      }
      return entries;
   }

   private static List<Key> collect() {
      List<Key> keys = new ArrayList<>();
      collect(DwurdySharksConfig.SPEC.getValues(), DwurdySharksConfig.SPEC.getSpec(), keys);
      return List.copyOf(keys);
   }

   @SuppressWarnings("unchecked")
   private static void collect(UnmodifiableConfig values, UnmodifiableConfig specs, List<Key> keys) {
      values.valueMap().forEach((name, value) -> {
         if (value instanceof UnmodifiableConfig section) {
            collect(section, specs, keys);
         } else if (value instanceof ForgeConfigSpec.ConfigValue<?> setting && !name.equals(SCHEMA_VERSION)) {
            keys.add(new Key(String.join(".", setting.getPath()), (ForgeConfigSpec.ConfigValue<Object>)setting,
               specs.get(setting.getPath())));
         }
      });
   }
}
