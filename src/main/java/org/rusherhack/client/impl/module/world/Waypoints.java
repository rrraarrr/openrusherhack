package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.manager.ServerState;
import org.rusherhack.client.impl.command.WaypointsCommand;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.combat.AutoDisconnect;
import org.rusherhack.client.impl.module.misc.AutoReconnect;
import org.rusherhack.client.impl.module.render.Tracers;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class Waypoints extends ToggleableModule {
   private final BooleanSetting nametag = new BooleanSetting("Nametag", true);
   private final BooleanSetting autoDisconnect = new BooleanSetting("AutoDisconnect", false);
   private final BooleanSetting box = new BooleanSetting("Box", false);
   private final BooleanSetting customFont = new BooleanSetting("CustomFont", true);
   private final ColorSetting colorSetting;
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 20.0F, 0.0F, 100.0F);
   private final NumberSetting<Float> scale = new NumberSetting<>("Scale", 1.0F, 0.1F, 5.0F);
   private final BooleanSetting tracer = new BooleanSetting("Tracer", false);
   private final EnumSetting<WaypointsMode> mode = new EnumSetting<>("Mode", WaypointsMode.COORDS);
   private final BooleanSetting beam = new BooleanSetting("Beam", true);
   private final BooleanSetting vertical = new BooleanSetting("Vertical", true);

   private HashMap<Waypoint, Vec3> getVisibleWaypoints() {
      HashMap map = new HashMap();
      String str = ServerState.serverState.getServerIP();
      List list = RusherHackClient.rusherHackClient.getWaypointManager().getWaypointsForServer(str);
      Dimension dimension = Dimension.getLoaded();
      Iterator it = list.iterator();

      label45:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            Waypoint waypoint;
            if (!(waypoint = (Waypoint)it.next()).isEnabled()) {
               it2 = it;
            } else {
               if (dimension.isEnd() && !waypoint.getDimension().isEnd()) {
                  continue label45;
               }

               if (!dimension.isEnd() && waypoint.getDimension().isEnd()) {
                  it2 = it;
               } else {
                  Vec3 vec = waypoint.getPos();
                  HashMap map2;
                  if (waypoint.getDimension().isOverworld() && dimension.isNether()) {
                     vec = new Vec3(vec.x / 8.0, vec.y, vec.z / 8.0);
                     map2 = map;
                  } else {
                     if (waypoint.getDimension().isNether() && dimension.isOverworld()) {
                        vec = new Vec3(vec.x * 8.0, vec.y, vec.z * 8.0);
                     }

                     map2 = map;
                  }

                  map2.put(waypoint, vec);
                  it2 = it;
               }
            }
         }

         return map;
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      HashMap map;
      if (!(map = this.getVisibleWaypoints()).isEmpty()) {
         IRenderer3D renderer = event.getRenderer();
         int n = Globals.mc.options.renderDistance().get();
         renderer.begin(event.getMatrixStack());
         Iterator it = map.entrySet().iterator();

         while (it.hasNext()) {
            Entry entry;
            Waypoint waypoint = (Waypoint)(entry = (Entry)it.next()).getKey();
            Vec3 vec = (Vec3)entry.getValue();
            if ((Boolean)this.box.getValue()) {
               double d = vec.x - 0.3;
               double d2 = vec.z - 0.3;
               renderer.drawBox(d, vec.y, d2, 0.6, 2.0, 0.6, false, true, this.colorSetting.getValue().getRGB());
            }

            Vec3 vec2;
            double d3 = (vec2 = Globals.mc.gameRenderer.getMainCamera().position()).distanceTo(vec);
            double d4 = (n - n / 8.0F) * 16.0F;
            if (d3 > d4) {
               Vec3 vec3 = vec.subtract(vec2).normalize();
               vec = vec2.add(vec3.x * d4, vec3.y * d4, vec3.z * d4);
            }

            if ((Boolean)this.tracer.getValue()) {
               renderer.drawLine(Tracers.getCameraLookPoint(), vec, this.colorSetting.getValue().getRGB());
            }

            if ((Boolean)this.beam.getValue()) {
               double d5 = vec.x;
               double d6 = WorldUtils.getMinY();
               double d7 = vec.z;
               double height = Globals.mc.level.getHeight();
               Color color = ColorUtils.transparency(this.colorSetting.getValue(), 75);
               double d8 = d5 - 0.1;
               double d9 = d7 - 0.1;
               renderer.drawBox(d8, d6, d9, 0.2, height, 0.2, true, false, color.getRGB());
            }
         }

         renderer.end();
      }
   }

   @Subscribe
   private void onRender2D(EventRender2D event) {
      if ((Boolean)this.nametag.getValue()) {
         HashMap map;
         if (!(map = this.getVisibleWaypoints()).isEmpty()) {
            Matrix3x2fStack pose = event.getMatrixStack();
            IRenderer3D renderer = RusherHackAPI.getRenderer3D();
            IRenderer2D renderer2 = RusherHackAPI.getRenderer2D();
            IFontRenderer font = this.customFont.getValue() ? RusherHackAPI.fonts().getCustomFontRenderer() : RusherHackAPI.fonts().getVanillaFontRenderer();
            int n = Globals.mc.options.renderDistance().get();
            renderer2.begin(event.getGraphics(), font);
            Iterator it = map.entrySet().iterator();

            while (it.hasNext()) {
               Entry entry;
               Waypoint waypoint = (Waypoint)(entry = (Entry)it.next()).getKey();
               Vec3 vec;
               Vec3 vec2 = vec = (Vec3)entry.getValue();
               Vec3 vec3;
               double d = (vec3 = Globals.mc.gameRenderer.getMainCamera().position()).distanceTo(vec);
               double d2 = (n - n / 8.0F) * 16.0F;
               if (d > d2) {
                  Vec3 vec4 = vec.subtract(vec3).normalize();
                  vec2 = vec3.add(vec4.x * d2, vec4.y * d2, vec4.z * d2);
               }

               Vec2 vec22;
               if ((vec22 = renderer.projectToScreen(vec2)) == null) {
               } else {
                  double d3 = vec3.distanceTo(vec);
                  double d4 = Math.max(this.scale.getValue().floatValue() / 1.5, this.scale.getValue().floatValue() / 1.5 * (8.0 / d3));
                  pose.pushMatrix();
                  pose.translate(vec22.x, vec22.y);
                  pose.scale((float)d4, (float)d4);
                  ArrayList list = new ArrayList();
                  String str = this.vertical.getValue() ? "" : waypoint.getName() + " ";
                  Waypoints waypoints;
                  switch ((WaypointsMode)this.mode.getValue()) {
                     case COORDS:
                        Object[] args = new Object[]{ChatFormatting.GRAY, null, null, null};
                        args[1] = vec.x;
                        args[2] = vec.y;
                        args[3] = vec.z;
                        str = str + String.format("%s(%.1f, %.1f, %.1f)", args);
                        waypoints = this;
                        break;
                     case DISTANCE:
                        Object[] args2 = new Object[]{ChatFormatting.GRAY, null};
                        args2[1] = Globals.mc.player.position().distanceTo(vec);
                        str = str + String.format("%s(%.1f meters)", args2);
                     default:
                        waypoints = this;
                  }

                  if ((Boolean)waypoints.vertical.getValue()) {
                     list.add(waypoint.getName());
                  }

                  list.add(str);
                  double d5 = 0.0;
                  Iterator it2 = list.iterator();

                  for (Iterator it3 = it2; it3.hasNext(); d5 += font.getFontHeight()) {
                     String str2 = (String)it2.next();
                     it3 = it2;
                     double d6 = -(font.getStringWidth(str2) / 2.0);
                     int n2 = Color.WHITE.getRGB();
                     font.drawString(str2, d6, d5, n2, true);
                  }

                  pose.popMatrix();
               }
            }

            renderer2.end();
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if ((Boolean)this.autoDisconnect.getValue()) {
         String str = ServerState.serverState.getServerIP();
         List list = RusherHackClient.rusherHackClient.getWaypointManager().getWaypointsForServer(str);
         Dimension dimension = Dimension.getLoaded();
         Iterator it = list.iterator();

         label30:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               Waypoint waypoint;
               if (!(waypoint = (Waypoint)it.next()).isEnabled()) {
                  it2 = it;
               } else {
                  if (waypoint.getDimension() == dimension) {
                     if (RotationHelper.distanceToPlayer(new Vec3(waypoint.getPos().x, Globals.mc.player.getY(), waypoint.getPos().z)) <= this.range.getValue()) {
                        if ((Boolean)AutoDisconnect.INSTANCE.stopAutoRC.getValue()) {
                           AutoReconnect.INSTANCE.setToggled(false);
                        }

                        Globals.mc.player.connection.getConnection().disconnect(Component.literal("[rusherhack] Disconnected from Waypoints Range"));
                        this.autoDisconnect.setValue(false);
                        return;
                     }
                     continue label30;
                  }

                  it2 = it;
               }
            }

            return;
         }
      }
   }

   public Waypoints() {
      super("Waypoints", "Save points in the world and view them", ModuleCategory.WORLD);
      ColorSetting colorSetting2 = new ColorSetting("Color", Color.CYAN);
      this.colorSetting = colorSetting2.setThemeSync(true);
      this.nametag.addSubSettings(this.customFont, this.vertical, this.scale);
      this.autoDisconnect.addSubSettings(new Setting[]{this.range});
      this.registerSettings(this.mode, this.nametag, this.beam, this.box, this.tracer, this.autoDisconnect, this.colorSetting);
   }

   public ModuleCommand createWaypointsCommand() {
      return new WaypointsCommand(this, this);
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createWaypointsCommand(); }
}
