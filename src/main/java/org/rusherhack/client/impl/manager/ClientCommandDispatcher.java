package org.rusherhack.client.impl.manager;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandManager;
import org.rusherhack.core.command.CommandUtils;
import org.rusherhack.core.command.ICommandSource;
import org.rusherhack.core.command.dispatch.ICommandDispatcher;
import org.rusherhack.core.command.exceptions.CommandException;
import org.rusherhack.core.command.exceptions.DispatchException;
import org.rusherhack.core.command.exceptions.UnknownCommandException;
import org.rusherhack.core.command.exceptions.ValidationException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.command.processing.CommandProcessingSink$MethodProcessor;
import org.rusherhack.core.command.processing.CommandProcessingSink$ProcessedCommand;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.local.LocalAccess;

public final class ClientCommandDispatcher implements ICommandDispatcher<Component> {
   private final CommandManager commandManager;
   public static final Style style = Style.EMPTY.withColor(ChatFormatting.RED);

   public Component dispatchInternal(ICommandSource commandSource, String str) {
      Object obj = null;
      if (str.isEmpty()) {
         throw new UnknownCommandException("Empty command");
      }

      CommandProcessingSink sink = this.commandManager.getCommandProcessor().processCommand(this.commandManager, str);
      if (!commandSource.validate(sink.getCommandData())) {
         throw new ValidationException("You do not have permission to execute this command");
      }

      CommandProcessingSink$ProcessedCommand processedCommand;
      if ((processedCommand = sink.finish(false)) == null) {
         throw new UnknownCommandException("Unknown command: " + str);
      }

      CommandData data = processedCommand.commandData();
      Method method = processedCommand.methodData().method();
      Map map = processedCommand.parsedArguments();

      try {
         if (method.getReturnType().isAssignableFrom(String.class)) {
            String str2;
            return (str2 = (String)LocalAccess.invoke(method, data.getCommand(), map.values().toArray())) == null ? null : Component.literal(str2);
         }

         if (method.getReturnType().isAssignableFrom(Component.class)) {
            return (Component)LocalAccess.invoke(method, data.getCommand(), map.values().toArray());
         }

         LocalAccess.invoke(method, data.getCommand(), map.values().toArray());
         return null;
      } catch (ReflectiveOperationException e) {
         Throwable t;
         Throwable t2 = t = e.getCause();
         if (obj == null) {
            if (!(t2 instanceof CommandException)) {
               throw new RuntimeException("Failed to dispatch command", e);
            }

            t2 = t;
         }

         throw (CommandException)t2;
      }
   }

   public Component executeInternal(ICommandSource commandSource, String str) {
      int n = 0;
      int n2 = 0;
      long l = 51650925020279L;
      Object obj = null;

      try {
         return this.dispatchInternal(commandSource, str);
      } catch (UnknownCommandException e) {
         return Component.literal(e.getMessage() + " (Type " + this.commandManager.getPrefix() + "help for a list of commands)");
      } catch (ValidationException e2) {
         return Component.literal(e2.getMessage()).withStyle(style);
      } catch (CommandException e3) {
         MutableComponent component = Component.empty().append(Component.literal(e3.getMessage()).withStyle(style));
         CommandProcessingSink sink;
         CommandProcessingSink sink2 = sink = e3.getContext();
         if (obj == null) {
            if (sink2 == null) {
               return component;
            }

            sink2 = sink;
         }

         List list;
         label108: {
            list = CommandUtils.processArguments(sink2.getCommandString(), false);
            CommandProcessingSink$MethodProcessor methodProcessor;
            CommandProcessingSink$MethodProcessor methodProcessor2 = methodProcessor = sink2.getCurrentEntry();
            if (obj == null) {
               if (methodProcessor2 == null) {
                  n = list.size();
                  break label108;
               }

               methodProcessor2 = methodProcessor;
            }

            int n3 = methodProcessor2.getBaseDepth() + methodProcessor.getParsedArguments().size();
            n = n3 + 1;
         }

         int n4 = n;
         component.append("\n\nINPUT: ");
         int n5 = 0;
         int n6 = n5;

         while (true) {
            if (n6 > n4) {
               n2 = e3.shouldPrintSyntax() ? 1 : 0;
               break;
            }

            String str2 = "[missing argument]";

            label96: {
               try {
                  str2 = (String)list.get(n5);
               } catch (IndexOutOfBoundsException e4) {
                  n2 = n5;
                  break label96;
               }

               n2 = n5;
               if (obj != null) {
                  break;
               }
            }

            label92: {
               if (n2 == n4) {
                  component.append(Component.literal(str2).withStyle(style)).append(" ");
                  if (obj == null) {
                     break label92;
                  }
               }

               component.append(str2).append(" ");
            }

            n6 = ++n5;
         }

         if (n2 != 0) {
            component.append("\n\n");
            component.append("USAGE:    ");
            CommandData data = sink.getCommandData();
            List<String> list2 = CommandUtils.generateSyntaxList(data, true, true, 1);
            StringJoiner joiner = new StringJoiner("\n");
            list2.forEach(joiner::add);
            long l2 = 5581685235078891008L ^ l;
            MutableComponent component2 = Component.literal("[click for full list]").withStyle(style.withClickEvent(new RunCommand("rusherhack.chat:" + joiner)));
            int size = list2.size();
            if (obj == null) {
               if (size > 12) {
                  size = 1;
               } else {
                  size = 0;
               }
            }

            int n7 = size;

            for (int i = 0; i < Math.min(list2.size(), 12); i++) {
               String str3 = (String)list2.get(i);
               int n8 = i;
               if (obj == null) {
                  if (i != 0) {
                     component.append("\n\t\tOR:    ");
                  }

                  n8 = n7;
               }

               label70: {
                  if (obj == null) {
                     if (n8 == 0) {
                        break label70;
                     }

                     n8 = i;
                  }

                  if (n8 == 11) {
                     component.append(component2);
                     if (obj == null) {
                        continue;
                     }
                  }
               }

               component.append(str3);
            }
         }

         return component;
      } catch (Throwable e5) {
         long l3 = 4266263901988725805L ^ l;
         Object[] args = new Object[]{str, null};
         args[1] = e5.getMessage();
         String str4 = String.format("An error occurred while executing \"%s\" command: %s. Check console for more information.", args);
         ILogger logger = this.commandManager.getLogger();
         Object[] args2 = new Object[]{str, null};
         args2[1] = e5;
         logger.error("Error whilst executing {0}", args2);
         return Component.literal(str4).withStyle(style);
      }
   }

   public ClientCommandDispatcher(CommandManager commandManager2) {
      this.commandManager = commandManager2;
   }
   public net.minecraft.network.chat.Component dispatch(org.rusherhack.core.command.ICommandSource _a0, java.lang.String _a1) { return this.dispatchInternal(_a0, _a1); }
   public net.minecraft.network.chat.Component execute(org.rusherhack.core.command.ICommandSource _a0, java.lang.String _a1) { return this.executeInternal(_a0, _a1); }
}
