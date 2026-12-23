package org.rusherhack.client.impl.command.arg;

import java.awt.Font;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.rusherhack.client.impl.render.FontFileEntry;
import org.rusherhack.client.impl.render.FontLoader;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.processing.CommandProcessingSink;

public final class FontArg implements IArg<Font> {
   @Override
   public List<String> getSuggestions(CommandProcessingSink sink, CommandData$ArgumentData argumentData, String str) {
      ArrayList list = new ArrayList();
      Iterator it = FontLoader.getFontFiles().iterator();

      while (it.hasNext()) {
         FontFileEntry fontFileEntry;
         if ((fontFileEntry = (FontFileEntry)it.next()).getName().toLowerCase().contains(str.toLowerCase())) {
            list.add(fontFileEntry.getName());
         }
      }

      return list;
   }

   public Font parseFont(CommandProcessingSink sink, String str) {
      FontFileEntry fontFileEntry;
      if ((fontFileEntry = FontLoader.getFontFile(str)) == null) {
         throw new ArgumentException(String.format("Font \"%s\" not found", new Object[]{str}));
      } else {
         return fontFileEntry.getFont();
      }
   }
   public java.awt.Font parse(org.rusherhack.core.command.processing.CommandProcessingSink _a0, java.lang.String _a1) { return this.parseFont(_a0, _a1); }
}
