package org.rusherhack.client.impl.module.world;
import org.rusherhack.client.impl.config.BlockListConfig;
import org.rusherhack.client.impl.manager.RotationManager;
import org.rusherhack.client.impl.module.client.RotationsModule;
import org.rusherhack.client.impl.util.BlockListEntry;
import org.rusherhack.client.impl.util.enums.ScaffoldAntiCheat;
import org.rusherhack.client.impl.util.switchmap.ScaffoldSwitchMap;
import org.rusherhack.client.impl.module.client.DebugModule;
import org.rusherhack.client.impl.module.movement.Safewalk;
import org.rusherhack.client.impl.module.movement.Speed;

import net.minecraft.world.item.ItemStack;

import com.google.common.collect.Streams;
import it.unimi.dsi.fastutil.Pair;
import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.MotionPredictor;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.BlockListSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.client.api.utils.registry.BlockRegistry;
import org.rusherhack.client.impl.events.game.EventKeyMappingDown;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.notification.NotificationType;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.ListSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.Timer;

public final class Scaffold extends ToggleableModule {
   private float lastYaw;
   private final BooleanSetting strict = new BooleanSetting("Strict", "Adjust rotations for Updated-NCP", false);
   private final BooleanSetting constant = new BooleanSetting("Constant", "Keep rotations for however many ticks for Updated-NCP", false);
   private final BooleanSetting swap = new BooleanSetting("Swap", "Automatically swap to the block", true);
   private final ColorSetting colorSetting;
   private final BooleanSetting depthTest = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private float lastPitch;
   private final Timer timer = new Timer();
   private final BooleanSetting instant = new BooleanSetting("Instant", "Send rotations instantly", false).setVisibility(() -> !(Boolean)this.strict.getValue());
   private final EnumSetting<ScaffoldBlocks> blocks = new EnumSetting<>("Blocks", ScaffoldBlocks.BLACKLIST);
   private final BooleanSetting render = new BooleanSetting("Render", true);
   private final NumberSetting<Integer> numberSetting;
   private final EnumSetting<ScaffoldAntiCheat> strictSprint;
   private final ListSetting<Block> blacklist;
   private final NumberSetting<Integer> range;
   private final BooleanSetting grimPlace = new BooleanSetting("GrimPlace", "Bypasses placement checks on grim", false);
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", "Delay between block placements", 0, 0, 4);
   private final BooleanSetting sneak = new BooleanSetting("Sneak", "Sneak at the edge of blocks", false);
   private Map<BlockPos, BlockHitResult> blockPosMap;
   private final BooleanSetting holdY = new BooleanSetting("HoldY", "Allows you to jump without increasing height", false);
   private final Timer timer2 = new Timer();
   private final BooleanSetting strict2 = new BooleanSetting("Strict", "Disable tower for certain blocks for Updated-NCP", true);
   private final BooleanSetting tower = new BooleanSetting("Tower", "Build up faster", false);
   private Direction direction;
   private final BooleanSetting whileMoving = new BooleanSetting("WhileMoving", "Only expand while moving", true);
   private final BooleanSetting raytrace = new BooleanSetting("Raytrace", false).setVisibility(() -> !(Boolean)this.grimPlace.getValue());
   private final NumberSetting<Integer> speed;
   private Pair<BlockPos, BlockHitResult> targetPlacement;
   private final NumberSetting<Integer> ticks;
   private final BooleanSetting strictDir = new BooleanSetting("StrictDir", true).setVisibility(() -> !(Boolean)this.grimPlace.getValue());
   private final BooleanSetting rotate = new BooleanSetting("Rotate", true).setVisibility(() -> !(Boolean)this.grimPlace.getValue());
   private final NumberSetting<Float> width = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final WeakHashMap<Integer, Long> weakHashMap;
   private final ListSetting<Block> whitelist;
   private final BooleanSetting safewalk = new BooleanSetting("Safewalk", "Prevents you from walking off the edge of blocks", false);
   private final BooleanSetting onlyForward = new BooleanSetting("OnlyForward", "Only place blocks in front of you", true);
   private double holdYLevel;
   public static Scaffold INSTANCE;
   private final BooleanSetting expand = new BooleanSetting("Expand", "Place blocks around you", false);
   private final Timer timer3 = new Timer();
   private final BooleanSetting silent = new BooleanSetting("Silent", true);
   private static final long j = 1200L;

   private BlockHitResult adjustHitResult(BlockHitResult hit, BlockPos pos, BlockState state, VoxelShape shape) {
      if (!state.canSurvive(Globals.mc.level, pos)) {
         return null;
      }

      if (hit.getDirection() != Direction.UP && (state.getBlock() instanceof SlabBlock || state.getBlock() instanceof StairBlock)) {
         double d = this.holdY.getValue() ? this.holdYLevel : Math.min(Globals.mc.player.getY(), WorldUtils.getMaxY());
         if (d == Mth.floor(d)) {
            Vec3 vec = hit.getLocation();
            return new BlockHitResult(new Vec3(vec.x, Mth.floor(vec.y) + 0.9, vec.z), hit.getDirection(), hit.getBlockPos(), hit.isInside());
         }
      }

      return hit;
   }

   private Map<BlockPos, BlockHitResult> findPlacements(int n) {
      boolean flag = false;
      LinkedHashMap linkedHashMap = null;
      LinkedHashMap linkedHashMap2 = new LinkedHashMap();
      Item item;
      if ((item = Globals.mc.player.inventoryMenu.getSlot(n).getItem().getItem()) instanceof BlockItem) {
         BlockItem blockItem;
         BlockState state;
         BlockState state2 = state = (blockItem = (BlockItem)item).getBlock().defaultBlockState();
         VoxelShape shape = state2.getCollisionShape(Globals.mc.level, BlockPos.ZERO);
         double d = state2.isCollisionShapeFullBlock(Globals.mc.level, BlockPos.ZERO) ? 1.0 : shape.max(Axis.Y);
         double d2 = Math.min(Globals.mc.player.getY(), WorldUtils.getMaxY());
         PlayerInput text = PlayerUtils.getInput();
         if (this.holdYLevel < WorldUtils.getMinY() || Globals.mc.player.onGround() || text.jumping() && !text.hasHorizontalInput()) {
            this.holdYLevel = d2;
         }

         double d3 = this.holdY.getValue() ? this.holdYLevel : d2;
         int n2 = Mth.floor(d3 - d);
         Vec3 vec;
         boolean flag2 = !(!(Math.abs((vec = Globals.mc.player.getDeltaMovement()).x) > 0.01) && !(Math.abs(vec.z) > 0.01));

         int n3;
         int n4 = n3 = 0;

         while (true) {
            int n5;
            if (flag2) {
               n5 = this.numberSetting.getValue();
               n5 += 1;
            } else {
               n5 = 1;
            }

            if (n4 < n5) {
               Vec3 vec2 = MotionPredictor.predictEntity(Globals.mc.player, n3);
               BlockPos pos;
               if (!WorldUtils.isReplaceble(pos = new BlockPos(Mth.floor(vec2.x), n2, Mth.floor(vec2.z)))) {
                  n4 = ++n3;
                  continue;
               }

               boolean flag3 = false;
               BlockPos pos2 = null;
               Direction dir = null;
               Direction[] directions;
               int n6 = (directions = Direction.values()).length;
               int n7;
               int n8 = n7 = 0;

               while (true) {
                  if (n8 >= n6) {
                     flag = flag3;
                     break;
                  }

                  Direction dir2;
                  if ((dir2 = directions[n7]) != Direction.UP) {
                     BlockPos pos3;
                     if (!WorldUtils.isReplaceble(pos3 = pos.relative(dir2))) {
                        boolean flag4;
                        flag = flag4 = true;
                        break;
                     }

                     Direction[] directions2;
                     int n9 = (directions2 = Direction.values()).length;

                     for (int i = 0; i < n9; i++) {
                        Direction dir3;
                        if ((dir3 = directions2[i]).getAxis() != Axis.Y && !WorldUtils.isReplaceble(pos3.relative(dir3))) {
                           pos2 = pos3;
                           dir = dir2;
                           if (dir3 != this.direction) {
                              break;
                           }
                        }
                     }
                  }

                  n8 = ++n7;
               }

               if (flag) {
                  linkedHashMap = linkedHashMap2;
                  linkedHashMap2.put(pos, this.getPlaceHit(pos, state, shape));
                  break;
               }

               if (pos2 != null) {
                  linkedHashMap2.put(pos2, this.getPlaceHit(pos2, state, shape));
                  Vec3 vec3 = RaycastHelper.getFaceCenter(pos2, dir.getOpposite());
                  BlockHitResult hit = new BlockHitResult(vec3, dir.getOpposite(), pos2, false);
                  linkedHashMap = linkedHashMap2;
                  linkedHashMap2.put(pos, this.adjustHitResult(hit, pos, state, shape));
                  break;
               }
            }

            linkedHashMap = linkedHashMap2;
            break;
         }

         if (linkedHashMap.isEmpty()) {
            linkedHashMap2.put(BlockPos.ZERO, null);
         }

         if ((Boolean)this.expand.getValue() && (!(Boolean)this.whileMoving.getValue() || text.hasHorizontalInput())) {
            TreeMap treeMap = new TreeMap<>(Comparator.comparingDouble((BlockPos p) -> RotationHelper.distanceToPlayer(p)));
            if ((Boolean)this.onlyForward.getValue()) {
               int n10;
               int n11 = n10 = 1;

               while (true) {
                  int value = this.range.getValue();
                  if (n11 >= value + 1) {
                     break;
                  }
                  int n12 = Globals.mc.player.getBlockX();
                  int n13 = switch (ScaffoldSwitchMap.ints2[Globals.mc.player.getDirection().ordinal()]) {
                     case 1 -> -n10;
                     case 2 -> n10;
                     default -> 0;
                  }; BlockPos pos4 = new BlockPos(
                     n12 + n13, n2, Globals.mc.player.getBlockZ() + switch (ScaffoldSwitchMap.ints2[Globals.mc.player.getDirection().ordinal()]) {
                        case 3 -> -n10;
                        case 4 -> n10;
                        default -> 0;
                     }
                  );
                  n10++;
                  treeMap.put(pos4, this.getPlaceHit(pos4, state, shape));
                  n11 = n10;
               }
            } else {
               Iterator it = WorldUtils.getCircle(
                     new BlockPos(Globals.mc.player.getBlockX(), n2, Globals.mc.player.getBlockZ()), this.range.getValue().intValue()
                  )
                  .iterator();

               while (it.hasNext()) {
                  BlockPos pos5 = (BlockPos)it.next();
                  treeMap.put(pos5, this.getPlaceHit(pos5, state, shape));
               }
            }

            linkedHashMap2.putAll(treeMap);
            return linkedHashMap2;
         } else {
            return linkedHashMap2;
         }
      } else {
         return linkedHashMap2;
      }
   }

   private BlockHitResult getPlaceHit(BlockPos pos, BlockState state, VoxelShape shape) {
      boolean flag;
      Scaffold scaffold;
      if ((Boolean)this.strictDir.getValue() && !(Boolean)this.grimPlace.getValue()) {
         flag = true;
         scaffold = this;
      } else {
         flag = false;
         scaffold = this;
      }

      boolean flag2 = (Boolean)scaffold.raytrace.getValue() && !(Boolean)this.grimPlace.getValue();

      BlockHitResult hit;
      return (hit = InteractionHelper.getPlaceBlockHit(pos, shape, flag, flag2, PlayerUtils.getBlockReach())) == null ? null : this.adjustHitResult(hit, pos, state, shape);
   }

   @Override
   public void onEnable() {
      this.blockPosMap.clear();
      this.targetPlacement = null;
      this.holdYLevel = -999.0;
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundPlayerCommandPacket) {
         ServerboundPlayerCommandPacket packet2 = (ServerboundPlayerCommandPacket)packet;
         if (!this.blockPosMap.isEmpty() && this.strictSprint.getValue() == ScaffoldAntiCheat.NCP) {
            if (packet2.getAction() == Action.START_SPRINTING) {
               send.setCancelled(true);
            }

            return;
         }
      }
   }

   @Subscribe
   private void onKeyMappingDown(EventKeyMappingDown event) {
      if ((Boolean)this.safewalk.getValue() && (Boolean)this.sneak.getValue() && Safewalk.isStrictAtEdge() && event.getKeyMapping().equals(Globals.mc.options.keySprint)) {
         event.setDown(false);
      }
   }

   @Subscribe
   private void onMove(EventMove event) {
      if ((Boolean)this.safewalk.getValue()) {
         Safewalk.INSTANCE.atEdge = false;
         Safewalk.INSTANCE.clampMovement(Globals.mc.player, event, (Boolean)this.sneak.getValue());
      }
   }

   @Override
   public void onDisable() {
      Safewalk.INSTANCE.strictMode = false;
   }

   @Subscribe
   private void onInputTick(EventInputTick event) {
      if ((Boolean)this.safewalk.getValue() && (Boolean)this.sneak.getValue() && Safewalk.INSTANCE.atEdge) {
         PlayerInput$Builder text = event.getInput();
         text.sneak(true);
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if ((Boolean)this.render.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         renderer.begin(event.getMatrixStack());
         renderer.setLineWidth(this.width.getValue());
         renderer.setDepthTest((Boolean)this.depthTest.getValue());
         BlockPos pos = this.targetPlacement != null ? (BlockPos)this.targetPlacement.first() : null;
         Iterator it = this.blockPosMap.entrySet().iterator();

         while (it.hasNext()) {
            Entry entry;
            BlockPos pos2 = (BlockPos)(entry = (Entry)it.next()).getKey();
            if ((BlockHitResult)entry.getValue() == null) {
            } else {
               boolean flag = pos2.equals(pos);
               renderer.drawBox(pos2, flag, true, this.colorSetting.getValueRGB());
            }
         }

         renderer.end();
      }
   }

   public Scaffold() {
      super("Scaffold", "Automatically bridges and towers with blocks", ModuleCategory.WORLD);
      Stream[] streams = new Stream[]{Arrays.stream(BlockRegistry.getBlocks("shulkers")), null};
      Block[] blocks2 = new Block[]{Blocks.GRAVEL, null, null, null, null, null, null, null, null, null, null, null, null};
      blocks2[1] = Blocks.SAND;
      blocks2[2] = Blocks.ANVIL;
      blocks2[3] = Blocks.CHIPPED_ANVIL;
      blocks2[4] = Blocks.DAMAGED_ANVIL;
      blocks2[5] = Blocks.COBWEB;
      blocks2[6] = Blocks.SWEET_BERRY_BUSH;
      blocks2[7] = Blocks.POWDER_SNOW;
      blocks2[8] = Blocks.CHEST;
      blocks2[9] = Blocks.ENDER_CHEST;
      blocks2[10] = Blocks.ENCHANTING_TABLE;
      blocks2[11] = Blocks.CAULDRON;
      blocks2[12] = Blocks.HOPPER;
      streams[1] = Arrays.stream(blocks2);
      this.blacklist = new BlockListSetting("Blacklist", "Configure Scaffold Blacklist", (Block[])Streams.concat(streams).toArray(Block[]::new))
         .setVisibility(() -> this.blocks.getValue().equals(ScaffoldBlocks.BLACKLIST));
      Block[] blocks3 = new Block[]{Blocks.STONE, null, null};
      blocks3[1] = Blocks.COBBLESTONE;
      blocks3[2] = Blocks.OBSIDIAN;
      this.whitelist = new BlockListSetting("Whitelist", "Configure Scaffold Whitelist", blocks3)
         .setVisibility(() -> this.blocks.getValue().equals(ScaffoldBlocks.WHITELIST));
      Integer n = 4;
      this.range = new NumberSetting<>("Range", n, 1, 4);
      this.strictSprint = new EnumSetting<>("StrictSprint", "Allows you to sprint on certain anticheats", ScaffoldAntiCheat.OFF).onChange(a -> {
         if (a == ScaffoldAntiCheat.NCP && RotationsModule.INSTANCE != null && (Boolean)RotationsModule.INSTANCE.moveFix.getValue()) {
            this.sendNotification(NotificationType.ERROR, "This feature is incompatible with the MoveFix setting in the Rotations module!");
         }
      });
      Integer n2 = 180;
      this.speed = new NumberSetting<>("Speed", n2, 1, 180);
      Integer n3 = 1;
      this.ticks = new NumberSetting<>("Ticks", n3, 1, 20);
      ColorSetting colorSetting2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 50));
      this.colorSetting = colorSetting2.setThemeSync(true);
      NumberSetting setting = new NumberSetting<>("Extrapolation", 0, 0, 20);
      this.numberSetting = setting.setHidden(true);
      this.weakHashMap = new WeakHashMap<>();
      this.blockPosMap = new LinkedHashMap<>();
      this.holdYLevel = -999.0;
      INSTANCE = this;
      this.swap.addSubSettings(new Setting[]{this.silent});
      this.safewalk.addSubSettings(new Setting[]{this.sneak});
      this.expand.addSubSettings(this.range, this.onlyForward, this.whileMoving);
      this.tower.addSubSettings(new Setting[]{this.strict2});
      this.rotate.addSubSettings(this.speed, this.constant, this.strict, this.instant);
      this.constant.addSubSettings(new Setting[]{this.ticks});
      this.render.addSubSettings(this.colorSetting, this.width, this.depthTest);
      this.registerSettings(this.blocks, this.blacklist, this.whitelist, this.swap, this.safewalk, this.expand, this.tower, this.grimPlace, this.strictSprint, this.holdY, this.delay, this.strictDir, this.raytrace, this.rotate, this.render);
      BlockListConfig blockListConfig = new BlockListConfig("scaffold", "whitelist");
      BlockListConfig blockListConfig2 = new BlockListConfig("scaffold", "blacklist");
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

   private float computeGrimPitch(Vec3 vec) {
      Vec3 vec2 = Globals.mc.player.getEyePosition();
      float f = Globals.mc.player.getXRot();
      Direction dir = Globals.mc.player.getDirection();

      double d = switch (ScaffoldSwitchMap.ints3[dir.getAxis().ordinal()]) {
         case 1 -> {
            yield vec.z - vec2.z;
         }
         case 2 -> vec.x - vec2.x;
         default -> 0.0;
      };

      double d2 = switch (ScaffoldSwitchMap.ints[dir.getAxisDirection().ordinal()]) {
         case 1 -> {
            yield d;

         }
         case 2 -> -d;
         default -> throw new MatchException(null, null);
      };
      return f + Mth.wrapDegrees((float)(-Math.toDegrees(Mth.atan2((float)(vec.y - vec2.y), d2))) - f);
   }

   @Subscribe(stage = Stage.PRE, priority = 1000)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if (!this.blockPosMap.isEmpty()) {
         if ((Boolean)this.rotate.getValue()
            && !(Boolean)this.grimPlace.getValue()
            && (Boolean)this.constant.getValue()
            && !this.timer3.ticksPassed(this.ticks.getValue())) {
            RusherHackAPI.getRotationManager().updateRotation(this.lastYaw, this.lastPitch, 180.0F);
         }

         if (this.strictSprint.getValue() == ScaffoldAntiCheat.NCP) {
            event.setOnGround(false);
            if (RusherHackAPI.getServerState().isPlayerSprinting()) {
               Globals.mc.player.connection.send(new ServerboundPlayerCommandPacket(Globals.mc.player, Action.STOP_SPRINTING));
            }
         }
      }
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      Scaffold scaffold = null;
      BlockHitResult hit = null;
      int n = 0;
      Predicate<ItemStack> predicate = a -> {
         Item item;
         if ((item = a.getItem()) instanceof BlockItem) {
            Block block;
            if ((block = ((BlockItem)item).getBlock()).defaultBlockState().getCollisionShape(Globals.mc.level, BlockPos.ZERO).isEmpty()) {
               return false;
            }

            switch ((ScaffoldBlocks)this.blocks.getValue()) {
               case BLACKLIST:
                  return true;
               case ALL:
                  if (!this.blacklist.contains(block)) {
                     return true;
                  }

                  return false;
               case WHITELIST:
                  return this.whitelist.contains(block);
               default:
                  throw new MatchException(null, null);
            }
         } else {
            return false;
         }
      };
      int n2;
      int n3 = n2 = InventoryUtils.findItem(predicate, true, true);
      this.targetPlacement = null;
      if (n3 >= 36 && ((Boolean)this.swap.getValue() || n2 == InventoryUtils.getSelectedHotbarSlot() + 36 || n2 == 45)) {
         this.blockPosMap = this.findPlacements(n2);
         Pair pair = null;
         Iterator it = this.blockPosMap.entrySet().iterator();

         while (true) {
            if (!it.hasNext()) {
               scaffold = this;
               break;
            }

            Entry entry;
            BlockPos pos = (BlockPos)(entry = (Entry)it.next()).getKey();
            BlockHitResult hit2 = (BlockHitResult)entry.getValue();
            if (this.targetPlacement != null) {
               pair = Pair.of(pos, hit2);
               scaffold = this;
               break;
            }

            if (hit2 == null) {
            } else {
               this.targetPlacement = Pair.of(pos, hit2);
            }
         }

         if (scaffold.targetPlacement != null) {
            if (!Globals.mc.options.keyShift.isDown()) {
               RotationManager rotationManager = RusherHackClient.rusherHackClient.getRotationManager();
               Vec3 vec = MotionPredictor.predictEntityPosition(Globals.mc.player.getEyePosition(), Globals.mc.player, 2);
               BlockHitResult hit3 = (BlockHitResult)this.targetPlacement.right();
               boolean flag = false;
               if ((Boolean)this.rotate.getValue() && !(Boolean)this.grimPlace.getValue()) {
                  if (this.strictSprint.getValue() == ScaffoldAntiCheat.GRIM && !(Boolean)this.strict.getValue()) {
                     Vec3 vec2 = hit3.getBlockPos().getCenter();
                     float f = this.computeGrimPitch(vec2);
                     if (rotationManager.raycastBlock(hit3.getBlockPos(), Globals.mc.player.getYRot(), f).getType() != Type.MISS) {
                        rotationManager.updateRotation(Globals.mc.player.getYRot(), f, this.speed.getValue().intValue());
                     } else {
                        rotationManager.updateRotation(hit3.getBlockPos(), this.speed.getValue().intValue());
                     }
                  } else {
                     BlockPos pos2 = hit3.getBlockPos();
                     Scaffold scaffold2;
                     Direction dir;
                     if ((Boolean)this.strict.getValue()) {
                        dir = hit3.getDirection();
                        scaffold2 = this;
                     } else {
                        dir = null;
                        scaffold2 = this;
                     }

                     rotationManager.updateRotation(vec, pos2, dir, scaffold2.speed.getValue().intValue());
                  }

                  label133: {
                     this.lastYaw = RusherHackClient.rusherHackClient.getRotationManager().serverYaw;
                     this.lastPitch = RusherHackClient.rusherHackClient.getRotationManager().serverPitch;
                     this.timer3.reset();
                     BlockHitResult hit4;
                     if ((hit4 = rotationManager.getLookRaycast(hit3.getBlockPos())).getType() == Type.MISS) {
                        if ((Boolean)this.instant.getValue() && !(Boolean)this.strict.getValue()) {
                           BlockHitResult hit5;
                           if ((hit5 = rotationManager.raycastBlock(hit3.getBlockPos(), this.lastYaw, this.lastPitch)).getType() == Type.MISS) {
                              return;
                           }

                           flag = true;
                           hit = hit5;
                           break label133;
                        }

                        if (!(Boolean)this.grimPlace.getValue()) {
                           return;
                        }
                     }

                     hit = hit4;
                  }

                  if (hit.getDirection() != hit3.getDirection() && (Boolean)this.strict.getValue()) {
                     return;
                  }
               }

               if (this.timer2.ticksPassed(this.delay.getValue())) {
                  BlockState state = Globals.mc.level.getBlockState(hit3.getBlockPos());
                  boolean flag2 = !(Globals.mc.level.getBlockEntity(hit3.getBlockPos()) == null && !state.is(Blocks.ANVIL) && !(state.getBlock() instanceof SlabBlock));

                  label178: {
                     PlayerInput text = PlayerUtils.getInput();
                     if ((Boolean)this.tower.getValue() && text.jumping() && !text.hasHorizontalInput() && (!(Boolean)this.strict2.getValue() || !flag2)) {
                        Globals.mc.player.setDeltaMovement(0.0, 0.42, 0.0);
                        if (this.timer.passed(1500.0)) {
                           Globals.mc.player.setDeltaMovement(0.0, -0.28, 0.0);
                           n = n2;
                           this.timer.reset();
                           break label178;
                        }
                     } else {
                        this.timer2.reset();
                        this.timer.reset();
                     }

                     n = n2;
                  }

                  InteractionHand hand = n < 45 ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                  int n4 = InventoryUtils.getSelectedHotbarSlot();
                  if (hand == InteractionHand.MAIN_HAND) {
                     InventoryUtils.setHotbarSlot(n2 - 36);
                  }

                  if (flag) {
                     Globals.mc
                        .player
                        .connection
                        .send(
                           new PosRot(
                              Globals.mc.player.getX(),
                              Globals.mc.player.getY(),
                              Globals.mc.player.getZ(),
                              this.lastYaw,
                              this.lastPitch,
                              Globals.mc.player.onGround(),
                              Globals.mc.player.horizontalCollision
                           )
                        );
                     ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
                     Globals.mc.player.connection.send(new ServerboundUseItemPacket(hand, 0, this.lastYaw, this.lastPitch));
                  }

                  if ((Boolean)this.grimPlace.getValue()) {
                     AirPlace.INSTANCE.markPendingPlace();
                  }

                  InteractionHelper.placeBlock(hit3, hand, true);
                  this.weakHashMap.put(n2, System.currentTimeMillis());
                  this.direction = hit3.getDirection().getOpposite();
                  if ((Boolean)this.silent.getValue()) {
                     InventoryUtils.setHotbarSlot(n4);
                  }

                  if ((Boolean)this.rotate.getValue()
                     && !(Boolean)this.instant.getValue()
                     && pair != null
                     && pair.second() != null
                     && !(Boolean)this.grimPlace.getValue()) {
                     BlockPos pos3 = (BlockPos)pair.first();
                     BlockHitResult hit6 = (BlockHitResult)pair.second();
                     DebugModule.vec3 = hit6.getLocation();
                     float[] floats = RotationUtils.getRotations(vec, hit6.getLocation());
                     this.lastYaw = floats[0];
                     this.lastPitch = floats[1];
                     float f2 = floats[0];
                     rotationManager.updateRotation(f2, floats[1], this.speed.getValue().intValue());
                  }
               }
            }
         }
      } else {
         this.blockPosMap.clear();
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundContainerSetSlotPacket) {
         int n = ((ClientboundContainerSetSlotPacket)packet).getSlot();
         if (this.weakHashMap.containsKey(n)) {
            long l = this.weakHashMap.get(n);
            if (System.currentTimeMillis() - l <= j) {
               receive.setCancelled(true);
               return;
            }

            this.weakHashMap.remove(n);
         }
      }
   }
}
