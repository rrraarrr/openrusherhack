package org.rusherhack.client.impl.module.movement;
import org.rusherhack.client.impl.gui.screen.ClickGuiScreen;
import org.rusherhack.client.impl.gui.screen.HudEditorScreen;
import org.rusherhack.client.impl.gui.screen.WindowsScreen;
import org.rusherhack.client.impl.module.client.Windows;
import org.rusherhack.client.impl.module.misc.PingSpoof;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.List;
import java.util.Queue;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.HashedStack;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Pos;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.ClickType;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinKeyMapping;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.EventContainerClose;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class InventoryMove extends ToggleableModule {
   private final BooleanSetting hudEditor = new BooleanSetting("HudEditor", true);
   private final BooleanSetting always = new BooleanSetting("Always", false);
   private final NullSetting screens = new NullSetting("Screens");
   private final Queue<ServerboundContainerClickPacket> serverboundContainerClickPacketQueue;
   private final BooleanSetting containers = new BooleanSetting("Containers", true);
   private final BooleanSetting windows = new BooleanSetting("Windows", false);
   private long lastLookTime;
   private final BooleanSetting look = new BooleanSetting("Look", true);
   private final BooleanSetting escapeMenu = new BooleanSetting("EscapeMenu", true);
   public static InventoryMove INSTANCE;
   private final NumberSetting<Float> speed = new NumberSetting<>("Speed", 8.0F, 1.0F, 20.0F);
   private final EnumSetting<InventoryMoveMode> mode = new EnumSetting<>("Mode", InventoryMoveMode.NEW_GRIM);
   private final BooleanSetting clickGui = new BooleanSetting("ClickGui", true);
   public static final List<KeyMapping> keyMappingList = List.of(
      Globals.mc.options.keyUp,
      Globals.mc.options.keyDown,
      Globals.mc.options.keyLeft,
      Globals.mc.options.keyRight,
      Globals.mc.options.keyJump,
      Globals.mc.options.keySprint
   );
   private final BooleanSetting others = new BooleanSetting("Others", false);

   @Subscribe
   private void onContainerClickPacket(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundContainerClickPacket) {
         ServerboundContainerClickPacket packet2 = (ServerboundContainerClickPacket)packet;
         switch ((InventoryMoveMode)this.mode.getValue()) {
            case NEW_GRIM:
               if (!this.shouldDelayClick(packet2)) {
                  this.flushClickQueue();
                  return;
               }

               this.serverboundContainerClickPacketQueue.add(packet2);
               send.setCancelled(true);
               return;
            case NCP:
               boolean flag;
               if (Globals.mc.player.isSprinting() && RusherHackAPI.getServerState().isPlayerSprinting()) {
                  flag = true;
               } else {
                  flag = false;
               }

               boolean flag2 = flag;
               if (flag2) {
                  Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.STOP_SPRINTING));
               }

               if (Globals.mc.player.onGround()) {
                  Globals.mc
                     .player
                     .connection
                     .send(
                        new Pos(
                           Globals.mc.player.getX(), Globals.mc.player.getY() + 0.1, Globals.mc.player.getZ(), false, Globals.mc.player.horizontalCollision
                        )
                     );
               }

               PingSpoof.sendPacketImmediate(packet2);
               if (flag2) {
                  Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.START_SPRINTING));
               }

               send.setCancelled(true);
         }
      }
   }

   private boolean shouldDelayClick(ServerboundContainerClickPacket packet) {
      if (packet.slotNum() < 0) {
         return false;
      }

      if (packet.clickType() != ClickType.PICKUP) {
         return false;
      }

      if (packet.carriedItem().equals(HashedStack.EMPTY)) {
         return false;
      }

      byte b = packet.buttonNum();
      if (b == 1 && Globals.mc.player.containerMenu.getSlot(packet.slotNum()).getItem().is(ItemTags.BUNDLES)) {
         return false;
      }

      return true;
   }

   public InventoryMove() {
      super("InventoryMove", "Move and look around while in an inventory screen", ModuleCategory.MOVEMENT);
      this.serverboundContainerClickPacketQueue = new ArrayDeque<>();
      this.lastLookTime = System.currentTimeMillis();
      INSTANCE = this;
      this.screens.addSubSettings(this.containers, this.clickGui, this.hudEditor, this.windows, this.escapeMenu, this.others);
      this.look.addSubSettings(this.always, this.speed);
      this.registerSettings(this.mode, this.look, this.screens);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      label37:
      if ((Boolean)this.look.getValue()) {
         if (!(Boolean)this.always.getValue()) {
            if (!this.canMoveInCurrentScreen(true)) {
               break label37;
            }
         }

         Window window = Globals.mc.getWindow();
         double d = 0.0;
         double d2 = 0.0;
         if (InputConstants.isKeyDown(window, 265)) {
            d2 -= this.speed.getValue().floatValue();
         }

         if (InputConstants.isKeyDown(window, 264)) {
            d2 += this.speed.getValue().floatValue();
         }

         if (InputConstants.isKeyDown(window, 263)) {
            d -= this.speed.getValue().floatValue();
         }

         if (InputConstants.isKeyDown(window, 262)) {
            d += this.speed.getValue().floatValue();
         }

         if (d2 != 0.0 || d != 0.0) {
            float f = (float)(System.currentTimeMillis() - this.lastLookTime) / 1000.0F;
            Globals.mc.player.turn(d * 100.0 * f, d2 * 100.0 * f);
         }

         this.lastLookTime = System.currentTimeMillis();
         return;
      }

      this.lastLookTime = System.currentTimeMillis();
   }

   private void flushClickQueue() {
      for (InventoryMove inventoryMove = this; !inventoryMove.serverboundContainerClickPacketQueue.isEmpty(); inventoryMove = this) {
         PingSpoof.sendPacketImmediate(this.serverboundContainerClickPacketQueue.poll());
      }
   }

   public boolean canMoveInCurrentScreen(boolean flag) {
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen != null && !(screen instanceof ChatScreen)) {
         if (flag) {
            Iterator it = screen.children().iterator();

            while (it.hasNext()) {
               GuiEventListener guiEventListener;
               if ((guiEventListener = (GuiEventListener)it.next()) instanceof EditBox && ((EditBox)guiEventListener).isFocused()) {
                  return false;
               }
            }

            if (ClickGuiScreen.handledKey) {
               return false;
            }
         }

         if (screen instanceof AbstractContainerScreen) {
            return (Boolean)this.containers.getValue();
         } else if (screen instanceof ClickGuiScreen) {
            return (Boolean)this.clickGui.getValue();
         } else if (screen instanceof HudEditorScreen) {
            return (Boolean)this.hudEditor.getValue();
         } else if (screen instanceof WindowsScreen) {
            return (Boolean)this.windows.getValue();
         } else {
            return screen instanceof PauseScreen ? (Boolean)this.escapeMenu.getValue() : (Boolean)this.others.getValue();
         }
      } else {
         return false;
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if (this.mode.getValue() == InventoryMoveMode.NEW_GRIM && (packet = receive.getPacket()) instanceof ClientboundContainerClosePacket) {
         ClientboundContainerClosePacket packet2 = (ClientboundContainerClosePacket)packet;
         if (!Globals.mc.player.isDeadOrDying() && packet2.getContainerId() == 0) {
            receive.setCancelled(true);
            Globals.mc.player.containerMenu.removed(Globals.mc.player);
         }
      }
   }

   public void onShouldHideCursor(CallbackInfoReturnable<Boolean> cir) {
      if ((Boolean)this.look.getValue()) {
         cir.setReturnValue(false);
         cir.cancel();
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if (this.canMoveInCurrentScreen(true)) {
         Iterator it = keyMappingList.iterator();

         while (it.hasNext()) {
            KeyMapping keyMapping;
            if ((keyMapping = (KeyMapping)it.next()).isUnbound()) {
            } else {
               Key key = ((IMixinKeyMapping)keyMapping).getKey();
               KeyMapping.set(key, InputConstants.isKeyDown(Globals.mc.getWindow(), key.getValue()));
            }
         }
      } else {
         Iterator it2 = keyMappingList.iterator();

         label29:
         while (true) {
            for (Iterator it3 = it2; it3.hasNext(); it3 = it2) {
               KeyMapping keyMapping2;
               if (!(keyMapping2 = (KeyMapping)it2.next()).isUnbound()) {
                  Key key2 = ((IMixinKeyMapping)keyMapping2).getKey();
                  if (!InputConstants.isKeyDown(Globals.mc.getWindow(), key2.getValue())) {
                     KeyMapping.set(key2, false);
                  }
                  continue label29;
               }
            }

            return;
         }
      }
   }

   @Subscribe
   private void onContainerClose(EventContainerClose event) {
      this.flushClickQueue();
   }
}
