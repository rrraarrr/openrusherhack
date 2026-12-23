package org.rusherhack.client.api.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import org.rusherhack.client.api.utils.registry.EntityTypeRegistry;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.setting.ListSetting;

public class EntityTypeListSetting extends ListSetting<EntityType<?>> {
   public EntityTypeListSetting(String str, String str2, EntityType<?>... entityType) {
      super(str, str2, new HashSet<>(List.of(entityType)));
   }

   @Override
   public Collection<EntityType<?>> getPossibleElements() {
      return EntityTypeRegistry.ENTITY_TYPES.values();
   }

   public String[] getElementAttributes(EntityType<?> entityType) {
      if (entityType == null) {
         return new String[]{"Entity Type"};
      } else {
         return new String[]{this.getElementDisplayName(entityType)};
      }
   }

   public String getElementDisplayName(EntityType<?> entityType) {
      return Component.translatable(entityType.getDescriptionId()).getString();
   }

   public EntityTypeListSetting(String str, EntityType<?>... entityType) {
      super(str, "", new HashSet<>(List.of(entityType)));
   }

   public JsonElement serializeElement(EntityType<?> entityType) {
      return new JsonPrimitive(EntityTypeRegistry.getID(entityType));
   }

   public EntityType<?> parseElement(String str) {
      EntityType[] entityTypes;
      return (entityTypes = EntityTypeRegistry.getEntityTypes(str)).length == 0 ? null : entityTypes[0];
   }

   public EntityType<?> deserializeElement(JsonElement element) {
      JsonPrimitive jsonPrimitive;
      return element instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)element).isString() ? this.parseElement(jsonPrimitive.getAsString()) : null;
   }

   @Override
   public AbstractCommand createCommand(AbstractCommand cmd) {
      return super.createCommand(cmd);
   }

   @Override
   public AbstractCommand createRemoveCommand(AbstractCommand cmd) {
      EntityTypeListSetting$2 v2;
      EntityTypeListSetting$2 v22 = v2 = new EntityTypeListSetting$2(this, cmd, "remove", "Removes an entity type from the list");
      String[] strings = new String[]{"rm", null, null};
      strings[1] = "delete";
      strings[2] = "del";
      v22.addAliases(strings);
      return v2;
   }

   @Override
   public AbstractCommand createListCommand(AbstractCommand cmd) {
      return new EntityTypeListSetting$3(this, cmd, "list", "List the entity types in the list");
   }

   public EntityTypeListSetting(String str, String str2, boolean flag, EntityType<?>... entityType) {
      super(str, str2, flag, new HashSet<>(List.of(entityType)));
   }

   @Override
   public AbstractCommand createAddCommand(AbstractCommand cmd) {
      return new EntityTypeListSetting$1(this, cmd, "add", "Adds an entity type to the list");
   }
}
