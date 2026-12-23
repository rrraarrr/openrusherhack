package org.rusherhack.core.command.processing;

import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import org.rusherhack.core.command.CommandManager;
import org.rusherhack.core.command.CommandUtils;
import org.rusherhack.core.command.argument.StringCapture;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.argument.parser.impl.BooleanArg;
import org.rusherhack.core.command.argument.parser.impl.ColorArg;
import org.rusherhack.core.command.argument.parser.impl.DoubleArg;
import org.rusherhack.core.command.argument.parser.impl.EnumArg;
import org.rusherhack.core.command.argument.parser.impl.IntegerArg;
import org.rusherhack.core.command.argument.parser.impl.StringArg;
import org.rusherhack.core.command.argument.parser.impl.StringCapturerArg;

public final class CommandProcessor implements ICommandProcessor {
   private final Map<Predicate<Class<?>>, IArg<?>> argumentParsers = new HashMap<>();

   public CommandProcessor() {
      this.addArgumentParser(Boolean.class, new BooleanArg());
      this.addArgumentParser(boolean.class, new BooleanArg());
      this.addArgumentParser(Double.class, new DoubleArg());
      this.addArgumentParser(double.class, new DoubleArg());
      this.addArgumentParser(Integer.class, new IntegerArg());
      this.addArgumentParser(int.class, new IntegerArg());
      this.addArgumentParser(String.class, new StringArg());
      this.addArgumentParser(Class::isEnum, new EnumArg());
      this.addArgumentParser(Color.class, new ColorArg());
      this.addArgumentParser(StringCapture.class, new StringCapturerArg());
   }

   @Override
   public void addArgumentParser(Predicate<Class<?>> predicate, IArg<?> arg) {
      this.argumentParsers.put(predicate, arg);
   }

   @Override
   public void addArgumentParser(Class<?> cls, IArg<?> arg) {
      this.argumentParsers.put(a -> {
         Class cls2 = a;
         Class cls3 = cls;
         return cls2.equals(cls3);
      }, arg);
   }

   public CommandProcessingSink processCommand(CommandManager commandManager, String str) {
      CommandProcessingSink sink = new CommandProcessingSink(commandManager, this);
      Iterator it = CommandUtils.processArguments(str, true).iterator();

      while (it.hasNext()) {
         String str2 = (String)it.next();
         sink.accept(str2);
      }

      return sink;
   }

   @Override
   public IArg<?> getArgumentParser(Class<?> cls) {
      Iterator it = this.argumentParsers.entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (((Predicate)(entry = (Entry)it.next()).getKey()).test(cls)) {
            return (IArg<?>)entry.getValue();
         }
      }

      return null;
   }
}
