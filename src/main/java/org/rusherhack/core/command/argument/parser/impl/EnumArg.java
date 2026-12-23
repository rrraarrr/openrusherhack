package org.rusherhack.core.command.argument.parser.impl;

import java.util.ArrayList;
import java.util.List;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.utils.StringUtils;

public final class EnumArg<T extends Enum<T>> implements IArg<T> {
   public T parse(CommandProcessingSink sink, String str) {
      Class cls;
      if (!(cls = sink.getCurrentEntry().getMethodData().arguments().get(sink.getCurrentEntry().getParsedArguments().size()).type()).isEnum()) {
         throw new ArgumentException("Invalid enum type: " + cls.getSimpleName());
      }

      Enum[] enums;
      int n = (enums = (Enum[])cls.getEnumConstants()).length;

      for (int i = 0; i < n; i++) {
         Enum enumVal;
         String str2;
         if ((str2 = (enumVal = enums[i]).name()).equalsIgnoreCase(str) || StringUtils.toTitleCase(str2).equalsIgnoreCase(str)) {
            return (T)enumVal;
         }
      }

      throw new ArgumentException("Could not find enum constant: " + str);
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Class cls;
      if ((cls = argumentData.type()).isEnum()) {
         Enum[] enums;
         int n = (enums = (Enum[])cls.getEnumConstants()).length;

         for (int i = 0; i < n; ) {
            Enum enumVal = enums[i];
            i++;
            list.add(StringUtils.toTitleCase(enumVal.name()));
         }
      }

      return list;
   }
}
