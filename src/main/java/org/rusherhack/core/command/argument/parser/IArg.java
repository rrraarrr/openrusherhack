package org.rusherhack.core.command.argument.parser;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public interface IArg<T> {
   List<String> EMPTY_SUGGESTIONS = new ArrayList<>();

   T parse(CommandProcessingSink sink, String str);

   default boolean captureRemaining() {
      return false;
   }

   default List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      return EMPTY_SUGGESTIONS;
   }
}
