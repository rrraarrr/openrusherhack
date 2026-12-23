package org.rusherhack.client.impl.module.misc;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.util.Tuple;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinAbstractSignEditScreen;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.screen.EventScreen$Initialize;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;

public final class ExtraSign extends ToggleableModule {
   private long screenOpenTime;
   private final BooleanSetting autoUpdate = new BooleanSetting("AutoUpdate", false).setVisibility(() -> !(Boolean)this.autoClose.getValue());
   private final BooleanSetting coloredSigns = new BooleanSetting("ColoredSigns", true);
   private final StringSetting line1 = new StringSetting("Line1", "buy rusherhack").setNameVisible(false);
   private final List<Tuple<ServerboundSignUpdatePacket, Long>> tupleList;
   private final BooleanSetting strict = new BooleanSetting("Strict", true);
   private final BooleanSetting autoSign = new BooleanSetting("AutoSign", false);
   private final StringSetting line3 = new StringSetting("Line3", "rusherhack.org").setNameVisible(false);
   private final StringSetting line4 = new StringSetting("Line4", "buy rusherhack").setNameVisible(false);
   private BooleanSetting autoClose = new BooleanSetting("AutoClose", false);
   private final StringSetting format = new StringSetting("Format", "MM-dd-yyyy").setNameVisible(false);
   private final BooleanSetting dateAppend = new BooleanSetting("DateAppend", true);
   private final StringSetting line2 = new StringSetting("Line2", "today at").setNameVisible(false);
   private final NumberSetting<Integer> line;

   private long calculateStrictDelay(String[] strings) {
      HashSet set = new HashSet(60);
      long l = 150L;
      int n = 0;
      int n2 = strings.length;

      for (int i = 0; i < n2; i++) {
         String str;
         String str2;
         if ((str = strings[i]) != null && !(str2 = str.trim().toLowerCase()).isEmpty()) {
            n++;
            set.clear();
            char[] chars;
            int n3 = (chars = str2.toCharArray()).length;

            for (int j = 0; j < n3; ) {
               set.add(chars[j++]);
            }

            l += 50L * set.size();
         }
      }

      if (n > 1) {
         l += 50L * n;
      }

      return l;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.strict.getValue() && !this.tupleList.isEmpty()) {
         Iterator it = this.tupleList.iterator();

         while (it.hasNext()) {
            Tuple tuple;
            ServerboundSignUpdatePacket packet = (ServerboundSignUpdatePacket)(tuple = (Tuple)it.next()).getA();
            if (System.currentTimeMillis() - (Long)tuple.getB() > this.calculateStrictDelay(packet.getLines())) {
               Globals.mc.player.connection.send(packet);
               it.remove();
            }
         }
      }
   }

   @Subscribe
   private void onScreenInitialize(EventScreen$Initialize initialize) {
      Screen screen;
      if ((screen = initialize.getScreen()) instanceof AbstractSignEditScreen) {
         AbstractSignEditScreen abstractSignEditScreen = (AbstractSignEditScreen)screen;
         if ((Boolean)this.autoSign.getValue()) {
            IMixinAbstractSignEditScreen abstractSignEditScreen2;
            (abstractSignEditScreen2 = (IMixinAbstractSignEditScreen)abstractSignEditScreen).getMessages()[0] = (String)this.line1.getValue();
            String[] strings = abstractSignEditScreen2.getMessages();
            strings[1] = (String)this.line2.getValue();
            abstractSignEditScreen2.getMessages()[2] = (String)this.line3.getValue();
            abstractSignEditScreen2.getMessages()[3] = (String)this.line4.getValue();
         }

         this.screenOpenTime = System.currentTimeMillis();
         if ((Boolean)this.autoClose.getValue()) {
            abstractSignEditScreen.onClose();
         }
      }
   }

   public ExtraSign() {
      super("ExtraSign", "Modifications to signs", ModuleCategory.MISC);
      Integer n = 4;
      this.line = new NumberSetting<>("Line", n, 1, 4).clampMin().clampMax();
      this.screenOpenTime = System.currentTimeMillis();
      this.tupleList = new ArrayList<>();
      this.autoSign.addSubSettings(this.line1, this.line2, this.line3, this.line4, this.autoUpdate, this.autoClose);
      this.dateAppend.addSubSettings(this.line, this.format);
      this.registerSettings(this.coloredSigns, this.autoSign, this.dateAppend, this.strict);
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      int n = 0;
      boolean flag = false;
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundSignUpdatePacket) {
         ServerboundSignUpdatePacket packet2 = (ServerboundSignUpdatePacket)packet;
         if (this.tupleList.stream().anyMatch(a -> {
            Tuple tuple = a;
            return ((ServerboundSignUpdatePacket)tuple.getA()).equals(packet2);
         })) {
            return;
         }

         int n2;
         if ((Boolean)this.autoSign.getValue() && (Boolean)this.autoUpdate.getValue()) {
            for (n2 = 0; n2 < packet2.getLines().length; n2++) {
               switch (n2) {
                  case 0:
                     this.line1.setValue(packet2.getLines()[n2]);
                     break;
                  case 1:
                     this.line2.setValue(packet2.getLines()[n2]);
                     break;
                  case 2:
                     this.line3.setValue(packet2.getLines()[n2]);
                     break;
                  case 3:
                     this.line4.setValue(packet2.getLines()[n2]);
               }
            }
         }

         ExtraSign extraSign;
         label72: {
            if ((Boolean)this.dateAppend.getValue()) {
               int value = this.line.getValue();
               int n3 = value - 1;
               label70:
               if (packet2.getLines()[n3].isEmpty()) {
                  try {
                     SimpleDateFormat simpleDateFormat = new SimpleDateFormat((String)this.format.getValue());
                     packet2.getLines()[n3] = simpleDateFormat.format(new Date());
                  } catch (Exception e) {
                     this.getLogger().error("Invalid date format: " + (String)this.format.getValue());
                     break label70;
                  }

                  extraSign = this;
                  break label72;
               }
            }

            extraSign = this;
         }

         n = (Boolean)extraSign.coloredSigns.getValue() ? 1 : 0;
         label56:
         if (!flag) {
            if (n != 0) {
               int n4;
               n = n4 = 0;

               while (n < packet2.getLines().length) {
                  String[] strings = packet2.getLines();
                  String[] strings2 = packet2.getLines();
                  int n5 = n4;
                  String str = strings2[n4].replaceAll("&", "§");
                  n4++;
                  strings[n5] = str;
                  n = n4;
                  if (flag) {
                     break label56;
                  }
               }
            }

            n = (Boolean)this.strict.getValue() ? 1 : 0;
         }

         if (!flag) {
            if (n == 0) {
               return;
            }

            long l;
            n = (l = System.currentTimeMillis() - this.screenOpenTime - this.calculateStrictDelay(packet2.getLines())) == 0L ? 0 : (l < 0L ? -1 : 1);
         }

         if (!flag && n < 0) {
            this.tupleList.add(new Tuple<>(packet2, this.screenOpenTime));
            send.setCancelled(true);
         }
      }
   }
}
