package org.rusherhack.core.command.argument.parser.impl;

import org.rusherhack.core.command.argument.StringCapture;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class StringCapturerArg implements IArg<StringCapture> {
   public StringCapture parse(CommandProcessingSink sink, String str) {
      return new StringCapture(str.trim());
   }

   @Override
   public boolean captureRemaining() {
      return true;
   }
}
