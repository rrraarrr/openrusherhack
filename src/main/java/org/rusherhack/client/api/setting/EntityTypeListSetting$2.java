package org.rusherhack.client.api.setting;

import net.minecraft.world.entity.EntityType;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class EntityTypeListSetting$2 extends AbstractCommand {
   public final EntityTypeListSetting this$0;

   public EntityTypeListSetting$2(EntityTypeListSetting entityTypeListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = entityTypeListSetting;
   }

   @CommandExecutor
   @CommandExecutor$Argument("entity type")
   public String remove(EntityType<?> entityType) {
      String str = this.this$0.getElementDisplayName(entityType);
      if (this.this$0.remove(entityType)) {
         Object[] args = new Object[]{str, null};
         args[1] = this.this$0.getDisplayString();
         return String.format("Removed entity type %s from the %s list", args);
      } else {
         Object[] args2 = new Object[]{str, null};
         args2[1] = this.this$0.getDisplayString();
         return String.format("%s was not found in the %s list", args2);
      }
   }
}
