package org.rusherhack.client.impl.module.player;
import org.rusherhack.client.impl.manager.RelationManager;
import org.rusherhack.client.impl.util.switchmap.MiddleClickSwitchMap;
import java.awt.Color;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class MiddleClick extends ToggleableModule {
   private final BooleanSetting firework = new BooleanSetting("Firework", "Uses a firework rocket", false);
   private final BooleanSetting pearl = new BooleanSetting("Pearl", "Throws an Ender Pearl", false);
   private final BooleanSetting notification = new BooleanSetting("Notification", false);
   private final BooleanSetting friend = new BooleanSetting("Friend", "Adds the player you're looking at to the friends list", true);
   public static BlockHitResult blockHitResult = null;
   private final BooleanSetting entityNBT = new BooleanSetting("EntityNBT", "Prints entity data to chat", false);
   private final BooleanSetting blockCheck = new BooleanSetting("BlockCheck", "Don't use a firework if looking at a block", true);
   private final BooleanSetting booleanSetting;
   private final BooleanSetting blockNBT = new BooleanSetting("BlockNBT", "Prints block data to chat", false);

   @Subscribe
   private void onMouseKey(EventMouse$Key key) {
      if (key.getButton() == 2) {
         int action = key.getAction();
         if (action == 1) {
            Player player;
            if ((Boolean)this.friend.getValue() && (player = this.getLookedAtPlayer()) != null) {
               String name = player.getName().getString();
               RelationManager relationManager;
               if ((relationManager = RusherHackClient.rusherHackClient.getRelationManager()).isFriend(name)) {
                  relationManager.removeFriend(name);
                  if ((Boolean)this.notification.getValue()) {
                     this.sendNotification(NotificationType.INFO, "Removed " + name + " from your friends list");
                  }
               } else {
                  relationManager.addFriend(name);
                  if ((Boolean)this.notification.getValue()) {
                     this.sendNotification(NotificationType.INFO, "Added " + name + " to your friends list");
                  }
               }
            }

            if (Globals.mc.hitResult != null) {
               switch (MiddleClickSwitchMap.ints[Globals.mc.hitResult.getType().ordinal()]) {
                  case 1:
                     Entity entity = ((EntityHitResult)Globals.mc.hitResult).getEntity();
                     if ((Boolean)this.entityNBT.getValue()) {
                        TagValueOutput tagValueOutput = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
                        entity.saveWithoutId(tagValueOutput);
                        tagValueOutput.buildResult().asString().ifPresent(ChatUtils::print);
                        return;
                     }
                     break;
                  case 2:
                     if ((Boolean)this.booleanSetting.getValue()) {
                        BlockPos pos = ((BlockHitResult)Globals.mc.hitResult).getBlockPos();
                        blockHitResult = InteractionHelper.getInteractBlockHit(pos, true, true, PlayerUtils.getBlockReach());
                        return;
                     }

                     if ((Boolean)this.blockNBT.getValue()) {
                        BlockPos pos2 = ((BlockHitResult)Globals.mc.hitResult).getBlockPos();
                        BlockState state = Globals.mc.level.getBlockState(pos2);
                        ChatUtils.print(String.valueOf(state.getProperties()));
                        if (state.hasBlockEntity()) {
                           Globals.mc
                              .level
                              .getBlockEntity(pos2)
                              .saveWithFullMetadata(Globals.mc.level.registryAccess())
                              .asString()
                              .ifPresent(ChatUtils::print);
                        }

                        return;
                     }
               }
            }

            this.useMiddleClickItem();
            return;
         }
      }
   }

   private void useMiddleClickItem() {
      Item item = null;
      Item item2;
      if ((Boolean)this.pearl.getValue() && !Globals.mc.player.isFallFlying()) {
         item2 = item = Items.ENDER_PEARL;
      } else {
         if ((Boolean)this.firework.getValue()) {
            if ((Boolean)this.blockCheck.getValue() && Globals.mc.hitResult != null && Globals.mc.hitResult.getType() == Type.BLOCK) {
               return;
            }

            item = Items.FIREWORK_ROCKET;
         }

         item2 = item;
      }

      if (item2 != null) {
         if (Globals.mc.player.getMainHandItem().getItem().equals(item)) {
            Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.MAIN_HAND);
            Globals.mc.player.swing(InteractionHand.MAIN_HAND);
         } else if (Globals.mc.player.getOffhandItem().getItem().equals(item)) {
            Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.OFF_HAND);
            Globals.mc.player.swing(InteractionHand.OFF_HAND);
         } else {
            int n;
            if ((n = InventoryUtils.findItem(item, true, false)) == -1) {
               this.sendNotification(NotificationType.ERROR, "Cannot find item: " + item.getDescriptionId());
            } else {
               int n2 = InventoryUtils.invToHotbarSlot(n);
               if (n != n2) {
                  int n3 = InventoryUtils.getSelectedHotbarSlot();
                  InventoryUtils.setHotbarSlot(n2);
                  Globals.mc.gameMode.tick();
                  Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.MAIN_HAND);
                  Globals.mc.player.swing(InteractionHand.MAIN_HAND);
                  InventoryUtils.setHotbarSlot(n3);
               } else {
                  boolean flag = Globals.mc.player.inventoryMenu.getCarried().isEmpty();
                  InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
                  Globals.mc.gameMode.useItem(Globals.mc.player, InteractionHand.MAIN_HAND);
                  Globals.mc.player.swing(InteractionHand.MAIN_HAND);
                  InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
               }
            }
         }
      }
   }

   private Player getLookedAtPlayer() {
      Vec3 vec = Globals.mc.player.getEyePosition();
      Vec3 vec2 = Globals.mc.player.getViewVector(1.0F).scale(100.0);
      Vec3 vec3 = vec.add(vec2);
      AABB box = Globals.mc.player.getBoundingBox().expandTowards(vec2).inflate(1.0, 1.0, 1.0);
      EntityHitResult hit;
      Entity entity;
      return (hit = ProjectileUtil.getEntityHitResult(Globals.mc.player, vec, vec3, box, a -> a instanceof Player, Mth.square(100.0))) != null
            && hit.getType() == Type.ENTITY
            && (entity = hit.getEntity()) instanceof Player
         ? (Player)entity
         : null;
   }

   public MiddleClick() {
      super("MiddleClick", "Actions for middle clicking", ModuleCategory.PLAYER);
      BooleanSetting setting = new BooleanSetting("BlockHitDebug", false);
      this.booleanSetting = setting.setHidden(true);
      this.firework.addSubSettings(new Setting[]{this.blockCheck});
      this.friend.addSubSettings(new Setting[]{this.notification});
      Setting[] settings = new Setting[6];
      settings[0] = this.friend;
      settings[1] = this.pearl;
      settings[2] = this.firework;
      settings[3] = this.entityNBT;
      settings[4] = this.blockNBT;
      settings[5] = this.booleanSetting;
      this.registerSettings(settings);
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.booleanSetting.getValue() && blockHitResult != null) {
         Vec3 vec = blockHitResult.getLocation();
         event.getRenderer().begin(event.getMatrixStack());
         IRenderer3D renderer = event.getRenderer();
         double d = vec.x - 0.1;
         double d2 = vec.y - 0.1;
         double d3 = vec.z - 0.1;
         renderer.drawBox(d, d2, d3, 0.2, 0.2, 0.2, true, true, Color.RED.getRGB());
         event.getRenderer().end();
      }
   }
}
