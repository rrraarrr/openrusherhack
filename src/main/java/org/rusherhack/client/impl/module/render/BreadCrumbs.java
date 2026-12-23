package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.BreadCrumbPoint;
import org.rusherhack.client.impl.command.BreadCrumbsCommand;

import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;

public final class BreadCrumbs extends ToggleableModule {
   private final BooleanSetting active = new BooleanSetting("Active", true);
   public static final File file = Configuration.CONFIG_DIRECTORY.resolve("breadcrumbs").toFile();
   private final ColorSetting color = new ColorSetting("Color", Color.CYAN);
   private final NumberSetting<Integer> limit = new NumberSetting<>("Limit", 500, 0, 5000);
   private final NumberSetting<Float> width = new NumberSetting<>("Width", 1.0F, 0.1F, 5.0F);
   public final List<BreadCrumbPoint> breadCrumbPointList;

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.limit.getValue() != 0) {
         if (this.breadCrumbPointList.size() > this.limit.getValue()) {
            this.breadCrumbPointList.remove(0);
         }
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      renderer.begin(event.getMatrixStack());
      renderer.setLineWidth(this.width.getValue());
      int n;
      int n2 = n = 0;

      while (true) {
         int size = this.breadCrumbPointList.size();
         if (n2 >= size - 1) {
            renderer.end();
            return;
         }

         if (n < this.limit.getValue() && this.breadCrumbPointList.get(n).B() == Globals.mc.player.level().dimension()) {
            if (this.breadCrumbPointList.get(n + 1).B() == Globals.mc.player.level().dimension()) {
               Vec3 vec = this.breadCrumbPointList.get(n).vec();
               Vec3 vec2 = this.breadCrumbPointList.get(n + 1).vec();
               renderer.drawLine(vec, vec2, this.color.getValueRGB());
            }
         }

         n2 = ++n;
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      if ((Boolean)this.active.getValue()) {
         double d;
         double d2;
         double d3;
         Packet packet;
         ServerboundMovePlayerPacket packet2;
         if ((packet = send.getPacket()) instanceof ServerboundMovePlayerPacket && (packet2 = (ServerboundMovePlayerPacket)packet).hasPosition()) {
            d = packet2.getX(Globals.mc.player.getX());
            d2 = packet2.getY(Globals.mc.player.getY());
            d3 = packet2.getZ(Globals.mc.player.getZ());
         } else {
            Packet packet3;
            if (!((packet3 = send.getPacket()) instanceof ServerboundMoveVehiclePacket)) {
               return;
            }

            ServerboundMoveVehiclePacket packet4 = (ServerboundMoveVehiclePacket)packet3;
            ServerboundMoveVehiclePacket packet5 = (ServerboundMoveVehiclePacket)packet3;
            d = ((ServerboundMoveVehiclePacket)packet3).position().x;
            d2 = packet4.position().y;
            d3 = packet5.position().z;
         }

         BreadCrumbPoint breadCrumbPoint = new BreadCrumbPoint(Globals.mc.player.level().dimension(), new Vec3(d, d2, d3));
         if (!this.breadCrumbPointList.contains(breadCrumbPoint)) {
            this.breadCrumbPointList.add(breadCrumbPoint);
         }
      }
   }

   public ModuleCommand createBreadCrumbsCommand() {
      return new BreadCrumbsCommand(this, this);
   }

   @Override
   public void onDisable() {
      this.breadCrumbPointList.clear();
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.breadCrumbPointList.clear();
   }

   public BreadCrumbs() {
      super("BreadCrumbs", "Draws a line behind you", ModuleCategory.RENDER);
      this.breadCrumbPointList = new ArrayList<>();
      this.registerSettings(this.active, this.width, this.limit, this.color);
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.createBreadCrumbsCommand(); }
}
