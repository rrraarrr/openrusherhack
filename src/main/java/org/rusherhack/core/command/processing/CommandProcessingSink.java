package org.rusherhack.core.command.processing;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.StringJoiner;
import java.util.function.Consumer;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandData$MethodData;
import org.rusherhack.core.command.CommandManager;
import org.rusherhack.core.command.exceptions.BadSyntaxException;
import org.rusherhack.core.command.exceptions.UnknownCommandException;

public final class CommandProcessingSink implements Consumer<String> {
   public StringBuilder inputBuffer;
   public final StringJoiner commandString;
   public LinkedHashMap<CommandData, HashSet<CommandProcessingSink$MethodProcessor>> candidates;
   public final CommandProcessor commandProcessor;
   public CommandData commandData = null;
   private CommandProcessingSink$MethodProcessor currentEntry;
   public final CommandManager commandManager;
   public ArrayList<String> arguments;

   public void accept(String str) {
      this.commandString.add(str);
      if (!this.inputBuffer.isEmpty()) {
         this.inputBuffer.append(" ");
      }

      this.inputBuffer.append(str);
      CommandData data = this.commandData == null
         ? this.commandManager.getCommandData(this.inputBuffer.toString())
         : this.commandData.findSubCommand(this.inputBuffer.toString());
      CommandData data2 = this.commandData;
      if (data != null) {
         this.inputBuffer = new StringBuilder();
         if (this.commandData == null) {
            this.arguments.clear();
         }

         this.commandData = data;
         this.candidates.put(data, new LinkedHashSet<>());
         Iterator it = data.getMethods().iterator();

         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            CommandData$MethodData methodData = (CommandData$MethodData)it.next();
            this.candidates.get(data).add(new CommandProcessingSink$MethodProcessor(this, data, methodData));
         }
      }

      if (data2 != null) {
         this.arguments.add(str);
      }
   }

   public CommandData getCommandData() {
      return this.commandData;
   }

   public String getCommandString() {
      return this.commandString.toString();
   }

   public CommandProcessingSink$MethodProcessor getCurrentEntry() {
      return this.currentEntry;
   }

   public List<String> getArguments() {
      return this.arguments;
   }

   @SuppressWarnings("unchecked")
   static <E extends Throwable> RuntimeException sneaky(Throwable t) throws E {
      throw (E)t;
   }

   public CommandProcessingSink$ProcessedCommand finish(boolean flag) {
      Object obj = null;
      if (this.commandData == null) {
         throw sneaky(new UnknownCommandException("Unknown command: " + this.inputBuffer.toString()));
      }

      CommandProcessingSink$MethodProcessor methodProcessor = null;
      int n = 0;
      Iterator it = this.candidates.keySet().iterator();

      Object obj2;
      label136:
      while (true) {
         if (it.hasNext()) {
            obj2 = it.next();

            label132:
            while (true) {
               CommandData data = (CommandData)obj2;
               Iterator it2 = this.candidates.get(data).iterator();

               while (true) {
                  int n2;
                  CommandProcessingSink$MethodProcessor methodProcessor2 = null;
                  label128:
                  while (true) {
                     boolean flag2 = it2.hasNext();

                     CommandProcessingSink$MethodProcessor methodProcessor3;
                     while (true) {
                        if (!flag2) {
                           continue label136;
                        }

                        methodProcessor3 = (CommandProcessingSink$MethodProcessor)it2.next();
                        this.currentEntry = methodProcessor3;
                        String[] strings = this.arguments.subList(methodProcessor3.baseDepth, this.arguments.size()).toArray(new String[0]);
                        byte b = 1;

                        label142: {
                           try {
                              methodProcessor3.process(strings);
                           } catch (Exception e) {
                              label143: {
                                 boolean flag3 = e instanceof BadSyntaxException;
                                 if (obj == null) {
                                    if (!flag3) {
                                       break label143;
                                    }

                                    flag3 = e.getMessage().contains("few");
                                 }

                                 if (obj == null) {
                                    if (!flag3) {
                                       break label143;
                                    }

                                    flag3 = false;
                                 }

                                 b = (byte)(flag3 ? 1 : 0);
                              }

                              obj2 = methodProcessor3;
                              break label142;
                           }

                           obj2 = methodProcessor3;
                           if (obj != null) {
                              continue label132;
                           }

                           if (obj != null) {
                              break label136;
                           }
                        }

                        int size = ((CommandProcessingSink$MethodProcessor)obj2).getParsedArguments().size();
                        int size2 = methodProcessor3.getMethodData().arguments().size();
                        int n3 = (obj == null) ? (size == size2 ? 1 : 0) : size;
                        n2 = methodProcessor3.baseDepth + methodProcessor3.getParsedArguments().size();
                        if (methodProcessor == null) {
                           break;
                        }

                        label122: {
                           label144: {
                              label145: {
                                 int n4 = b;
                                 if (obj == null) {
                                    if (b == 0) {
                                       if (!flag) {
                                          n4 = n2;
                                          break label145;
                                       }
                                    }

                                    n4 = n2;
                                 }

                                 if (obj != null) {
                                    break label122;
                                 }

                                 if (n4 >= n) {
                                    methodProcessor2 = methodProcessor3;
                                    break label128;
                                 }
                                 break label144;
                              }

                              if (obj != null) {
                                 break label122;
                              }

                              if (n2 > n) {
                                 break;
                              }
                           }

                           flag2 = n3 != 0;
                        }

                        if (obj == null) {
                           if (!flag2) {
                              continue label128;
                           }
                           break;
                        }
                     }

                     methodProcessor2 = methodProcessor3;
                     break;
                  }

                  methodProcessor = (CommandProcessingSink$MethodProcessor)methodProcessor2;
                  n = n2;
                  if (obj != null) {
                     break label132;
                  }
               }
            }
         }

         this.currentEntry = methodProcessor;
         obj2 = methodProcessor;
         break;
      }

      if (obj == null) {
         if (obj2 == null) {
            throw sneaky(new BadSyntaxException("Invalid syntax", this));
         }

         obj2 = methodProcessor;
      }

      if (obj == null) {
         if (((CommandProcessingSink$MethodProcessor)obj2).commandException != null) {
            throw sneaky(methodProcessor.commandException);
         }

         obj2 = methodProcessor;
      }

      return ((CommandProcessingSink$MethodProcessor)obj2).processed();
   }

   public CommandProcessingSink(CommandManager commandManager2, CommandProcessor commandProcessor2) {
      this.commandString = new StringJoiner(" ");
      this.inputBuffer = new StringBuilder();
      this.arguments = new ArrayList<>();
      this.candidates = new LinkedHashMap<>();
      this.commandManager = commandManager2;
      this.commandProcessor = commandProcessor2;
   }
}
