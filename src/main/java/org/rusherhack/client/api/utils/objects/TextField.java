package org.rusherhack.client.api.utils.objects;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.core.interfaces.ITypeable;

public final class TextField implements ITypeable {
   private int cursorPosition;
   private final int maxLength;
   private Predicate<Character> characterFilter;
   private boolean shiftDown;
   private int highlightPos;
   @Nullable
   private Consumer<String> consumer;
   private String displayText = "";

   public String getHighlighted() {
      int n = Math.min(this.cursorPosition, this.highlightPos);
      int n2 = Math.max(this.cursorPosition, this.highlightPos);
      return this.displayText.substring(n, n2);
   }

   public int getHighlightEndPos() {
      return Math.max(this.cursorPosition, this.highlightPos);
   }

   private void deleteByKeyEvent(KeyEvent keyEvent, int n) {
      if (keyEvent.hasControlDown()) {
         this.deleteWords(n);
      } else {
         this.deleteChars(n);
      }
   }

   public void setCursorPosition(int n) {
      this.cursorPosition = Mth.clamp(n, 0, this.displayText.length());
   }

   private int findWordBoundary(int n, int n2, boolean flag) {
      int n3 = this.displayText.length();
      int n4 = Mth.clamp(n2, 0, n3);

      int n5;
      for (int i = n5 = 0; i < Math.abs(n); i = ++n5) {
         if (n > 0) {
            i = n4;

            while (i < n3 && !Character.isWhitespace(this.displayText.charAt(n4))) {
               i = ++n4;
            }

            for (boolean flag2 = flag; flag2 && n4 < n3 && Character.isWhitespace(this.displayText.charAt(n4)); n4++) {
               flag2 = flag;
            }
         } else if (n < 0) {
            for (boolean flag3 = flag; flag3 && n4 > 0; n4--) {
               if (!Character.isWhitespace(this.displayText.charAt(n4 - 1))) {
                  break;
               }

               flag3 = flag;
            }

            for (int j = n4; j > 0; j = --n4) {
               if (Character.isWhitespace(this.displayText.charAt(n4 - 1))) {
                  break;
               }
            }
         }
      }

      return n4;
   }

   public void insertText(String str) {
      int n = Math.min(this.cursorPosition, this.highlightPos);
      int n2 = Math.max(this.cursorPosition, this.highlightPos);
      int n3 = this.maxLength - this.displayText.length() - (n - n2);
      String str2;
      int n4 = (str2 = this.filterString(str)).length();
      if (n3 < n4) {
         str2 = str2.substring(0, n3);
         n4 = n3;
      }

      this.displayText = new StringBuilder(this.displayText).replace(n, n2, str2).toString();
      this.setCursorPosition(n + n4);
      this.setHighlightPos(this.cursorPosition);
      this.notifyChanged(this.displayText);
   }

   public void deleteWords(int n) {
      if (!this.displayText.isEmpty()) {
         if (this.highlightPos != this.cursorPosition) {
            this.insertText("");
            return;
         }

         this.deleteChars(this.getWordPosition(n) - this.cursorPosition);
      }
   }

   public void moveCursor(int n) {
      this.moveCursorTo(this.offsetCursor(n));
   }

   public void setCharacterFilter(Predicate<Character> predicate) {
      this.characterFilter = predicate;
   }

   public int getCursorPosition() {
      return this.cursorPosition;
   }

   private String filterString(@NotNull String str) {
      StringBuilder sb = new StringBuilder();
      char[] chars;
      int n = (chars = str.toCharArray()).length;

      for (int i = 0; i < n; i++) {
         char ch;
         if (this.isAllowedChar(ch = chars[i])) {
            sb.append(ch);
         }
      }

      return sb.toString();
   }

   @Override
   public boolean charTyped(char ch) {
      if (this.isAllowedChar(ch)) {
         this.insertText(Character.toString(ch));
         return true;
      } else {
         return false;
      }
   }

   private int getWordPositionFrom(int n, int n2) {
      return this.findWordBoundary(n, n2, true);
   }

   private int offsetCursor(int n) {
      return Util.offsetByCodepoints(this.displayText, this.cursorPosition, n);
   }

   public int getWordPosition(int n) {
      return this.getWordPositionFrom(n, this.getCursorPosition());
   }

   private boolean isAllowedChar(char ch) {
      if (this.characterFilter != null && !this.characterFilter.test(ch)) {
         return false;
      }

      return true;
   }

   public void moveCursorToEnd() {
      this.moveCursorTo(this.displayText.length());
   }

   public void setHighlightPos(int n) {
      int n2 = this.displayText.length();
      this.highlightPos = Mth.clamp(n, 0, n2);
   }

   public void moveCursorToStart() {
      this.moveCursorTo(0);
   }

   public void reset() {
      this.displayText = "";
      this.cursorPosition = 0;
      this.highlightPos = 0;
   }

   public void deleteChars(int n) {
      if (!this.displayText.isEmpty()) {
         if (this.highlightPos != this.cursorPosition) {
            this.insertText("");
            return;
         }

         int n2;
         int n3 = Math.min(n2 = this.offsetCursor(n), this.cursorPosition);
         int n4 = Math.max(n2, this.cursorPosition);
         if (n3 != n4) {
            this.displayText = new StringBuilder(this.displayText).delete(n3, n4).toString();
            this.moveCursorTo(n3);
         }
      }
   }

   public TextField() {
      this(null);
   }

   public TextField(Consumer<String> consumer2) {
      this(consumer2, 128);
   }

   public void moveCursorTo(int n) {
      this.setCursorPosition(n);
      if (!this.shiftDown) {
         this.setHighlightPos(this.cursorPosition);
      }

      this.notifyChanged(this.displayText);
   }

   public String getDisplayText() {
      return this.displayText;
   }

   private void notifyChanged(String str) {
      if (this.consumer != null) {
         this.consumer.accept(str);
      }
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      KeyEvent keyEvent = new KeyEvent(n, n2, n3);
      this.shiftDown = keyEvent.hasShiftDown();
      if (keyEvent.isSelectAll()) {
         this.moveCursorToEnd();
         this.setHighlightPos(0);
         return true;
      }

      if (keyEvent.isCopy()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getHighlighted());
         return true;
      }

      if (keyEvent.isPaste()) {
         this.insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
         return true;
      }

      if (keyEvent.isCut()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getHighlighted());
         this.insertText("");
         return true;
      }

      switch (n) {
         case 259:
            this.shiftDown = false;
            this.deleteByKeyEvent(keyEvent, -1);
            this.shiftDown = keyEvent.hasShiftDown();
            return true;
         case 260:
         case 264:
         case 265:
         case 266:
         case 267:
         default:
            return false;
         case 261:
            this.shiftDown = false;
            this.deleteByKeyEvent(keyEvent, 1);
            this.shiftDown = keyEvent.hasShiftDown();
            return true;
         case 262:
            if (keyEvent.hasControlDown()) {
               this.moveCursorTo(this.getWordPosition(1));
            } else {
               this.moveCursor(1);
            }

            return true;
         case 263:
            if (keyEvent.hasControlDown()) {
               this.moveCursorTo(this.getWordPosition(-1));
            } else {
               this.moveCursor(-1);
            }

            return true;
         case 268:
            this.moveCursorToStart();
            return true;
         case 269:
            this.moveCursorToEnd();
            return true;
      }
   }

   public int getHighlightStartPos() {
      return Math.min(this.cursorPosition, this.highlightPos);
   }

   public void setConsumer(Consumer<String> consumer2) {
      this.consumer = consumer2;
   }

   public TextField(Consumer<String> consumer2, int n) {
      this.cursorPosition = 0;
      this.characterFilter = a -> {
         if (a != 167 && a >= ' ' && a != 127) {
            return true;
         } else {
            return false;
         }
      };
      this.consumer = consumer2;
      this.maxLength = n;
   }
}
