package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.manager.Macro;
import it.unimi.dsi.fastutil.Pair;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.rusherhack.client.ProjectilePredictor;
import org.rusherhack.client.PredictedPath;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.entity.IMixinAbstractArrow;
import org.rusherhack.client.api.accessors.entity.IMixinLocalPlayer;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.impl.events.game.EventReleaseUseItem;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Timer;

public final class Quiver extends ToggleableModule {
   private final BooleanSetting others = new BooleanSetting("Others", false);
   private final BindSetting macro = new BindSetting("Macro", NullKey.INSTANCE).setVisibility(() -> !(Boolean)this.automatic.getValue());
   private final BooleanSetting self = new BooleanSetting("Self", true);
   private boolean shootingSelf;
   private InteractionHand interactionHand;
   private boolean drawingBow;
   private final Map<Player, Map<MobEffect, IntObjectPair<Timer>>> appliedEffects;
   private int prevHotbarSlot;
   private final BooleanSetting whileMoving = new BooleanSetting("WhileMoving", true);
   private IntObjectPair<ItemStack> savedArrowSlot;
   private final Timer timer = new Timer();
   private MobEffectInstance mobEffectInstance;
   private final BooleanSetting automatic = new BooleanSetting("Automatic", true);
   private final Map<Arrow, Pair<BlockPos, MobEffectInstance>> pendingArrows;
   private final NumberSetting<Integer> cooldown = new NumberSetting<>("Cooldown", 0, 0, 20);

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      Entity entity;
      if ((entity = remove.getEntity()) instanceof Arrow) {
         Arrow arrow = (Arrow)entity;
         if (this.pendingArrows.containsKey(arrow)) {
            Pair pair = this.pendingArrows.get(arrow);
            if (((IMixinAbstractArrow)arrow).rh_invokeIsInGround()) {
               if (((BlockPos)pair.left()).equals(PlayerUtils.getEyeBlockPos())) {
                  return;
               }

               this.pendingArrows.remove(arrow);
               return;
            }

            Vec3 vec = arrow.position();
            Vec3 vec2 = arrow.getDeltaMovement();
            EntityHitResult hit;
            Entity entity2;
            if ((
                     hit = ProjectileUtil.getEntityHitResult(
                        Globals.mc.level,
                        arrow,
                        vec,
                        vec.add(vec2),
                        arrow.getBoundingBox().expandTowards(vec2).inflate(1.0),
                        a -> a instanceof LivingEntity
                     )
                  )
                  != null
               && (entity2 = hit.getEntity()) instanceof RemotePlayer) {
               RemotePlayer remotePlayer = (RemotePlayer)entity2;
               Map map = this.appliedEffects.getOrDefault(remotePlayer, new HashMap<>());
               MobEffectInstance mobEffectInstance2 = (MobEffectInstance)pair.right();
               map.put(mobEffectInstance2.getEffect().value(), IntObjectPair.of(mobEffectInstance2.getDuration(), new Timer()));
               this.appliedEffects.put(remotePlayer, map);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      this.drawingBow = false;
      this.shootingSelf = false;
      this.interactionHand = null;
      this.prevHotbarSlot = -1;
      this.savedArrowSlot = null;
      this.mobEffectInstance = null;
      this.pendingArrows.clear();
      this.appliedEffects.clear();
   }

   public Quiver() {
      super("Quiver", "Shoots yourself with positive potion effects", ModuleCategory.COMBAT);
      this.pendingArrows = new HashMap<>();
      this.appliedEffects = new HashMap<>();
      this.prevHotbarSlot = -1;
      this.self.addSubSettings(this.cooldown, this.whileMoving, this.automatic, this.macro);
      this.registerSettings(this.self, this.others);
   }

   private boolean isBowReady(int n) {
      if (!Globals.mc.player.getUseItem().is(Items.BOW)) {
         return false;
      } else if (BowItem.getPowerForTime(Globals.mc.player.getTicksUsingItem() + n) >= 0.1) {
         return true;
      } else {
         return false;
      }
   }

   private void startDrawingBow(int n, InteractionHand hand) {
      Quiver quiver;
      if (hand == InteractionHand.MAIN_HAND) {
         if (this.prevHotbarSlot == -1) {
            this.prevHotbarSlot = InventoryUtils.getSelectedHotbarSlot();
         }

         InventoryUtils.setHotbarSlot(n);
         quiver = this;
      } else {
         quiver = this;
         this.prevHotbarSlot = -1;
      }

      quiver.drawingBow = true;
      this.interactionHand = hand;
      Globals.mc.options.keyUse.setDown(false);
      if (Globals.mc.player.getUseItem().isEmpty() || ((IMixinLocalPlayer)Globals.mc.player).getUsingItemHand() != hand) {
         InteractionResult interactionResult;
         if ((interactionResult = Globals.mc.gameMode.useItem(Globals.mc.player, hand)) instanceof Success) {
            if (((Success)interactionResult).swingSource() == SwingSource.CLIENT) {
               Globals.mc.player.swing(hand);
            }

            Globals.mc.gameRenderer.itemInHandRenderer.itemUsed(hand);
         }

         Globals.mc.player.startUsingItem(hand);
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      Entity entity;
      Arrow arrow;
      if ((entity = add.getEntity()) instanceof Arrow && (arrow = (Arrow)entity).getOwner() instanceof LocalPlayer && this.mobEffectInstance != null) {
         Map map = this.pendingArrows;
         BlockPos pos;
         Quiver quiver;
         if (PlayerUtils.getInput().hasHorizontalInput()) {
            pos = BlockPos.ZERO;
            quiver = this;
         } else {
            pos = PlayerUtils.getEyeBlockPos();
            quiver = this;
         }

         map.put(arrow, Pair.of(pos, quiver.mobEffectInstance));
         this.mobEffectInstance = null;
      }
   }

   @Override
   public void onDisable() {
      this.resetBowState();
   }

   private Player findTargetPlayer() {
      if ((Boolean)this.others.getValue() && Globals.mc.player.getUseItem().is(Items.BOW)) {
         LivingEntity living;
         if ((living = BowAimbot.INSTANCE.getTarget()) instanceof Player) {
            Player player;
            return player = (Player)living;
         }

         if (BowAimbot.INSTANCE.getTarget() != null) {
            return null;
         }

         PredictedPath predictedPath;
         HitResult hit;
         Entity entity;
         EntityHitResult hit2;
         if ((predictedPath = ProjectilePredictor.predictHeldItem(Globals.mc.player, false, 150)) != null
            && (hit = predictedPath.getHitResult()) instanceof EntityHitResult
            && (entity = (hit2 = (EntityHitResult)hit).getEntity()) instanceof Player) {
            return (Player)entity;
         }
      }

      return this.self.getValue() && Globals.mc.gameMode.getPlayerMode().isSurvival() ? Globals.mc.player : null;
   }

   @Subscribe
   private void onReleaseUseItem(EventReleaseUseItem event) {
      if (this.drawingBow && Globals.mc.player.getUseItem().is(Items.BOW)) {
         event.setCancelled(true);
      }
   }

   private boolean hasEffectOrPending(Player player, Holder<MobEffect> holder) {
      if (player instanceof LocalPlayer) {
         return Globals.mc.player.hasEffect(holder);
      }

      Map map;
      if ((map = this.appliedEffects.get(player)) != null && map.containsKey(holder.value())) {
         IntObjectPair intObjectPair = (IntObjectPair)map.get(holder.value());
         int n = intObjectPair.leftInt();
         if (!((Timer)intObjectPair.right()).ticksPassed(n)) {
            return true;
         }

         map.remove(holder.value());
         if (map.isEmpty()) {
            this.appliedEffects.remove(player);
         } else {
            this.appliedEffects.put(player, map);
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean prepareArrow(Player player) {
      this.pendingArrows.entrySet().removeIf(a -> {
         Entry entry = a;
         Arrow arrow = (Arrow)entry.getKey();
         BlockPos pos = (BlockPos)((Pair)entry.getValue()).left();
         if ((((IMixinAbstractArrow)arrow).rh_invokeIsInGround() || arrow.isRemoved()) && !pos.equals(PlayerUtils.getEyeBlockPos())) {
            return true;
         } else {
            return false;
         }
      });
      Predicate predicate = ((ProjectileWeaponItem)Items.BOW).getSupportedHeldProjectiles();
      Predicate predicate2 = ((ProjectileWeaponItem)Items.BOW).getAllSupportedProjectiles();
      int n = -999;
      if (predicate.test(Globals.mc.player.getOffhandItem())) {
         if (this.isValidArrow(Globals.mc.player.getOffhandItem(), player)) {
            return true;
         }

         n = 45;
      }

      if (predicate.test(Globals.mc.player.getMainHandItem())) {
         if (this.isValidArrow(Globals.mc.player.getMainHandItem(), player)) {
            if (n == -999) {
               return true;
            }

            if (this.savedArrowSlot == null) {
               this.savedArrowSlot = IntObjectPair.of(n, Globals.mc.player.inventoryMenu.getSlot(n).getItem());
            }

            InventoryUtils.swapSlots(n, InventoryUtils.getSelectedHotbarSlot());
            return true;
         }

         n = InventoryUtils.getSelectedHotbarSlot() + 36;
      }

      for (int i = 0; i < Globals.mc.player.getInventory().getContainerSize(); i++) {
         ItemStack stack = Globals.mc.player.getInventory().getItem(i);
         if (predicate2.test(stack)) {
            if (this.isValidArrow(stack, player)) {
               if (n == -999) {
                  return true;
               }

               if (this.savedArrowSlot == null) {
                  this.savedArrowSlot = IntObjectPair.of(n, Globals.mc.player.inventoryMenu.getSlot(n).getItem());
               }

               InventoryUtils.swapSlots(n, i);
               return true;
            }

            n = InventoryUtils.hotbarToInvSlot(i);
         }
      }

      return false;
   }

   @Subscribe(stage = Stage.POST, priority = -100)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (this.timer.ticksPassed(this.cooldown.getValue())) {
         if (!AutoTotem.INSTANCE.isActive() && !AutoSurround.INSTANCE.isActive()) {
            if (!this.drawingBow) {
               if (this.prevHotbarSlot != -1) {
                  InventoryUtils.setHotbarSlot(this.prevHotbarSlot);
                  this.prevHotbarSlot = -1;
               }

               if (!Globals.mc.player.getUseItem().is(Items.BOW) && !this.shootingSelf && this.savedArrowSlot != null) {
                  int n = this.savedArrowSlot.leftInt();
                  Predicate<ItemStack> predicate = a -> ItemStack.isSameItemSameComponents(a, (ItemStack)this.savedArrowSlot.right());
                  int n2;
                  if ((n2 = InventoryUtils.findItem(predicate, false, true)) != -1) {
                     InventoryUtils.swapSlots(n2, InventoryUtils.invToHotbarSlot(n));
                  }

                  this.savedArrowSlot = null;
               }
            }

            int n3;
            if ((n3 = InventoryUtils.findItem(Items.BOW, true, true)) < 36) {
               int n4 = 2 & 5;
               this.resetBowState();
               this.shootingSelf = (n4 != 0);
            } else {
               Player player;
               if ((player = this.findTargetPlayer()) == null) {
                  this.resetBowState();
                  this.shootingSelf = false;
               } else {
                  if (player instanceof LocalPlayer) {
                     if (!(Boolean)this.automatic.getValue() && !((IKey)this.macro.getValue()).isKeyDown() && !this.shootingSelf) {
                        return;
                     }
                  } else if (!Globals.mc.player.getUseItem().is(Items.BOW)) {
                     return;
                  }

                  if (!this.prepareArrow(player)) {
                     this.resetBowState();
                     if (this.pendingArrows.isEmpty()) {
                        this.shootingSelf = false;
                     }
                  } else {
                     this.shootingSelf = player instanceof LocalPlayer;
                     if (this.shootingSelf) {
                        if (this.drawingBow) {
                           if (this.interactionHand == null || !Globals.mc.player.getItemInHand(this.interactionHand).is(Items.BOW)) {
                              this.resetBowState();
                              this.shootingSelf = false;
                              return;
                           }

                           if (this.isBowReady(0)) {
                              this.releaseBow();
                              return;
                           }
                        } else if (Globals.mc.player.isUsingItem()) {
                           return;
                        }

                        if ((Boolean)this.whileMoving.getValue() || !PlayerUtils.getInput().hasHorizontalInput()) {
                           this.startDrawingBow(n3 % 9, n3 < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
                        }
                     }
                  }
               }
            }
         } else {
            this.prevHotbarSlot = -1;
            this.resetBowState();
            this.shootingSelf = false;
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.drawingBow) {
         if (this.isBowReady(1)) {
            float f = Globals.mc.player.getYRot();
            float f2 = -90.0F;
            if (PlayerUtils.getInput().hasHorizontalInput()) {
               Vec3 vec = Globals.mc.player.getDeltaMovement();
               f = RotationUtils.getRotations(new Vec3(Globals.mc.player.getX() + vec.x, Globals.mc.player.getY(), Globals.mc.player.getZ() + vec.z))[0];
               f2 = -60.0F;
            }

            RusherHackAPI.getRotationManager().updateRotation(f, f2);
            return;
         }
      }
   }

   private boolean isValidArrow(ItemStack stack, Player player) {
      if (!stack.has(DataComponents.POTION_CONTENTS)) {
         return false;
      }

      PotionContents potionContents = stack.get(DataComponents.POTION_CONTENTS);
      ArrayList list = new ArrayList();
      potionContents.getAllEffects().forEach(list::add);
      int size = list.size();
      if (size != 1) {
         return false;
      }

      Holder holder;
      MobEffectInstance mobEffectInstance2;
      if (((MobEffect)(holder = (mobEffectInstance2 = (MobEffectInstance)list.get(0)).getEffect()).value()).isInstantenous()) {
         if (!(player instanceof LocalPlayer)) {
            return true;
         } else {
            return false;
         }
      } else {
         if (this.hasEffectOrPending(player, holder)) {
            return false;
         }

         Iterator it = this.pendingArrows.values().iterator();

         while (it.hasNext()) {
            MobEffectInstance mobEffectInstance3 = (MobEffectInstance)((Pair)it.next()).right();
            if (holder.equals(mobEffectInstance3.getEffect())) {
               return false;
            }
         }

         this.mobEffectInstance = mobEffectInstance2;
         boolean flag = ((MobEffect)holder.value()).isBeneficial();
         boolean flag2 = !(!(player instanceof LocalPlayer) && !RusherHackAPI.getRelationManager().isFriend(player));

         if (flag == flag2) {
            return true;
         } else {
            return false;
         }
      }
   }

   private void releaseBow() {
      if (this.drawingBow) {
         ItemStack stack;
         if ((stack = Globals.mc.player.getUseItem()).is(Items.BOW) && Globals.mc.player.isHolding(stack.getItem())) {
            Globals.mc.gameMode.releaseUsingItem(Globals.mc.player);
            this.timer.reset();
         }

         this.drawingBow = false;
         this.interactionHand = null;
      }
   }

   private void resetBowState() {
      if (Globals.mc.player != null && this.prevHotbarSlot != -1) {
         InventoryUtils.setHotbarSlot(this.prevHotbarSlot);
      }

      this.drawingBow = false;
      this.interactionHand = null;
      this.prevHotbarSlot = -1;
      this.mobEffectInstance = null;
   }
}
