package org.rusherhack.client.impl.module.combat;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.util.AutoCrystalBreakData;
import org.rusherhack.client.impl.util.AutoCrystalPlaceData;
import org.rusherhack.client.impl.util.enums.AutoCrystalActionPriority;
import org.rusherhack.client.impl.util.enums.AutoCrystalRenderMode;
import org.rusherhack.client.impl.util.enums.CrystalPlaceResult;
import org.rusherhack.client.impl.util.enums.FeatureListBracketsMode;
import org.rusherhack.client.impl.hud.FeatureListHud;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.movement.Speed;
import org.rusherhack.client.impl.module.player.AutoEat;
import org.rusherhack.client.impl.module.player.Swing;
import org.rusherhack.client.impl.module.render.ESP;
import org.rusherhack.client.impl.module.world.AirPlace;
import org.rusherhack.client.impl.module.world.FastBreak;

import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntIntPair;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.awt.Color;
import java.text.DecimalFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.EndCrystalItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.apache.commons.lang3.tuple.MutablePair;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.InteractionHelper;
import org.rusherhack.client.MotionPredictor;
import org.rusherhack.client.RaycastHelper;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.world.IMixinClientLevel;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.IRotationManager;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.RotationUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.bind.key.NullKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;
import org.rusherhack.core.utils.StringUtils;
import org.rusherhack.core.utils.Timer;

public final class AutoCrystal extends ToggleableModule {
   private int placeCooldown;
   private final NumberSetting<Integer> ticks2;
   private final BooleanSetting visual1 = new BooleanSetting("Visual1", false);
   private final BooleanSetting instant = new BooleanSetting("Instant", "Place a crystal after one is destroyed", true);
   private final NumberSetting<Integer> placeSpeed;
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final NumberSetting<Float> selfDamageRatio = new NumberSetting<>("SelfDamageRatio", "Maximum ratio between target and self damage", 1.0F, 0.1F, 5.0F);
   private final EnumSetting<AutoCrystalMode> mode = new EnumSetting<>("Mode", "Method used for swapping", AutoCrystalMode.SWITCH);
   private final BooleanSetting speeds = new BooleanSetting("Speeds", "How many times per second you are exploding and placing", false);
   private final NumberSetting<Float> wallRange = new NumberSetting<>("WallRange", "Maximum range to crystal if it is hidden", 3.0F, 0.0F, 6.0F);
   private final EnumSetting<AutoCrystalTiming> timing = new EnumSetting<>("Timing", "Timing method used for breaking and placing", AutoCrystalTiming.ALTERNATE);
   private final NumberSetting<Float> selfDamageRatio2 = new NumberSetting<>("SelfDamageRatio", "Maximum ratio between target and self damage", 1.0F, 0.1F, 5.0F);
   private final LongSet placedPositions;
   private final BooleanSetting randomizeSpeed = new BooleanSetting("RandomizeSpeed", "Randomizes rotation speed", false);
   private final BooleanSetting instant2 = new BooleanSetting("Instant", "Destroy placed crystal upon spawning", true);
   private final Map<BlockPos, CrystalPlaceResult> blockPosMap;
   private final NumberSetting<Integer> msWait = new NumberSetting<>("MSWait", "Milliseconds to wait before placing", 0, 0, 50);
   private final BooleanSetting nonFullArmor = new BooleanSetting("NonFullArmor", "Faceplace if target does not have full armor", true);
   private final BooleanSetting box = new BooleanSetting("Box", "Render a box on the current place position", true);
   private final BooleanSetting place = new BooleanSetting("Place", "Place crystals", true);
   private Vec3 renderPos;
   private final BooleanSetting await = new BooleanSetting("Await", "Doesn't attempt to place until you have broken a crystal", true);
   private float lastPlaceDamage;
   private final Timer timer = new Timer();
   private final NumberSetting<Float> width = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final NumberSetting<Integer> ticks3;
   private final Timer timer2 = new Timer();
   private final EnumSetting<AutoCrystalPriority> priority = new EnumSetting<>("Priority", "How targets are selected", AutoCrystalPriority.ANGLE);
   private final Map<EndCrystal, Long> endCrystalMap;
   private EndCrystal endCrystal;
   private final BooleanSetting silent = new BooleanSetting("Silent", "Switch server side only", false);
   private final BooleanSetting clientSync = new BooleanSetting("ClientSync", "Sync placing with the client", true);
   private int prevSlot;
   private LivingEntity livingEntity;
   private final BooleanSetting print1 = new BooleanSetting("Print1", false);
   private EndCrystal endCrystal2;
   private final NumberSetting<Integer> targetExtrapolation = new NumberSetting<>("TargetExtrapolation", "How many ticks in the future to extrapolate", 0, 0, 5);
   private final BooleanSetting rotate = new BooleanSetting("Rotate", "Rotations", true);
   private final BooleanSetting outline = new BooleanSetting("Outline", "Outline the box", true);
   private Direction direction;
   private int switchTicks;
   private final NullSetting explode = new NullSetting("Explode", "Explode crystals");
   private final NumberSetting<Integer> pauseAtHP = new NumberSetting<>("PauseAtHP", "Health to pause on", 2, 0, 36);
   private final BooleanSetting clientSyncSetting = new BooleanSetting("ClientSync", "Sync breaking with the client", true);
   private final BooleanSetting target = new BooleanSetting("Target", "Name of the current target", true);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", "Maximum range to block", 3.0F, 0.0F, 6.0F);
   private Map<BlockPos, Vec3> blockPosMap2;
   private int breakCooldown;
   private final NumberSetting<Integer> ignoreRatioUnder;
   private final List<BlockPos> potentialPlacePositions;
   private final NumberSetting<Integer> speed2;
   private final BooleanSetting motion = new BooleanSetting("Motion", false);
   private final Deque<MutablePair<BlockPos, Integer>> mutablePairQueue;
   private final EnumSetting<AutoCrystalMode> mode2 = new EnumSetting<>("Mode", "Method used for swapping", AutoCrystalMode.SWITCH);
   private final List<BlockPos> blockPosList;
   private final Int2IntMap int2IntMap;
   private final BooleanSetting booleanSetting = new BooleanSetting("1.12.2", "For servers with versions below 1.13", false);
   private LivingEntity livingEntity2;
   private final NumberSetting<Integer> ticksExisted = new NumberSetting<>("TicksExisted", "Minimum ticks a crystal must exist", 0, 0, 20);
   private final NumberSetting<Integer> minDamage2;
   private final NumberSetting<Integer> ignoreRatioUnder2;
   private final ColorSetting colorSetting;
   private boolean switched;
   private final Timer timer3 = new Timer();
   private final BooleanSetting depthTest = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private final BooleanSetting autoSwitch = new BooleanSetting("AutoSwitch", "Switch to a crystal", true);
   private final List<EndCrystal> endCrystalList;
   private final Int2ObjectMap<IntIntPair> attackedCrystals;
   private final BooleanSetting print2 = new BooleanSetting("Print2", false);
   private final BooleanSetting whileMining = new BooleanSetting("WhileMining", "Attempt to place crystals while mining", false);
   private BlockPos blockPos;
   private AutoCrystalPlaceData autoCrystalPlaceData;
   private final BooleanSetting crystalPvPCC = new BooleanSetting("CrystalPvP.CC", "For the server crystalpvp.cc", false).setVisibility(() -> !(Boolean)this.booleanSetting.getValue());
   private BlockPos blockPos2;
   private int targetSlot;
   private final BooleanSetting customFont = new BooleanSetting("CustomFont", "Use custom font renderer", true);
   private final BindSetting force = new BindSetting("Force", "Bind to force faceplacing", NullKey.INSTANCE);
   private final BooleanSetting returnSetting = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent.getValue());
   private final BooleanSetting render = new BooleanSetting("Render", "Place renders", true);
   private final NumberSetting<Integer> speed;
   private final BooleanSetting damage = new BooleanSetting("Damage", "Render the current place position damage", true);
   private int lastDebugTick;
   private final BooleanSetting render2 = new BooleanSetting("Render", "Crystal ESP", false);
   private final Timer timer4 = new Timer();
   private final EnumSetting<AutoCrystalRenderMode> mode3 = new EnumSetting<>("Mode", "Rendering transition style", AutoCrystalRenderMode.STATIC);
   private final NumberSetting<Float> wallRange2 = new NumberSetting<>("WallRange", "Maximum range to block if it is hidden", 3.0F, 0.0F, 6.0F);
   private final NumberSetting<Integer> selfDamageLimit;
   private final NumberSetting<Integer> fadeSpeed;
   private final BooleanSetting silent2 = new BooleanSetting("Silent", "Switch server side only", false);
   private final BooleanSetting whileEating = new BooleanSetting("WhileEating", "Attempt to place crystals while eating", false);
   private final BooleanSetting returnSetting2 = new BooleanSetting("Return", "Returns to the previous item you were holding", true).setVisibility(() -> !(Boolean)this.silent2.getValue());
   private final EnumSetting<AutoCrystalActionPriority> priority2 = new EnumSetting<>("Priority", "What action should run first", AutoCrystalActionPriority.EXPLODE);
   private Vec3i vec3i;
   private final BooleanSetting outline2 = new BooleanSetting("Outline", "Outline the box", true);
   private final BooleanSetting fill = new BooleanSetting("Fill", "Fill the box", true);
   private BlockPos blockPos3;
   private final BooleanSetting tickSequence = new BooleanSetting("TickSequence", false);
   private MutableBlockPos[] sphereOffsets;
   private final EnumSetting<AutoCrystalStrictDir> strictDir = new EnumSetting<>("StrictDir", "Raycast block face", AutoCrystalStrictDir.NORMAL);
   private final NumberSetting<Integer> armorPercent = new NumberSetting<>("ArmorPercent", "Armor damage to start faceplacing", 10, 0, 100);
   private final BooleanSetting depthTest2 = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private final BooleanSetting whileMining2 = new BooleanSetting("WhileMining", "Attempt to attack crystals while mining", true);
   private final BooleanSetting depthTest3 = new BooleanSetting("DepthTest", "Hide hidden sides", false);
   private final BooleanSetting swing = new BooleanSetting("Swing", "Swing hand upon placing a crystal", false);
   private final NullSetting nullSetting;
   private final NumberSetting<Integer> minDamage;
   private final NullSetting predict = new NullSetting("Predict", "Prediction settings");
   private final NumberSetting<Integer> timeout = new NumberSetting<>("Timeout", "Ticks to pause placing", 1, 0, 5);
   private final BooleanSetting waitForRotate = new BooleanSetting("WaitForRotate", "Pause exploding and placing until rotated", true).setVisibility(() -> this.timing.getValue() != AutoCrystalTiming.INSTANT);
   private boolean facePlacing;
   private final BooleanSetting antiWeakness = new BooleanSetting("AntiWeakness", "Switch to a weapon when you have weakness", true);
   private final NumberSetting<Integer> health = new NumberSetting<>("Health", "Health to start faceplacing", 4, 0, 36);
   private final Timer timer5 = new Timer();
   private int predictionSequence;
   private final BooleanSetting visual2 = new BooleanSetting("Visual2", false);
   private static final Direction[] DIRECTIONS;
   private final NumberSetting<Integer> checkLimit;
   private final NumberSetting<Double> slideSpeed = new NumberSetting<>("SlideSpeed", "Speed of box sliding", 1.0, 0.5, 5.0).setVisibility(() -> this.mode3.getValue() == AutoCrystalRenderMode.SLIDE);
   private float lastPitch;
   private final NullSetting damageCalcs = new NullSetting("DamageCalcs", "Calculate damage");
   private final NumberSetting<Integer> ignoreTicks = new NumberSetting<>("IgnoreTicks", "Maximum ticks you can ignore a broken crystal for", 1, 0, 5);
   private final List<LivingEntity> targetCandidates;
   private final ColorSetting colorSetting2;
   private final Map<BlockPos, Long> blockPosMap3;
   private final NumberSetting<Float> range2 = new NumberSetting<>("Range", "Maximum range to crystal", 3.0F, 0.0F, 6.0F);
   private LivingEntity livingEntity3;
   private final BooleanSetting outline3 = new BooleanSetting("Outline", "Outline the box", true);
   private final NumberSetting<Integer> explodeSpeed;
   private final NumberSetting<Integer> unpauseWait = new NumberSetting<>("UnpauseWait", "Ticks to wait before unpausing", 0, 0, 5);
   private boolean needSwitchBack;
   private final BooleanSetting facePlace = new BooleanSetting("FacePlace", "Settings controlling when to faceplace", true);
   private float lastYaw;
   private EndCrystal endCrystal3;
   private final BooleanSetting metadata = new BooleanSetting("Metadata", "What to display on hud", true);
   private boolean silentSwitched;
   public static AutoCrystal INSTANCE;
   private final BooleanSetting render3 = new BooleanSetting("Render", "Target ESP", false);
   private final NumberSetting<Integer> mSWait = new NumberSetting<>("MSWait", "Milliseconds to wait before hitting", 0, 0, 50);
   private final BooleanSetting damages = new BooleanSetting("Damages", "The current damage calculations", false);
   private final NumberSetting<Integer> selfDamageLimit2;
   private final NumberSetting<Integer> hitAttempts;
   private final BooleanSetting latency = new BooleanSetting("Latency", false);
   private final NumberSetting<Float> width2 = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final NullSetting damageCalcs2 = new NullSetting("DamageCalcs", "Calculate damage");
   private final BooleanSetting crystalCount = new BooleanSetting("CrystalCount", "The number of crystals in your inventory", true);
   private Map<EndCrystal, Vec3> endCrystalMap2;
   private final NumberSetting<Integer> facePlaceSpeed;
   private final BooleanSetting fill2 = new BooleanSetting("Fill", "Fill the box", true);
   private final NullSetting miscellaneous = new NullSetting("Miscellaneous", "Miscellaneous settings");
   private final NumberSetting<Integer> selfExtrapolation = new NumberSetting<>("SelfExtrapolation", "How many ticks in the future to extrapolate", 0, 0, 5);
   private BlockPos blockPos4;
   private final BooleanSetting constant = new BooleanSetting("Constant", "Waits a set amount of ticks before resetting", true);
   private LivingEntity livingEntity4;
   private final BooleanSetting whileEating2 = new BooleanSetting("WhileEating", "Attempt to attack crystals while eating", true);
   private final NumberSetting<Integer> ticks;
   private final ColorSetting color = new ColorSetting("Color", "The color of the text", Color.WHITE).setAlphaAllowed(false);
   private final LongSet brokenPositions;
   private int tickCounter;
   private final BooleanSetting basePlace = new BooleanSetting("BasePlace", "Places obsidian if there are no valid positions", false);
   private EndCrystal endCrystal4;
   private final BooleanSetting fillSetting = new BooleanSetting("Fill", "Fill the box", true);
   private int constantRotateTicks;
   private float lastBreakDamage;
   private EndCrystal endCrystal5;
   private final BooleanSetting ignoreTerrain = new BooleanSetting("IgnoreTerrain", "Calculate damage through explodable blocks", true);
   private final ColorSetting colorSetting3;
   private final BooleanSetting swing2 = new BooleanSetting("Swing", "Swing hand upon attacking a crystal", true);
   private final NumberSetting<Float> width3 = new NumberSetting<>("Width", "Width of outline", 2.0F, 0.1F, 3.0F);
   private final DecimalFormat decimalFormat;

   @Subscribe(priority = -2)
   private void onUpdate(EventUpdate event) {
      this.printDebug("start tick");
      if ((Boolean)this.visual1.getValue()) {
         this.blockPosMap.keySet().removeIf(a2 -> {
            if (RaycastHelper.getDistanceToBlock(a2) > 6.0F) {
               boolean flag5 = true;
               return true;
            } else {
               return false;
            }
         });
      }

      if (this.mode3.getValue() == AutoCrystalRenderMode.FADE) {
         this.mutablePairQueue.forEach(a3 -> a3.setRight((Integer)a3.getRight() - this.fadeSpeed.getValue()));
         this.mutablePairQueue.removeIf(a4 -> {
            if ((Integer)a4.getRight() <= 0) {
               boolean flag6 = true;
               return true;
            } else {
               return false;
            }
         });
      }

      this.tickCounter++;
      this.updateCooldowns();
      this.updateRotations(false);
      if (!(Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount() <= this.pauseAtHP.getValue().intValue()) && !AutoTotem.INSTANCE.isActive()) {
         this.updateSphereOffsets();
         this.selectTarget();
         AutoCrystalBreakData autoCrystalBreakData;
         if ((autoCrystalBreakData = this.findBestBreak(this.livingEntity3)) != null) {
            this.endCrystal = autoCrystalBreakData.getCrystal();
            this.lastBreakDamage = autoCrystalBreakData.getValue();
         }

         if (this.endCrystal != null) {
         }

         int n;
         label158: {
            label157: {
               if (this.endCrystal == null && this.endCrystal3 == null) {
                  n = this.placeCooldown;
                  this.placeCooldown--;
                  if (n <= 0) {
                     break label157;
                  }
               }

               if ((Boolean)this.await.getValue()) {
                  n = 1;
                  break label158;
               }
            }

            n = 0;
         }

         boolean flag = (n != 0);
         if (!flag) {
            if (this.priority.getValue() != AutoCrystalPriority.DAMAGE && this.priority.getValue() != AutoCrystalPriority.DAMAGE_RATIO || this.blockPosList.isEmpty()) {
               this.autoCrystalPlaceData = this.getBestPlaceForTarget(this.livingEntity3);
            }

            if (this.autoCrystalPlaceData != null) {
               this.blockPos = this.autoCrystalPlaceData.getPos();
               this.direction = this.autoCrystalPlaceData.getDirection();
               this.lastPlaceDamage = this.autoCrystalPlaceData.getValue2();
            }
         }

         if (this.livingEntity3 != null || this.livingEntity != null || this.livingEntity2 == null) {
            this.livingEntity4 = this.livingEntity3 != null ? this.livingEntity3 : this.livingEntity;
         }

         if (this.endCrystal != null || this.endCrystal3 != null || this.endCrystal5 == null) {
            this.endCrystal4 = this.endCrystal3 != null ? this.endCrystal3 : this.endCrystal;
         }

         if (this.blockPos != null || this.blockPos4 != null || this.blockPos2 == null) {
            if (this.mode3.getValue() != AutoCrystalRenderMode.FADE) {
               this.mutablePairQueue.clear();
            }

            BlockPos pos = this.blockPos4 != null ? this.blockPos4 : this.blockPos;
            if (pos != null) {
               if (this.mode3.getValue() == AutoCrystalRenderMode.FADE) {
                  this.mutablePairQueue.removeIf(a5 -> {
                     MutablePair mutablePair = a5;
                     return ((BlockPos)mutablePair.getLeft()).equals(pos);
                  });
               }

               this.mutablePairQueue.addFirst(MutablePair.of(pos, this.colorSetting3.getAlpha()));
            }
         }

         boolean flag2 = AutoEat.INSTANCE.isEating();
         boolean flag3 = FastBreak.INSTANCE.isActive();
         if (flag2 && !(Boolean)this.whileEating2.getValue() || flag3 && !(Boolean)this.whileMining2.getValue()) {
            this.printDebug("crystal nulled due to eating/mining");
            this.endCrystal = null;
         }

         if (flag2 && !(Boolean)this.whileEating.getValue() || flag3 && !(Boolean)this.whileMining.getValue()) {
            this.printDebug("place pos nulled due to eating/mining");
            this.blockPos = null;
            this.direction = null;
         }

         if (flag) {
            this.printDebug("place pos nulled due to await");
            this.blockPos = null;
            this.direction = null;
         }

         if (this.endCrystal != null && this.endCrystal.tickCount < this.ticksExisted.getValue()) {
            this.printDebug("crystal nulled due to minticksexisted");
            this.endCrystal = null;
         }

         BlockStatePredictionHandler blockStatePredictionHandler;
         BlockStatePredictionHandler blockStatePredictionHandler2 = blockStatePredictionHandler = ((IMixinClientLevel)Globals.mc.level).invokeGetBlockStatePredictionHandler();
         this.predictionSequence = blockStatePredictionHandler.startPredicting().currentSequence();
         blockStatePredictionHandler2.close();
         if (this.endCrystal != null || this.blockPos != null) {
            this.sendAttackPacket(this.endCrystal, this.blockPos);
         } else if ((Boolean)this.basePlace.getValue()) {
            this.switchBack();
         }

         boolean flag4 = false;
         if (this.timing.getValue() != AutoCrystalTiming.SEQUENTIAL) {
            this.executeActions(this.endCrystal, this.blockPos, event.getStage());
            flag4 = true;
         }

         this.printDebug("end tick " + flag4);
      }
   }

   @Subscribe(stage = Stage.PRE, priority = 1000)
   private void onPlayerUpdate(EventPlayerUpdate event) {
      if ((Boolean)this.constant.getValue() && this.constantRotateTicks > 0) {
         RusherHackAPI.getRotationManager().updateRotation(this.lastYaw, this.lastPitch, 180.0F);
         this.constantRotateTicks--;
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      AutoCrystal autoCrystal;
      IRenderer3D renderer;
      AutoCrystal autoCrystal2;
      label71: {
         autoCrystal = this;
         autoCrystal.findBestPlace();
         (renderer = event.getRenderer()).begin(event.getMatrixStack());
         if ((Boolean)autoCrystal.render3.getValue() && autoCrystal.livingEntity4 != null) {
            renderer.setLineWidth(autoCrystal.width2.getValue());
            renderer.setDepthTest((Boolean)autoCrystal.depthTest3.getValue());
            if ((Boolean)autoCrystal.motion.getValue() && autoCrystal.targetExtrapolation.getValue() > 0) {
               Vec3 vec = MotionPredictor.predictEntity(autoCrystal.livingEntity4, autoCrystal.targetExtrapolation.getValue());
               AABB box2 = autoCrystal.livingEntity4.getBoundingBox().move(-vec.x, -vec.y, -vec.z);
               double d = MathUtils.interpolate(vec.x, autoCrystal.livingEntity4.xo, event.getPartialTicks()) + box2.minX;
               double d2 = MathUtils.interpolate(vec.y, autoCrystal.livingEntity4.yo, event.getPartialTicks()) + box2.minY;
               double d3 = MathUtils.interpolate(vec.z, autoCrystal.livingEntity4.zo, event.getPartialTicks()) + box2.minZ;
               renderer.drawBox(
                  d,
                  d2,
                  d3,
                  box2.getXsize(),
                  box2.getYsize(),
                  box2.getZsize(),
                  (Boolean)autoCrystal.fill.getValue(),
                  (Boolean)autoCrystal.outline2.getValue(),
                  autoCrystal.colorSetting.getValueRGB()
               );
               autoCrystal2 = autoCrystal;
               break label71;
            }

            renderer.drawBox(autoCrystal.livingEntity4, event.getPartialTicks(), (Boolean)autoCrystal.fill.getValue(), (Boolean)autoCrystal.outline2.getValue(), autoCrystal.colorSetting.getValueRGB());
         }

         autoCrystal2 = autoCrystal;
      }

      if ((Boolean)autoCrystal2.render2.getValue() && autoCrystal.endCrystal4 != null) {
         renderer.setLineWidth(autoCrystal.width.getValue());
         renderer.setDepthTest((Boolean)autoCrystal.depthTest.getValue());
         renderer.drawBox(autoCrystal.endCrystal4, event.getPartialTicks(), (Boolean)autoCrystal.fillSetting.getValue(), (Boolean)autoCrystal.outline.getValue(), autoCrystal.colorSetting2.getValueRGB());
      }

      label62: {
         if ((Boolean)autoCrystal.render.getValue() && (Boolean)autoCrystal.box.getValue() && !autoCrystal.mutablePairQueue.isEmpty()) {
            renderer.setLineWidth(autoCrystal.width3.getValue());
            renderer.setDepthTest((Boolean)autoCrystal.depthTest2.getValue());
            Iterator it;
            switch (autoCrystal.mode3.getValue().ordinal()) {
               case 0:
                  BlockPos pos = (BlockPos)autoCrystal.mutablePairQueue.peek().getLeft();
                  renderer.drawBox(pos, (Boolean)autoCrystal.fill2.getValue(), (Boolean)autoCrystal.outline3.getValue(), autoCrystal.colorSetting3.getValueRGB());
                  autoCrystal2 = autoCrystal;
                  break label62;
               case 1:
                  Vec3 vec2 = Vec3.atLowerCornerOf((BlockPos)autoCrystal.mutablePairQueue.peek().getLeft());
                  if (autoCrystal.renderPos.equals(Vec3.ZERO)) {
                     autoCrystal.renderPos = vec2;
                     autoCrystal2 = autoCrystal;
                  } else {
                     if (!autoCrystal.renderPos.equals(vec2)) {
                        double d4 = MathUtils.interpolate(vec2.x, autoCrystal.renderPos.x, autoCrystal.slideSpeed.getValue() / 10.0);
                        double d5 = MathUtils.interpolate(vec2.y, autoCrystal.renderPos.y, autoCrystal.slideSpeed.getValue() / 10.0);
                        double d6 = MathUtils.interpolate(vec2.z, autoCrystal.renderPos.z, autoCrystal.slideSpeed.getValue() / 10.0);
                        autoCrystal.renderPos = new Vec3(d4, d5, d6);
                     }

                     autoCrystal2 = autoCrystal;
                  }

                  double d7 = autoCrystal2.renderPos.x;
                  double d8 = autoCrystal.renderPos.y;
                  double d9 = autoCrystal.renderPos.z;
                  double d10 = 1.0;
                  double d11 = 1.0;
                  double d12 = 1.0;
                  if ((Boolean)autoCrystal.depthTest2.getValue()) {
                     d7 -= 0.001;
                     d8 -= 0.001;
                     d9 -= 0.001;
                     d10 += 0.002;
                     d11 += 0.002;
                     d12 += 0.002;
                  }

                  renderer.drawBox(
                     d7, d8, d9, d10, d11, d12, (Boolean)autoCrystal.fill2.getValue(), (Boolean)autoCrystal.outline3.getValue(), autoCrystal.colorSetting3.getValueRGB()
                  );
                  autoCrystal2 = autoCrystal;
                  break label62;
               case 2:
                  for (it = autoCrystal.mutablePairQueue.iterator(); it.hasNext(); ) {
                     MutablePair mutablePair;
                     BlockPos pos2 = (BlockPos)(mutablePair = (MutablePair)it.next()).getLeft();
                     int n = (Integer)mutablePair.getRight();
                     renderer.drawBox(
                        pos2, (Boolean)autoCrystal.fill2.getValue(), (Boolean)autoCrystal.outline3.getValue(), ColorUtils.transparency(autoCrystal.colorSetting3.getValueRGB(), n)
                     );
                  }
            }
         }

         autoCrystal2 = autoCrystal;
      }

      Iterator it2;
      if ((Boolean)autoCrystal2.visual1.getValue()) {
         for (it2 = autoCrystal.blockPosMap.entrySet().iterator(); it2.hasNext(); ) {
            Entry entry = (Entry)it2.next();
            BlockPos pos3 = (BlockPos)entry.getKey();
            renderer.drawBox(pos3, true, true, ColorUtils.transparency(Color.RED.getRGB(), 20));
         }
      }

      renderer.end();
   }

   private void attackCrystal(EndCrystal endCrystal6, int n) {
      if (endCrystal6 == null) {
         this.printDebug("null crystal");
      } else {
         MobEffectInstance mobEffectInstance = Globals.mc.player.getEffect(MobEffects.WEAKNESS);
         MobEffectInstance mobEffectInstance2 = Globals.mc.player.getEffect(MobEffects.STRENGTH);
         AutoCrystal autoCrystal;
         if (mobEffectInstance != null && (mobEffectInstance2 == null || mobEffectInstance.getAmplifier() >= mobEffectInstance2.getAmplifier()) && !ItemUtils.isSword(Globals.mc.player.getMainHandItem())) {
            int n2 = -1;
            int n3;
            if ((Boolean)this.antiWeakness.getValue() && (n3 = InventoryUtils.findItemHotbar(ItemUtils::isSword)) != -1) {
               n2 = n3;
            }

            if (n2 == -1) {
               this.printDebug("failed antiweakness");
               return;
            }

            this.switchToSlot(n2, (Boolean)this.silent2.getValue(), this.mode2.getValue(), (Boolean)this.returnSetting2.getValue(), this.ticks.getValue());
            autoCrystal = this;
         } else {
            autoCrystal = this;
         }

         if (!autoCrystal.timer4.passed(1050.0) && !this.timer4.passed(1000.0 / n)) {
            this.printDebug("crystalling overspeed");
         } else {
            if ((Boolean)this.rotate.getValue() && !RusherHackAPI.getRotationManager().isLookingAt(endCrystal6)) {
               if (this.timing.getValue() != AutoCrystalTiming.INSTANT) {
                  return;
               }

               Vec3 vec;
               if ((vec = this.endCrystalMap2.remove(endCrystal6)) == null) {
                  vec = RaycastHelper.getClosestPointOnEntity(endCrystal6, true);
               }

               float[] floats = RotationUtils.getRotations(vec);
               InteractionHand[] interactionHands;
               int n4 = (interactionHands = InteractionHand.values()).length;
               int n5;
               int n6 = n5 = 0;

               boolean flag;
               while (true) {

                  InteractionHand hand = interactionHands[n5];
                  if (!InteractionHelper.canUseItem(Globals.mc.player.getItemInHand(hand), null)) {
                     ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
                     float f2 = floats[0];
                     Globals.mc.player.connection.send(new ServerboundUseItemPacket(hand, 0, f2, floats[1]));
                     boolean flag2;
                     flag = flag2 = true;
                     break;
                  }

                  n6 = ++n5;
               }

               if (!flag) {
                  float f3 = floats[0];
                  Globals.mc.player.connection.send(new Rot(f3, floats[1], Globals.mc.player.onGround(), Globals.mc.player.horizontalCollision));
               }
            }

            this.endCrystal3 = null;
            if ((Boolean)this.clientSyncSetting.getValue()) {
               Globals.mc.gameMode.attack(Globals.mc.player, endCrystal6);
               autoCrystal = this;
            } else {
               ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
               Globals.mc.player.connection.send(ServerboundInteractPacket.createAttackPacket(endCrystal6, Globals.mc.player.isShiftKeyDown()));
               autoCrystal = this;
               this.endCrystal2 = endCrystal6;
            }

            if ((Boolean)autoCrystal.swing2.getValue()) {
               Globals.mc.player.swing(InteractionHand.MAIN_HAND);
               autoCrystal = this;
            } else {
               Globals.mc.player.connection.send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
               autoCrystal = this;
            }

            autoCrystal.timer4.reset();
            if ((Boolean)this.print2.getValue()) {
               this.printDebug("sent attack packet");
            }

            this.debug("hit");
            int n7 = this.int2IntMap.getOrDefault(endCrystal6.getId(), 0);
            int n8 = n7 + 1;
            this.int2IntMap.put(endCrystal6.getId(), n8);
            if (n8 >= this.hitAttempts.getValue()) {
               this.endCrystalList.remove(endCrystal6);
            }

            this.attackedCrystals.put(endCrystal6.getId(), IntIntPair.of(0, this.tickCounter));
            this.endCrystalMap.put(endCrystal6, System.currentTimeMillis());
         }
      }
   }

   private boolean isValidTarget(LivingEntity living) {
      if (!(Boolean)this.facePlace.getValue()) {
         return false;
      }

      if (((IKey)this.force.getValue()).isKeyDown()) {
         return true;
      }

      if (living.getHealth() + living.getAbsorptionAmount() <= this.health.getValue().intValue()) {
         return true;
      }

      Iterator it = PlayerUtils.getArmorStacks(living).iterator();

      label41:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ItemStack stack = (ItemStack)it.next();
            if ((Boolean)this.nonFullArmor.getValue() && (stack.isEmpty() || stack.is(Items.ELYTRA))) {
               return true;
            }

            if (!stack.isEmpty()) {
               if (ItemUtils.getDurability(stack) * 100.0F <= this.armorPercent.getValue().intValue()) {
                  return true;
               }
               continue label41;
            }
         }

         return false;
      }
   }

   @Subscribe
   private void onEntityRemove(EventEntity$Remove remove) {
      int n = remove.getEntity().getId();
      if (remove.getEntity() instanceof LivingEntity) {
         this.targetCandidates.removeIf(a2 -> {
            LivingEntity living = a2;
            int n2 = n;
            if (living.getId() == n2) {
               return true;
            } else {
               return false;
            }
         });
      } else {
         Entity entity;
         if ((entity = remove.getEntity()) instanceof EndCrystal) {
            EndCrystal endCrystal6 = (EndCrystal)entity;
            this.endCrystalList.remove(endCrystal6);
            this.int2IntMap.remove(n);
            this.attackedCrystals.remove(n);
            if (this.endCrystalMap.containsKey(endCrystal6)) {
               long l = this.endCrystalMap.remove(endCrystal6);
               long l2 = System.currentTimeMillis();
               if ((Boolean)this.latency.getValue()) {
                  ChatUtils.print("Broke in " + (l2 - l) + " MS");
               }

               this.brokenPositions.add(l2);
            }
         }
      }

      if (Globals.mc.player != null) {
         Entity entity2;
         if ((Boolean)this.instant.getValue() && (this.livingEntity3 != null || this.livingEntity2 != null) && (entity2 = remove.getEntity()) instanceof EndCrystal) {
            EndCrystal endCrystal7;
            EndCrystal endCrystal8 = endCrystal7 = (EndCrystal)entity2;
            BlockPos pos = endCrystal8.blockPosition().below();
            if (!endCrystal8.equals(this.endCrystal2) || this.endCrystal != null && !endCrystal7.equals(this.endCrystal)) {
               return;
            }

            boolean flag;
            BlockPos pos2;
            if (this.blockPos != null) {
               flag = true;
               pos2 = pos;
            } else {
               flag = false;
               pos2 = pos;
            }

            boolean flag2 = !pos2.equals(this.blockPos);

            if (flag & flag2) {
               return;
            }

            AutoCrystal autoCrystal;
            switch ((AutoCrystalRenderMode)this.mode3.getValue()) {
               case STATIC:
               case SLIDE:
                  autoCrystal = this;
                  this.mutablePairQueue.clear();
                  break;
               case FADE:
                  this.mutablePairQueue.removeIf(a3 -> {
                     MutablePair mutablePair = a3;
                     BlockPos pos3 = pos;
                     return ((BlockPos)mutablePair.getLeft()).equals(pos3);
                  });
               default:
                  autoCrystal = this;
            }

            autoCrystal.mutablePairQueue.addFirst(MutablePair.of(this.blockPos4 = pos, this.colorSetting3.getAlpha()));
            this.timer3.reset();
            this.livingEntity = this.livingEntity4 = this.livingEntity3 != null ? this.livingEntity3 : this.livingEntity2;
            this.sendAttackPacket(null, this.blockPos4);
         }
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundSoundPacket) {
         ClientboundSoundPacket packet2 = (ClientboundSoundPacket)packet;
         RusherHackAPI.schedule(
            () -> {
               if (packet2.getSource() == SoundSource.BLOCKS && SoundEvents.GENERIC_EXPLODE.is(packet2.getSound())) {
                  double x = packet2.getX();
                  double y2 = packet2.getY();
                  double z2 = packet2.getZ();
                  Vec3 vec = new Vec3(x, y2, z2);
                  AABB box2 = new AABB(
                     Mth.floor(x - 12.0 - 1.0),
                     Mth.floor(y2 - 12.0 - 1.0),
                     Mth.floor(z2 - 12.0 - 1.0),
                     Mth.floor(x + 12.0 + 1.0),
                     Mth.floor(y2 + 12.0 + 1.0),
                     Mth.floor(z2 + 12.0 + 1.0)
                  );
                  Iterator it = Globals.mc.level.getEntitiesOfClass(EndCrystal.class, box2).iterator();

                  label23:
                  while (true) {
                     Iterator it2 = it;

                     while (it2.hasNext()) {
                        EndCrystal endCrystal6;
                        EndCrystal endCrystal7 = endCrystal6 = (EndCrystal)it.next();
                        double d = Math.sqrt(endCrystal7.distanceToSqr(vec)) / 12.0;
                        double d2 = x = endCrystal7.getX() - x;
                        double d3 = d2 * d2;
                        double d4 = y2 = endCrystal6.getEyeY() - y2;
                        double d5 = d3 + d4 * d4;
                        d4 = z2 = endCrystal6.getZ() - z2;
                        double d6 = Math.sqrt(d5 + d4 * d4);
                        if (d > 1.0) {
                           continue label23;
                        }

                        if (d6 == 0.0) {
                           it2 = it;
                        } else {
                           x /= d6;
                           y2 /= d6;
                           z2 /= d6;
                           it2 = it;
                           endCrystal6.remove(RemovalReason.KILLED);
                           Globals.mc.level.removeEntity(endCrystal6.getId(), RemovalReason.KILLED);
                        }
                     }

                     return;
                  }
               }
            }
         );
      }
   }

   private void sendAttackPacket(EndCrystal endCrystal6, BlockPos pos) {
      if ((Boolean)this.rotate.getValue()) {
         IRotationManager rotationManager = RusherHackAPI.getRotationManager();
         int n = this.randomizeSpeed.getValue() ? ThreadLocalRandom.current().nextInt(20) - 10 : 0;
         AutoCrystal autoCrystal;
         if (endCrystal6 != null) {
            Vec3 vec;
            if ((vec = this.endCrystalMap2.remove(endCrystal6)) == null) {
               vec = RaycastHelper.getClosestPointOnEntity(endCrystal6, true);
            }

            float[] floats = RotationUtils.getRotations(vec);
            float f2 = floats[0];
            rotationManager.updateRotation(f2, floats[1], this.explodeSpeed.getValue() + n);
            autoCrystal = this;
            this.printDebug("rotating to end crystal");
         } else {
            if (pos != null) {
               if (!Globals.mc.player.isHolding(Items.END_CRYSTAL)
                  && (!(Boolean)this.autoSwitch.getValue() || InventoryUtils.findItemHotbar(Items.END_CRYSTAL) == -1)) {
                  return;
               }

               Vec3 vec2;
               if ((vec2 = this.blockPosMap2.remove(pos)) == null) {
                  Direction dir = this.direction != null ? this.direction : Direction.UP;
                  vec2 = RaycastHelper.getHitVec(pos, dir, true);
               }

               float[] floats2 = RotationUtils.getRotations(vec2);
               float f3 = floats2[0];
               rotationManager.updateRotation(f3, floats2[1], this.placeSpeed.getValue() + n);
               this.printDebug("rotating to block pos");
            }

            autoCrystal = this;
         }

         autoCrystal.constantRotateTicks = this.ticks3.getValue();
         this.lastYaw = RusherHackClient.rusherHackClient.getRotationManager().serverYaw;
         this.lastPitch = RusherHackClient.rusherHackClient.getRotationManager().serverPitch;
      }
   }

   private AutoCrystalPlaceData evaluatePlace(BlockPos pos, LivingEntity living, BlockPos pos2, float f2) {
      Direction dir = null;
      Vec3 vec = null;
      Direction[] directions = DIRECTIONS;
      int n = DIRECTIONS.length;
      int n2;
      int n3 = n2 = 0;

      Direction dir2;
      while (true) {
         if (n3 >= n) {
            dir2 = dir;
            break;
         }

         Direction dir3;
         Vec3 vec2;
         label127: {
            dir3 = directions[n2];
            if ((!(Boolean)this.booleanSetting.getValue() || dir3 != Direction.UP || pos.getY() < WorldUtils.getMaxY())
               && ExplosionDamageHelper.getBlockState(pos.relative(dir3)).canBeReplaced()
               && (this.strictDir.getValue() == AutoCrystalStrictDir.OFF || RaycastHelper.isFaceVisible(pos, dir3))) {
               float f3;
               if (!((f3 = RotationHelper.eyeDistanceTo(vec2 = RaycastHelper.getHitVec(pos, dir3, true))) > this.range.getValue())) {
                  if (!(f3 > this.wallRange2.getValue())) {
                     break label127;
                  }

                  BlockHitResult hit;
                  boolean flag = !(hit = RaycastHelper.raycast(Globals.mc.player.getEyePosition(), vec2, Block.OUTLINE, Fluid.NONE, Globals.mc.player))
                     .getBlockPos()
                     .equals(pos);

                  boolean flag2 = flag;
                  if (hit.getDirection() != dir3) {
                     flag = true;
                  } else {
                     flag = false;
                  }

                  boolean flag3 = flag;
                  if (hit.getType() != Type.BLOCK || !flag2 && !flag3) {
                     break label127;
                  }
               }
            }

            n3 = ++n2;
            continue;
         }

         dir = dir3;
         vec = vec2;
         dir2 = dir;
         break;
      }

      if (dir2 == null) {
         return new AutoCrystalPlaceData(pos, null, 0.0F, 0.0F, CrystalPlaceResult.INVALID_FACES);
      }

      float f4 = ExplosionDamageHelper.calculateCrystalDamageAtBlock(pos, Globals.mc.player, (Boolean)this.ignoreTerrain.getValue(), this.motion.getValue() ? this.selfExtrapolation.getValue() : 0);
      if ((this.selfDamageLimit2.getValue() <= 0 || !(f4 > this.selfDamageLimit2.getValue().intValue()))
         && !(f4 >= Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount())) {
         float f5;
         if ((f5 = ExplosionDamageHelper.calculateCrystalDamageAtBlock(pos, living, (Boolean)this.ignoreTerrain.getValue(), this.motion.getValue() ? this.targetExtrapolation.getValue() : 0))
               < living.getHealth() + living.getAbsorptionAmount()
            && f5 > this.ignoreRatioUnder2.getValue().intValue()
            && f4 > 0.0F
            && f5 > 0.0F
            && f4 / f5 > this.selfDamageRatio.getValue()) {
            return new AutoCrystalPlaceData(pos, null, 0.0F, 0.0F, CrystalPlaceResult.DAMAGE_RATIO);
         }

         if ((Boolean)this.rotate.getValue() && this.placeSpeed.getValue() < 180 && pos2 != null && Math.abs(f2 - f5) < 1.0F) {
            Vec3 vec3 = pos2.getCenter();
            float f6 = RotationHelper.getAngleDistance(vec3, true);
            Vec3 vec4 = pos.getCenter();
            if (RotationHelper.getAngleDistance(vec4, true) > f6) {
               return new AutoCrystalPlaceData(pos, null, 0.0F, 0.0F, CrystalPlaceResult.CROSSHAIR_PRIORITY);
            }
         } else if (f5 < f2) {
            return new AutoCrystalPlaceData(pos, null, 0.0F, 0.0F, CrystalPlaceResult.DAMAGE_PRIORITY);
         }

         this.blockPosMap2.put(pos, vec);
         return new AutoCrystalPlaceData(pos, dir, f4, f5, CrystalPlaceResult.SUCCESS);
      } else {
         return new AutoCrystalPlaceData(pos, null, 0.0F, 0.0F, CrystalPlaceResult.SELF_DAMAGE);
      }
   }

   static {
      Direction[] directions = new Direction[]{Direction.UP, null, null, null, null, null};
      directions[1] = Direction.DOWN;
      directions[2] = Direction.NORTH;
      directions[3] = Direction.SOUTH;
      directions[4] = Direction.EAST;
      directions[5] = Direction.WEST;
      DIRECTIONS = directions;
   }

   @Override
   public String getMetadata() {
      if (!(Boolean)this.metadata.getValue()) {
         return "";
      }

      boolean flag = FeatureListHud.INSTANCE.metadata.getValue() == FeatureListBracketsMode.BRACKETS;

      StringJoiner joiner = new StringJoiner(flag ? ChatFormatting.GRAY + "] [" + ChatFormatting.RESET : " ");
      if ((Boolean)this.target.getValue() && this.livingEntity4 != null) {
         joiner.add(EntityUtils.getNameForEntity(this.livingEntity4));
      }

      if ((Boolean)this.crystalCount.getValue()) {
         joiner.add(String.valueOf(InventoryUtils.getItemCount(Items.END_CRYSTAL, false, true)));
      }

      if ((Boolean)this.damages.getValue()) {
         String str = this.decimalFormat.format(this.lastBreakDamage);
         String str2;
         AutoCrystal autoCrystal;
         if (flag) {
            str2 = ", ";
            autoCrystal = this;
         } else {
            str2 = ",";
            autoCrystal = this;
         }

         joiner.add(str + str2 + autoCrystal.decimalFormat.format(this.lastPlaceDamage));
      }

      if ((Boolean)this.speeds.getValue()) {
         int size = this.brokenPositions.size();
         String str3;
         AutoCrystal autoCrystal2;
         if (flag) {
            str3 = ", ";
            autoCrystal2 = this;
         } else {
            str3 = ",";
            autoCrystal2 = this;
         }

         joiner.add(size + str3 + autoCrystal2.placedPositions.size());
      }

      return String.valueOf(joiner);
   }

   private boolean isValidCrystal(Entity entity) {
      if (entity instanceof LivingEntity living) {
         this.targetCandidates.add(living);
         return true;
      } else if (entity instanceof EndCrystal endCrystal6) {
         if (this.int2IntMap.getOrDefault(endCrystal6.getId(), 0) > this.hitAttempts.getValue()) {
            return false;
         }

         this.endCrystalList.add(endCrystal6);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void onEnable() {
      this.updateRotations(true);
      this.resetState();
   }

   public static void recordExternalAttack(int n, int n2) {
      Globals.mc.gameMode.handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, n, n2, ClickType.SWAP, Globals.mc.player);
      Globals.mc.gameMode.tick();
      if (!(Globals.mc.screen instanceof AbstractContainerScreen)) {
         Globals.mc.player.connection.send(new ServerboundContainerClosePacket(Globals.mc.player.containerMenu.containerId));
      }
   }

   private void debug(String str) {
      if ((Boolean)this.tickSequence.getValue()) {
         ChatUtils.print(this.tickCounter - this.lastDebugTick + ", " + str);
         this.lastDebugTick = this.tickCounter;
      }
   }

   public AutoCrystal() {
      super("AutoCrystal", "Automatically places and explodes end crystals for crystal pvp", ModuleCategory.COMBAT);
      CollapsibleSettingGroup collapsibleSettingGroup2 = new CollapsibleSettingGroup("Targeting", "How targets are selected");
      this.collapsibleSettingGroup = collapsibleSettingGroup2.withDefaults(true, false).onChangeGroup(this::resetState);
      Integer n = 5;
      this.checkLimit = new NumberSetting<>("CheckLimit", "Maximum targets to check while selecting", n, 1, 10);
      ColorSetting colorSetting4 = new ColorSetting("Color", "The color of the box", ColorUtils.transparency(Color.WHITE, 64));
      this.colorSetting = colorSetting4.setThemeSync(true);
      Integer n2 = 20;
      this.speed = new NumberSetting<>("Speed", "Maximum crystal attacks per second", n2, 1, 20);
      Integer n3 = 2;
      this.hitAttempts = new NumberSetting<>("HitAttempts", "Maximum times you can attack a crystal", n3, 1, 5);
      Integer n4 = 8;
      this.minDamage = new NumberSetting<>("MinDamage", "Minimum damage a crystal should do to the target", n4, 1, 20);
      Integer n5 = 6;
      this.selfDamageLimit = new NumberSetting<>("SelfDamageLimit", "Maximum damage a crystal should do to you", n5, 1, 20);
      Integer n6 = 4;
      this.ignoreRatioUnder = new NumberSetting<>("IgnoreRatioUnder", "Override ratio when damage is under this", n6, 1, 20);
      Integer n7 = 10;
      this.ticks = new NumberSetting<>("Ticks", "Ticks to wait until you swap back", n7, 1, 20);
      colorSetting4 = new ColorSetting("Color", "The color of the box", ColorUtils.transparency(Color.WHITE, 64));
      this.colorSetting2 = colorSetting4.setThemeSync(true);
      n2 = 20;
      this.speed2 = new NumberSetting<>("Speed", "Maximum crystal places per second", n2, 1, 20);
      Integer n8 = 8;
      this.minDamage2 = new NumberSetting<>("MinDamage", "Minimum damage a crystal should do to the target", n8, 1, 20);
      n4 = 6;
      this.selfDamageLimit2 = new NumberSetting<>("SelfDamageLimit", "Maximum damage a crystal should do to you", n4, 1, 20);
      Integer n9 = 4;
      this.ignoreRatioUnder2 = new NumberSetting<>("IgnoreRatioUnder", "Override ratio when damage is under this", n9, 1, 20);
      Integer n10 = 10;
      this.ticks2 = new NumberSetting<>("Ticks", "Ticks to wait until you swap back", n10, 1, 20);
      n8 = 20;
      this.facePlaceSpeed = new NumberSetting<>("Speed", "Maximum faceplaces per second", n8, 1, 20);
      Integer n11 = 5;
      this.fadeSpeed = new NumberSetting<>("FadeSpeed", "Speed of box fading", n11, 1, 10).setVisibility(() -> this.mode3.getValue() == AutoCrystalRenderMode.FADE);
      ColorSetting colorSetting5 = new ColorSetting("Color", "The color of the box", ColorUtils.transparency(Color.WHITE, 64));
      this.colorSetting3 = colorSetting5.setThemeSync(true);
      Integer n12 = 1;
      this.ticks3 = new NumberSetting<>("Ticks", "Ticks to wait before resetting", n12, 1, 20);
      Integer n13 = 180;
      this.explodeSpeed = new NumberSetting<>("ExplodeSpeed", "Speed of rotation", n13, 1, 180);
      Integer n14 = 180;
      this.placeSpeed = new NumberSetting<>("PlaceSpeed", "Speed of rotation", n14, 1, 180);
      NullSetting nullSetting2 = new NullSetting("Debug");
      this.nullSetting = nullSetting2.setHidden(true);
      this.decimalFormat = new DecimalFormat("#.#");
      this.targetCandidates = new ArrayList<>();
      this.endCrystalList = new ArrayList<>();
      this.int2IntMap = new Int2IntOpenHashMap();
      this.attackedCrystals = new Int2ObjectOpenHashMap();
      this.blockPosList = new ArrayList<>();
      this.potentialPlacePositions = new ArrayList<>();
      this.brokenPositions = new LongOpenHashSet();
      this.placedPositions = new LongOpenHashSet();
      this.endCrystalMap = new WeakHashMap<>();
      this.blockPosMap3 = new Object2LongOpenHashMap();
      this.blockPosMap = new HashMap<>();
      this.mutablePairQueue = new ArrayDeque<>();
      this.targetSlot = -999;
      this.prevSlot = -999;
      this.renderPos = Vec3.ZERO;
      this.vec3i = Vec3i.ZERO;
      this.endCrystalMap2 = new Object2ObjectOpenHashMap();
      this.blockPosMap2 = new Object2ObjectOpenHashMap();
      this.lastDebugTick = 0;
      INSTANCE = this;
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "target", () -> this.livingEntity3);
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "crystal", () -> this.endCrystal);
      RusherHackClient.rusherHackClient.getFieldRegistry().registerField(this, "placePos", () -> this.blockPos);
      this.clientSyncSetting.setHidden(true);
      this.constant.setHidden(true);
      this.unpauseWait.setHidden(true);
      this.randomizeSpeed.setHidden(true);
      this.collapsibleSettingGroup.addSubSettings(this.priority, this.checkLimit, this.render3);
      this.render3.addSubSettings(this.colorSetting, this.fill, this.outline2, this.depthTest3);
      this.outline2.addSubSettings(new Setting[]{this.width2});
      this.explode.addSubSettings(this.speed, this.range2, this.wallRange, this.hitAttempts, this.ticksExisted, this.damageCalcs2, this.instant2, this.clientSyncSetting, this.antiWeakness, this.whileEating2, this.whileMining2, this.render2);
      this.damageCalcs2.addSubSettings(this.minDamage, this.selfDamageLimit, this.selfDamageRatio2, this.ignoreRatioUnder);
      this.instant2.addSubSettings(new Setting[]{this.mSWait});
      this.antiWeakness.addSubSettings(new Setting[]{this.returnSetting2});
      this.returnSetting2.addSubSettings(new Setting[]{this.ticks});
      this.render2.addSubSettings(this.swing2, this.colorSetting2, this.fillSetting, this.outline, this.depthTest);
      this.outline.addSubSettings(new Setting[]{this.width});
      this.place.addSubSettings(this.speed2, this.range, this.wallRange2, this.ignoreTicks, this.damageCalcs, this.instant, this.basePlace, this.await, this.clientSync, this.booleanSetting, this.crystalPvPCC, this.ignoreTerrain, this.autoSwitch, this.facePlace, this.whileEating, this.whileMining, this.render);
      this.damageCalcs.addSubSettings(this.minDamage2, this.selfDamageLimit2, this.selfDamageRatio, this.ignoreRatioUnder2);
      this.instant.addSubSettings(new Setting[]{this.msWait});
      this.await.addSubSettings(new Setting[]{this.timeout});
      this.autoSwitch.addSubSettings(this.mode, this.silent, this.returnSetting);
      this.returnSetting.addSubSettings(new Setting[]{this.ticks2});
      this.facePlace.addSubSettings(this.health, this.armorPercent, this.nonFullArmor, this.facePlaceSpeed, this.force);
      this.render.addSubSettings(this.swing, this.damage, this.box);
      this.damage.addSubSettings(this.customFont, this.color);
      this.box.addSubSettings(this.mode3, this.slideSpeed, this.fadeSpeed, this.colorSetting3, this.fill2, this.outline3, this.depthTest2);
      this.outline3.addSubSettings(new Setting[]{this.width3});
      this.rotate.addSubSettings(this.constant, this.waitForRotate, this.explodeSpeed, this.placeSpeed, this.randomizeSpeed, this.strictDir);
      this.constant.addSubSettings(new Setting[]{this.ticks3});
      this.waitForRotate.addSubSettings(new Setting[]{this.unpauseWait});
      this.predict.addSubSettings(new Setting[]{this.motion});
      this.motion.addSubSettings(this.targetExtrapolation, this.selfExtrapolation);
      this.miscellaneous.addSubSettings(this.pauseAtHP, this.timing, this.priority2, this.metadata);
      this.metadata.addSubSettings(this.target, this.crystalCount, this.damages, this.speeds);
      this.nullSetting.addSubSettings(this.print1, this.print2, this.visual1, this.visual2, this.tickSequence, this.latency);
      this.registerSettings(this.collapsibleSettingGroup, this.explode, this.place, this.rotate, this.predict, this.miscellaneous, this.nullSetting);
   }

   private boolean isBlockedByEntity(BlockPos pos, Entity entity) {
      if (pos.equals(entity.blockPosition().offset(Direction.NORTH.getUnitVec3i()))) {
         return true;
      } else if (pos.equals(entity.blockPosition().offset(Direction.SOUTH.getUnitVec3i()))) {
         return true;
      } else if (pos.equals(entity.blockPosition().offset(Direction.WEST.getUnitVec3i()))) {
         return true;
      } else if (pos.equals(entity.blockPosition().offset(Direction.EAST.getUnitVec3i()))) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onPlayerUpdate2(EventPlayerUpdate event) {
      boolean flag = false;
      if (this.timing.getValue() != AutoCrystalTiming.VANILLA) {
         this.executeActions(this.endCrystal, this.blockPos, event.getStage());
         flag = true;
      }

      this.printDebug("post tick " + flag);
   }

   private void findBestPlace() {
      if (!(Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount() <= this.pauseAtHP.getValue().intValue()) && !AutoTotem.INSTANCE.isActive()) {
         boolean flag = AutoEat.INSTANCE.isEating();
         boolean flag2 = FastBreak.INSTANCE.isActive();
         if (flag && !(Boolean)this.whileEating2.getValue() || flag2 && !(Boolean)this.whileMining2.getValue()) {
            this.endCrystal3 = null;
         }

         if (flag && !(Boolean)this.whileEating.getValue() || flag2 && !(Boolean)this.whileMining.getValue()) {
            this.blockPos4 = null;
         }

         if (this.endCrystal3 != null || this.blockPos4 != null) {
            if (this.livingEntity != null && this.collapsibleSettingGroup.matches(this.livingEntity)) {
               if (!(Boolean)this.rotate.getValue() || !this.shouldPause(this.endCrystal3, this.blockPos4)) {
                  AutoCrystalBreakData autoCrystalBreakData;
                  if (this.endCrystal3 != null
                     && this.timer.passed(this.mSWait.getValue().intValue())
                     && (autoCrystalBreakData = this.evaluateBreak(this.endCrystal3, this.livingEntity, null, Math.min(0.5F, this.minDamage.getValue().intValue()))) != null) {
                     boolean flag3 = this.isValidTarget(this.livingEntity) && this.isBlockedByEntity(this.endCrystal3.blockPosition().below(), this.livingEntity);

                     if (autoCrystalBreakData.value() >= this.minDamage.getValue().intValue() || flag3) {
                        this.endCrystal = null;
                        this.attackCrystal(this.endCrystal3, 1000);
                     }
                  }

                  if (this.blockPos4 != null && this.timer3.passed(this.msWait.getValue().intValue())) {
                     MutableBlockPos mutableBlockPos = this.blockPos4.mutable();
                     double d = !this.booleanSetting.getValue() && this.crystalPvPCC.getValue() ? 2.0 : 3.0;
                     AABB box2 = new AABB(mutableBlockPos.getX(), mutableBlockPos.getY() + 1.0, mutableBlockPos.getZ(), mutableBlockPos.getX() + 1.0, mutableBlockPos.getY() + d, mutableBlockPos.getZ() + 1.0);
                     List list = Globals.mc.level.getEntities(null, box2);
                     BlockState state;
                     AutoCrystalPlaceData autoCrystalPlaceData2;
                     if (((state = ExplosionDamageHelper.getBlockState(mutableBlockPos)).is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK))
                        && this.checkPlacePosition(mutableBlockPos, list, box2) == CrystalPlaceResult.SUCCESS
                        && (autoCrystalPlaceData2 = this.evaluatePlace(this.blockPos4, this.livingEntity, null, Math.min(0.5F, this.minDamage2.getValue().intValue()))).crystalPlaceResult() == CrystalPlaceResult.SUCCESS) {
                        boolean flag4 = this.isValidTarget(this.livingEntity) && this.isBlockedByEntity(this.blockPos4, this.livingEntity);

                        this.facePlacing = flag4;
                        if (autoCrystalPlaceData2.value2() >= this.minDamage2.getValue().intValue() || this.facePlacing) {
                           this.blockPos = null;
                           this.placeCrystal(this.blockPos4, autoCrystalPlaceData2.direction(), 1000);
                        }
                     }
                  }

                  this.updateCooldowns();
               }
            }
         }
      }
   }

   private AutoCrystalBreakData findBestBreak(LivingEntity living) {
      if (living == null) {
         return null;
      }

      this.printDebug(String.format("selecting a crystal from %s possible crystals", new Object[]{this.endCrystalList.size()}));
      EndCrystal endCrystal6 = null;
      float f2 = Math.min(0.5F, this.minDamage.getValue().intValue());
      Iterator it = this.endCrystalList.iterator();

      while (it.hasNext()) {
         EndCrystal endCrystal7;
         if ((endCrystal7 = (EndCrystal)it.next()).tickCount < this.ticksExisted.getValue() && endCrystal6 != null && endCrystal6.tickCount >= this.ticksExisted.getValue()) {
         } else {
            AutoCrystalBreakData autoCrystalBreakData;
            if ((autoCrystalBreakData = this.evaluateBreak(endCrystal7, living, endCrystal6, f2)) == null) {
            } else {
               endCrystal6 = autoCrystalBreakData.crystal();
               f2 = autoCrystalBreakData.value();
            }
         }
      }

      if (endCrystal6 == null) {
         this.printDebug("failed to find any valid crystals");
         return null;
      }

      boolean flag = this.isValidTarget(living) && this.isBlockedByEntity(endCrystal6.blockPosition().below(), living);

      if (f2 < this.minDamage.getValue().intValue() && !flag) {
         Object[] args = new Object[]{this.minDamage.getValue(), null};
         args[1] = f2;
         this.printDebug(String.format("failed to find a crystal with enough damage: %s, %s", args));
         return null;
      } else {
         this.printDebug("successfully found a crystal");
         return new AutoCrystalBreakData(endCrystal6, f2);
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      this.isValidCrystal(add.getEntity());
      Entity entity = add.getEntity();
      if (entity instanceof EndCrystal endCrystal6 && this.blockPosMap3.containsKey(endCrystal6.blockPosition().below())) {
         long l = this.blockPosMap3.remove(endCrystal6.blockPosition().below());
         long l2 = System.currentTimeMillis();
         if ((Boolean)this.latency.getValue()) {
            ChatUtils.print("Placed in " + (l2 - l) + " MS");
         }

         this.placedPositions.add(l2);
      }

      if (Globals.mc.player != null) {
         Entity entity2;
         if ((Boolean)this.instant2.getValue() && (this.livingEntity3 != null || this.livingEntity2 != null) && (entity2 = add.getEntity()) instanceof EndCrystal) {
            EndCrystal endCrystal7;
            BlockPos pos;
            if (!(pos = (endCrystal7 = (EndCrystal)entity2).blockPosition().below()).equals(this.blockPos3) || this.endCrystal != null && !endCrystal7.equals(this.endCrystal)) {
               return;
            }

            boolean flag;
            BlockPos pos2;
            if (this.blockPos != null) {
               flag = true;
               pos2 = pos;
            } else {
               flag = false;
               pos2 = pos;
            }

            boolean flag2 = !pos2.equals(this.blockPos);

            if (flag & flag2) {
               return;
            }

            this.timer.reset();
            this.endCrystal3 = this.endCrystal4 = endCrystal7;
            this.livingEntity = this.livingEntity4 = this.livingEntity3 != null ? this.livingEntity3 : this.livingEntity2;
            this.sendAttackPacket(this.endCrystal3, null);
         }
      }
   }

   private void switchToSlot(int n, boolean flag, AutoCrystalMode autoCrystalMode, boolean flag2, int n2) {
      if (this.prevSlot == -999) {
         this.prevSlot = InventoryUtils.getSelectedHotbarSlot();
      }

      this.targetSlot = n;
      this.needSwitchBack = flag;
      this.silentSwitched = flag2;
      AutoCrystal autoCrystal;
      switch (autoCrystalMode) {
         case SWITCH:
            autoCrystal = this;
            boolean flag3 = false;
            InventoryUtils.setHotbarSlot(this.targetSlot % 9);
            break;
         case SWAP:
            recordExternalAttack(this.targetSlot, InventoryUtils.getSelectedHotbarSlot());
            this.switched = true;
         default:
            autoCrystal = this;
      }

      autoCrystal.switchTicks = n2 + 1;
      this.timer2.reset();
   }

   @Subscribe
   public void onInteract(EventInteract event) {
      Entity entity;
      if (event.getAction() == EventInteract$Action.ATTACK && (entity = event.getTargetEntity()) instanceof EndCrystal) {
         EndCrystal endCrystal6 = (EndCrystal)entity;
         this.endCrystal2 = endCrystal6;
      }
   }

   @Override
   public void onDisable() {
      this.switchTicks = 0;
      this.updateCooldowns();
      this.updateRotations(true);
   }

   private void switchBack() {
      if (!this.potentialPlacePositions.isEmpty() && this.livingEntity3 != null) {
         int n = -1;
         InteractionHand hand = null;
         InteractionHand hand2;
         if (Globals.mc.player.getOffhandItem().is(Items.OBSIDIAN)) {
            hand2 = hand = InteractionHand.OFF_HAND;
         } else if (Globals.mc.player.getMainHandItem().is(Items.OBSIDIAN)) {
            hand2 = hand = InteractionHand.MAIN_HAND;
         } else {
            if ((Boolean)this.autoSwitch.getValue() && (n = InventoryUtils.findItemHotbar(Items.OBSIDIAN)) != -1) {
               hand = InteractionHand.MAIN_HAND;
            }

            hand2 = hand;
         }

         if (hand2 != null) {
            BlockHitResult hit = null;
            BlockPos pos = null;
            float f2 = this.minDamage2.getValue().intValue();
            Iterator it = this.potentialPlacePositions.iterator();

            while (it.hasNext()) {
               BlockPos pos2;
               if (!WorldUtils.checkCollision(pos2 = (BlockPos)it.next())) {
               } else {
                  BlockHitResult hit2 = null;
                  if (!AirPlace.INSTANCE.isToggled()) {
                     boolean flag;
                     AutoCrystal autoCrystal;
                     if (this.strictDir.getValue() != AutoCrystalStrictDir.OFF) {
                        flag = true;
                        autoCrystal = this;
                     } else {
                        flag = false;
                        autoCrystal = this;
                     }

                     if ((hit2 = InteractionHelper.getPlaceBlockHit(pos2, flag, autoCrystal.range.getValue().floatValue(), this.wallRange2.getValue().floatValue())) == null) {
                        continue;
                     }
                  }

                  ExplosionDamageHelper.setBlockState(pos2, Blocks.OBSIDIAN.defaultBlockState());
                  AutoCrystalPlaceData autoCrystalPlaceData2 = this.evaluatePlace(pos2, this.livingEntity3, pos, f2);
                  ExplosionDamageHelper.setBlockState(pos2, null);
                  if (autoCrystalPlaceData2.crystalPlaceResult() != CrystalPlaceResult.SUCCESS) {
                  } else {
                     hit = hit2;
                     pos = autoCrystalPlaceData2.pos();
                     f2 = autoCrystalPlaceData2.value2();
                  }
               }
            }

            if (pos != null && AirPlace.INSTANCE.isToggled()) {
               Vec3 vec;
               Direction dir = Direction.getApproximateNearest(
                     (vec = Globals.mc.player.position().subtract(pos.getX(), pos.getY(), pos.getZ())).x, vec.y, vec.z
                  )
                  .getOpposite();
               hit = new BlockHitResult(RaycastHelper.getHitVec(pos, dir, false), dir, pos, false);
            }

            if (hit != null) {
               if ((Boolean)this.rotate.getValue() && !AirPlace.INSTANCE.isToggled()) {
                  IRotationManager rotationManager = RusherHackAPI.getRotationManager();
                  int n2 = this.randomizeSpeed.getValue() ? ThreadLocalRandom.current().nextInt(20) - 10 : 0;
                  rotationManager.updateRotation(hit, this.placeSpeed.getValue() + n2);
                  BlockHitResult hit3;
                  if ((hit3 = rotationManager.getLookRaycast(hit.getBlockPos())).getType() == Type.MISS || hit3.getDirection() != hit.getDirection()) {
                     return;
                  }

                  hit = hit3;
               }

               if (n != -1) {
                  this.switchToSlot(n, (Boolean)this.silent.getValue(), this.mode.getValue(), (Boolean)this.returnSetting.getValue(), this.ticks2.getValue());
               }

               InteractionHelper.placeBlock(hit, hand, true, true, this.predictionSequence);
               this.updateCooldowns();
            }
         }
      }
   }

   private AutoCrystalPlaceData getBestPlaceForTarget(LivingEntity living) {
      if (living == null) {
         return null;
      }

      this.printDebug(String.format("selecting a place position from %s possible place positions", new Object[]{this.blockPosList.size()}));
      BlockPos pos = null;
      Direction dir = null;
      float f2 = 0.0F;
      float f3 = Math.min(0.5F, this.minDamage2.getValue().intValue());
      Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();

      for (BlockPos pos2 : this.blockPosList) {
         AutoCrystalPlaceData autoCrystalPlaceData2;
         if ((autoCrystalPlaceData2 = this.evaluatePlace(pos2, living, pos, f3)).crystalPlaceResult() == CrystalPlaceResult.SUCCESS) {
            pos = autoCrystalPlaceData2.pos();
            dir = autoCrystalPlaceData2.direction();
            f2 = autoCrystalPlaceData2.value();
            f3 = autoCrystalPlaceData2.value2();
            this.blockPosMap.remove(pos);
         } else {
            CrystalPlaceResult crystalPlaceResult = autoCrystalPlaceData2.crystalPlaceResult();
            int n = object2IntOpenHashMap.getOrDefault(autoCrystalPlaceData2.crystalPlaceResult(), 0);
            object2IntOpenHashMap.put(crystalPlaceResult, n + 1);
            this.blockPosMap.put(autoCrystalPlaceData2.pos(), autoCrystalPlaceData2.crystalPlaceResult());
         }
      }

      if (pos == null) {
         this.printDebug("failed to find any possible place positions");
         if ((Boolean)this.print1.getValue()) {
            StringJoiner joiner = new StringJoiner(", ");

            for (ObjectIterator it2 = object2IntOpenHashMap.object2IntEntrySet().iterator(); it2.hasNext(); ) {
               it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry)it2.next();
               joiner.add(StringUtils.toTitleCase(((CrystalPlaceResult)entry.getKey()).name()) + ": " + entry.getIntValue());
            }

            this.printDebug(String.valueOf(joiner));
         }

         return null;
      } else {
         boolean flag = this.isValidTarget(living) && this.isBlockedByEntity(pos, living);

         this.facePlacing = flag;
         if (f3 < this.minDamage2.getValue().intValue() && !this.facePlacing) {
            Object[] args = new Object[]{this.minDamage2.getValue(), null};
            args[1] = f3;
            this.printDebug(String.format("failed to find a place position with enough damage: %s, %s", args));
            return null;
         } else {
            this.printDebug("successfully found a place position");
            return new AutoCrystalPlaceData(pos, dir, f2, f3, CrystalPlaceResult.SUCCESS);
         }
      }
   }

   private void executeActions(@Nullable EndCrystal endCrystal6, @Nullable BlockPos pos, Stage stage) {
      if (this.priority2.getValue() == AutoCrystalActionPriority.EXPLODE) {
      } else {
      }

      AutoCrystal autoCrystal;
      label53: {
         if (this.timing.getValue() == AutoCrystalTiming.ALTERNATE && endCrystal6 != null && pos != null) {
            boolean flag;
            AutoCrystal autoCrystal2;
            if (stage == Stage.ON) {
               flag = true;
               autoCrystal2 = this;
            } else {
               flag = false;
               autoCrystal2 = this;
            }

            boolean flag2 = autoCrystal2.priority2.getValue() == AutoCrystalActionPriority.EXPLODE;

            if (flag == flag2) {
               pos = null;
               autoCrystal = this;
               break label53;
            }

            endCrystal6 = null;
         }

         autoCrystal = this;
      }

      if (!(Boolean)autoCrystal.rotate.getValue() || !this.shouldPause(endCrystal6, pos)) {
         if (this.priority2.getValue() == AutoCrystalActionPriority.EXPLODE) {
            this.attackCrystal(endCrystal6, this.speed.getValue());
            this.placeCrystal(pos, this.direction, this.facePlacing ? this.facePlaceSpeed.getValue() : this.speed2.getValue());
            autoCrystal = this;
         } else {
            this.placeCrystal(pos, this.direction, this.facePlacing ? this.facePlaceSpeed.getValue() : this.speed2.getValue());
            this.attackCrystal(endCrystal6, this.speed.getValue());
            autoCrystal = this;
         }

         autoCrystal.updateCooldowns();
      }
   }

   private void placeCrystal(BlockPos pos, Direction dir, int n) {
      if (pos != null && dir != null) {
         InteractionHand hand = null;
         InteractionHand hand2;
         if (Globals.mc.player.getOffhandItem().getItem() instanceof EndCrystalItem) {
            hand2 = hand = InteractionHand.OFF_HAND;
         } else if (Globals.mc.player.getMainHandItem().getItem() instanceof EndCrystalItem) {
            hand2 = hand = InteractionHand.MAIN_HAND;
         } else {
            int n2;
            if ((Boolean)this.autoSwitch.getValue() && (n2 = InventoryUtils.findItemHotbar(a2 -> a2.getItem() instanceof EndCrystalItem)) != -1) {
               hand = InteractionHand.MAIN_HAND;
               this.switchToSlot(n2, (Boolean)this.silent.getValue(), this.mode.getValue(), (Boolean)this.returnSetting.getValue(), this.ticks2.getValue());
            }

            hand2 = hand;
         }

         if (hand2 == null) {
            this.printDebug("no hand found");
         } else if (!this.timer5.passed(1050.0) && !this.timer5.passed(1000.0 / n)) {
            this.printDebug("placing overspeed");
         } else {
            BlockHitResult hit;
            label74: {
               if ((hit = RusherHackAPI.getRotationManager().getLookRaycast(pos)).getType() == Type.MISS) {
                  if ((Boolean)this.rotate.getValue() && this.timing.getValue() != AutoCrystalTiming.INSTANT) {
                     return;
                  }

                  Vec3 vec;
                  if ((vec = this.blockPosMap2.remove(pos)) == null) {
                     vec = RaycastHelper.getHitVec(pos, dir, true);
                  }

                  if ((Boolean)this.rotate.getValue()) {
                     float[] floats = RotationUtils.getRotations(vec);
                     ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
                     float f2 = floats[0];
                     Globals.mc.player.connection.send(new ServerboundUseItemPacket(hand, 0, f2, floats[1]));
                     hit = RusherHackAPI.getRotationManager().getLookRaycast(pos);
                     break label74;
                  }

                  hit = new BlockHitResult(vec, dir, pos, false);
               }
            }

            if (!WorldUtils.isReplaceble(pos.relative(hit.getDirection())) || !RaycastHelper.isFaceVisible(pos, hit.getDirection())) {
               if ((Boolean)this.rotate.getValue() && this.strictDir.getValue() == AutoCrystalStrictDir.STRICT) {
                  this.printDebug("place cancelled due to strictdir");
                  return;
               }

               hit = hit.withDirection(dir);
            }

            this.blockPos4 = null;
            ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
            if ((Boolean)this.clientSync.getValue()) {
               ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokePerformUseItemOn(Globals.mc.player, hand, hit);
            }

            Globals.mc.player.connection.send(new ServerboundUseItemOnPacket(hand, hit, this.predictionSequence));
            AutoCrystal autoCrystal;
            if ((Boolean)this.swing.getValue()) {
               Globals.mc.player.swing(hand);
               autoCrystal = this;
            } else {
               Globals.mc.player.connection.send(new ServerboundSwingPacket(hand));
               autoCrystal = this;
            }

            autoCrystal.timer5.reset();
            if ((Boolean)this.print2.getValue()) {
               this.printDebug("sent place packet");
            }

            this.debug("place");
            this.placeCooldown = this.timeout.getValue();
            this.blockPosMap3.put(pos, System.currentTimeMillis());
         }
      } else {
         this.printDebug("null pos/face");
      }
   }

   private void initSphereOffsets() {
      if (this.sphereOffsets == null) {
         this.sphereOffsets = new MutableBlockPos[925];
         int n = Mth.square(6);
         int n2 = 0;

         for (int j = -6; j <= 6; j++) {
            int n3 = Mth.square(j);

            for (int k = -6; k <= 6; k++) {
               int n4;
               int n5;
               if ((n5 = n3 + Mth.square(k)) <= n) {
                  for (n4 = -6; n4 <= 6; n4++) {
                     if (n5 + Mth.square(n4) <= n) {
                        this.sphereOffsets[n2++] = new MutableBlockPos(j, k, n4);
                     }
                  }
               }
            }
         }

         this.vec3i = Vec3i.ZERO;
      }
   }

   private void resetState() {
      this.targetCandidates.clear();
      Iterator it = WorldUtils.getEntities().iterator();

      while (it.hasNext()) {
         Entity entity = (Entity)it.next();
         this.isValidCrystal(entity);
      }
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.updateRotations(true);
      this.resetState();
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundUseItemOnPacket) {
         ServerboundUseItemOnPacket packet2 = (ServerboundUseItemOnPacket)packet;
         if (Globals.mc.player.getItemInHand(packet2.getHand()).getItem() instanceof EndCrystalItem) {
            this.blockPos3 = packet2.getHitResult().getBlockPos();
         }
      }
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      this.updateRotations(true);
   }

   private void updateSphereOffsets() {
      if ((Boolean)this.place.getValue()) {
         this.printDebug("searching positions");
         Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
         int n;
         int n2 = Mth.square(n = (int)Math.ceil(Math.max(this.range.getValue(), this.wallRange2.getValue())));
         Vec3i vec3i2;
         Vec3i vec3i3 = vec3i2 = new Vec3i(Globals.mc.player.getBlockX(), Mth.floor(Globals.mc.player.getEyeY()), Globals.mc.player.getBlockZ());
         this.initSphereOffsets();
         Vec3i vec3i4 = vec3i3.above();
         double d = !this.booleanSetting.getValue() && this.crystalPvPCC.getValue() ? 1.0 : 2.0;
         AABB box2;
         AABB box3 = (box2 = new AABB(vec3i4.getX(), vec3i4.getY(), vec3i4.getZ(), vec3i4.getX() + 1.0, vec3i4.getY() + d, vec3i4.getZ() + 1.0)).inflate(n);
         List list = Globals.mc.level.getEntities(null, box3);
         boolean flag = false;
         MutableBlockPos[] mutableBlockPosArray = this.sphereOffsets;
         int n3 = this.sphereOffsets.length;

         for (int j = 0; j < n3; j++) {
            MutableBlockPos mutableBlockPos;
            MutableBlockPos mutableBlockPos2 = mutableBlockPos = mutableBlockPosArray[j];
            mutableBlockPos2.move(vec3i2.getX() - this.vec3i.getX(), vec3i2.getY() - this.vec3i.getY(), vec3i2.getZ() - this.vec3i.getZ());
            if (mutableBlockPos2.getY() <= WorldUtils.getMaxY() && mutableBlockPos.getY() >= WorldUtils.getMinY()) {
               int n4 = Mth.square(vec3i2.getX() - mutableBlockPos.getX());
               int n5 = Mth.square(vec3i2.getY() - mutableBlockPos.getY());
               int n6 = Mth.square(vec3i2.getZ() - mutableBlockPos.getZ());
               if (n4 + n5 + n6 <= n2) {
                  BlockState state;
                  boolean flag2 = !(!(state = ExplosionDamageHelper.getBlockState(mutableBlockPos)).is(Blocks.OBSIDIAN) && !state.is(Blocks.BEDROCK));

                  boolean flag3 = flag2;
                  if ((Boolean)this.basePlace.getValue() && !flag) {
                     flag2 = true;
                  } else {
                     flag2 = false;
                  }

                  boolean flag4 = flag2;
                  if (flag3 || flag4) {
                     int y2 = mutableBlockPos.getY();
                     CrystalPlaceResult crystalPlaceResult = this.checkPlacePosition(mutableBlockPos, list, box2.move(-vec3i4.getX(), -vec3i4.getY(), -vec3i4.getZ()));
                     mutableBlockPos.setY(y2);
                     BlockPos pos = mutableBlockPos.immutable();
                     if (flag3 && crystalPlaceResult == CrystalPlaceResult.SUCCESS) {
                        flag2 = flag4;
                        this.blockPosList.add(pos);
                        this.blockPosMap.remove(pos);
                     } else {
                        if ((Boolean)this.print1.getValue() || (Boolean)this.print2.getValue() || (Boolean)this.visual1.getValue() || (Boolean)this.visual2.getValue()
                           )
                         {
                           int n7 = object2IntOpenHashMap.getOrDefault(crystalPlaceResult, 0);
                           object2IntOpenHashMap.put(crystalPlaceResult, n7 + 1);
                           if (crystalPlaceResult != CrystalPlaceResult.INVALID_BLOCK && crystalPlaceResult != CrystalPlaceResult.ABOVE_NOT_EMPTY) {
                              this.blockPosMap.put(pos, crystalPlaceResult);
                           }
                        }

                        flag2 = flag4;
                     }

                     if (flag2) {
                        if (state.is(Blocks.BEDROCK)) {
                           this.potentialPlacePositions.clear();
                           flag = true;
                        } else if (state.isAir() && crystalPlaceResult == CrystalPlaceResult.SUCCESS) {
                           this.potentialPlacePositions.add(pos);
                        }
                     }
                  }
               }
            }
         }

         this.vec3i = vec3i2;
         this.printDebug(String.format("found %s positions", new Object[]{this.blockPosList.size()}));
         if (this.blockPosList.isEmpty() && (Boolean)this.print1.getValue()) {
            StringJoiner joiner = new StringJoiner(", ");

            for (ObjectIterator it2 = object2IntOpenHashMap.object2IntEntrySet().iterator(); it2.hasNext(); ) {
               it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry)it2.next();
               joiner.add(StringUtils.toTitleCase(((CrystalPlaceResult)entry.getKey()).name()) + ": " + entry.getIntValue());
            }

            this.printDebug(String.valueOf(joiner));
         }
      }
   }

   private CrystalPlaceResult checkPlacePosition(MutableBlockPos mutableBlockPos, List<Entity> list, AABB box2) {
      mutableBlockPos.move(0, 1, 0);
      if (!ExplosionDamageHelper.getBlockState(mutableBlockPos).isAir()) {
         return CrystalPlaceResult.ABOVE_NOT_EMPTY;
      }

      mutableBlockPos.move(0, 1, 0);
      if ((Boolean)this.booleanSetting.getValue() && !ExplosionDamageHelper.getBlockState(mutableBlockPos).isAir()) {
         return CrystalPlaceResult.ABOVE_NOT_EMPTY;
      }

      mutableBlockPos.move(0, -2, 0);
      mutableBlockPos.move(0, 1, 0);
      Iterator it = list.iterator();
      Iterator it2 = it;

      while (true) {
         if (!it2.hasNext()) {
            return CrystalPlaceResult.SUCCESS;
         }

         Entity entity;
         if ((entity = (Entity)it.next()).getBoundingBox().intersects(box2.move(mutableBlockPos))) {
            if (!(entity instanceof EndCrystal) || !this.attackedCrystals.containsKey(entity.getId())) {
               break;
            }

            IntIntPair intIntPair = (IntIntPair)this.attackedCrystals.get(entity.getId());
            int n = intIntPair.firstInt();
            if (intIntPair.secondInt() != this.tickCounter) {
               this.attackedCrystals.put(entity.getId(), IntIntPair.of(++n, this.tickCounter));
            }

            if (n > this.ignoreTicks.getValue()) {
               break;
            }

            it2 = it;
         } else {
            it2 = it;
         }
      }

      return CrystalPlaceResult.ENTITIES_BLOCKING;
   }

   private void selectTarget() {
      this.printDebug(String.format("selecting a target from %s possible entities", new Object[]{this.targetCandidates.size()}));
      float f2 = 999.0F;
      float f3 = -999.0F;
      float f4 = -999.0F;
      float f5 = 999.0F;
      double d = 999.0;
      float f6 = 999.0F;
      int n = 0;
      boolean flag = false;
      float f7 = RotationHelper.max(this.range2.getValue(), this.wallRange.getValue(), this.range.getValue(), this.wallRange2.getValue()) + 12.0F;
      this.targetCandidates.sort(Comparator.comparing(Globals.mc.player::distanceToSqr));
      Iterator it = this.targetCandidates.iterator();

      AutoCrystal autoCrystal;
      label144:
      while (true) {
         Iterator it2 = it;

         while (it2.hasNext()) {
            LivingEntity living = (LivingEntity)it.next();
            if (this.collapsibleSettingGroup.matches(living)) {
               double d2;
               if ((d2 = Globals.mc.player.distanceToSqr(living)) > f7 * f7) {
                  autoCrystal = this;
                  break label144;
               }

               boolean flag2 = false;
               if (living instanceof Player player && this.collapsibleSettingGroup.shouldPrioritizeEnemies()) {
                  flag2 = RusherHackAPI.getRelationManager().isEnemy(player.getName().getString());
               }

               if (!flag2 && flag) {
                  it2 = it;
               } else {
                  int n2 = n;
                  Object val = this.checkLimit.getValue();
                  n++;
                  if (n2 > (Integer)val) {
                     autoCrystal = this;
                     break label144;
                  }

                  AutoCrystalPriority autoCrystalPriority;
                  if (((autoCrystalPriority = this.priority.getValue()) == AutoCrystalPriority.DAMAGE || autoCrystalPriority == AutoCrystalPriority.DAMAGE_RATIO) && this.blockPosList.isEmpty()) {
                     autoCrystalPriority = AutoCrystalPriority.CRYSTAL_DISTANCE;
                  }

                  AutoCrystalPriority autoCrystalPriority2;
                  switch (autoCrystalPriority.ordinal()) {
                     case 1:
                        AutoCrystalPlaceData autoCrystalPlaceData2;
                        if ((autoCrystalPlaceData2 = this.getBestPlaceForTarget(living)) != null) {
                           if (!(autoCrystalPlaceData2.getValue2() > f3) && (!flag2 || flag)) {
                              continue label144;
                           }

                           f3 = autoCrystalPlaceData2.getValue2();
                           flag = flag2;
                           it2 = it;
                           this.livingEntity3 = living;
                           this.autoCrystalPlaceData = autoCrystalPlaceData2;
                           continue;
                        }

                        autoCrystalPriority2 = autoCrystalPriority = AutoCrystalPriority.CRYSTAL_DISTANCE;
                        break;
                     case 2:
                        AutoCrystalPlaceData autoCrystalPlaceData3;
                        if ((autoCrystalPlaceData3 = this.getBestPlaceForTarget(living)) != null) {
                           float f8;
                           if (!((f8 = autoCrystalPlaceData3.value() / autoCrystalPlaceData3.value2()) > f4) && (!flag2 || flag)) {
                              continue label144;
                           }

                           f4 = f8;
                           flag = flag2;
                           it2 = it;
                           this.livingEntity3 = living;
                           this.autoCrystalPlaceData = autoCrystalPlaceData3;
                           continue;
                        }

                        autoCrystalPriority = AutoCrystalPriority.CRYSTAL_DISTANCE;
                     default:
                        autoCrystalPriority2 = autoCrystalPriority;
                  }

                  if (autoCrystalPriority2 == AutoCrystalPriority.CRYSTAL_DISTANCE && this.endCrystalList.isEmpty()) {
                     autoCrystalPriority = AutoCrystalPriority.DISTANCE;
                  }

                  switch (autoCrystalPriority) {
                     case ANGLE:
                        float f9;
                        if ((f9 = RotationHelper.getAngleDistance(living.getBoundingBox().getCenter(), false)) < f2 || flag2 && !flag) {
                           f2 = f9;
                           flag = flag2;
                           this.livingEntity3 = living;
                        }
                     case DAMAGE:
                     case DAMAGE_RATIO:
                     default:
                        continue label144;
                     case CRYSTAL_DISTANCE:
                        float f10 = 999.0F;

                        for (EndCrystal endCrystal6 : this.endCrystalList) {
                           float f11;
                           if ((f11 = living.distanceTo(endCrystal6)) < f10) {
                              f10 = f11;
                           }
                        }

                        if (f10 < f6 || flag2 && !flag) {
                           f6 = f10;
                           flag = flag2;
                           this.livingEntity3 = living;
                        }
                        continue label144;
                     case DISTANCE:
                        if (d2 < d || flag2 && !flag) {
                           d = d2;
                           flag = flag2;
                           this.livingEntity3 = living;
                        }
                        continue label144;
                     case HEALTH:
                        float f12;
                        if ((f12 = living.getHealth() + living.getAbsorptionAmount()) < f5 || flag2 && !flag) {
                           f5 = f12;
                           flag = flag2;
                           this.livingEntity3 = living;
                        }
                        continue label144;
                  }
               }
            } else {
               it2 = it;
            }
         }

         autoCrystal = this;
         break;
      }

      String str;
      if (this.livingEntity3 != null) {
         str = String.format("selected %s as a target", new Object[]{this.livingEntity3.getName().getString()});
      } else {
         str = "failed to find a valid target";
      }

      autoCrystal.printDebug(str);
   }

   private void updateRotations(boolean flag) {
      this.brokenPositions.removeIf(a2 -> {
         if (System.currentTimeMillis() - a2 > 1050L) {
            return true;
         } else {
            return false;
         }
      });
      this.placedPositions.removeIf(a3 -> {
         if (System.currentTimeMillis() - a3 > 1050L) {
            return true;
         } else {
            return false;
         }
      });
      this.endCrystalMap.values().removeIf(a4 -> {
         if (System.currentTimeMillis() - a4 > 1050L) {
            return true;
         } else {
            return false;
         }
      });
      this.blockPosMap3.values().removeIf(a5 -> {
         if (System.currentTimeMillis() - a5 > 1050L) {
            return true;
         } else {
            return false;
         }
      });
      if (this.timer.passed(100.0)) {
         this.endCrystal3 = null;
      }

      if (this.timer3.passed(100.0)) {
         this.blockPos4 = null;
      }

      this.livingEntity2 = this.livingEntity3;
      this.endCrystal5 = this.endCrystal;
      this.blockPos2 = this.blockPos;
      this.livingEntity3 = null;
      this.endCrystal = null;
      this.blockPos = null;
      this.direction = null;
      this.autoCrystalPlaceData = null;
      this.facePlacing = this.needSwitchBack = this.switched = false;
      this.blockPosList.clear();
      this.potentialPlacePositions.clear();
      if (flag) {
         this.livingEntity2 = this.livingEntity = this.livingEntity4 = null;
         this.endCrystal5 = this.endCrystal3 = this.endCrystal4 = null;
         this.blockPos2 = this.blockPos4 = null;
         this.lastBreakDamage = this.lastPlaceDamage = this.tickCounter = this.lastDebugTick = this.constantRotateTicks = this.switchTicks = 0;
         this.prevSlot = this.targetSlot = -999;
         this.needSwitchBack = this.switched = this.silentSwitched = false;
         this.targetCandidates.clear();
         this.endCrystalList.clear();
         this.int2IntMap.clear();
         this.attackedCrystals.clear();
         this.mutablePairQueue.clear();
         this.endCrystalMap2.clear();
         this.blockPosMap2.clear();
      }

      if (this.mutablePairQueue.isEmpty()) {
         this.renderPos = Vec3.ZERO;
      }
   }

   private boolean shouldPause(EndCrystal endCrystal6, BlockPos pos) {
      if (this.timing.getValue() == AutoCrystalTiming.INSTANT) {
         return false;
      }

      if ((Boolean)this.waitForRotate.getValue()) {
         if (endCrystal6 != null) {
            if (!RusherHackAPI.getRotationManager().isLookingAt(endCrystal6)) {
               this.printDebug("awaiting crystal rotations");
               return true;
            }
         } else {
            if (pos == null) {
               return true;
            }

            if (!RusherHackAPI.getRotationManager().isLookingAt(pos)) {
               this.printDebug("awaiting block rotations");
               return true;
            }
         }

         if (this.breakCooldown > 0) {
            this.breakCooldown--;
            this.printDebug("awaiting pause ticks");
            return true;
         }

         this.breakCooldown = this.unpauseWait.getValue();
      }

      return false;
   }

   private void updateCooldowns() {
      if (this.prevSlot != -999) {
         if (this.needSwitchBack || this.silentSwitched && this.timer2.ticksPassed(this.switchTicks)) {
            this.timer2.reset();
            if (this.switched) {
               recordExternalAttack(this.prevSlot + 36, this.targetSlot != -999 ? this.targetSlot % 9 : InventoryUtils.getSelectedHotbarSlot());
            }

            InventoryUtils.setHotbarSlot(this.prevSlot);
            this.prevSlot = this.targetSlot = -999;
            this.needSwitchBack = this.switched = this.silentSwitched = false;
         }
      }
   }

   private void printDebug(String str) {
      if ((Boolean)this.print1.getValue() || (Boolean)this.print2.getValue() && !(Boolean)this.print1.getValue()) {
         ChatUtils.print(str);
      }
   }

   private AutoCrystalBreakData evaluateBreak(EndCrystal endCrystal6, LivingEntity living, EndCrystal endCrystal7, float f2) {
      Vec3 vec;
      float f3;
      if ((f3 = RotationHelper.eyeDistanceTo(vec = RaycastHelper.getClosestPointOnEntity(endCrystal6, true))) > this.range2.getValue()) {
         return null;
      }

      if (f3 > this.wallRange.getValue()
         && RaycastHelper.raycast(Globals.mc.player.getEyePosition(), vec, Block.OUTLINE, Fluid.NONE, Globals.mc.player).getType() == Type.BLOCK) {
         return null;
      }

      float f4 = ExplosionDamageHelper.calculateCrystalDamage(endCrystal6, living, (Boolean)this.ignoreTerrain.getValue(), this.motion.getValue() ? this.targetExtrapolation.getValue() : 0);
      if ((Boolean)this.rotate.getValue() && this.explodeSpeed.getValue() < 180 && endCrystal7 != null && Math.abs(f2 - f4) < 1.0F) {
         Vec3 vec2 = endCrystal7.getBoundingBox().getCenter();
         float f5 = RotationHelper.getAngleDistance(vec2, true);
         Vec3 vec3 = endCrystal6.getBoundingBox().getCenter();
         if (RotationHelper.getAngleDistance(vec3, true) > f5) {
            return null;
         }
      } else if (f4 < f2) {
         return null;
      }

      float f6 = ExplosionDamageHelper.calculateCrystalDamage(endCrystal6, Globals.mc.player, (Boolean)this.ignoreTerrain.getValue(), this.motion.getValue() ? this.selfExtrapolation.getValue() : 0);
      if ((this.selfDamageLimit.getValue() <= 0 || !(f6 > this.selfDamageLimit.getValue().intValue()))
         && !(f6 >= Globals.mc.player.getHealth() + Globals.mc.player.getAbsorptionAmount())) {
         if (f4 < living.getHealth() + living.getAbsorptionAmount()
            && f4 > this.ignoreRatioUnder.getValue().intValue()
            && f6 > 0.0F
            && f4 > 0.0F
            && f6 / f4 > this.selfDamageRatio2.getValue()) {
            return null;
         }

         this.endCrystalMap2.put(endCrystal6, vec);
         return new AutoCrystalBreakData(endCrystal6, f4);
      } else {
         return null;
      }
   }

   @Subscribe
   private void onRender2D(EventRender2D event) {
      Matrix3x2fStack pose = event.getMatrixStack();
      IRenderer2D renderer = RusherHackAPI.getRenderer2D();
      IFontRenderer font = this.customFont.getValue() ? RusherHackAPI.fonts().getCustomFontRenderer() : RusherHackAPI.fonts().getVanillaFontRenderer();
      renderer.begin(event.getGraphics(), font);
      if ((Boolean)this.render.getValue() && (Boolean)this.damage.getValue() && !this.mutablePairQueue.isEmpty()) {
         BlockPos pos = (BlockPos)this.mutablePairQueue.peek().getLeft();
         Vec3 vec = this.mode3.getValue() == AutoCrystalRenderMode.SLIDE && !this.renderPos.equals(Vec3.ZERO) ? this.renderPos.add(0.5, 0.5, 0.5) : pos.getCenter();
         Vec2 vec2;
         if ((vec2 = RusherHackAPI.getRenderer3D().projectToScreen(vec)) != null) {
            pose.pushMatrix();
            pose.translate(vec2.x, vec2.y);
            String str;
            font.drawString(str = this.decimalFormat.format(this.lastPlaceDamage), -(font.getStringWidth(str) / 2.0), 0.0, this.color.getValueRGB());
            pose.popMatrix();
         }
      }

      if ((Boolean)this.visual1.getValue()) {
         Iterator it = this.blockPosMap.entrySet().iterator();

         while (it.hasNext()) {
            Entry entry;
            BlockPos pos2 = (BlockPos)(entry = (Entry)it.next()).getKey();
            Vec2 vec22;
            if ((vec22 = RusherHackAPI.getRenderer3D().projectToScreen(pos2.getCenter())) != null) {
               pose.pushMatrix();
               pose.translate(vec22.x, vec22.y);
               String str2;
               font.drawString(
                  str2 = StringUtils.toTitleCase(((CrystalPlaceResult)entry.getValue()).name()), -(font.getStringWidth(str2) / 2.0), 0.0, Color.WHITE.getRGB()
               );
               pose.popMatrix();
            }
         }
      }

      renderer.end();
   }
}
