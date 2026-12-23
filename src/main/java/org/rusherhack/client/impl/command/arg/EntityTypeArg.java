package org.rusherhack.client.impl.command.arg;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.EntityType;
import org.rusherhack.client.api.utils.registry.EntityTypeRegistry;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class EntityTypeArg implements IArg<EntityType<?>> {

   public EntityType<?> parseEntityType(CommandProcessingSink sink, String str) {
      EntityType[] entityTypes;
      if ((entityTypes = EntityTypeRegistry.getEntityTypes(str)).length == 0) {
         throw new ArgumentException("Unknown block: " + str);
      } else {
         return entityTypes[0];
      }
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = EntityTypeRegistry.ENTITY_TYPES.keySet().iterator();

      while (it.hasNext()) {
         String str2;
         if ((str2 = (String)it.next()).contains(str.toLowerCase())) {
            list.add(str2);
         }
      }

      return list;
   }
   public net.minecraft.world.entity.EntityType parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseEntityType(_a0, _a1); }
}
