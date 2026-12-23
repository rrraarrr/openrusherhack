package org.rusherhack.client.api.feature.hud;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public abstract class ListHudElement extends HudElement {
   public final ColorSetting color;
   public final EnumSetting<ListHudElement$ColorMode> colorMode;
   private double height;
   private List<String> stringList = new ArrayList<>();
   public List<ListHudElement$ListItem> members = new ArrayList<>();
   public final BooleanSetting animations;
   private int max = Integer.MAX_VALUE;
   private double width;
   private final boolean sortable;
   public final EnumSetting<ListHudElement$SortingMode> sortMode;

   @Override
   public double getHeight() {
      return !(this.height <= 0.0) || Globals.mc.player != null && Globals.mc.level != null ? this.height : this.getFontRenderer().getFontHeight() + 2.0;
   }

   public void setMax(int n) {
      this.max = n;
   }

   @Override
   public void tick() {
      Iterator it;
      Iterator it2 = it = this.members.iterator();

      while (it2.hasNext()) {
         ListHudElement$ListItem listItem = (ListHudElement$ListItem)it.next();
         it2 = it;
         listItem.tick();
      }

      this.members.removeIf(varItem -> ((ListHudElement$ListItem)varItem).shouldDelete());
      int n = 0;

      for (int i = n; i < this.members.size(); i = ++n) {
         if (n > this.max) {
            this.members.remove(n--);
         }
      }

      ArrayList list = new ArrayList();
      Iterator it3;
      it2 = it3 = this.members.iterator();

      while (it2.hasNext()) {
         ListHudElement$ListItem listItem2 = (ListHudElement$ListItem)it3.next();
         it2 = it3;
         list.add(listItem2.getCachedText().getString());
      }

      if (!list.equals(this.stringList)) {
         this.stringList = list;
         if (!this.shouldAutomaticallyResort()) {
            return;
         }

         this.resort();
      }
   }

   public ListHudElement(String str) {
      this(str, true);

   }

   public List<ListHudElement$ListItem> getMembers() {
      return this.members;
   }

   @Override
   public void renderContent(RenderContext context, double d, double d2) {
      if (this.members.isEmpty()) {
         if (Globals.mc.screen != null && Globals.mc.screen.equals(RusherHackAPI.getThemeManager().getHudEditorScreen())) {
            IFontRenderer font = this.getFontRenderer();
            double d3 = font.getStringWidth("(empty list)") + 2.0;
            double d4 = font.getFontHeight() + 2.0;
            font.drawString("(empty list)", 1.0, 1.0, this.color.getValueRGB());
            this.width = d3;
            this.height = d4;
         } else {
            this.height = 0.0;
         }
      } else {
         this.renderList(context);
      }
   }

   public ListHudElement(String str, boolean flag) {
      super(str);
      this.color = new ListHudElement$1(this, "Color", new Color(0, 100, 255)).setVisibility(() -> {
         if (!RusherHackAPI.getHudManager().isThemeColorSynced()) {
            return true;
         } else {
            return false;
         }
      }).setAlphaAllowed(false);
      this.colorMode = new EnumSetting<>("ColorMode", ListHudElement$ColorMode.DYNAMIC).setVisibility(this.color::isRainbow);
      this.sortMode = new EnumSetting<>("Sorting", ListHudElement$SortingMode.LEXICOGRAPHICAL).onChange(this::resort);
      this.animations = new BooleanSetting("Animations", true);
      this.sortable = flag;
      Setting[] settings = new Setting[]{this.color, null, null};
      settings[1] = this.animations;
      settings[2] = this.colorMode;
      this.registerSettings(settings);
      if (flag) {
         this.registerSettings(new Setting[]{this.sortMode});
      }
   }

   public boolean shouldAutomaticallyResort() {
      if (this.getComparator() != null) {
         return true;
      } else {
         return false;
      }
   }

   public void resort() {
      Comparator comparator;
      if ((comparator = this.getComparator()) != null) {
         this.members.sort(comparator);
      }
   }

   @Override
   public double getWidth() {
      return !(this.width <= 0.0) || Globals.mc.player != null && Globals.mc.level != null
         ? this.width
         : this.getFontRenderer().getStringWidth(this.getDisplayName());
   }

   public Comparator<? super ListHudElement$ListItem> getComparator() {
      return this.sortable ? this.sortMode.getValue().comparator : null;
   }

   public void add(ListHudElement$ListItem listItem) {
      this.members.add(listItem);
      listItem.tick();
      this.resort();
   }

   public void renderList(RenderContext context) {
      Matrix3x2fStack pose = context.pose();
      HudElement$Alignment alignment;
      boolean flag = !((alignment = this.getAlignment()) == null || !alignment.equals(HudElement$Alignment.BOTTOM_LEFT) && !alignment.equals(HudElement$Alignment.BOTTOM_RIGHT));

      double d = 1.0;
      double d2 = 1.0;
      double d3 = 0.0;

      for (int i = 0; i < this.members.size(); ) {
         ListHudElement$ListItem listItem;
         double d4;
         double d5;
         if ((d5 = (d4 = (listItem = this.members.get(i)).getWidth()) * (this.animations.getValue() ? listItem.getAnimation().get() : 1.0)) > d3) {
            d3 = d5;
         }

         if (alignment != null) {
            d = switch (ListHudElement$2.$SwitchMap$org$rusherhack$client$api$feature$hud$HudElement$Alignment[alignment.ordinal()]) {
               case 1, 2 -> -(d4 - d5) + 1.0;
               case 3, 4 -> this.getWidth() - d5 - 1.0;
               case 5 -> this.getWidth() / 2.0 - d5 / 2.0;
               default -> throw new MatchException(null, null);
            };
         }

         pose.pushMatrix();
         pose.translate((float)d, (float)(flag ? this.getHeight() - d2 - listItem.getHeight() : d2));
         listItem.render(context, i);
         pose.popMatrix();
         double height2 = listItem.getHeight();
         i++;
         d2 += height2 + 1.0;
      }

      double d6 = Math.max(d3, 10.0) + 2.0;
      double d7 = Math.max(Math.abs(d2), 10.0);
      this.width = d6;
      this.height = d7;
   }
}
