package org.rusherhack.client.api.setting;

import net.minecraft.world.entity.EntityType;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class EntityTypeListSetting$1 extends AbstractCommand {
   public final EntityTypeListSetting this$0;

   public EntityTypeListSetting$1(EntityTypeListSetting entityTypeListSetting, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.this$0 = entityTypeListSetting;
   }

   @CommandExecutor
   @CommandExecutor$Argument("entity type")
   public String add(EntityType<?> entityType) {
      this.this$0.add(entityType);
      String str = this.this$0.getElementDisplayName(entityType);
      Object[] args = new Object[]{str, null};
      args[1] = this.this$0.getDisplayString();
      return String.format("Added entity type %s to the %s list", args);
   }
}
