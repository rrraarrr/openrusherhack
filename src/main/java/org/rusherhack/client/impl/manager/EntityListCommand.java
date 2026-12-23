package org.rusherhack.client.impl.manager;
import org.rusherhack.client.impl.setting.SearchEntityListSetting;

import java.awt.Color;
import java.util.Optional;
import net.minecraft.world.entity.EntityType;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;

public final class EntityListCommand extends AbstractCommand {
   public final SearchEntityListSetting searchEntityListSetting;

   public EntityListCommand(SearchEntityListSetting searchEntityListSetting2, AbstractCommand cmd, String str, String str2) {
      super(cmd, str, str2);
      this.searchEntityListSetting = searchEntityListSetting2;
   }

   @CommandExecutor
   @CommandExecutor$Argument({"entity type", "color"})
   public String addEntityType(EntityType<?> entityType, Optional<Color> opt) {
      int n = opt.map(Color::getRGB).orElseGet(this.searchEntityListSetting.search.colorSetting::getValueRGB);
      this.searchEntityListSetting.addEntityTypeWithColor(entityType, n);
      String str = this.searchEntityListSetting.getElementDisplayName(entityType);
      Object[] args = new Object[]{str, null};
      args[1] = this.searchEntityListSetting.getDisplayString();
      return String.format("Added entity type %s to the %s list", args);
   }
}
