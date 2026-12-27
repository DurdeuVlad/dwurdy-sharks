package com.dwurdy.sharks.entity;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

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

   void save(SynchedEntityData data, ValueOutput tag) {
      tag.putInt(HEALTH_KEY, data.get(this.health));
      tag.putString(NAME_KEY, data.get(this.name));
      tag.putInt(OXYGEN_KEY, data.get(this.oxygen));
      tag.putString(OWNER_KEY, data.get(this.owner));
   }

   void load(SynchedEntityData data, ValueInput tag) {
      data.set(this.health, tag.getIntOr(HEALTH_KEY, data.get(this.health)));
      tag.getString(NAME_KEY).ifPresent(value -> data.set(this.name, value));
      data.set(this.oxygen, tag.getIntOr(OXYGEN_KEY, data.get(this.oxygen)));
      tag.getString(OWNER_KEY).ifPresent(value -> data.set(this.owner, value));
   }
}
