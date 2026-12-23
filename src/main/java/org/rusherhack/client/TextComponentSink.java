package org.rusherhack.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSink;

public final class TextComponentSink implements FormattedCharSink {
   public final List<StyledChar> styledCharList;
   private final int defaultColor;
   private StringBuilder stringBuilder;
   private TextColor textColor;
   private final StringBuilder stringBuilder2;

   public TextComponentSink(int n) {
      super();

      this.styledCharList = new ArrayList<>();
      this.textColor = null;
      this.stringBuilder = new StringBuilder();
      this.stringBuilder2 = new StringBuilder();
      this.defaultColor = n;
   }

   public String getText() {
      return this.stringBuilder2.toString();
   }

   public List<StyledChar> getStyledChars() {
      if (!this.stringBuilder.isEmpty()) {
         this.styledCharList.add(new StyledChar(this.stringBuilder.toString(), this.textColor == null ? this.defaultColor : this.textColor.getValue()));
      }

      return this.styledCharList;
   }

   @Override
   public boolean accept(int n, Style style, int n2) {
      char ch = (char)n2;
      TextColor textColor2;
      if ((textColor2 = style.getColor()) != this.textColor) {
         if (!this.stringBuilder.isEmpty()) {
            this.styledCharList.add(new StyledChar(this.stringBuilder.toString(), this.textColor == null ? this.defaultColor : this.textColor.getValue()));
            this.stringBuilder = new StringBuilder();
         }

         this.textColor = textColor2;
      }

      switch (n2) {
         case 9:
            this.stringBuilder.append("   ");
            this.stringBuilder2.append("   ");
            return true;
         case 13:
            return true;
         default:
            this.stringBuilder.append(ch);
            this.stringBuilder2.append(ch);
            return true;
      }
   }
}
