package org.rusherhack.core.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.rusherhack.core.feature.IFeature;
import org.rusherhack.core.interfaces.IHideable;
import org.rusherhack.core.utils.StringUtils;

public abstract class AbstractCommand implements IFeature, IHideable {
   private final List<AbstractCommand> abstractCommandList;
   private final List<String> aliases = new ArrayList<>();
   private final AbstractCommand abstractCommand;
   private final String description;
   private final String name;

   public AbstractCommand getParent() {
      return this.abstractCommand;
   }

   public List<AbstractCommand> getSubCommands() {
      return this.abstractCommandList;
   }

   @Override
   public String getReferenceKey() {
      return "feature.command." + IFeature.super.getReferenceKey();
   }

   @Override
   public String getDescription() {
      return this.description;
   }

   @Override
   public boolean isHidden() {
      return false;
   }

   public void addAliases(String... strings) {
      this.aliases.addAll(Arrays.asList(strings));
   }

   @Override
   public String getDisplayName() {
      return StringUtils.toTitleCase(this.name);
   }

   @Override
   public String getName() {
      return this.name;
   }

   public AbstractCommand(AbstractCommand cmd, String str, String str2) {
      this.abstractCommandList = new ArrayList<>();
      this.abstractCommand = cmd;
      this.name = str;
      this.description = str2;
      this.addAliases(new String[]{str});
   }

   public void registerSubCommand(AbstractCommand cmd) {
      this.abstractCommandList.add(cmd);
   }

   @Override
   public String[] getAliases() {
      return this.aliases.toArray(new String[0]);
   }

   public AbstractCommand(String str, String str2) {
      this(null, str, str2);
   }
}
