package org.rusherhack.core.command.argument.parser.impl;

import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class IntegerArg implements IArg<Integer> {
   public Integer parse(CommandProcessingSink sink, String str) {
      try {
         return (int)Double.parseDouble(str);
      } catch (Throwable e) {
         throw new ArgumentException("Invalid number");
      }
   }
}
