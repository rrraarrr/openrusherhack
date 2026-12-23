package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.util.AntiAFKHelper;
import org.rusherhack.client.impl.util.enums.AntiAFKAction;
import org.rusherhack.client.impl.module.player.Swing;
import org.rusherhack.client.impl.module.render.Freecam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.KeyMapping;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventKeyMappingDown;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class AntiAFK extends ToggleableModule {
   private final BooleanSetting move = new BooleanSetting("Move", false);
   private final BooleanSetting sneak = new BooleanSetting("Sneak", false);
   private final BooleanSetting jump = new BooleanSetting("Jump", false);
   public static final List<KeyMapping> keyMappingList;
   private final BooleanSetting rotate = new BooleanSetting("Rotate", false);
   private final BooleanSetting baritone = new BooleanSetting("Baritone", false);
   private final BooleanSetting stats = new BooleanSetting("/stats", false);
   private final Timer timer = new Timer();
   private final BooleanSetting activityCheck = new BooleanSetting("ActivityCheck", false);
   private final BooleanSetting focusedCheck = new BooleanSetting("FocusedCheck", false);
   private final NumberSetting<Float> delay = new NumberSetting<>("Delay", 10.0F, 1.0F, 60.0F);
   private final Timer timer2 = new Timer();
   public static final Timer timer3 = new Timer();
   private final NumberSetting<Float> delay2 = new NumberSetting<>("Delay", 20.0F, 1.0F, 60.0F);
   private final BooleanSetting swing = new BooleanSetting("Swing", true);

   @Override
   public String getMetadata() {
      return String.format("%s SEC", new Object[]{this.timer.getTime()});
   }

   @Subscribe
   private void onKeyMappingDown(EventKeyMappingDown event) {
      if ((Boolean)this.activityCheck.getValue() && (!Freecam.freecam.isToggled() || Freecam.freecam.isControllingPlayer())) {
         if ((
               event.getKeyMapping().equals(Globals.mc.options.keyUp)
                  || event.getKeyMapping().equals(Globals.mc.options.keyDown)
                  || event.getKeyMapping().equals(Globals.mc.options.keyLeft)
                  || event.getKeyMapping().equals(Globals.mc.options.keyRight)
                  || event.getKeyMapping().equals(Globals.mc.options.keyJump)
                  || event.getKeyMapping().equals(Globals.mc.options.keyShift)
            )
            && event.isDown()) {
            this.timer2.reset();
            this.timer.reset();
         }
      }
   }

   private List<AntiAFKAction> getEnabledActions() {
      ArrayList list = new ArrayList();
      if ((Boolean)this.jump.getValue()) {
         list.add(AntiAFKAction.JUMP);
      }

      if ((Boolean)this.swing.getValue()) {
         list.add(AntiAFKAction.SWING);
      }

      if ((Boolean)this.rotate.getValue()) {
         list.add(AntiAFKAction.ROTATE);
      }

      if ((Boolean)this.sneak.getValue()) {
         list.add(AntiAFKAction.SNEAK);
      }

      if ((Boolean)this.move.getValue()) {
         list.add(AntiAFKAction.MOVE);
      }

      if ((Boolean)this.stats.getValue()) {
         list.add(AntiAFKAction.STATS);
      }

      if (RusherHackClient.BARITONE_LOADED && (Boolean)this.baritone.getValue()) {
         list.add(AntiAFKAction.BARITONE);
      }

      return list;
   }

   static {
      KeyMapping[] keyMappings = new KeyMapping[]{Globals.mc.options.keyUp, null, null, null};
      keyMappings[1] = Globals.mc.options.keyDown;
      keyMappings[2] = Globals.mc.options.keyLeft;
      keyMappings[3] = Globals.mc.options.keyRight;
      keyMappingList = Arrays.asList(keyMappings);
   }

   @Override
   public void onDisable() {
      if (RusherHackClient.BARITONE_LOADED && Globals.mc.level != null) {
         AntiAFKHelper.resetCorner();
      }
   }

   @Override
   public void onEnable() {
      this.timer.reset();
      timer3.reset();
      if (RusherHackClient.BARITONE_LOADED && Globals.mc.level != null) {
         AntiAFKHelper.onToggle();
      }
   }

   public AntiAFK() {
      super("AntiAFK", "Do things to prevent afk kick", ModuleCategory.MISC);
      this.activityCheck.addSubSettings(new Setting[]{this.delay});
      this.registerSettings(this.delay2, this.focusedCheck, this.activityCheck, this.jump, this.swing, this.rotate, this.sneak, this.move, this.stats);
      if (RusherHackClient.BARITONE_LOADED) {
         this.registerSettings(new Setting[]{this.baritone});
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.timer.passed(this.delay2.getValue() * 1000.0F)
         && (!(Boolean)this.focusedCheck.getValue() || !Globals.mc.isWindowActive())
         && (!(Boolean)this.activityCheck.getValue() || this.timer2.passed(this.delay.getValue() * 1000.0F))) {
         if ((Boolean)this.move.getValue() && timer3.passed(5000.0)) {
            Iterator it = keyMappingList.iterator();

            while (it.hasNext()) {
               KeyMapping keyMapping;
               if ((keyMapping = (KeyMapping)it.next()).isDown()) {
                  keyMapping.setDown(false);
               }
            }
         }

         List list;
         if (!(list = this.getEnabledActions()).isEmpty()) {
            AntiAFKAction antiAFKAction = (AntiAFKAction)list.get(new Random().nextInt(list.size()));
            antiAFKAction.action.run();
            this.timer.reset();
         }
      }
   }
}
