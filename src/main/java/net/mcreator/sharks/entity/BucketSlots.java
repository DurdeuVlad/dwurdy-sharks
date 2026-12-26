package net.mcreator.sharks.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;

/**
 * Synced and saved values that bucketed animals used up to 1.4.1. Nothing reads them any more, but they are part of
 * the network format of all 1.x versions, and a world must open in an older version the way it was saved.
 */
record BucketSlots(EntityDataAccessor<Integer> health, EntityDataAccessor<String> name, EntityDataAccessor<Integer> oxygen, EntityDataAccessor<String> owner) {
   private static final String HEALTH_KEY = "Datahealth";
   private static final String NAME_KEY = "Datanametag";
   private static final String OXYGEN_KEY = "Dataoxygen";
   private static final String OWNER_KEY = "Datauuid";

   void define(SynchedEntityData.Builder builder, int defaultHealth) {
      builder.define(this.health, defaultHealth);
      builder.define(this.name, "");
      builder.define(this.oxygen, 0);
      builder.define(this.owner, "");
   }

   void save(SynchedEntityData data, CompoundTag tag) {
      tag.putInt(HEALTH_KEY, data.get(this.health));
      tag.putString(NAME_KEY, data.get(this.name));
      tag.putInt(OXYGEN_KEY, data.get(this.oxygen));
      tag.putString(OWNER_KEY, data.get(this.owner));
   }

   void load(SynchedEntityData data, CompoundTag tag) {
      if (tag.contains(HEALTH_KEY)) {
         data.set(this.health, tag.getInt(HEALTH_KEY));
      }
      if (tag.contains(NAME_KEY)) {
         data.set(this.name, tag.getString(NAME_KEY));
      }
      if (tag.contains(OXYGEN_KEY)) {
         data.set(this.oxygen, tag.getInt(OXYGEN_KEY));
      }
      if (tag.contains(OWNER_KEY)) {
         data.set(this.owner, tag.getString(OWNER_KEY));
      }
   }
}
