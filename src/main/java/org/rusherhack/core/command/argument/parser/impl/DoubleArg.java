package org.rusherhack.core.command.argument.parser.impl;

import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class DoubleArg implements IArg<Double> {
   public Double parse(CommandProcessingSink sink, String str) {
      try {
         return Double.parseDouble(str);
      } catch (Throwable e) {
         throw new ArgumentException("Invalid number");
      }
   }
}
