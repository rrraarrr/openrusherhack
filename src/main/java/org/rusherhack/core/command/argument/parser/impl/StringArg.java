package org.rusherhack.core.command.argument.parser.impl;

import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class StringArg implements IArg<String> {
   public String parse(CommandProcessingSink sink, String str) {
      if (str == null) {
         throw new ArgumentException("Null string value");
      } else {
         return str;
      }
   }
}
