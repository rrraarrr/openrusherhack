package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.gui.component.AirPlaceHandler;
import org.rusherhack.client.impl.util.switchmap.AirPlaceSwitchMap;
import org.rusherhack.client.impl.module.player.Reach;

import java.awt.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.packet.IMixinServerboundUseItemOnPacket;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.impl.events.game.EventFovModifier;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class AirPlace extends ToggleableModule {
   public boolean pendingPlace;
   private final ColorSetting color = new ColorSetting("Color", ColorUtils.transparency(Color.WHITE, 50));
   public static AirPlace INSTANCE;
   private long lastPlaceTime;
   private BlockHitResult blockHitResult;
   private final BooleanSetting grim = new BooleanSetting("Grim", true);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private BlockHitResult fakeHitResult;
   private InteractionHand pendingHand;
   private static final long i = 100L;

   @Subscribe
   private void onFovModifier(EventFovModifier event) {
      if (Globals.mc.hitResult != null && Globals.mc.hitResult.getType() != Type.MISS) {
         if (this.fakeHitResult != null) {
            HitResult hit = Globals.mc.hitResult;
            BlockHitResult hit2;
            if (Globals.mc.hitResult instanceof BlockHitResult && (hit2 = (BlockHitResult)hit).getBlockPos().equals(this.fakeHitResult.getBlockPos())) {
               return;
            }
         }

         this.fakeHitResult = null;
      } else {
         this.fakeHitResult = null;
         this.blockHitResult = null;
         this.pendingHand = null;
         if (Globals.mc.player.getMainHandItem().getItem() instanceof BlockItem || Globals.mc.player.getOffhandItem().getItem() instanceof BlockItem) {
            double d = Reach.INSTANCE.isToggled() ? Reach.INSTANCE.blockReach.getValue().floatValue() : PlayerUtils.getBlockReach();
            float f = event.getFovModifier();
            Vec3 vec = Globals.mc.player.getEyePosition(f);
            Vec3 vec2 = Globals.mc.player.getViewVector(f);
            Vec3 vec3 = vec.add(vec2.x * d, vec2.y * d, vec2.z * d);
            BlockHitResult hit3;
            if ((hit3 = RaycastHelper.clipFiltered(
                     new ClipContext(vec3, vec, Block.OUTLINE, Fluid.ANY, Globals.mc.player), a -> Globals.mc.level.getBlockState(a).canBeReplaced()
                  ))
                  .getType()
               != Type.MISS) {
               Globals.mc.hitResult = this.fakeHitResult = hit3;
            }
         }
      }
   }

   public AirPlace() {
      super("AirPlace", "Place blocks in midair", ModuleCategory.WORLD);
      this.blockHitResult = null;
      this.pendingHand = null;
      this.lastPlaceTime = 0L;
      INSTANCE = this;
      this.render.addSubSettings(new Setting[]{this.color});
      this.registerSettings(this.grim, this.render);
      RusherHackAPI.getEventBus().subscribe(new AirPlaceHandler(this));
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue() && this.fakeHitResult != null) {
         if (Globals.mc.player.getMainHandItem().getItem() instanceof BlockItem || Globals.mc.player.getOffhandItem().getItem() instanceof BlockItem) {
            IRenderer3D renderer = event.getRenderer();
            renderer.begin(event.getMatrixStack());
            BlockPos pos = this.fakeHitResult.getBlockPos();
            renderer.drawBox(pos, false, true, this.color.getValueRGB());
            renderer.end();
         }
      }
   }

   public void markPendingPlace() {
      this.pendingPlace = true;
   }

   @Subscribe(stage = Stage.ALL)
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundUseItemOnPacket) {
         ServerboundUseItemOnPacket packet2;
         BlockHitResult hit = (packet2 = (ServerboundUseItemOnPacket)packet).getHitResult();
         if ((Boolean)this.grim.getValue()
            && this.blockHitResult != null
            && System.currentTimeMillis() - this.lastPlaceTime <= i
            && hit.getBlockPos().equals(this.blockHitResult.getBlockPos())
            && (
               Globals.mc.level.getBlockState(hit.getBlockPos().relative(hit.getDirection())).canBeReplaced()
                  || !RaycastHelper.isFaceVisible(hit.getBlockPos(), hit.getDirection())
            )) {
            switch (AirPlaceSwitchMap.ints[send.getStage().ordinal()]) {
               case 1:
                  Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
                  InteractionHand hand = packet2.getHand().equals(InteractionHand.MAIN_HAND) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                  ((IMixinServerboundUseItemOnPacket)packet2).setHand(hand);
                  return;
               case 2:
                  Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.SWAP_ITEM_WITH_OFFHAND, BlockPos.ZERO, Direction.DOWN));
                  this.blockHitResult = null;
                  this.pendingHand = null;
            }
         } else {
            this.pendingHand = null;
            this.blockHitResult = null;
         }
      }
   }

   public void recordPlace(InteractionHand hand, BlockHitResult hit, InteractionResult interactionResult) {
      if (interactionResult.equals(InteractionResult.SUCCESS)) {
         this.blockHitResult = hit;
         this.pendingHand = hand;
         this.lastPlaceTime = System.currentTimeMillis();
      }
   }
}
