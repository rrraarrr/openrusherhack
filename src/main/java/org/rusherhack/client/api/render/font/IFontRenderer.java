package org.rusherhack.client.api.render.font;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.rusherhack.client.api.render.IScissorable;

public interface IFontRenderer extends IScissorable {
   double drawString(PoseStack poseStack, String str, double d, double d2, int n, boolean flag);

   default double drawWrappedText(FormattedText formattedText, double d, double d2, int n, boolean flag, double d3, double d4) {
      return this.drawWrappedText(null, formattedText, d, d2, n, flag, d3, d4);
   }

   double getFontHeight();

   default double drawString(FormattedCharSequence formattedCharSequence, double d, double d2, int n) {
      return this.drawString(null, formattedCharSequence, d, d2, n, this.getDefaultShadowState());
   }

   default double drawString(String str, double d, double d2, int n) {
      return this.drawString(null, str, d, d2, n, this.getDefaultShadowState());
   }

   double drawWrappedText(PoseStack poseStack, String str, double d, double d2, int n, boolean flag, double d3, double d4);

   void setDefaultShadowState(boolean flag);

   default String trimStringToWidth(String str, double d) {
      if (this.getStringWidth(str) <= d) {
         return str;
      }

      StringBuilder sb = new StringBuilder();

      for (int i = 0; i < str.length(); ) {
         char ch = str.charAt(i);
         if (this.getStringWidth(sb.toString() + ch) > d) {
            return sb.toString();
         }

         i++;
         sb.append(ch);
      }

      return sb.toString();
   }

   default double drawString(FormattedText formattedText, double d, double d2, int n) {
      return this.drawString(null, Language.getInstance().getVisualOrder(formattedText), d, d2, n, this.getDefaultShadowState());
   }

   double drawString(PoseStack poseStack, FormattedCharSequence formattedCharSequence, double d, double d2, int n, boolean flag);

   default double drawWrappedText(FormattedText formattedText, double d, double d2, int n, double d3, double d4) {
      return this.drawWrappedText(null, formattedText, d, d2, n, this.getDefaultShadowState(), d3, d4);
   }

   default List<String> splitString(String str, double d) {
      ArrayList list = new ArrayList();
      if (!str.contains("\n")) {
         String[] strings = str.split(" ");
         StringBuilder sb = new StringBuilder();
         int n = strings.length;

         for (int i = 0; i < n; ) {
            String str2 = strings[i];
            if (this.getStringWidth(sb + str2) > d) {
               list.add(sb.toString());
               sb = new StringBuilder();
            }

            StringBuilder sb2 = sb.append(str2);
            i++;
            sb2.append(" ");
         }

         list.add(sb.toString());
         return list;
      } else {
         String[] strings2;
         int n2 = (strings2 = str.split("\n")).length;

         for (int j = 0; j < n2; ) {
            String str3 = strings2[j];
            j++;
            list.addAll(this.splitString(str3, d));
         }

         return list;
      }
   }

   double getStringWidth(String str);

   default double drawWrappedText(String str, double d, double d2, int n, boolean flag, double d3, double d4) {
      return this.drawWrappedText(null, str, d, d2, n, flag, d3, d4);
   }

   double drawWrappedText(PoseStack poseStack, FormattedText formattedText, double d, double d2, int n, boolean flag, double d3, double d4);

   default double drawString(String str, double d, double d2, int n, boolean flag) {
      return this.drawString(null, str, d, d2, n, flag);
   }

   default double drawWrappedText(String str, double d, double d2, int n, double d3, double d4) {
      return this.drawWrappedText(null, str, d, d2, n, this.getDefaultShadowState(), d3, d4);
   }

   boolean getDefaultShadowState();

   void begin(GuiGraphics graphics);

   void end();

   default double drawString(FormattedText formattedText, double d, double d2, int n, boolean flag) {
      return this.drawString(null, Language.getInstance().getVisualOrder(formattedText), d, d2, n, flag);
   }

   default double drawString(FormattedCharSequence formattedCharSequence, double d, double d2, int n, boolean flag) {
      return this.drawString(null, formattedCharSequence, d, d2, n, flag);
   }

   boolean isBuilding();
}
