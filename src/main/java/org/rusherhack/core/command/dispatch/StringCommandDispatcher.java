package org.rusherhack.core.command.dispatch;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandManager;
import org.rusherhack.core.command.CommandUtils;
import org.rusherhack.core.command.ICommandSource;
import org.rusherhack.core.command.exceptions.CommandException;
import org.rusherhack.core.command.exceptions.DispatchException;
import org.rusherhack.core.command.exceptions.UnknownCommandException;
import org.rusherhack.core.command.exceptions.ValidationException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.command.processing.CommandProcessingSink$MethodProcessor;
import org.rusherhack.core.command.processing.CommandProcessingSink$ProcessedCommand;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.local.LocalAccess;

public final class StringCommandDispatcher implements ICommandDispatcher<String> {
   public final CommandManager commandManager;

   public String dispatch(ICommandSource commandSource, String str) {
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
            return (String)LocalAccess.invoke(method, data.getCommand(), map.values().toArray());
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

   public String execute(ICommandSource commandSource, String str) {
      long l = 81662648512371L;
      Object obj = null;

      try {
         return this.dispatch(commandSource, str);
      } catch (UnknownCommandException e) {
         return e.getMessage() + " (Type " + this.commandManager.getPrefix() + "help for a list of commands)";
      } catch (ValidationException e2) {
         return e2.getMessage();
      } catch (CommandException e3) {
         StringBuilder sb = new StringBuilder(e3.getMessage());
         CommandProcessingSink sink;
         CommandProcessingSink sink2 = sink = e3.getContext();
         if (obj == null) {
            if (sink2 == null) {
               return sb.toString();
            }

            sink2 = sink;
         }

         List list;
         int n;
         label85: {
            list = CommandUtils.processArguments(sink2.getCommandString(), false);
            CommandProcessingSink$MethodProcessor methodProcessor;
            CommandProcessingSink$MethodProcessor methodProcessor2 = methodProcessor = sink2.getCurrentEntry();
            if (obj == null) {
               if (methodProcessor2 == null) {
                  n = list.size();
                  break label85;
               }

               methodProcessor2 = methodProcessor;
            }

            int n2 = methodProcessor2.getBaseDepth() + methodProcessor.getParsedArguments().size();
            n = n2 + 1;
         }

         int n3 = n;
         sb.append("\n\nINPUT: ");
         int n4 = 0;
         int n5 = n4;
         boolean varPrintSyntax;

         while (true) {
            if (n5 > n3) {
               varPrintSyntax = e3.shouldPrintSyntax();
               break;
            }

            String str2 = "[missing argument]";

            int n6;
            label73: {
               try {
                  str2 = (String)list.get(n4);
               } catch (IndexOutOfBoundsException e4) {
                  n6 = n4;
                  break label73;
               }

               n6 = n4;
               if (obj != null) {
                  varPrintSyntax = n6 != 0;
                  break;
               }
            }

            label69: {
               if (n6 == n3) {
                  sb.append(" >>> ").append(str2).append(" <<< ");
                  if (obj == null) {
                     break label69;
                  }
               }

               sb.append(str2).append(" ");
            }

            n5 = ++n4;
         }

         if (varPrintSyntax) {
            sb.append("\n\n");
            sb.append("USAGE:    ");
            CommandData data = sink.getCommandData();
            List list2 = CommandUtils.generateSyntaxList(data, true, true);
            int n7 = 0;
            int n8 = n7;

            while (n8 < list2.size()) {
               String str3 = (String)list2.get(n7);
               if (obj != null) {
                  return str3;
               }

               n8 = n7;
               if (obj == null) {
                  if (n7 != 0) {
                     sb.append("\n\t\tOR:    ");
                  }

                  n7++;
                  sb.append(str3);
                  n8 = n7;
               }
            }
         }

         return sb.toString();
      } catch (Throwable e5) {
         long l2 = 5543275378782277839L ^ l;
         Object[] args = new Object[]{str, null};
         args[1] = e5.getMessage();
         String str4 = String.format("An error occurred while executing \"%s\" command: %s. Check console for more information.", args);
         ILogger logger = this.commandManager.getLogger();
         Object[] args2 = new Object[]{str, null};
         args2[1] = e5;
         logger.error("Error whilst executing {0}", args2);
         return str4;
      }
   }

   public StringCommandDispatcher(CommandManager commandManager2) {
      this.commandManager = commandManager2;
   }
}
