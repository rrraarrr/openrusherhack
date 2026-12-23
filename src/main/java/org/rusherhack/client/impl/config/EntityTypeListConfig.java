package org.rusherhack.client.impl.config;
import org.rusherhack.client.impl.util.EntityTypeEntry;

import com.google.gson.JsonElement;
import java.io.File;
import java.util.Iterator;
import net.minecraft.world.entity.EntityType;

public final class EntityTypeListConfig extends JsonListConfig<EntityTypeEntry> {
   public EntityTypeListConfig(String str, String str2) {
      super(str, str2);
   }

   public void addEntityType(EntityType<?> entityType) {
      this.removeEntityType(entityType);
      this.getItems().add(new EntityTypeEntry(entityType));
   }

   public EntityTypeListConfig(String str, File file) {
      super(str, file);
   }

   public EntityTypeEntry deserializeEntityType(JsonElement element) {
      EntityType entityType = EntityType.byString(element.getAsJsonObject().get("entityType").getAsString()).get();
      return new EntityTypeEntry(entityType);
   }

   public boolean containsEntityType(EntityType<?> entityType) {
      Iterator it = this.getItems().iterator();

      while (it.hasNext()) {
         if (((EntityTypeEntry)it.next()).entityType().equals(entityType)) {
            return true;
         }
      }

      return false;
   }

   public boolean removeEntityType(EntityType<?> entityType) {
      return this.getItems().removeIf(a -> {
         EntityTypeEntry entityTypeEntry = a;
         EntityType entityType2 = entityType;
         return entityTypeEntry.entityType().equals(entityType2);
      });
   }
   public org.rusherhack.client.impl.util.EntityTypeEntry fromJsonElement(com.google.gson.JsonElement _a0) { return this.deserializeEntityType(_a0); }
}
