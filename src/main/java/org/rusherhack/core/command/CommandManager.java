package org.rusherhack.core.command;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import org.rusherhack.client.impl.plugin.JarEntryHelper;
import org.rusherhack.core.command.annotations.CommandExecutor;
import org.rusherhack.core.command.annotations.CommandExecutor$Argument;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.rusherhack.core.command.dispatch.ICommandDispatcher;
import org.rusherhack.core.command.dispatch.StringCommandDispatcher;
import org.rusherhack.core.command.processing.CommandProcessor;
import org.rusherhack.core.interfaces.INamed;
import org.rusherhack.core.logging.ILogger;

public class CommandManager implements ICommandManager {
   public ICommandDispatcher<?> dispatcher;
   public final ILogger logger;
   private final Map<AbstractCommand, CommandData> abstractCommandMap = new HashMap<>();
   public final CommandProcessor commandProcessor;

   public CommandManager(CommandProcessor commandProcessor2, ICommandDispatcher<?> commandDispatcher, ILogger logger2) {
      this.logger = logger2;
      if (commandDispatcher == null) {
         commandDispatcher = new StringCommandDispatcher(this);
      }

      this.commandProcessor = commandProcessor2;
      this.dispatcher = commandDispatcher;
   }

   public CommandManager(CommandProcessor commandProcessor2, ILogger logger2) {
      this(commandProcessor2, null, logger2);
   }

   public CommandManager(ILogger logger2) {
      this(new CommandProcessor(), null, logger2);
   }

   @Override
   public String getPrefix() {
      return "";
   }

   public CommandProcessor getCommandProcessor() {
      return this.commandProcessor;
   }

   public List<AbstractCommand> getFeatures() {
      ArrayList list;
      (list = new ArrayList<>(this.abstractCommandMap.keySet())).sort(Comparator.comparing(INamed::getName));
      return list;
   }

   public ILogger getLogger() {
      return this.logger;
   }

   public CommandData createCommandData(AbstractCommand param1) {
CommandData data = new CommandData(param1);
List<Method> methods = new ArrayList<>();
for (Class<?> cls = param1.getClass(); cls != null; cls = cls.getSuperclass()) {
   methods.addAll(Arrays.asList(cls.getDeclaredMethods()));
}
for (Method m : methods) {
   if (!m.isAnnotationPresent(CommandExecutor.class)) continue;
   try {
      if (!m.canAccess(param1)) {
         m.setAccessible(true);
      }
      String[] subCmds = m.getAnnotation(CommandExecutor.class).subCommand();
      List<CommandData$ArgumentData> args = new ArrayList<>();
      if (m.isAnnotationPresent(CommandExecutor$Argument.class)) {
         CommandExecutor$Argument ann = m.getAnnotation(CommandExecutor$Argument.class);
         for (int i = 0; i < ann.value().length; i++) {
            String argName = ann.value()[i];
            Class<?> type = m.getParameterTypes()[i];
            boolean optional = false;
            if (type.isAssignableFrom(Optional.class)) {
               String tn = m.getGenericParameterTypes()[i].getTypeName().split("<")[1].split(">")[0];
               type = Class.forName(JarEntryHelper.a(tn));
               optional = true;
            }
            args.add(new CommandData$ArgumentData(i, argName, type, optional));
         }
      }
      if (subCmds.length > 0) {
         CommandData cur = data;
         String[] parts = subCmds[0].split(" ");
         for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            CommandData child = cur.findSubCommand(part);
            if (child == null) {
               String[] aliases = new String[subCmds.length];
               for (int j = 0; j < subCmds.length; j++) {
                  aliases[j] = subCmds[j].split(" ")[i];
               }
               child = new CommandData(param1, part, aliases);
               child.setParent(cur);
               cur.getSubCommands().add(child);
            }
            cur = child;
         }
         cur.addMethod(m, args);
      } else {
         data.addMethod(m, args);
      }
   } catch (Throwable t) {
      this.logger.error("Failed to register command " + param1.getName(), new Object[]{t});
   }
}
for (AbstractCommand sub : param1.getSubCommands()) {
   CommandData subData = this.createCommandData(sub);
   subData.setParent(data);
   data.getSubCommands().add(subData);
}
return data;
   }

   @Override
   public ICommandDispatcher<?> getDispatcher() {
      return this.dispatcher;
   }

   public void registerFeature(AbstractCommand cmd) {
      CommandData data = this.createCommandData(cmd);
      this.abstractCommandMap.put(cmd, data);
   }

   public CommandData getCommandData(AbstractCommand cmd) {
      return this.abstractCommandMap.get(cmd);
   }

   @Override
   public Optional<AbstractCommand> getFeature(String str) {
      Iterator it = this.abstractCommandMap.keySet().iterator();

      while (it.hasNext()) {
         String[] strings;
         AbstractCommand cmd;
         int n = (strings = (cmd = (AbstractCommand)it.next()).getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return Optional.of(cmd);
            }
         }
      }

      return Optional.empty();
   }

   public CommandData getCommandData(String str) {
      Iterator it = this.abstractCommandMap.values().iterator();

      while (it.hasNext()) {
         String[] strings;
         CommandData data;
         int n = (strings = (data = (CommandData)it.next()).getCommand().getAliases()).length;

         for (int i = 0; i < n; i++) {
            if (strings[i].equalsIgnoreCase(str)) {
               return data;
            }
         }
      }

      return null;
   }
}
