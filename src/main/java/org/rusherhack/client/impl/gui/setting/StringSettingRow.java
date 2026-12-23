package org.rusherhack.client.impl.gui.setting;
import org.rusherhack.client.impl.gui.panel.ClassicPanelItem;

import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.setting.StringSetting;

public final class StringSettingRow extends SettingRowBase<StringSetting> {
   private String inputBuffer;
   private boolean editing = false;

   @Override
   public String getValueText() {
      return this.editing ? "" : ((StringSetting)super.setting).getDisplayValue();
   }

   @Override
   public boolean charTyped(char ch) {
      if (this.editing) {
         this.inputBuffer = this.inputBuffer + ch;
         return true;
      } else {
         return super.charTyped(ch);
      }
   }

   @Override
   public boolean keyTyped(int n, int n2, int n3) {
      if (this.editing) {
         switch (n) {
            case 256:
            case 257:
               this.editing = false;
               this.applyInput();
               return true;
            case 258:
            default:
               return true;
            case 259:
               if (!this.inputBuffer.isEmpty()) {
                  String str = this.inputBuffer;
                  int n4 = this.inputBuffer.length();
                  this.inputBuffer = str.substring(0, n4 - 1);
               }

               return true;
         }
      } else {
         return super.keyTyped(n, n2, n3);
      }
   }

   public String getInputBuffer() {
      return this.inputBuffer;
   }

   @Override
   public boolean showValueText() {
      return false;
   }

   public StringSettingRow(PanelBase<?> panelBase, ClassicPanelItem classicPanelItem, StringSetting setting) {
      super(panelBase, classicPanelItem, setting);
      this.inputBuffer = "";
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      this.getPanel().getRenderer();
      this.getPanel().getFontRenderer();
      super.backgroundColor = this.getBackgroundColor(d, d2);
      super.render(context, d, d2);
   }

   public boolean isEditing() {
      return this.editing;
   }

   private void applyInput() {
      ((StringSetting)super.setting).setValue(this.inputBuffer);
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      StringSettingRow stringSettingRow;
      if (this.isHeaderHovered(d, d2)) {
         boolean flag = !this.editing;

         this.editing = flag;
         if (this.editing) {
            this.inputBuffer = (String)((StringSetting)super.setting).getValue();
            stringSettingRow = this;
         } else {
            stringSettingRow = this;
            this.applyInput();
         }
      } else {
         if (this.editing) {
            this.editing = false;
            this.applyInput();
         }

         stringSettingRow = this;
      }

      return super.mouseClicked(d, d2, n);
   }

   @Override
   public String getLabelText() {
      if (this.editing) {
         return this.inputBuffer + "_";
      } else {
         return ((StringSetting)super.setting).isNameVisible() ? ((StringSetting)super.setting).getDisplayName() : "";
      }
   }
}
