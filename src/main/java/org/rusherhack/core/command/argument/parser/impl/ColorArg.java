package org.rusherhack.core.command.argument.parser.impl;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.utils.ColorUtils;

public final class ColorArg implements IArg<Color> {

   public Color parse(CommandProcessingSink sink, String str) {
      Color color;
      if ((color = ColorUtils.parseColor(str)) == null) {
         throw new ArgumentException("Invalid color: " + str);
      } else {
         return color;
      }
   }

   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = ColorUtils.COLOR_MAP.keySet().iterator();

      while (it.hasNext()) {
         String[] strings = (String[])it.next();
         list.add(strings[0]);
      }

      return list;
   }
}
