package org.rusherhack.core.command.processing;

import java.util.function.Predicate;
import org.rusherhack.core.command.argument.parser.IArg;

public interface ICommandProcessor {
   void addArgumentParser(Class<?> cls, IArg<?> arg);

   IArg<?> getArgumentParser(Class<?> cls);

   void addArgumentParser(Predicate<Class<?>> predicate, IArg<?> arg);
}
