package org.rusherhack.core.command.processing;

import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Optional;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.CommandData$MethodData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.exceptions.BadSyntaxException;
import org.rusherhack.core.command.exceptions.CommandException;
import org.rusherhack.core.command.exceptions.UnknownArgumentTypeException;

public final class CommandProcessingSink$MethodProcessor {
   private final CommandData$MethodData methodData;
   public final CommandProcessingSink this$0;
   final int baseDepth;
   private final CommandData commandData;
   private final LinkedHashMap<CommandData$ArgumentData, Object> parsedArguments;
   CommandException commandException;

   public void process(String... strings) {
      Object obj = null;

      try {
         this.parsedArguments.clear();
         int n = 0;
         Iterator it = this.methodData.arguments().iterator();

         while (it.hasNext()) {
            if (!((CommandData$ArgumentData)it.next()).optional()) {
               n++;
            }
         }

         int n2 = 0;
         Iterator it2 = this.methodData.arguments().iterator();

         while (true) {
            if (!it2.hasNext()) {
               if (n2 < strings.length) {
                  Object[] args = new Object[]{strings.length + this.baseDepth, null};
                  args[1] = n + this.baseDepth;
                  throw new BadSyntaxException(String.format("Too many arguments (%s, expected %s)", args), this.this$0);
               }
               break;
            }

            CommandData$ArgumentData argumentData;
            CommandData$ArgumentData argumentData2 = argumentData = (CommandData$ArgumentData)it2.next();
            Class cls = argumentData2.type();
            boolean flag = argumentData2.optional();
            Object obj2 = null;

            try {
               label109: {
                  if (obj != null) {
                     break;
                  }

                  IArg arg;
                  IArg arg2 = arg = this.this$0.commandProcessor.getArgumentParser(cls);
                  if (obj == null) {
                     if (arg2 == null) {
                        throw new UnknownArgumentTypeException(String.format("Unknown argument type: \"%s\"", new Object[]{cls.getName()}));
                     }

                     arg2 = arg;
                  }

                  label71: {
                     boolean flag2 = arg2.captureRemaining();
                     if (obj == null) {
                        if (!flag2) {
                           break label71;
                        }
                     }

                     if (n2 < strings.length) {
                        int n3 = strings.length;
                        int n4 = n2;
                        String str = String.join(" ", Arrays.copyOfRange(strings, n4, n3));
                        obj2 = arg.parse(this.this$0, str);
                        n2 = strings.length;
                        break label109;
                     }
                  }

                  String str2 = strings[n2];
                  obj2 = arg.parse(this.this$0, str2);
                  n2++;
               }
            } catch (ArgumentException | IndexOutOfBoundsException e) {
               label116: {
                  boolean flag3 = flag;
                  label88:
                  if (obj == null) {
                     if (flag) {
                        flag3 = e instanceof ArgumentException;
                        if (obj == null) {
                           if (!flag3) {
                              break label116;
                           }
                        }

                        if (obj != null) {
                           break label88;
                        }

                        if (n2 < n) {
                           break label116;
                        }
                     }

                     if (obj != null) {
                        throw e;
                     }

                     flag3 = e instanceof IndexOutOfBoundsException;
                  }

                  if (flag3) {
                     Object[] args2 = new Object[]{strings.length + this.baseDepth, null};
                     args2[1] = n + this.baseDepth;
                     throw new BadSyntaxException(String.format("Too few arguments (%s, expected %s)", args2), this.this$0);
                  }

                  throw e;
               }
            }

            this.parsedArguments.put(argumentData, flag ? Optional.ofNullable(obj2) : obj2);
         }
      } catch (CommandException e2) {
         CommandException commandException2 = this.commandException = e2;
         e2.setContext(this.this$0);
         throw CommandProcessingSink.sneaky(commandException2);
      }
   }

   public CommandProcessingSink$MethodProcessor(CommandProcessingSink sink, CommandData data, CommandData$MethodData methodData2) {
      super();
      this.this$0 = sink;
      this.parsedArguments = new LinkedHashMap<>();
      this.commandException = null;
      this.commandData = data;
      this.methodData = methodData2;
      int n = 0;

      for (CommandData data2 = data; data2.getParent() != null; data2 = data2.getParent()) {
         n++;
      }

      this.baseDepth = n;
   }

   public LinkedHashMap<CommandData$ArgumentData, Object> getParsedArguments() {
      return this.parsedArguments;
   }

   public CommandProcessingSink$ProcessedCommand processed() {
      return new CommandProcessingSink$ProcessedCommand(this.commandData, this.methodData, this.parsedArguments);
   }

   public int getBaseDepth() {
      return this.baseDepth;
   }

   public CommandException getError() {
      return this.commandException;
   }

   public CommandData$MethodData getMethodData() {
      return this.methodData;
   }

   public CommandData getCommandData() {
      return this.commandData;
   }
}
