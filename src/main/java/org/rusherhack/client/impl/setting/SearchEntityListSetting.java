package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.manager.EntityListCommand;
import org.rusherhack.client.impl.module.render.Search;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import net.minecraft.world.entity.EntityType;
import org.rusherhack.client.api.setting.EntityTypeListSetting;
import org.rusherhack.core.command.AbstractCommand;

public final class SearchEntityListSetting extends EntityTypeListSetting {
   private final HashMap<EntityType<?>, Integer> entityTypeMap;
   public final Search search;

   public void addEntityTypeWithColor(EntityType<?> entityType, int n) {
      if (this.addEntityType(entityType)) {
         this.entityTypeMap.put(entityType, n);
      }
   }

   @Override
   public String[] getElementAttributes(EntityType<?> entityType) {
      if (entityType == null) {
         String[] strings = new String[]{"Entity Type", null};
         strings[1] = "Color";
         return strings;
      } else {
         int n = this.getEntityTypeColor(entityType);
         String[] strings2 = new String[]{this.getElementDisplayName(entityType), null};
         strings2[1] = Integer.toHexString(n);
         return strings2;
      }
   }

   public int getEntityTypeColor(EntityType<?> entityType) {
      return this.entityTypeMap.getOrDefault(entityType, this.search.colorSetting.getValueRGB());
   }

   @Override
   public JsonElement serializeElement(EntityType<?> entityType) {
      JsonElement element = super.serializeElement(entityType);
      JsonObject json = new JsonObject();
      json.add("entity_type", element);
      json.addProperty("color", this.getEntityTypeColor(entityType));
      return json;
   }

   @Override
   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new EntityListCommand(this, cmd, "add", "Adds an entity type to the list");
   }

   @Override
   public EntityType<?> deserializeElement(JsonElement element) {
      JsonObject json;
      if (!(element instanceof JsonObject) || !(json = (JsonObject)element).has("entity_type")) {
         return null;
      }

      EntityType entityType;
      if ((entityType = super.deserializeElement(json.get("entity_type"))) == null) {
         return null;
      }

      if (json.has("color")) {
         this.entityTypeMap.put(entityType, json.get("color").getAsInt());
      }

      return entityType;
   }

   @Override
   public void reset(boolean flag) {
      super.reset(flag);
      this.entityTypeMap.clear();
   }

   public SearchEntityListSetting(Search search2, String str, String str2) {
      super(str, str2, true);
      this.search = search2;
      this.entityTypeMap = new HashMap<>();
   }

   public boolean addEntityType(EntityType<?> entityType) {
      return super.add(entityType);
   }

   @Override
   public void clear() {
      this.entityTypeMap.clear();
      super.clear();
   }

   @Override
   public boolean add(net.minecraft.world.entity.EntityType<?> entityType) { return this.addEntityType(entityType); }
}
