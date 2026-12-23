package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.module.client.ColorsModule;
import org.rusherhack.client.impl.util.enums.ExtraTabPingMode;
import org.rusherhack.client.impl.util.enums.ExtraTabSortMode;
import org.rusherhack.client.impl.module.client.Background;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.client.IMixinKeyMapping;
import org.rusherhack.client.api.events.client.input.EventKeyboard;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.impl.events.game.EventKeyMappingDown;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class ExtraTab extends ToggleableModule {
   public final NumberSetting<Integer> maxHeight = new NumberSetting<>("MaxHeight", "Change the maximum number of rows before creating a new column", 20, 5, 100);
   public final EnumSetting<ExtraTabSortMode> sorting = new EnumSetting<>("Sorting", ExtraTabSortMode.NORMAL);
   private static final Comparator<PlayerInfo> NAME_LENGTH_COMPARATOR = Comparator.comparing(
      a -> Globals.mc.font.width(Globals.mc.gui.getTabList().getNameForDisplay(a).getString())
   );
   public static ExtraTab INSTANCE;
   public final BooleanSetting enemies = new BooleanSetting("Enemies", true);
   private boolean tabToggled;
   public final ColorSetting names = new ColorSetting("Names", new Color(-1));
   public final BooleanSetting self = new BooleanSetting("Self", true);
   public final BooleanSetting enemies2 = new BooleanSetting("Enemies", true);
   public final BooleanSetting onlyShow = new BooleanSetting("OnlyShow", false);
   public final EnumSetting<ExtraTabPingMode> ping = new EnumSetting<>("Ping", ExtraTabPingMode.NORMAL);
   public final ColorSetting item = new ColorSetting("Item", new Color(553648127, true));
   public final BooleanSetting colors = new BooleanSetting("Colors", true);
   public final ColorSetting background = new ColorSetting("Background", new Color(Integer.MIN_VALUE, true));
   public final NumberSetting<Integer> players = new NumberSetting<>("Players", 180, 0, 500);
   public final BooleanSetting friends = new BooleanSetting("Friends", true);
   private final BooleanSetting toggle = new BooleanSetting("Toggle", false);
   private static final Comparator<PlayerInfo> PING_COMPARATOR = Comparator.comparing(PlayerInfo::getLatency);
   public final BooleanSetting friends2 = new BooleanSetting("Friends", true);
   public final ColorSetting colorSetting;

   public ExtraTab() {
      super("ExtraTab", "Modifications to the tablist", ModuleCategory.MISC);
      ColorSetting colorSetting2 = new ColorSetting("Color", Color.CYAN);
      this.colorSetting = colorSetting2.setRainbow(true);
      this.tabToggled = false;
      INSTANCE = this;
      this.self.addSubSettings(new Setting[]{this.colorSetting});
      this.onlyShow.addSubSettings(this.friends2, this.enemies2);
      this.colors.addSubSettings(this.background, this.item, this.names, this.self, this.friends, this.enemies);
      this.registerSettings(this.sorting, this.ping, this.onlyShow, this.players, this.maxHeight, this.toggle, this.colors);
   }

   public MutableComponent formatPlayerName(PlayerInfo playerInfo, MutableComponent component) {
      if (!(Boolean)this.colors.getValue()) {
         return component;
      } else {
         String str = playerInfo.getProfile().name();
         if ((Boolean)this.self.getValue() && str.equals(Globals.mc.player.getGameProfile().name())) {
            return Component.literal(component.getString()).withStyle(Style.EMPTY.withColor(this.colorSetting.getValueRGB()));
         } else if ((Boolean)this.friends.getValue() && RusherHackClient.rusherHackClient.getRelationManager().isFriend(str)) {
            return Component.literal(component.getString()).withStyle(Style.EMPTY.withColor(ColorsModule.INSTANCE.friends.getValueRGB()));
         } else if ((Boolean)this.enemies.getValue() && RusherHackClient.rusherHackClient.getRelationManager().isEnemy(str)) {
            return Component.literal(component.getString()).withStyle(Style.EMPTY.withColor(ColorsModule.INSTANCE.enemies.getValueRGB()));
         } else {
            return this.names.getValue().equals(Color.WHITE) ? component : component.withStyle(Style.EMPTY.withColor(this.names.getValueRGB()));
         }
      }
   }

   @Override
   public void onEnable() {
      this.tabToggled = false;
   }

   @Subscribe
   private void onKeyboard(EventKeyboard event) {
      if (!(Boolean)this.toggle.getValue()) {
         this.tabToggled = false;
      }

      int action = event.getAction();
      if (action == 1) {
         if (event.getKey() == ((IMixinKeyMapping)Globals.mc.options.keyPlayerList).getKey().getValue()) {
            boolean flag = !this.tabToggled;

            this.tabToggled = flag;
         }
      }
   }

   public List<PlayerInfo> sortAndFilterPlayers(List<PlayerInfo> list) {
      ArrayList list2 = new ArrayList(list);
      if (this.sorting.getValue().equals(ExtraTabSortMode.FRIENDS)) {
         ArrayList list3 = new ArrayList();

         for (PlayerInfo playerInfo : (Iterable<PlayerInfo>)list2) {
            if (RusherHackClient.rusherHackClient.getRelationManager().isFriend(playerInfo.getProfile().name())) {
               list3.add(playerInfo);
            }
         }

         list2.removeAll(list3);
         list2.addAll(0, list3);
      }

      if ((Boolean)this.onlyShow.getValue()) {
         list2.removeIf(a -> {
            String str = ((PlayerInfo)a).getProfile().name();
            if ((Boolean)this.friends2.getValue() && RusherHackClient.rusherHackClient.getRelationManager().isFriend(str)) {
               return false;
            } else if ((Boolean)this.enemies2.getValue() && RusherHackClient.rusherHackClient.getRelationManager().isEnemy(str)) {
               return false;
            } else if (!Globals.mc.player.getGameProfile().name().equalsIgnoreCase(str)) {
               return true;
            } else {
               return false;
            }
         });
      }

      ArrayList list4;
      switch ((ExtraTabSortMode)this.sorting.getValue()) {
         case PING:
            list2.sort(PING_COMPARATOR);
         default:
            list4 = list2;
            break;
         case LENGTH:
            list4 = list2;
            list2.sort(NAME_LENGTH_COMPARATOR);
      }

      return list4.subList(0, MathUtils.clamp(this.players.getValue(), 0, list2.size()));
   }

   @Subscribe
   private void onKeyMappingDown(EventKeyMappingDown event) {
      if (event.getKeyMapping().equals(Globals.mc.options.keyPlayerList) && (Boolean)this.toggle.getValue() && this.tabToggled) {
         event.setDown(true);
      }
   }
}