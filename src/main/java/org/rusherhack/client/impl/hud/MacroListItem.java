package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.manager.Macro;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.feature.hud.ListHudElement;
import org.rusherhack.client.api.feature.hud.ListHudElement$ListItem;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;

public final class MacroListItem extends ListHudElement$ListItem {
   public final MacroListHud macroListHud;
   final Macro macro;

   @Override
   public double getHeight() {
      double height = super.getHeight();
      if ((Boolean)this.macroListHud.commands.getValue()) {
         IFontRenderer font = this.getFontRenderer();
         height += (font.getFontHeight() + 1.0) * this.macro.getCommands().size();
      }

      return height;
   }

   @Override
   public void render(RenderContext context, int n) {
      super.render(context, n);
      if ((Boolean)this.macroListHud.commands.getValue()) {
         IFontRenderer font;
         double d = (font = this.getFontRenderer()).getFontHeight() + 1.0;

         for (int i = 0; i < this.macro.getCommands().size(); ) {
            String str = this.macro.getCommands().get(i);
            MutableComponent component = Component.literal(i + 1 + ". " + str);
            font.drawString(component, 10.0, d, this.getColor(n));
            double d2 = font.getFontHeight();
            i++;
            d += d2 + 1.0;
         }
      }
   }

   @Override
   public boolean shouldRemove() {
      if (!this.macroListHud.shouldDisplayMacro(this.macro)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public Component getText() {
      IKey key;
      String str;
      if ((key = RusherHackClient.rusherHackClient.getBindManager().getBind(this.macro)) instanceof NullKey) {
         str = "unbound";
      } else {
         boolean flag = !(key instanceof KeyboardKey);

         str = key.getLabel(flag);
      }

      String str2 = str;
      return Component.literal(this.macro.getName() + " - " + str2);
   }

   @Override
   public double getWidth() {
      double width = super.getWidth();
      if ((Boolean)this.macroListHud.commands.getValue()) {
         IFontRenderer font = this.getFontRenderer();

         for (int i = 0; i < this.macro.getCommands().size(); i++) {
            String str = this.macro.getCommands().get(i);
            String str2 = i + 1 + ". " + str;
            double d;
            if ((d = font.getStringWidth(str2) + 10.0) > width) {
               width = d;
            }
         }
      }

      return width;
   }

   public MacroListItem(MacroListHud macroListHud2, ListHudElement listHudElement, Macro macro2) {
      super(macroListHud2, listHudElement);
      this.macroListHud = macroListHud2;
      this.macro = macro2;
   }
}
