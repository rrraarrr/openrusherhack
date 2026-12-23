package org.rusherhack.core.command;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.core.interfaces.INamed;

public final class CommandData implements INamed {
   private final String[] aliases;
   private final List<CommandData$MethodData> methods = new ArrayList<>();
   private CommandData commandData = null;
   private final List<CommandData> commandDataList = new ArrayList<>();
   private final AbstractCommand abstractCommand;
   private final String name;

   public List<CommandData> getSubCommands() {
      return this.commandDataList;
   }

   @Override
   public String getName() {
      return this.name;
   }

   public CommandData(AbstractCommand cmd) {
      this(cmd, cmd.getName().toLowerCase(), cmd.getAliases());
   }

   public List<CommandData$MethodData> getMethods() {
      return this.methods;
   }

   public void addMethod(Method method, List<CommandData$ArgumentData> list) {
      this.methods.add(new CommandData$MethodData(method, list));
      this.methods.sort(Comparator.comparingInt(a -> a.list().size()));
   }

   @Override
   public String[] getAliases() {
      return this.aliases;
   }

   public CommandData findSubCommand(String str) {
      Iterator it = this.commandDataList.iterator();

      while (it.hasNext()) {
         String[] strings;
         CommandData data;
         int n = (strings = (data = (CommandData)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return data;
            }
         }

         if (data.getName().equalsIgnoreCase(str)) {
            return data;
         }
      }

      return null;
   }

   public void setParent(CommandData data) {
      this.commandData = data;
   }

   public AbstractCommand getCommand() {
      return this.abstractCommand;
   }

   public CommandData(AbstractCommand cmd, String str, String... strings) {
      this.abstractCommand = cmd;
      this.name = str;
      this.aliases = strings;
   }

   public CommandData getParent() {
      return this.commandData;
   }
}
