package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.LogoutSpotEntry;
import org.rusherhack.client.impl.util.switchmap.LogoutSpotsSwitchMap;
import org.rusherhack.client.impl.module.client.CustomFont;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.ChatFormatting;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPlayerConnection;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.MathUtils;

public final class LogoutSpots extends ToggleableModule {
   private final EnumSetting<LogoutSpotsMode> mode = new EnumSetting<>("Mode", LogoutSpotsMode.COORDS);
   private final Map<String, LogoutSpotEntry> stringMap;
   private final Object2LongMap<Player> recentLogouts;
   private final ColorSetting boxColor;
   private final BooleanSetting ghost = new BooleanSetting("Ghost", false);
   private final NumberSetting<Integer> opacity = new NumberSetting<>("Opacity", 20, 0, 100);
   private final BooleanSetting text = new BooleanSetting("Text", true);
   private final NumberSetting<Float> lineWidth = new NumberSetting<>("LineWidth", 2.0F, 1.0F, 5.0F);
   private final BooleanSetting delete = new BooleanSetting("Delete", true);
   private final BooleanSetting message = new BooleanSetting("Message", true);
   private final BooleanSetting box = new BooleanSetting("Box", true);
   private final ColorSetting color = new ColorSetting("Color", Color.WHITE).setAlphaAllowed(false);
   private final NumberSetting<Float> scale = new NumberSetting<>("Scale", 1.0F, 0.1F, 5.0F);
   private final BooleanSetting health = new BooleanSetting("Health", true);
   private final BooleanSetting time = new BooleanSetting("Time", true);
   private final BooleanSetting customFont = new BooleanSetting("CustomFont", true);
   public static LogoutSpots INSTANCE;
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private static final long j = 1050L;

   @Override
   public void onDisable() {
      this.stringMap.clear();
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && (Boolean)this.box.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         renderer.setLineWidth(this.lineWidth.getValue());
         Iterator it = this.stringMap.values().iterator();

         label28:
         while (true) {
            for (Iterator it2 = it; it2.hasNext(); it2 = it) {
               LogoutSpotEntry logoutSpotEntry;
               if ((logoutSpotEntry = (LogoutSpotEntry)it.next()).player().level().dimension() != Globals.mc.level.dimension()) {
                  continue label28;
               }

               if (!(RotationHelper.distanceToPlayer(logoutSpotEntry.vec()) > 200.0F)) {
                  if ((Boolean)this.box.getValue()) {
                     double d = logoutSpotEntry.vec().x - 0.3;
                     double d2 = logoutSpotEntry.vec().y;
                     double d3 = logoutSpotEntry.vec().z - 0.3;
                     renderer.drawBox(d, d2, d3, 0.6, 2.0, 0.6, false, true, this.boxColor.getValueRGB());
                  }
                  continue label28;
               }
            }

            renderer.end();
            return;
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.stringMap.clear();
   }

   public Map<String, LogoutSpotEntry> getSpots() {
      return this.stringMap;
   }

   public LogoutSpots() {
      super("LogoutSpots", "Highlights where players have logged out", ModuleCategory.RENDER);
      ColorSetting colorSetting = new ColorSetting("Color", Color.RED);
      this.boxColor = colorSetting.setThemeSync(true);
      this.stringMap = new ConcurrentHashMap<>();
      this.recentLogouts = new Object2LongOpenHashMap();
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "spots", () -> {
         LogoutSpots logoutSpots = this;
         HashMap map = new HashMap();
         logoutSpots.stringMap.forEach((a, b) -> {
            LogoutSpotEntry logoutSpotEntry = b;
            map.put(a, logoutSpotEntry.vec());
         });
         return map;
      });
      this.render.addSubSettings(this.box, this.text, this.delete);
      this.ghost.addSubSettings(new Setting[]{this.opacity});
      this.box.addSubSettings(this.boxColor, this.lineWidth);
      this.text.addSubSettings(this.scale, this.health, this.time, this.customFont, this.color);
      this.registerSettings(this.mode, this.message, this.render);
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.recentLogouts.object2LongEntrySet().removeIf(a -> {
         if (System.currentTimeMillis() - a.getLongValue() > j) {
            return true;
         } else {
            return false;
         }
      });
   }

   @Subscribe
   private void onRender2D(EventRender2D event) {
      if ((Boolean)this.text.getValue()) {
         Matrix3x2fStack pose = event.getMatrixStack();
         IRenderer2D renderer = RusherHackAPI.getRenderer2D();
         IFontRenderer font = this.customFont.getValue() ? RusherHackAPI.fonts().getCustomFontRenderer() : RusherHackAPI.fonts().getVanillaFontRenderer();
         renderer.begin(event.getGraphics(), font);
         Iterator it = this.stringMap.values().iterator();

         label46:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               LogoutSpotEntry logoutSpotEntry;
               if ((logoutSpotEntry = (LogoutSpotEntry)it.next()).player().level().dimension() != Globals.mc.level.dimension()) {
                  continue label46;
               }

               if (RotationHelper.distanceToPlayer(logoutSpotEntry.vec()) > 200.0F) {
                  it2 = it;
               } else {
                  Vec2 vec2;
                  if ((vec2 = RusherHackAPI.getRenderer3D().projectToScreen(logoutSpotEntry.vec().add(0.0, 2.3, 0.0))) == null) {
                     it2 = it;
                  } else {
                     double d = Globals.mc.gameRenderer.getMainCamera().position().distanceTo(logoutSpotEntry.vec());
                     double d2 = Math.max(this.scale.getValue().floatValue() / 1.5, this.scale.getValue().floatValue() / 1.5 * (8.0 / d));
                     pose.pushMatrix();
                     pose.translate(vec2.x, vec2.y);
                     pose.scale((float)d2, (float)d2);
                     String str = logoutSpotEntry.profile().name();
                     if ((Boolean)this.health.getValue()) {
                        double d3 = logoutSpotEntry.player().getHealth();
                        str = str + ", " + MathUtils.round(d3, 1) + "HP";
                     }

                     if ((Boolean)this.time.getValue()) {
                        str = str + ", " + TimeUnit.MILLISECONDS.toMinutes(System.currentTimeMillis() - logoutSpotEntry.time()) + "m ago";
                     }

                     IFontRenderer font2;
                     switch ((LogoutSpotsMode)this.mode.getValue()) {
                        case COORDS:
                           Object[] args = new Object[]{ChatFormatting.GRAY, null, null, null};
                           args[1] = logoutSpotEntry.vec().x;
                           args[2] = logoutSpotEntry.vec().y;
                           args[3] = logoutSpotEntry.vec().z;
                           str = str + String.format(" %s(%.1f, %.1f, %.1f)", args);
                           font2 = font;
                           break;
                        case DISTANCE:
                           Object[] args2 = new Object[]{ChatFormatting.GRAY, null};
                           args2[1] = RotationHelper.distanceToPlayer(logoutSpotEntry.vec());
                           str = str + String.format(" %s(%.1f meters)", args2);
                        default:
                           font2 = font;
                     }

                     font2.drawString(str, -(font.getStringWidth(str) / 2.0), 0.0, this.color.getValueRGB());
                     pose.popMatrix();
                     it2 = it;
                  }
               }
            }

            renderer.end();
            return;
         }
      }
   }

   @Subscribe
   private void onPlayerConnection(EventPlayerConnection event) {
      switch (LogoutSpotsSwitchMap.ints[event.getAction().ordinal()]) {
         case 1:
            Player player = null;
            ObjectIterator it = this.recentLogouts.keySet().iterator();

            Player player2;
            while (true) {
               if (it.hasNext()) {
                  Player player3;
                  if (!(player3 = (Player)it.next()).getName().getString().equals(event.getName())) {
                     continue;
                  }

                  player2 = player = player3;
                  break;
               }

               player2 = player;
               break;
            }

            if (player2 != null && !player.equals(Globals.mc.player)) {
               this.recentLogouts.removeLong(player);
               if ((Boolean)this.message.getValue()) {
                  this.sendNotification(NotificationType.INFO, event.getName() + " has logged out", this.hashCode() + event.getName().hashCode());
               }

               this.stringMap.put(event.getName(), new LogoutSpotEntry(player.getGameProfile(), player.position(), player, System.currentTimeMillis()));
               return;
            } else {
               return;
            }
         case 2:
            if (this.stringMap.containsKey(event.getName())) {
               if ((Boolean)this.message.getValue()) {
                  this.sendNotification(NotificationType.INFO, event.getName() + " has logged back in", this.hashCode() + event.getName().hashCode());
               }

               if ((Boolean)this.delete.getValue()) {
                  this.stringMap.remove(event.getName());
               }
            }
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      if ((Boolean)this.delete.getValue()) {
         this.stringMap.remove(add.getEntity().getName().getString());
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      if ((entity = remove.getEntity()) instanceof Player) {
         Player player = (Player)entity;
         this.recentLogouts.put(player, System.currentTimeMillis());
      }
   }
}
