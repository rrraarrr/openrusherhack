package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.config.BlockListConfig;
import org.rusherhack.client.impl.manager.RotationManager;
import org.rusherhack.client.impl.util.BlockListEntry;
import org.rusherhack.client.impl.util.enums.BreakFadeMode;
import org.rusherhack.client.impl.util.enums.PacketActionMode;
import org.rusherhack.client.impl.util.switchmap.FastBreakSwitchMap;
import org.rusherhack.client.impl.module.misc.PingSpoof;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.player.AutoTool;
import org.rusherhack.client.impl.module.player.MultiTask;
import org.rusherhack.client.impl.module.player.Swing;
import org.rusherhack.client.impl.module.render.BreakESP;

import it.unimi.dsi.fastutil.floats.FloatFloatMutablePair;
import java.awt.Color;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.world.IMixinClientLevel;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.internal.EventKeybindPress;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.events.game.EventBlockAttack;
import org.rusherhack.client.impl.events.game.EventBlockContinueDestroy;
import org.rusherhack.client.impl.events.game.EventBlockUpdate;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;
import org.rusherhack.core.utils.Timer;

public final class FastBreak extends ToggleableModule {
   private final BooleanSetting depthTest = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private final BooleanSetting raytrace = new BooleanSetting("Raytrace", "Prevent mining through walls", false).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the box", true);
   public final NumberSetting<Float> speed = new NumberSetting<>("Speed", 0.3F, 0.0F, 1.0F).incremental(0.1F);
   private final Map<BlockPos, FloatFloatMutablePair> blockPosMap;
   private int startTick;
   private final BooleanSetting autoRebreak = new BooleanSetting("AutoRebreak", "Automatically remine the last block you mined", false).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", "Ticks between destroying blocks", 0, 0, 5);
   private final BooleanSetting instantRebreak = new BooleanSetting("InstantRebreak", "Instantly break the last block you mined", true);
   private final ColorSetting startColor = new ColorSetting("StartColor", ColorUtils.transparency(Color.RED, 50));
   private final ListSetting<Block> whitelist = new BlockListSetting("Whitelist", "Configure FastBreak Blocks").setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET && this.blocks.getValue().equals(FastBreakBlocks.WHITELIST));
   private final EnumSetting<FastBreakPriority> priority = new EnumSetting<>("Priority", FastBreakPriority.OLDEST);
   private final NumberSetting<Float> width = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final BooleanSetting doubleBreak = new BooleanSetting("DoubleBreak", "Breaks multiple blocks at the same time", true);
   private BlockHitResult blockHitResult;
   private boolean instantBreaking;
   private final BooleanSetting booleanSetting;
   private final BooleanSetting render = new BooleanSetting("Render", true).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private long startTime;
   private final BooleanSetting tPSSync = new BooleanSetting("TPSSync", "Syncs mining to the server TPS", true).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", "Rotates to the block you are currently mining", true).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private LinkedList<BlockPos> blockPosList;
   private final BooleanSetting grim = new BooleanSetting("Grim", "Grim bypass", true).setVisibility(() -> !(!(this.speed.getValue() > 0.0F) && this.delay.getValue() >= 5 && this.mode2.getValue() != PacketActionMode.PACKET));
   private final EnumSetting<BreakFadeMode> mode = new EnumSetting<>("Mode", BreakFadeMode.STATIC);
   private final BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", "Automatically switches to best tool", true);
   private final EnumSetting<FastBreakBlocks> blocks = new EnumSetting<>("Blocks", FastBreakBlocks.ALL).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private int prevSlot;
   private final BooleanSetting staticSetting = new BooleanSetting("Static", false).setVisibility(() -> this.mode.getValue() != BreakFadeMode.STATIC);
   private final BooleanSetting pauseWhileEating = new BooleanSetting("PauseWhileEating", false).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private final BooleanSetting updatedNCP = new BooleanSetting("UpdatedNCP", "UpdatedNCP adjustments", false);
   private final BooleanSetting cancelCurrent = new BooleanSetting("CancelCurrent", "Cancel the current mining progress", false);
   private final BooleanSetting silent = new BooleanSetting("Silent", "Switch server side only", true);
   private BlockPos blockPos;
   private final BooleanSetting instamine = new BooleanSetting("Instamine", "Instantly mine some blocks that normally wouldn't be", true).setVisibility(() -> this.speed.getValue() > 0.0F);
   private int toolSlot;
   private int breakDelayTicks;
   private final BooleanSetting booleanSetting2;
   private final BindSetting abort = new BindSetting("Abort", "Bind to abort breaking", NullKey.INSTANCE).setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET);
   private final ColorSetting endColor = new ColorSetting("EndColor", ColorUtils.transparency(Color.GREEN, 50));
   private BlockPos packetTarget;
   private final ListSetting<Block> blacklist = new BlockListSetting("Blacklist", "Configure FastBreak Blocks").setVisibility(() -> this.mode2.getValue() == PacketActionMode.PACKET && this.blocks.getValue().equals(FastBreakBlocks.BLACKLIST));
   public static FastBreak INSTANCE;
   private final Timer timer = new Timer();
   private final BooleanSetting queue;
   private BlockPos lastBrokenPos;
   private float destroyProgress;
   private final BooleanSetting inventory = new BooleanSetting("Inventory", "Pull tools out of inventory", true);
   private BlockPos blockPos2;
   private boolean packetMining;
   private final BooleanSetting outline = new BooleanSetting("Outline", "Outline the box", true);
   public final EnumSetting<PacketActionMode> mode2 = new EnumSetting<>("Mode", PacketActionMode.NORMAL);
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());

   @Override
   public String getMetadata() {
      return this.mode2.getDisplayValue();
   }

   private BlockHitResult getHitResult(BlockPos pos) {
      return InteractionHelper.getInteractBlockHit(pos, (Boolean)this.raytrace.getValue(), (Boolean)this.raytrace.getValue(), PlayerUtils.getBlockReach());
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.blockPosList.clear();
      this.blockPosMap.clear();
      this.blockPos2 = this.lastBrokenPos = this.packetTarget = this.blockPos = BlockPos.ZERO;
      this.blockHitResult = null;
      this.packetMining = false;
      this.prevSlot = this.toolSlot = -1;
   }

   @Override
   public void onDisable() {
      this.packetMining = false;
      this.switchBack();
   }

   public boolean isQueued(BlockPos pos) {
      if (this.isToggled()
         && this.mode2.getValue().equals(PacketActionMode.PACKET)
         && (Boolean)this.queue.getValue()
         && !(Boolean)this.cancelCurrent.getValue()
         && this.blockPosList.contains(pos)) {
         return true;
      } else {
         return false;
      }
   }

   private boolean startPacketMine(BlockHitResult hit, BlockState state) {
      BlockPos pos = hit.getBlockPos();
      Direction dir = hit.getDirection();
      this.debug("begin " + pos);
      if (state.getDestroyProgress(Globals.mc.player, Globals.mc.player.level(), pos) >= 1.0F) {
         return false;
      }

      BlockStatePredictionHandler blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
      int n = blockStatePredictionHandler.startPredicting().currentSequence();
      blockStatePredictionHandler.close();
      this.switchToBestTool(state);
      this.sendStartDestroy(pos, dir, n);
      float f2 = state.getDestroyProgress(Globals.mc.player, Globals.mc.player.level(), pos);
      this.switchBack();
      if (f2 >= (!this.grim.getValue() && this.instamine.getValue() ? 1.0F - this.speed.getValue() : 1.0F)) {
         return true;
      }

      if ((Boolean)this.instantRebreak.getValue() && Objects.equals(this.lastBrokenPos, pos)) {
         return true;
      }

      this.packetTarget = pos;
      this.packetMining = true;
      this.destroyProgress = 0.0F;
      this.blockPosMap.keySet().removeIf(a -> {
         if (!Objects.equals(this.blockPos, a)) {
            return true;
         } else {
            return false;
         }
      });
      this.blockPosMap.put(pos, FloatFloatMutablePair.of(this.destroyProgress, this.destroyProgress));
      if ((Boolean)this.rotate.getValue()) {
         RusherHackAPI.getRotationManager().updateRotation(hit.getBlockPos(), hit.getDirection(), 180.0F);
      }

      return true;
   }

   @Override
   public void onEnable() {
      this.blockPosList.clear();
      this.blockPosMap.clear();
      this.blockPos2 = this.lastBrokenPos = this.packetTarget = this.blockPos = BlockPos.ZERO;
      this.blockHitResult = null;
   }

   public FastBreak() {
      super("FastBreak", "Break blocks faster", ModuleCategory.WORLD);
      BooleanSetting setting = new BooleanSetting("MultiTask", true);
      this.booleanSetting = setting.setHidden(true);
      this.queue = new BooleanSetting("Queue", "Queue up blocks to be mined", true).onChange(a -> this.blockPosList.clear()).setVisibility(() -> {
         if (this.mode2.getValue() == PacketActionMode.PACKET) {
            return true;
         } else {
            return false;
         }
      });
      BooleanSetting setting2 = new BooleanSetting("Debug", false);
      this.booleanSetting2 = setting2.setHidden(true);
      this.blockPosList = new LinkedList<>();
      this.blockPosMap = new HashMap<>();
      this.blockPos2 = BlockPos.ZERO;
      this.lastBrokenPos = BlockPos.ZERO;
      this.packetTarget = BlockPos.ZERO;
      this.blockPos = BlockPos.ZERO;
      this.prevSlot = -1;
      this.toolSlot = -1;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "isActive", this::isActive);
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "destroyProgress", () -> this.destroyProgress);
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "packetMineQueue", () -> this.blockPosList);
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "packetTarget", () -> this.packetTarget);
      this.instamine.setHidden(true);
      this.queue.addSubSettings(this.priority, this.cancelCurrent, this.doubleBreak);
      this.autoSwitch.addSubSettings(this.silent, this.returnSetting, this.inventory, this.updatedNCP);
      this.silent.addSubSettings(new Setting[]{this.booleanSetting});
      this.render.addSubSettings(this.mode, this.startColor, this.endColor, this.fill, this.outline, this.depthTest);
      this.outline.addSubSettings(this.width, this.staticSetting);
      this.registerSettings(this.mode2, this.speed, this.delay, this.instamine, this.tPSSync, this.grim, this.raytrace, this.rotate, this.autoSwitch, this.instantRebreak, this.autoRebreak, this.queue, this.pauseWhileEating, this.blocks, this.whitelist, this.blacklist, this.abort, this.render, this.booleanSetting2);
      BlockListConfig blockListConfig = new BlockListConfig("fastbreak", "whitelist");
      BlockListConfig blockListConfig2 = new BlockListConfig("fastbreak", "blacklist");
      if (blockListConfig.getFile().exists()) {
         blockListConfig.read(blockListConfig);
         Iterator it = blockListConfig.getItems().iterator();

         while (it.hasNext()) {
            BlockListEntry blockListEntry = (BlockListEntry)it.next();
            this.whitelist.add(blockListEntry.getBlock());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.whitelist);
      }

      if (blockListConfig2.getFile().exists()) {
         blockListConfig2.read(blockListConfig2);
         Iterator it2 = blockListConfig2.getItems().iterator();

         while (it2.hasNext()) {
            BlockListEntry blockListEntry2 = (BlockListEntry)it2.next();
            this.blacklist.add(blockListEntry2.getBlock());
         }

         RusherHackClient.rusherHackClient.getConfigManager().getGlobalConfig().registerEntry(this.blacklist);
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      if (this.mode2.getValue() == PacketActionMode.PACKET) {
         boolean flag = (Boolean)this.pauseWhileEating.getValue() && AutoEat.INSTANCE.isEating();

         if (!BlockPos.ZERO.equals(this.blockPos)) {
            if ((Boolean)this.rotate.getValue() && this.blockHitResult != null) {
               RusherHackAPI.getRotationManager().updateRotation(this.blockHitResult, 180.0F);
            }

            FloatFloatMutablePair floatFloatMutablePair;
            if ((floatFloatMutablePair = this.blockPosMap.get(this.blockPos)) != null) {
               BlockState state = Globals.mc.level.getBlockState(this.blockPos);
               if (!flag) {
                  this.switchToBestTool(state);
               }

               float f2;
               floatFloatMutablePair.second(f2 = floatFloatMutablePair.firstFloat());
               float f3 = this.tPSSync.getValue() ? RusherHackAPI.getServerState().getTPS() / 20.0F : 1.0F;
               float f4 = f2 + state.getDestroyProgress(Globals.mc.player, Globals.mc.level, this.blockPos) * f3;
               floatFloatMutablePair.first(f4);
               if (!flag) {
                  this.switchBack();
               }

               if (f4 >= 1.0F) {
                  this.blockPos = BlockPos.ZERO;
                  this.blockHitResult = null;
               }
            }
         }

         if (this.breakDelayTicks > 0) {
            this.breakDelayTicks--;
         } else if (!flag) {
            BlockPos pos;
            FastBreak fastBreak;
            if (!this.packetMining) {
               this.blockPosMap.keySet().removeIf(a -> {
                  if (!this.blockPosList.contains(a) && !a.equals(this.blockPos)) {
                     return true;
                  } else {
                     return false;
                  }
               });
               if (this.blockPosList.isEmpty()) {
                  if (this.prevSlot != -1) {
                     this.switchBack();
                  }

                  return;
               }

               if (!BlockPos.ZERO.equals(this.blockPos)) {
                  return;
               }

               fastBreak = this;
               pos = this.pollNextBlock();
            } else {
               fastBreak = this;
               pos = this.packetTarget;
            }

            BlockHitResult hit;
            if ((hit = fastBreak.getHitResult(pos)) != null) {
               BlockStatePredictionHandler blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
               int n = blockStatePredictionHandler.startPredicting().currentSequence();
               blockStatePredictionHandler.close();
               BlockState state2 = Globals.mc.level.getBlockState(pos);
               if (!Objects.equals(this.packetTarget, pos)) {
                  this.startDoubleBreak(n);
                  this.startTime = System.currentTimeMillis();
                  this.startTick = Globals.mc.player.tickCount;
                  String str = "Hit %s, %s, %s";
                  Object[] args = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
                  args[1] = System.currentTimeMillis() - this.startTime;
                  args[2] = this.mode2.getValue() == PacketActionMode.NORMAL ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() : this.destroyProgress;
                  this.debug(String.format(str, args));
                  if (this.startPacketMine(hit, state2)) {
                     Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
                  }
               } else {
                  if ((Boolean)this.rotate.getValue()) {
                     RusherHackAPI.getRotationManager().updateRotation(hit, 180.0F);
                     if ((hit = RusherHackAPI.getRotationManager().getLookRaycast(pos)).getType() == Type.MISS) {
                        return;
                     }
                  }

                  if (!(Boolean)this.updatedNCP.getValue() || this.timer.passed(25.0)) {
                     this.switchToBestTool(state2);
                     float f5 = this.tPSSync.getValue() ? RusherHackAPI.getServerState().getTPS() / 20.0F : 1.0F;
                     float f6 = this.destroyProgress;
                     this.destroyProgress = this.destroyProgress + state2.getDestroyProgress(Globals.mc.player, Globals.mc.level, pos) * f5;
                     FloatFloatMutablePair floatFloatMutablePair2;
                     if ((floatFloatMutablePair2 = this.blockPosMap.get(pos)) != null) {
                        floatFloatMutablePair2.first(this.destroyProgress);
                        floatFloatMutablePair2.second(f6);
                     }

                     Object[] args2 = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
                     args2[1] = System.currentTimeMillis() - this.startTime;
                     args2[2] = this.mode2.getValue() == PacketActionMode.NORMAL ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() : this.destroyProgress;
                     this.debug(String.format("Update %s, %s, %s", args2));
                     if (this.destroyProgress >= 1.0F - this.speed.getValue()) {
                        this.sendStopDestroy(hit.getBlockPos(), hit.getDirection(), n);
                        this.packetMining = false;
                     }

                     Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
                     this.switchBack();
                  }
               }
            }
         }
      }
   }

   private BlockPos pollNextBlock() {
      switch ((FastBreakPriority)this.priority.getValue()) {
         case NEWEST:
            return this.blockPosList.pollLast();
         case OLDEST:
            return this.blockPosList.pollFirst();
         case CLOSEST:
            BlockPos pos = BlockPos.ZERO;
            Iterator it = this.blockPosList.iterator();

            while (it.hasNext()) {
               BlockPos pos2;
               if (RotationHelper.eyeDistanceTo(pos2 = (BlockPos)it.next()) < RotationHelper.eyeDistanceTo(pos)) {
                  pos = pos2;
               }
            }

            this.blockPosList.remove(pos);
            return pos;
         default:
            throw new MatchException(null, null);
      }
   }

   private void sendStartDestroy(BlockPos pos, Direction dir, int n) {
      Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, pos, dir, n));
   }

   private void sendAbortDestroy(BlockPos pos, Direction dir, int n) {
      Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.ABORT_DESTROY_BLOCK, pos, dir, 0));
   }

   public boolean isActive() {
      if ((!this.isToggled() || !this.packetMining && BlockPos.ZERO.equals(this.blockPos)) && !Globals.mc.gameMode.isDestroying()) {
         return false;
      }

      return true;
   }

   @Subscribe(stage = Stage.ALL, ignoreCancelled = true)
   private void onPacketSend(EventPacket$Send send) {
      if (send.getPacket() instanceof ServerboundSwingPacket && send.getStage() == Stage.POST) {
         this.debug("Swing");
      }

      if (send.getPacket() instanceof ServerboundSetCarriedItemPacket && send.getStage() == Stage.POST) {
         this.timer.reset();
      }

      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundPlayerActionPacket) {
         ServerboundPlayerActionPacket packet2;
         BlockPos pos;
         if ((pos = (packet2 = (ServerboundPlayerActionPacket)packet).getPos()).getY() <= WorldUtils.getMaxY()) {
            BlockState state = Globals.mc.level.getBlockState(pos);
            float f2 = state.getDestroyProgress(Globals.mc.player, Globals.mc.player.level(), pos);
            if ((Boolean)this.grim.getValue()
               && packet2.getAction().equals(Action.STOP_DESTROY_BLOCK)
               && send.getStage().equals(Stage.PRE)
               && (this.speed.getValue() > 0.0F || this.delay.getValue() < 5)
               && (!this.instantBreaking || !Objects.equals(this.lastBrokenPos, pos))) {
               PingSpoof.sendPacketImmediate(new ServerboundPlayerActionPacket(Action.START_DESTROY_BLOCK, pos.above(1337), Direction.DOWN, packet2.getSequence()));
            }

            if (packet2.getAction() != Action.ABORT_DESTROY_BLOCK && !state.canBeReplaced()) {
               if (Globals.mc.player.isCreative() || Globals.mc.player.blockActionRestricted(Globals.mc.level, pos, Globals.mc.gameMode.getPlayerMode())) {
                  return;
               }

               if (f2 >= 1.0F) {
                  if (packet2.getAction() == Action.START_DESTROY_BLOCK && send.getStage() == Stage.POST) {
                     this.breakDelayTicks = this.delay.getValue();
                  }

                  return;
               }

               if (state.getDestroySpeed(Globals.mc.level, pos) == -1.0F) {
                  return;
               }
            }

            if (send.getStage() == Stage.PRE) {
               switch (FastBreakSwitchMap.ints2[packet2.getAction().ordinal()]) {
                  case 1:
                     if (state.canBeReplaced()) {
                        return;
                     }

                     if ((Boolean)this.instantRebreak.getValue() && Objects.equals(this.lastBrokenPos, pos)) {
                        if (this.mode2.getValue() == PacketActionMode.PACKET) {
                           this.blockPosMap.put(pos, FloatFloatMutablePair.of(1.0F, 1.0F));
                           this.instantBreaking = true;
                           this.sendStopDestroy(pos, packet2.getDirection(), packet2.getSequence());
                           this.instantBreaking = false;
                        }

                        send.setCancelled(true);
                        return;
                     }
                     break;
                  case 2:
                     if (!(Boolean)this.grim.getValue()
                        || !(this.speed.getValue() > 0.0F) && this.delay.getValue() >= 5
                        || !this.instantBreaking
                        || Objects.equals(this.lastBrokenPos, pos)) {
                        break;
                     }

                     return;
                  default:
                     return;
               }
            } else if (send.getStage() == Stage.POST) {
               switch (FastBreakSwitchMap.ints2[packet2.getAction().ordinal()]) {
                  case 1:
                     if (state.canBeReplaced()) {
                        return;
                     }

                     if (!Globals.mc.level.mayInteract(Globals.mc.player, pos) || Globals.mc.player.getMainHandItem().is(Items.DEBUG_STICK)) {
                        return;
                     }

                     Object[] args = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
                     args[1] = System.currentTimeMillis() - this.startTime;
                     args[2] = this.mode2.getValue() == PacketActionMode.NORMAL ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() : this.destroyProgress;
                     this.debug(String.format("Start %s, %s, %s", args));
                     this.blockPos2 = pos.immutable();
                     this.lastBrokenPos = BlockPos.ZERO;
                     this.destroyProgress = 0.0F;
                     if (!(Boolean)this.grim.getValue() && (Boolean)this.instamine.getValue() && f2 >= 1.0F - this.speed.getValue()) {
                        this.sendStopDestroy(pos, packet2.getDirection(), packet2.getSequence());
                        Globals.mc.gameMode.destroyBlock(pos);
                        ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).setIsDestroying(false);
                        return;
                     }
                     break;
                  case 2:
                     this.destroyProgress = 0.0F;
                     this.breakDelayTicks = this.delay.getValue();
                     Object[] args2 = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
                     args2[1] = System.currentTimeMillis() - this.startTime;
                     args2[2] = this.mode2.getValue() == PacketActionMode.NORMAL
                        ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress()
                        : this.destroyProgress;
                     this.debug(String.format("Stop %s, %s, %s", args2));
                     this.debug("Broken in " + (System.currentTimeMillis() - this.startTime) + " MS");
                     return;
                  case 3:
                     if (!Objects.equals(this.blockPos2, pos) && !BlockPos.ZERO.equals(this.blockPos2)) {
                        this.blockPos2 = this.lastBrokenPos = BlockPos.ZERO;
                     }
               }
            }
         }
      }
   }

   @Subscribe
   private void onBlockUpdate(EventBlockUpdate event) {
      if (Globals.mc.level != null && event.getBlockPos() != null && event.getBlockState() != null) {
         BlockPos pos = event.getBlockPos();
         BlockState state = event.getBlockState();
         BlockState state2 = Globals.mc.level.getBlockState(pos);
         if (!state.is(state2.getBlock())) {
            this.blockPosMap.remove(pos);
         }

         if (state.canBeReplaced()) {
            if (Objects.equals(this.packetTarget, pos)) {
               this.packetMining = false;
               this.packetTarget = BlockPos.ZERO;
               this.destroyProgress = 0.0F;
            }

            if (Objects.equals(this.blockPos, pos)) {
               this.blockPos = BlockPos.ZERO;
               this.blockHitResult = null;
            }

            if (Objects.equals(this.blockPos2, pos)) {
               this.lastBrokenPos = this.blockPos2;
            }

            this.blockPosList.remove(pos);
         } else if (state.getDestroySpeed(Globals.mc.level, pos) == -1.0F) {
            this.blockPosList.remove(pos);
         } else {
            FastBreak fastBreak;
            label43: {
               switch ((FastBreakBlocks)this.blocks.getValue()) {
                  case BLACKLIST:
                     if (this.blacklist.contains(state.getBlock())) {
                        fastBreak = this;
                        break label43;
                     }
                     break;
                  case WHITELIST:
                     if (!this.whitelist.contains(state.getBlock())) {
                        fastBreak = this;
                        break label43;
                     }
                     break;
                  default:
                     return;
               }

               return;
            }

            fastBreak.blockPosList.remove(pos);
         }
      }
   }

   private void startDoubleBreak(int n) {
      if ((Boolean)this.doubleBreak.getValue() && BlockPos.ZERO.equals(this.blockPos)) {
         BlockHitResult hit = null;
         FastBreak fastBreak = this;

         while (!fastBreak.blockPosList.isEmpty() && (hit = this.getHitResult(this.pollNextBlock())) == null) {
            fastBreak = this;
         }

         if (hit != null) {
            if (n == -1) {
               BlockStatePredictionHandler blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
               n = blockStatePredictionHandler.startPredicting().currentSequence();
               blockStatePredictionHandler.close();
            }

            this.blockPos = hit.getBlockPos();
            this.switchToBestTool(Globals.mc.level.getBlockState(this.blockPos));
            RotationManager rotationManager = (RotationManager)RusherHackAPI.getRotationManager();
            if ((Boolean)this.rotate.getValue()) {
               label35: {
                  if (!rotationManager.isLookingAt(this.blockPos)) {
                     rotationManager.updateRotation(hit, 180.0F);
                     if ((Boolean)this.grim.getValue()) {
                        Globals.mc.player.connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, n, rotationManager.serverYaw, rotationManager.serverPitch));
                        break label35;
                     }

                     Globals.mc.player.connection.send(new Rot(rotationManager.serverYaw, rotationManager.serverPitch, Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
                  }
               }

               BlockHitResult hit2;
               if ((hit2 = rotationManager.getLookRaycast(this.blockPos)) != null && hit2.getType() != Type.MISS) {
                  hit = hit2;
               }
            }

            this.blockHitResult = hit;
            if ((Boolean)this.grim.getValue()) {
            }

            this.sendStartDestroy(this.blockPos, hit.getDirection(), n);
            this.sendStopDestroy(this.blockPos, hit.getDirection(), n);
            Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
            this.blockPosMap.put(this.blockPos, FloatFloatMutablePair.of(0.0F, 0.0F));
            this.switchBack();
         }
      }
   }

   private void debug(String str) {
      if ((Boolean)this.booleanSetting2.getValue()) {
         ChatUtils.print(System.currentTimeMillis() + " " + str);
      }
   }

   @Subscribe
   private void onKeybindPress(EventKeybindPress event) {
      if (this.mode2.getValue() == PacketActionMode.PACKET && event.doesMatch((IKey)this.abort.getValue())) {
         this.packetMining = false;
         this.packetTarget = BlockPos.ZERO;
         this.destroyProgress = 0.0F;
         this.blockPosList.clear();
         this.blockPosMap.keySet().removeIf(a -> {
            if (!Objects.equals(this.blockPos, a)) {
               return true;
            } else {
               return false;
            }
         });
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onBlockContinueDestroy(EventBlockContinueDestroy event) {
      if (Globals.mc.level != null && event.getBlockPos() != null && event.getDirection() != null) {
         BlockPos pos;
         if ((pos = event.getBlockPos()).getY() <= WorldUtils.getMaxY()) {
            if (this.mode2.getValue() == PacketActionMode.PACKET && this.packetMining && Objects.equals(this.packetTarget, pos)) {
               this.debug("cancel already mining 2");
               event.setCancelled(true);
            } else {
               if (this.mode2.getValue() == PacketActionMode.NORMAL) {
                  switch (FastBreakSwitchMap.ints[event.getStage().ordinal()]) {
                     case 1:
                        if (((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyDelay() > this.delay.getValue()) {
                           ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).setDestroyDelay(this.delay.getValue());
                        }

                        this.switchToBestTool(Globals.mc.level.getBlockState(pos));
                        return;
                     case 2:
                        Object[] args = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
                        args[1] = System.currentTimeMillis() - this.startTime;
                        args[2] = this.mode2.getValue() == PacketActionMode.NORMAL
                           ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress()
                           : this.destroyProgress;
                        this.debug(String.format("Damage %s, %s, %s", args));
                        if (((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() >= 1.0F - this.speed.getValue()) {
                           ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).setDestroyProgress(1.0F);
                           return;
                        }

                        if ((Boolean)this.instantRebreak.getValue() && Objects.equals(this.lastBrokenPos, pos)) {
                           ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).setDestroyProgress(1.0F);
                           this.instantBreaking = true;
                           return;
                        }
                        break;
                     case 3:
                        this.instantBreaking = false;
                        this.switchBack();
                  }
               }
            }
         }
      }
   }

   private void switchBack() {
      if (!(Boolean)this.silent.getValue() && !(Boolean)this.returnSetting.getValue()) {
         this.prevSlot = this.toolSlot = -1;
      } else if (!(Boolean)this.updatedNCP.getValue() || this.timer.passed(25.0)) {
         boolean flag = !(this.toolSlot <= -1 || this.toolSlot >= 36 && (!(Boolean)this.silent.getValue() || !(Boolean)this.updatedNCP.getValue()));

         if (!flag || BlockPos.ZERO.equals(this.blockPos)) {
            if (this.prevSlot != -1 && ((Boolean)this.silent.getValue() || (Boolean)this.returnSetting.getValue() && !this.isActive())) {
               if (flag) {
                  InventoryUtils.swapSlots(this.toolSlot, this.prevSlot);
               }

               InventoryUtils.setHotbarSlot(this.prevSlot);
               this.prevSlot = this.toolSlot = -1;
               if ((Boolean)this.silent.getValue() && (Boolean)this.booleanSetting.getValue() && BlockPos.ZERO.equals(this.blockPos)) {
                  ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
               }
            }
         }
      }
   }

   public boolean isMiningPos(BlockPos pos) {
      if (!this.isToggled() || this.mode2.getValue() != PacketActionMode.PACKET) {
         return false;
      } else if (this.packetMining && Objects.equals(this.packetTarget, pos)) {
         return true;
      } else if (!BlockPos.ZERO.equals(this.blockPos) && Objects.equals(this.blockPos, pos)) {
         return true;
      } else if ((Boolean)this.autoRebreak.getValue() && Objects.equals(this.lastBrokenPos, pos)) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onBlockAttack(EventBlockAttack event) {
      if (Globals.mc.level != null && event.getBlockPos() != null && event.getDirection() != null) {
         BlockPos pos = event.getBlockPos();
         if (this.mode2.getValue() == PacketActionMode.PACKET && this.packetMining && Objects.equals(this.packetTarget, pos)) {
            this.debug("cancel already mining 1");
            event.setCancelled(true);
         } else {
            this.startTime = System.currentTimeMillis();
            this.startTick = Globals.mc.player.tickCount;
            String str = "Hit %s, %s, %s";
            Object[] args = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
            args[1] = System.currentTimeMillis() - this.startTime;
            args[2] = this.mode2.getValue() == PacketActionMode.NORMAL ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() : this.destroyProgress;
            this.debug(String.format(str, args));
            if (this.mode2.getValue() == PacketActionMode.PACKET) {
               if (pos.getY() <= WorldUtils.getMaxY()) {
                  if (!Globals.mc.player.isCreative() && !Globals.mc.player.blockActionRestricted(Globals.mc.level, pos, Globals.mc.gameMode.getPlayerMode())
                     )
                   {
                     BlockState state = Globals.mc.level.getBlockState(pos);
                     switch (this.blocks.getValue().ordinal()) {
                        case 1:
                           if (this.blacklist.contains(state.getBlock())) {
                              return;
                           }
                           break;
                        case 2:
                           if (!this.whitelist.contains(state.getBlock())) {
                              return;
                           }
                     }

                     if (state.getDestroySpeed(Globals.mc.level, pos) != -1.0F) {
                        if (this.packetMining && !Objects.equals(this.packetTarget, pos)) {
                           FastBreak fastBreak;
                           if ((Boolean)this.queue.getValue()) {
                              if (!(Boolean)this.cancelCurrent.getValue() && (BlockPos.ZERO.equals(this.packetTarget) || !(RotationHelper.eyeDistanceTo(this.packetTarget) > PlayerUtils.getBlockReach()))) {
                                 this.blockPosList.remove(pos);
                                 this.blockPosList.add(pos);
                                 event.setCancelled(true);
                                 return;
                              }

                              fastBreak = this;
                              this.blockPosList.remove(this.packetTarget);
                              this.blockPosList.add(this.packetTarget);
                              this.startDoubleBreak(-1);
                           } else {
                              fastBreak = this;
                           }

                           if (!Objects.equals(fastBreak.packetTarget, this.blockPos)) {
                              this.blockPosMap.remove(this.packetTarget);
                           }
                        }

                        HitResult hit = Globals.mc.hitResult;
                        BlockHitResult hit2;
                        BlockHitResult hit3;
                        FastBreak fastBreak2;
                        if (Globals.mc.hitResult instanceof BlockHitResult && Objects.equals((hit3 = (BlockHitResult)hit).getBlockPos(), pos)) {
                           hit2 = hit3;
                           fastBreak2 = this;
                        } else {
                           hit2 = new BlockHitResult(RaycastHelper.getFaceCenter(pos, event.getDirection()), event.getDirection(), pos, false);
                           fastBreak2 = this;
                        }

                        if (fastBreak2.startPacketMine(hit2, state)) {
                           event.setCancelled(true);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe(priority = -401)
   private void onRender3D(EventRender3D event) {
      if (this.mode2.getValue() == PacketActionMode.PACKET) {
         if ((Boolean)this.render.getValue()) {
            IRenderer3D renderer = event.getRenderer();
            renderer.begin(event.getMatrixStack());
            renderer.setLineWidth(this.width.getValue());
            renderer.setDepthTest((Boolean)this.depthTest.getValue());

            for (Iterator it = this.blockPosMap.entrySet().iterator(); it.hasNext(); ) {
               Entry entry;
               BlockPos pos = (BlockPos)(entry = (Entry)it.next()).getKey();
               float f2 = ((FloatFloatMutablePair)entry.getValue()).firstFloat();
               float f3 = ((FloatFloatMutablePair)entry.getValue()).secondFloat();
               float f4 = f2 > f3 ? (float)MathUtils.interpolate(f2, f3, event.getPartialTicks()) : f2;
               if (Objects.equals(this.packetTarget, pos)) {
                  f4 /= 1.0F - this.speed.getValue();
               }

               float f5 = MathUtils.clamp(f4, 0.0F, 1.0F);
               BreakESP.renderBreakProgress(
                  pos,
                  this.startColor.getValueRGB(),
                  this.endColor.getValueRGB(),
                  f5,
                  (Boolean)this.fill.getValue(),
                  (Boolean)this.outline.getValue(),
                  (Boolean)this.staticSetting.getValue(),
                  this.mode.getValue(),
                  renderer
               );
            }

            Iterator it2 = this.blockPosList.iterator();

            while (it2.hasNext()) {
               BlockPos pos2 = (BlockPos)it2.next();
               if (Objects.equals(this.packetTarget, pos2)) {
               } else {
                  renderer.drawBox(pos2, false, true, this.startColor.getValueRGB());
               }
            }

            if ((Boolean)this.instantRebreak.getValue()
               && !BlockPos.ZERO.equals(this.lastBrokenPos)
               && !Globals.mc.level.getBlockState(this.lastBrokenPos).canBeReplaced()
               && !(Globals.mc.level.getBlockState(this.lastBrokenPos).getBlock() instanceof LiquidBlock)) {
               renderer.drawBox(this.lastBrokenPos, false, true, this.endColor.getValueRGB());
            }

            renderer.end();
         }

         if ((Boolean)this.autoRebreak.getValue() && !this.packetMining && !BlockPos.ZERO.equals(this.lastBrokenPos) && !Globals.mc.level.isEmptyBlock(this.lastBrokenPos)) {
            BlockPos pos3 = this.lastBrokenPos;
            BlockState state;
            if ((state = Globals.mc.level.getBlockState(pos3)).getDestroySpeed(Globals.mc.level, pos3) == -1.0F) {
               return;
            }

            BlockHitResult hit;
            if ((hit = this.getHitResult(pos3)) == null) {
               return;
            }

            if (this.delay.getValue() > 0) {
               this.blockPosList.remove(pos3);
               this.blockPosList.add(pos3);
               return;
            }

            RotationManager rotationManager = (RotationManager)RusherHackAPI.getRotationManager();
            if ((Boolean)this.rotate.getValue()) {
               RotationManager rotationManager2;
               label73: {
                  if (!rotationManager.isLookingAt(hit.getBlockPos())) {
                     rotationManager.updateRotation(hit.getBlockPos(), hit.getDirection(), 180.0F);
                     if ((Boolean)this.grim.getValue()) {
                        rotationManager2 = rotationManager;
                        this.switchToBestTool(state);
                        Globals.mc.player.connection.send(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, 0, rotationManager.serverYaw, rotationManager.serverPitch));
                        this.switchBack();
                        break label73;
                     }

                     Globals.mc
                        .player
                        .connection
                        .send(new Rot(rotationManager.serverYaw, rotationManager.serverPitch, Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
                  }

                  rotationManager2 = rotationManager;
               }

               BlockHitResult hit2;
               if ((hit2 = rotationManager2.getLookRaycast(hit.getBlockPos())).getType() != Type.MISS) {
                  hit = hit2;
               }
            }

            this.startTime = System.currentTimeMillis();
            this.startTick = Globals.mc.player.tickCount;
            String str = "Hit %s, %s, %s";
            Object[] args = new Object[]{Globals.mc.player.tickCount - this.startTick, null, null};
            args[1] = System.currentTimeMillis() - this.startTime;
            args[2] = this.mode2.getValue() == PacketActionMode.NORMAL ? ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).getDestroyProgress() : this.destroyProgress;
            this.debug(String.format(str, args));
            if (this.startPacketMine(hit, state)) {
               Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
            }
         }
      }
   }

   private int findBestTool(BlockState state) {
      long l = 106452903695468L;
      if (AutoTool.INSTANCE.isToggled() && (Boolean)AutoTool.INSTANCE.mining.getValue()) {
         return AutoTool.INSTANCE.findBestTool(state);
      }

      float f2 = AutoTool.INSTANCE.getBreakSpeed(ItemStack.EMPTY, state);
      float f3 = 0.0F;
      long l2 = 3443371993450090077L ^ l;
      int n = -1;

      for (int i = 44; i >= (this.inventory.getValue() ? 9 : 36); i--) {
         ItemStack stack = Globals.mc.player.inventoryMenu.getSlot(i).getItem();
         float f4 = AutoTool.INSTANCE.getBreakSpeed(stack, state);
         float f5 = stack.getMaxDamage() - stack.getDamageValue();
         if (f4 > f2 || f4 == f2 && f3 > 0.0F && (f5 == 0.0F || f5 > f3)) {
            f2 = f4;
            f3 = f5;
            n = i;
         }
      }

      return n;
   }

   private void sendStopDestroy(BlockPos pos, Direction dir, int n) {
      Globals.mc.player.connection.send(new ServerboundPlayerActionPacket(Action.STOP_DESTROY_BLOCK, pos, dir, n));
   }

   private boolean switchToBestTool(BlockState state) {
      if (!(Boolean)this.autoSwitch.getValue()) {
         this.prevSlot = this.toolSlot = -1;
         return false;
      }

      int n;
      if ((n = this.findBestTool(state)) == -1) {
         this.prevSlot = this.toolSlot = -1;
         return false;
      }

      if (n == InventoryUtils.getSelectedHotbarSlot()) {
         return false;
      }

      if (this.prevSlot == -1 || (Boolean)this.silent.getValue()) {
         this.prevSlot = InventoryUtils.getSelectedHotbarSlot();
      }

      this.toolSlot = n;
      if (this.toolSlot >= 36 && (!(Boolean)this.silent.getValue() || !(Boolean)this.updatedNCP.getValue())) {
         InventoryUtils.setHotbarSlot(this.toolSlot % 9);
      } else {
         InventoryUtils.swapSlots(this.toolSlot, InventoryUtils.getSelectedHotbarSlot());
      }

      ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
      return true;
   }
}
