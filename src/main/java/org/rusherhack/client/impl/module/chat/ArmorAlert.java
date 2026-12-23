package org.rusherhack.client.impl.module.chat;
import java.awt.Color;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class ArmorAlert extends ToggleableModule {
   private final NumberSetting<Integer> threshold;
   private final Set<Player> playerSet;
   private final BooleanSetting friends = new BooleanSetting("Friends", true);
   private final ColorSetting color = new ColorSetting("Color", Color.RED);
   private final BooleanSetting others = new BooleanSetting("Others", true);
   private final BooleanSetting noLongerLowAlert = new BooleanSetting("NoLongerLow Alert", false);
   private final BooleanSetting self = new BooleanSetting("Self", true);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final BooleanSetting clientside = new BooleanSetting("Clientside", true);
   private final BooleanSetting notification = new BooleanSetting("Notification", true);

   @Subscribe
   public void onUpdate(EventUpdate event) {
      ArmorAlert armorAlert = null;
      ArmorAlert armorAlert2 = null;
      this.playerSet.removeIf(a -> {
         Player player = a;
         Iterator it = WorldUtils.getEntities().iterator();

         while (it.hasNext()) {
            if (((Entity)it.next()).equals(player)) {
               return false;
            }
         }

         return true;
      });
      if ((Boolean)this.self.getValue()) {
         if (this.isArmorDamaged(Globals.mc.player) && !this.playerSet.contains(Globals.mc.player)) {
            ArmorAlert armorAlert3;
            label107: {
               if ((Boolean)this.notification.getValue()) {
                  if ((Boolean)this.clientside.getValue()) {
                     armorAlert3 = this;
                     this.sendNotification(NotificationType.WARNING, "Your armor durability is low!", this.self.hashCode());
                     break label107;
                  }

                  Globals.mc.player.connection.sendChat("My armor durability is low!");
               }

               armorAlert3 = this;
            }

            armorAlert3.playerSet.add(Globals.mc.player);
         }

         if (!this.isArmorDamaged(Globals.mc.player) && this.playerSet.contains(Globals.mc.player)) {
            ArmorAlert armorAlert4;
            label95: {
               if ((Boolean)this.notification.getValue() && (Boolean)this.noLongerLowAlert.getValue()) {
                  if ((Boolean)this.clientside.getValue()) {
                     armorAlert4 = this;
                     this.sendNotification(NotificationType.INFO, "Your armor durability is no longer low!", this.self.hashCode());
                     break label95;
                  }

                  Globals.mc.player.connection.sendChat("My armor durability is no longer low!");
               }

               armorAlert4 = this;
            }

            armorAlert4.playerSet.remove(Globals.mc.player);
         }
      }

      Iterator it2 = WorldUtils.getEntities().iterator();

      label88:
      while (true) {
         for (Iterator it3 = it2; it3.hasNext(); it3 = it2) {
            Entity entity;
            if (!((entity = (Entity)it2.next()) instanceof Player)) {
               continue label88;
            }

            Player player2;
            if (!(player2 = (Player)entity).equals(Globals.mc.player)) {
               if (this.isArmorDamaged(player2) && !this.playerSet.contains(player2)) {
                  if ((Boolean)this.friends.getValue() && RusherHackAPI.getRelationManager().isFriend(player2.getName().getString())) {
                     Globals.mc.player.connection.sendCommand("msg " + player2.getName().getString() + " Your armor durability is low!");
                  }

                  label81: {
                     if ((Boolean)this.notification.getValue() && (Boolean)this.others.getValue()) {
                        if ((Boolean)this.clientside.getValue()) {
                           this.sendNotification(NotificationType.WARNING, player2.getName().getString() + " has low armor durability!", player2.getName().hashCode());
                           armorAlert = this;
                           break label81;
                        }

                        Globals.mc.player.connection.sendChat(player2.getName().getString() + " has low armor durability!");
                     }

                     armorAlert = this;
                  }

                  this.playerSet.add(player2);
               }

               if (!this.isArmorDamaged(player2) && this.playerSet.contains(player2)) {
                  label73: {
                     if ((Boolean)this.notification.getValue() && (Boolean)this.others.getValue() && (Boolean)this.noLongerLowAlert.getValue()) {
                        if ((Boolean)this.clientside.getValue()) {
                           this.sendNotification(
                              NotificationType.INFO, player2.getName().getString() + " no longer has low armor durability!", player2.getName().hashCode()
                           );
                           armorAlert2 = this;
                           break label73;
                        }

                        Globals.mc.player.connection.sendChat(player2.getName().getString() + " no longer has low armor durability!");
                     }

                     armorAlert2 = this;
                  }

                  this.playerSet.remove(player2);
               }
               continue label88;
            }
         }

         return;
      }
   }

   private boolean isArmorDamaged(Player player) {
      Iterator it = PlayerUtils.getArmorStacks(player).iterator();

      label21:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ItemStack stack;
            if (!(stack = (ItemStack)it.next()).isEmpty()) {
               if (ItemUtils.getDurability(stack) * 100.0F < this.threshold.getValue().intValue()) {
                  break label21;
               }
               continue label21;
            }
         }

         return false;
      }

      return true;
   }

   @Subscribe
   public void onRender2D(EventRender2D event) {
      if ((Boolean)this.render.getValue()) {
         IFontRenderer font = RusherHackAPI.fonts().getHudFontRenderer();
         font.begin(event.getGraphics());
         double d = 0.0;

         for (Iterator it = this.playerSet.iterator(); it.hasNext(); d += font.getFontHeight() + 2.0) {
            String str = EntityUtils.getNameForEntity((Player)it.next()) + " has low durability";
            font.drawString(str, (float)(event.getGraphics().guiWidth() / 2.0F - font.getStringWidth(str) / 2.0), 20.0 + d, this.color.getValueRGB());
         }

         font.end();
      }
   }

   public ArmorAlert() {
      super("ArmorAlert", "Alerts you and other players when your or someone's armor durability is low", ModuleCategory.CHAT);
      Integer n = 10;
      this.threshold = new NumberSetting<>("Threshold%", n, 1, 100);
      this.playerSet = Collections.newSetFromMap(new WeakHashMap<>());
      this.render.addSubSettings(new Setting[]{this.color});
      this.notification.addSubSettings(new Setting[]{this.clientside});
      this.registerSettings(this.render, this.notification, this.self, this.others, this.friends, this.noLongerLowAlert, this.threshold);
   }
}
