package org.rusherhack.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.GuiMessage.Line;
import net.minecraft.client.OptionInstance.IntRange;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.ChatComponent.ChatGraphicsAccess;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.EndFlashState;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Tuple;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.glfw.GLFW;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinClientInput;
import org.rusherhack.client.api.accessors.client.IMixinKeyMapping;
import org.rusherhack.client.api.accessors.client.IMixinOptions;
import org.rusherhack.client.api.accessors.entity.IMixinEntity;
import org.rusherhack.client.api.accessors.gui.IMixinChatComponent$DrawingBackgroundGraphicsAccess;
import org.rusherhack.client.api.accessors.gui.IMixinChatComponent$DrawingFocusedGraphicsAccess;
import org.rusherhack.client.api.accessors.render.IMixinLightTexture;
import org.rusherhack.client.api.accessors.world.IMixinLevel;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventQuit$Reason;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.chat.EventAddChat;
import org.rusherhack.client.api.events.client.chat.EventChatCommand;
import org.rusherhack.client.api.events.client.chat.EventChatMessage;
import org.rusherhack.client.api.events.client.input.EventInputTick;
import org.rusherhack.client.api.events.client.input.EventKeyboard;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.client.input.EventMouse$Move;
import org.rusherhack.client.api.events.client.input.EventMouse$Scroll;
import org.rusherhack.client.api.events.client.screen.EventResizeDisplay;
import org.rusherhack.client.api.events.client.screen.EventScreen$BuildButtons;
import org.rusherhack.client.api.events.client.screen.EventScreen$Change;
import org.rusherhack.client.api.events.client.screen.EventScreen$Initialize;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.network.EventPlayerConnection;
import org.rusherhack.client.api.events.network.EventPlayerConnection$Action;
import org.rusherhack.client.api.events.player.EventInteract;
import org.rusherhack.client.api.events.player.EventInteract$Action;
import org.rusherhack.client.api.events.player.EventMove;
import org.rusherhack.client.api.events.player.EventMove$FallOnBlock;
import org.rusherhack.client.api.events.player.EventMove$Mount;
import org.rusherhack.client.api.events.player.EventPlayerUpdate;
import org.rusherhack.client.api.events.player.EventTravel;
import org.rusherhack.client.api.events.player.EventTravel$Action;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.events.render.EventRenderBlockEntity;
import org.rusherhack.client.api.events.render.EventRenderEntity;
import org.rusherhack.client.api.events.render.EventRenderEntity$Armor;
import org.rusherhack.client.api.events.render.EventRenderEntity$ItemFrameParts;
import org.rusherhack.client.api.events.render.EventRenderEntity$ItemFrameParts$Part;
import org.rusherhack.client.api.events.render.EventRenderEntity$Nametag;
import org.rusherhack.client.api.events.render.EventRenderEntity$Nametag$Check;
import org.rusherhack.client.api.events.render.EventRenderEntity$State;
import org.rusherhack.client.api.events.render.EventRenderScreen;
import org.rusherhack.client.api.events.render.EventRenderScreen$Background;
import org.rusherhack.client.api.events.world.EventChunk$Load;
import org.rusherhack.client.api.events.world.EventChunk$Unload;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventEntity$Remove;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.utils.ChatUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.client.api.utils.objects.PlayerInput;
import org.rusherhack.client.api.utils.objects.PlayerInput$Builder;
import org.rusherhack.client.impl.module.render.Xray;
import org.rusherhack.client.impl.module.world.ForcePlace;
import org.rusherhack.client.impl.module.render.NoRender;
import org.rusherhack.client.impl.module.misc.LagReducer;
import org.rusherhack.client.impl.module.render.FullBright;
import org.rusherhack.client.impl.module.movement.ElytraFly;
import org.rusherhack.client.impl.module.world.LiquidInteract;
import org.rusherhack.client.impl.module.chat.ExtraChat;
import org.rusherhack.client.impl.module.player.ShulkerCeption;
import org.rusherhack.client.impl.module.render.ESP;
import org.rusherhack.client.impl.module.render.Zoom;
import org.rusherhack.client.impl.module.world.AirPlace;
import org.rusherhack.client.impl.module.movement.TridentTweaks;
import org.rusherhack.client.impl.module.world.ClientSideTime;
import org.rusherhack.client.impl.module.render.Freecam;
import org.rusherhack.client.impl.module.player.Reach;
import org.rusherhack.client.impl.module.render.RainbowEnchant;
import org.rusherhack.client.impl.module.movement.Sprint;
import org.rusherhack.client.impl.module.world.BlockTweaks;
import org.rusherhack.client.impl.module.movement.NoSlow;
import org.rusherhack.client.impl.module.movement.EntityControl;
import org.rusherhack.client.impl.module.misc.PingSpoof;
import org.rusherhack.client.impl.module.player.Swing;
import org.rusherhack.client.impl.hud.PlayerViewHud;
import org.rusherhack.client.impl.manager.PacketRegistry;
import org.rusherhack.client.impl.module.movement.BoatFly;
import org.rusherhack.client.impl.module.player.MultiTask;
import org.rusherhack.client.impl.module.misc.PortalGui;
import org.rusherhack.client.impl.module.misc.ExtraTab;
import org.rusherhack.client.impl.module.world.Environment;
import org.rusherhack.client.impl.module.movement.InventoryMove;
import org.rusherhack.client.impl.manager.ClientCommandManager;
import org.rusherhack.client.impl.module.player.XCarry;
import org.rusherhack.client.impl.util.enums.ExtraTabPingMode;
import org.rusherhack.client.impl.module.render.ViewModel;
import org.rusherhack.client.impl.module.world.TimerModule;
import org.rusherhack.client.impl.events.game.EventKeyMappingDown;
import org.rusherhack.client.impl.events.game.EventEntityStep;
import org.rusherhack.client.impl.events.game.EventUseItemFinish;
import org.rusherhack.client.impl.events.game.EventBlockAttack;
import org.rusherhack.client.impl.events.game.EventWeatherLevel;
import org.rusherhack.client.impl.events.game.EventFovModifier;
import org.rusherhack.client.impl.events.game.EventBlockFriction;
import org.rusherhack.client.impl.events.game.EventContainerClose;
import org.rusherhack.client.impl.events.game.EventPlayerPush;
import org.rusherhack.client.impl.events.game.EventBlockContinueDestroy;
import org.rusherhack.client.impl.events.game.EventBlockSpeedFactor;
import org.rusherhack.client.impl.events.game.WeatherType;
import org.rusherhack.client.impl.events.game.EventPlayerSkin;
import org.rusherhack.client.impl.events.game.EventHotbarScroll;
import org.rusherhack.client.impl.events.game.EventDestroyBlock;
import org.rusherhack.client.impl.events.game.PushType;
import org.rusherhack.client.impl.events.game.EventStopFireworkBoost;
import org.rusherhack.client.impl.events.game.EventBlockCollisionShape;
import org.rusherhack.client.impl.events.game.EventEntityTurn;
import org.rusherhack.client.impl.events.game.EventServerConnect;
import org.rusherhack.client.impl.events.game.EventPlayerIsUsingItem;
import org.rusherhack.client.impl.events.game.EventPlayerDeath;
import org.rusherhack.client.impl.events.game.EventEntityStepHeight;
import org.rusherhack.client.impl.events.game.EventScreenshot;
import org.rusherhack.client.impl.events.game.EventItemTooltip;
import org.rusherhack.client.impl.events.game.EventBlockPlace;
import org.rusherhack.client.impl.events.game.EventReleaseUseItem;
import org.rusherhack.client.impl.events.game.EventBlockUpdate;
import org.rusherhack.client.impl.events.game.render.EventCameraDistance;
import org.rusherhack.client.impl.events.game.render.EventRenderFirstPerson;
import org.rusherhack.client.impl.events.game.render.EventRenderArm;
import org.rusherhack.client.impl.events.game.render.EventEatParticle;
import org.rusherhack.client.impl.events.game.render.EventRenderWeatherEffect;
import org.rusherhack.client.impl.events.game.render.EventTotemParticle;
import org.rusherhack.client.impl.events.game.render.EventRenderItemDecorations;
import org.rusherhack.client.impl.events.game.render.EventRenderChat;
import org.rusherhack.client.impl.events.game.render.EventRenderChatLine;
import org.rusherhack.client.impl.events.game.render.EventFogBase;
import org.rusherhack.client.impl.events.game.render.EventRenderChatInput;
import org.rusherhack.client.impl.events.game.render.EventRenderHurtCam;
import org.rusherhack.client.impl.events.game.render.EventRenderOverlay;
import org.rusherhack.client.impl.events.game.render.EventRenderTooltip;
import org.rusherhack.client.impl.events.game.render.EventRenderPanorama;
import org.rusherhack.client.impl.events.game.render.EventFogColor;
import org.rusherhack.client.impl.events.game.render.EventAddParticle;
import org.rusherhack.client.impl.events.game.render.EventRenderChatMessage;
import org.rusherhack.client.impl.events.game.render.EventRenderSlot;
import org.rusherhack.client.impl.events.game.render.EventExplosionParticle;
import org.rusherhack.client.impl.events.game.render.RenderOverlayType;
import org.rusherhack.client.impl.events.game.render.EventCameraSetup;
import org.rusherhack.client.impl.events.game.render.EventRenderFog;
import org.rusherhack.client.impl.render.Renderer3DImpl;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;
import org.rusherhack.mixin.duck.ExtBlockEntityRenderState;
import org.rusherhack.mixin.duck.ExtEntityRenderState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

public final class MixinHelper implements Globals {
   private static boolean overrideLightmapColor = false;
   private static final boolean DEBUG_RENDER_3D = System.getProperty("rusherhack.debug.render_3d", "false").equalsIgnoreCase("true");
   private static boolean settingBoatInput;
   public static boolean cancelBaseFeatureRendering = false;
   private static Entity entity = null;
   private static final HashMap<String, Tuple<Runnable, Runnable>> debugTimers = new HashMap<>();
   private static boolean initialized = false;
   private static double savedY;
   private static double savedZ;
   private static double savedX;
   public static Color color = null;
   public static boolean disableDebugTimers = false;
   private static Entity entity2 = null;
   private static float savedYaw;
   private static boolean multiTaskActive = false;
   private static boolean savedOnGround;
   private static float savedPitch;
   private static boolean sendingChatMessage;

   public static void onEntityFallOnBlock(Entity entity3, Block block) {
      if (entity3.equals(Globals.mc.player)) {
         EventMove$FallOnBlock fallOnBlock = new EventMove$FallOnBlock(block, Globals.mc.player.getDeltaMovement());
         RusherHackClient.eventBus.post(fallOnBlock, Stage.PRE);
         Globals.mc.player.setDeltaMovement(fallOnBlock.getMotion());
      }
   }

   public static void onEntityStep(Entity entity3, double d, int n) {
      if (entity3 instanceof LivingEntity living) {
         RusherHackClient.eventBus.post(new EventEntityStep(living, (float)d), Stage.getStage(n));
      }
   }

   public static boolean shouldTridentBoost() {
      if (TridentTweaks.INSTANCE.isToggled() && (Boolean)TridentTweaks.INSTANCE.anywhere.getValue()) {
         return true;
      } else {
         return false;
      }
   }

   public static void sendPacket(Packet<?> packet, CallbackInfo ci, boolean flag) {
      Packet packet2 = packet;
      if (packet2 != null && Globals.mc.player != null && Globals.mc.level != null) {
         Stage stage = flag ? Stage.POST : Stage.PRE;
         EventPacket$Send send = new EventPacket$Send(packet2);
         RusherHackClient.eventBus.post(send, stage);
         if (send.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void getSkyFogDensity(CallbackInfoReturnable<Float> cir) {
      if (Environment.INSTANCE.isToggled() && (Boolean)Environment.INSTANCE.sky.getValue()) {
         cir.setReturnValue(1.0F);
      }
   }

   public static void spawnItemParticles(ItemStack stack, CallbackInfo ci) {
      if (stack.getComponents().has(DataComponents.FOOD)) {
         EventEatParticle event = new EventEatParticle();
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void onScreenInit(Screen screen, List<Renderable> list, int n, boolean flag) {
      List list2 = list;
      EventScreen$BuildButtons buildButtons = new EventScreen$BuildButtons(screen, list2);
      if (flag) {
         RusherHackClient.eventBus.post(buildButtons, Stage.getStage(n));
      } else {
         EventScreen$Initialize initialize = new EventScreen$Initialize(screen);
         RusherHackClient.eventBus.post(initialize, Stage.getStage(n));
         RusherHackClient.eventBus.post(buildButtons, Stage.getStage(n));
      }
   }

   public static EndFlashState getEndFlashState(EndFlashState endFlashState) {
      return NoRender.INSTANCE != null && NoRender.INSTANCE.isToggled() && NoRender.INSTANCE.endFlashes.getValue() ? null : endFlashState;
   }

   public static boolean isUsingPortalGui() {
      return PortalGui.INSTANCE.isToggled();
   }

   public static void onContainerClose(CallbackInfoReturnable<Boolean> cir) {
      CallbackInfoReturnable cir2 = cir;
      EventContainerClose event = new EventContainerClose();
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         cir2.setReturnValue(true);
      }
   }

   public static boolean shouldAddExplosionEffect() {
      EventExplosionParticle event = new EventExplosionParticle();
      RusherHackClient.eventBus.post(event);
      if (!event.isCancelled()) {
         return true;
      } else {
         return false;
      }
   }

   public static boolean shouldCancelBaseFeatureRendering() {
      return cancelBaseFeatureRendering;
   }

   public static void resizeDisplay() {
      RusherHackClient.eventBus.post(new EventResizeDisplay());
   }

   public static Object[] shouldRenderChatBackground(Line line, GuiGraphics graphics, int n, int n2, int n3, int n4, int n5) {
      EventRenderChatMessage event = new EventRenderChatMessage(line, graphics, n, n2, n3, n4, n5);
      RusherHackClient.eventBus.post(event);
      Object[] args = new Object[3];
      boolean flag = !event.isCancelled();

      args[0] = flag;
      args[1] = new int[]{event.getX1(), event.getY1(), event.getX2(), event.getY2()};
      args[2] = event.getColor();
      return args;
   }

   public static void onRenderBeaconBeam(CallbackInfo ci) {
      if (NoRender.INSTANCE.isToggled()) {
         NoRender.INSTANCE.cancelBeaconBeams(ci);
      }
   }

   public static boolean isUsingNoSlowSneak() {
      return NoSlow.INSTANCE.shouldKeepSneaking();
   }

   public static void onRegisterPacket(PacketFlow packetFlow, PacketType packetType) {
      if (packetFlow == PacketFlow.CLIENTBOUND) {
         PacketRegistry.registerServerbound(packetType);
      } else {
         if (packetFlow == PacketFlow.SERVERBOUND) {
            PacketRegistry.registerClientbound(packetType);
         }
      }
   }

   public static int getTabListItemColor(Options options, int n) {
      return ExtraTab.INSTANCE.isToggled() && ExtraTab.INSTANCE.colors.getValue() ? ExtraTab.INSTANCE.item.getValueRGB() : options.getBackgroundColor(n);
   }

   public static void onTick(int n) {
      if (n != 0 || Globals.mc.level != null && Globals.mc.player != null) {
         Profiler.get().push("rusherhack_tick");
         Stage stage = Stage.getStage(n);
         RusherHackClient.eventBus.post(new EventUpdate(), stage);
         Profiler.get().pop();
      }
   }

   public static void onGameShutdown() {
      RusherHackClient.rusherHackClient.shutdown();
   }

   public static void addParticle(ParticleOptions particleOptions, double d, double d2, double d3, CallbackInfoReturnable<Particle> cir) {
      CallbackInfoReturnable cir2 = cir;
      EventAddParticle event = new EventAddParticle(particleOptions, d, d2, d3);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         cir2.setReturnValue(null);
      }
   }

   public static void getMapDecorations(CallbackInfoReturnable<Iterable<MapDecoration>> cir) {
      if (NoRender.INSTANCE.isToggled()) {
         NoRender.INSTANCE.cancelMapDecorations(cir);
      }
   }

   public static void onRenderTooltip(
      GuiGraphics graphics, List<ClientTooltipComponent> list, int n, int n2, ClientTooltipPositioner clientTooltipPositioner, int n3, CallbackInfo ci
   ) {
      List list2 = list;
      EventRenderTooltip event = new EventRenderTooltip(graphics, list2, n, n2, clientTooltipPositioner);
      RusherHackClient.eventBus.post(event, Stage.getStage(n3));
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void getBlockCollisionShape(BlockPos pos, BlockState state, CollisionContext collisionContext, CallbackInfoReturnable<VoxelShape> cir) {
      if (initialized && Globals.mc.player != null && Globals.mc.level != null) {
         EventBlockCollisionShape event = new EventBlockCollisionShape(pos, state, collisionContext, (VoxelShape)cir.getReturnValue());
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            cir.setReturnValue(Shapes.empty());
         } else {
            cir.setReturnValue(event.getVoxelShape());
         }
      }
   }

   public static void multiTaskHook(int n, CallbackInfoReturnable<Boolean> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (MultiTask.INSTANCE.isToggled()) {
         if (n == -1) {
            multiTaskActive = true;
         } else {
            if (n == 1) {
               multiTaskActive = false;
            } else {
               if (n == 0 && multiTaskActive) {
                  cir2.setReturnValue(false);
               }
            }
         }
      }
   }

   public static EventRenderFog onSetupFog(
      FogMode fogMode, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10
   ) {
      EventRenderFog event = new EventRenderFog(fogMode, f5, f6, f7, f8, f9, f10, f, f2, f3, f4);
      RusherHackClient.eventBus.post(event);
      return event;
   }

   public static void onRenderEntityState(Entity entity3, float f, CallbackInfoReturnable<EntityRenderState> cir) {
      EventRenderEntity$State state = new EventRenderEntity$State(entity3, (EntityRenderState)cir.getReturnValue(), f);
      RusherHackClient.eventBus.post(state);
   }

   public static void onHitBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir, int n) {
      EventBlockAttack event = new EventBlockAttack(pos, dir);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      if (event.isCancelled() && cir.isCancellable()) {
         cir.setReturnValue(true);
      }
   }

   public static boolean isSpectator(boolean flag) {
      if (DEBUG_RENDER_3D) {
         return flag;
      } else {
         EventRenderHurtCam event = new EventRenderHurtCam();
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            return true;
         } else {
            return flag;
         }
      }
   }

   public static void onCameraSetup(Camera camera, Entity entity3, int n) {
      EventCameraSetup event = new EventCameraSetup(camera, entity3);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      if (n == -1) {
         if (event.getEntity() != entity3) {
            entity2 = Globals.mc.getCameraEntity();
            Globals.mc.setCameraEntity(event.getEntity());
            return;
         }
      } else {
         if (n == 1 && entity2 != null) {
            Globals.mc.setCameraEntity(entity2);
            entity2 = null;
         }
      }
   }

   public static void getMaxInventoryArmorSlotStackSize(CallbackInfoReturnable<Integer> cir) {
      if (XCarry.INSTANCE.isToggled() && (Boolean)XCarry.INSTANCE.armorSlots.getValue()) {
         cir.setReturnValue(64);
      }
   }

   public static void preStupidArrowKeyShitInScreens(CallbackInfoReturnable<Boolean> cir) {
      if (InventoryMove.INSTANCE.isToggled()) {
         InventoryMove.INSTANCE.onShouldHideCursor(cir);
      }
   }

   public static void onScreenshot(NativeImage image, CallbackInfo ci) {
      EventScreenshot event = new EventScreenshot(image);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void onUnloadChunk(int n, int n2, CallbackInfo ci) {
      RusherHackClient.eventBus.post(new EventChunk$Unload(new ChunkPos(n, n2)));
   }

   public static Entity getCurrentRenderEntity() {
      return entity;
   }

   public static void onEntityPushed(Entity entity3, double d, double d2, double d3, CallbackInfo ci) {
      if (entity3.equals(Globals.mc.player)) {
         EventPlayerPush event = new EventPlayerPush(PushType.ENTITY);
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void getDayTime(CallbackInfoReturnable<Long> cir) {
      if (ClientSideTime.INSTANCE != null && ClientSideTime.INSTANCE.isToggled()) {
         cir.setReturnValue(ClientSideTime.INSTANCE.getTime());
      }
   }

   public static void onRender2D(GuiGraphics graphics, float f, int n) {
      Stage stage = Stage.getStage(n);
      Profiler.get().push("rusherhack_render2d_" + stage.name());
      graphics.pose().pushMatrix();
      EventRender2D event = new EventRender2D(graphics, f);
      RusherHackClient.eventBus.post(event, stage);
      graphics.pose().popMatrix();
      Profiler.get().pop();
   }

   public static boolean onRenderEntity(
      Entity entity3, EntityRenderState entityRenderState, double d, double d2, double d3, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CallbackInfo ci, int n
   ) {
      LivingEntityRenderState livingEntityRenderState;
      float f = entityRenderState instanceof LivingEntityRenderState ? (livingEntityRenderState = (LivingEntityRenderState)entityRenderState).yRot : 0.0F;
      ExtEntityRenderState extEntityRenderState;
      float f2 = entityRenderState instanceof ExtEntityRenderState ? (extEntityRenderState = (ExtEntityRenderState)entityRenderState).rusherhack$getPartialTick() : 0.0F;
      EventRenderEntity event = new EventRenderEntity(entity3, entityRenderState, d, d2, d3, f, f2, poseStack, submitNodeCollector, entityRenderState.lightCoords);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      EventRenderEntity event2;
      if (n == -1) {
         event2 = event;
         entity = entity3;
      } else {
         if (n == 1) {
            entity = null;
         }

         event2 = event;
      }

      if (event2.isCancelled()) {
         ci.cancel();
      }

      return event.shouldRenderModel();
   }

   public static void onInteract(Player player, Entity entity3, EntityHitResult hit, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir, int n) {
      EventInteract event = new EventInteract(entity3, hand, player.isSecondaryUseActive(), hit == null ? EventInteract$Action.INTERACT : EventInteract$Action.INTERACT_AT, hit);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      if (event.isCancelled()) {
         cir.setReturnValue(InteractionResult.FAIL);
         cir.cancel();
      } else if (n == -1 && event.isUsingSecondaryAction() != player.isSecondaryUseActive()) {
         CallbackInfoReturnable cir2;
         if (hit == null) {
            Globals.mc.player.connection.send(ServerboundInteractPacket.createInteractionPacket(entity3, event.isUsingSecondaryAction(), hand));
            cir.setReturnValue(Globals.mc.gameMode.getPlayerMode() == GameType.SPECTATOR ? InteractionResult.PASS : player.interactOn(entity3, hand));
            cir2 = cir;
         } else {
            Vec3 vec = hit.getLocation().subtract(entity3.getX(), entity3.getY(), entity3.getZ());
            Globals.mc.player.connection.send(ServerboundInteractPacket.createInteractionPacket(entity3, event.isUsingSecondaryAction(), hand, vec));
            cir.setReturnValue(Globals.mc.gameMode.getPlayerMode() == GameType.SPECTATOR ? InteractionResult.PASS : entity3.interactAt(player, vec, hand));
            cir2 = cir;
         }

         cir2.cancel();
      }
   }

   public static Vector4fc getGlintColorModulator(Vector4fc vector4fc, String str) {
      if (RainbowEnchant.INSTANCE != null && RainbowEnchant.INSTANCE.isToggled() && str != null && str.contains("glint")) {
         float[] floats = ColorUtils.getRGBA(RainbowEnchant.colorSetting.getValueRGB());
         if ((Boolean)RainbowEnchant.strong.getValue()) {
            float f = 0.35F + floats[0] * 1.65F;
            return new Vector4f(f, 0.35F + floats[1] * 1.65F, 0.35F + floats[2] * 1.65F, floats[3]);
         } else {
            float f2 = (1.0F + floats[0]) * 0.5F;
            return new Vector4f(f2, (1.0F + floats[1]) * 0.5F, (1.0F + floats[2]) * 0.5F, floats[3]);
         }
      } else {
         return vector4fc;
      }
   }

   public static void onRenderHotbarItem(GuiGraphics graphics, int n, int n2, float f, ItemStack stack, CallbackInfo ci, int n3) {
      EventRenderItemDecorations event = new EventRenderItemDecorations(graphics, n, n2, f, stack);
      RusherHackClient.eventBus.post(event, Stage.getStage(n3));
   }

   public static Component onRenderEntityNametag(Entity entity3, Component component, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n, CallbackInfo ci, int n2) {
      if (entity3 == null) {
         return component;
      }

      EventRenderEntity$Nametag nametag = new EventRenderEntity$Nametag(entity3, component, poseStack, submitNodeCollector, n);
      RusherHackClient.eventBus.post(nametag, Stage.getStage(n2));
      if (nametag.isCancelled()) {
         ci.cancel();
      }

      return nametag.getDisplayName();
   }

   public static Entity getCameraEntityForPick(Minecraft minecraft) {
      return Freecam.freecam != null && Freecam.freecam.isToggled() && Freecam.freecam.isControllingPlayer() ? minecraft.player : minecraft.getCameraEntity();
   }

   public static void loadWorld(boolean flag) {
      RusherHackClient.eventBus.post(new EventLoadWorld(), flag ? Stage.PRE : Stage.POST);
   }

   public static void getPlayerSkin(CallbackInfoReturnable<PlayerSkin> cir, AbstractClientPlayer abstractClientPlayer, PlayerInfo playerInfo) {
      CallbackInfoReturnable cir2 = cir;
      if (playerInfo != null) {
         EventPlayerSkin event = new EventPlayerSkin((PlayerSkin)cir2.getReturnValue(), abstractClientPlayer, playerInfo);
         RusherHackClient.eventBus.post(event);
         if (event.isModified()) {
            cir2.setReturnValue(event.getPlayerSkin());
         }
      }
   }

   public static void onCompleteUsingItem(LivingEntity living, ItemStack stack, int n) {
      EventUseItemFinish event = new EventUseItemFinish(living, stack);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
   }

   public static double getEntityReach(double d) {
      if (Reach.INSTANCE.isToggled()) {
         switch (MixinSwitchMap.reachModeInts[Reach.INSTANCE.mode.getValue().ordinal()]) {
            case 1:
               return Reach.INSTANCE.entityReach.getValue().floatValue();
            case 2:
               return 128.0;
            default:
               throw new MatchException(null, null);
         }
      } else {
         return d;
      }
   }

   public static boolean shouldRenderString(
      ChatGraphicsAccess chatGraphicsAccess, GuiGraphics graphics, Font font, FormattedCharSequence formattedCharSequence, int n, int n2, int n3, Line line
   ) {
      EventRenderChatLine event = new EventRenderChatLine(chatGraphicsAccess, graphics, formattedCharSequence, line, n, n2, n3);
      RusherHackClient.eventBus.post(event);
      if (!event.isCancelled()) {
         return true;
      } else {
         return false;
      }
   }

   public static Entity getEntityRenderStateEntity(EntityRenderState entityRenderState) {
      return entityRenderState instanceof ExtEntityRenderState extEntityRenderState && Globals.mc.level != null ? Globals.mc.level.getEntity(extEntityRenderState.rusherhack$getEntityId()) : null;
   }

   public static void shouldRenderBlockFace(BlockState state, CallbackInfoReturnable<Boolean> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (initialized && Xray.INSTANCE != null && Xray.INSTANCE.isToggled()) {
         cir2.setReturnValue(Xray.INSTANCE.shouldRenderBlock(state.getBlock()));
      }
   }

   public static void onApplyItemTransforms(PoseStack poseStack, HumanoidArm humanoidArm, boolean flag, CallbackInfo ci) {
      EventRenderArm event = new EventRenderArm(poseStack, humanoidArm, flag);
      RusherHackClient.eventBus.post(event);
   }

   public static void onRenderScreenBackground(Screen screen, GuiGraphics graphics, CallbackInfo ci) {
      EventRenderScreen$Background background = new EventRenderScreen$Background(screen, graphics);
      RusherHackClient.eventBus.post(background);
      if (background.isCancelled()) {
         ci.cancel();
      }
   }

   public static void setBoatInput(AbstractBoat abstractBoat, boolean flag, boolean flag2, CallbackInfo ci) {
      if (!settingBoatInput) {
         if (Globals.mc.player != null
            && abstractBoat.equals(Globals.mc.player.getControlledVehicle())
            && BoatFly.INSTANCE.isToggled()
            && (Boolean)BoatFly.INSTANCE.fixYaw.getValue()) {
            settingBoatInput = true;
            abstractBoat.setInput(false, false, flag, flag2);
            settingBoatInput = false;
            ci.cancel();
         }
      }
   }

   public static void getSwingSpeed(LivingEntity living, CallbackInfoReturnable<Integer> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (living != null && living.equals(Globals.mc.player) && Swing.INSTANCE.isToggled() && cir2.getReturnValue() != null) {
         cir2.setReturnValue((int)(((Integer)cir2.getReturnValue()).intValue() / Swing.INSTANCE.speed.getValue()));
      }
   }

   public static void onRenderPanorama(GuiGraphics graphics, CallbackInfo ci) {
      EventRenderPanorama event = new EventRenderPanorama(graphics);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void getPigInput(Pig pig, CallbackInfoReturnable<Vec3> cir) {
      if (Globals.mc.player != null && pig.equals(Globals.mc.player.getVehicle())) {
         if (EntityControl.INSTANCE.isToggled() && (Boolean)EntityControl.INSTANCE.control.getValue()) {
            PlayerInput text = PlayerUtils.getInput();
            cir.setReturnValue(new Vec3(text.x(), 0.0, text.y()));
         }
      }
   }

   public static void sendChatCommand(String str, CallbackInfo ci, ClientPacketListener clientPacketListener) {
      EventChatCommand event = new EventChatCommand(str);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void onMouseScroll(long l, double d, double d2, CallbackInfo ci) {
      EventMouse$Scroll scroll = new EventMouse$Scroll(d, d2);
      RusherHackClient.eventBus.post(scroll);
      if (scroll.isCancelled()) {
         ci.cancel();
      }
   }

   public static void getTabListPlayers(CallbackInfoReturnable<List<PlayerInfo>> cir, Comparator<PlayerInfo> comparator) {
      Comparator comparator2 = comparator;
      CallbackInfoReturnable cir2 = cir;
      if (ExtraTab.INSTANCE.isToggled()) {
         cir2.setReturnValue(ExtraTab.INSTANCE.sortAndFilterPlayers(Globals.mc.player.connection.getListedOnlinePlayers().stream().sorted(comparator2).toList()));
      }
   }

   public static void addParticle(Particle particle, double d, double d2, double d3, CallbackInfo ci) {
      EventAddParticle event = new EventAddParticle(particle, d, d2, d3);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void isKeyMappingDown(CallbackInfoReturnable<Boolean> cir, KeyMapping keyMapping) {
      CallbackInfoReturnable cir2 = cir;
      EventKeyMappingDown event = new EventKeyMappingDown(keyMapping, (Boolean)cir2.getReturnValue());
      RusherHackClient.eventBus.post(event);
      if (event.isDown() != cir2.getReturnValueZ()) {
         cir2.setReturnValue(event.isDown());
      }
   }

   public static void getPigPassenger(Pig pig, CallbackInfoReturnable<LivingEntity> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (Globals.mc.player != null && pig.equals(Globals.mc.player.getVehicle())) {
         if (EntityControl.INSTANCE.isToggled() && (Boolean)EntityControl.INSTANCE.control.getValue()) {
            cir2.setReturnValue(Globals.mc.player);
         }
      }
   }

   public static void mayInteractWithInventoryArmorSlot(CallbackInfoReturnable<Boolean> cir) {
      if (XCarry.INSTANCE.isToggled() && (Boolean)XCarry.INSTANCE.armorSlots.getValue()) {
         cir.setReturnValue(true);
      }
   }

   public static void getFramerateLimit(CallbackInfoReturnable<Integer> cir) {
      if (initialized && LagReducer.INSTANCE != null && LagReducer.INSTANCE.isToggled() && !Globals.mc.isWindowActive()) {
         cir.setReturnValue(LagReducer.fpsCap.getValue());
      }
   }

   public static void getBlockShadeBrightness(CallbackInfoReturnable<Float> cir) {
      if (initialized && Xray.INSTANCE != null && Xray.INSTANCE.isToggled()) {
         cir.setReturnValue(1.0F);
      }
   }

   public static boolean isUsingNoSlowItems() {
      return NoSlow.INSTANCE.isActive();
   }

   public static boolean onRenderScreen(
      Screen screen, GuiGraphics graphics, CallbackInfoReturnable<Integer> cir, CallbackInfoReturnable<Integer> cir2, float f, int n
   ) {
      EventRenderScreen event = new EventRenderScreen(screen, graphics, cir.getReturnValueI(), cir2.getReturnValueI(), f);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      cir.setReturnValue(event.getMouseX());
      cir2.setReturnValue(event.getMouseY());
      if (!event.isCancelled()) {
         return true;
      } else {
         return false;
      }
   }

   public static void onRenderBlock(BlockState state, CallbackInfo ci) {
      if (initialized && Xray.INSTANCE != null && Xray.INSTANCE.isToggled() && !Xray.INSTANCE.shouldRenderBlock(state.getBlock())) {
         ci.cancel();
      }
   }

   public static void onTurn(Entity entity3, double d, double d2, CallbackInfo ci) {
      if (entity3.equals(Globals.mc.player)) {
         EventEntityTurn event = new EventEntityTurn(entity3, d, d2);
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void getItemTooltip(ItemStack stack, CallbackInfoReturnable<List<Component>> cir) {
      EventItemTooltip event = new EventItemTooltip(stack, new ArrayList<>((Collection<? extends Component>)cir.getReturnValue()));
      RusherHackClient.eventBus.post(event);
      cir.setReturnValue(event.getComponentList());
   }

   public static Font getChatFont(Font font) {
      return ExtraChat.INSTANCE.getChatFont(font);
   }

   public static void onUpdateLightmapTexture(Vector3f vector3f) {
      if (overrideLightmapColor) {
         Color color2;
         Color color3 = color2 = Environment.INSTANCE.color5.getValue();
         vector3f.x = color2.getRed() / 255.0F;
         vector3f.y = color2.getGreen() / 255.0F;
         vector3f.z = color3.getBlue() / 255.0F;
      }
   }

   public static boolean shouldCancelItemFramePart(int n) {
      EventRenderEntity$ItemFrameParts$Part part = n == 0 ? EventRenderEntity$ItemFrameParts$Part.ENTITY : EventRenderEntity$ItemFrameParts$Part.ITEM;
      EventRenderEntity$ItemFrameParts itemFrameParts = new EventRenderEntity$ItemFrameParts(part);
      RusherHackClient.eventBus.post(itemFrameParts);
      return itemFrameParts.isCancelled();
   }

   public static void postGameStart() {
      RusherHackClient.initialize();
      initialized = true;
   }

   public static void onBoatScale(PoseStack poseStack) {
      if (BoatFly.INSTANCE.isToggled()) {
         BoatFly.INSTANCE.scaleVehicle(poseStack);
      }
   }

   public static void forcePlaceItemHook(LocalPlayer player, InteractionHand hand) {
      if (player.equals(Globals.mc.player) && ForcePlace.INSTANCE.isToggled()) {
         ForcePlace.INSTANCE.pendingItem = player.getItemInHand(hand).getItem();
      }
   }

   public static void onEntityAdd(int n, Entity entity3, CallbackInfo ci, int n2) {
      EventEntity$Add add = new EventEntity$Add(entity3);
      RusherHackClient.eventBus.post(add, Stage.getStage(n2));
      if (add.isCancelled()) {
         ci.cancel();
      }
   }

   public static void getBlockSpeedFactor(Block block, CallbackInfoReturnable<Float> cir) {
      EventBlockSpeedFactor event = new EventBlockSpeedFactor(block, (Float)cir.getReturnValue());
      RusherHackClient.eventBus.post(event);
      if (event.getSpeedFactor() != cir.getReturnValueF()) {
         cir.setReturnValue(event.getSpeedFactor());
      }
   }

   public static Screen onSetScreen(Screen screen, CallbackInfo ci, int n) {
      EventScreen$Change change = new EventScreen$Change(Globals.mc.screen, screen);
      RusherHackClient.eventBus.post(change, Stage.getStage(n));
      if (change.isCancelled()) {
         ci.cancel();
         return null;
      } else {
         return change.getTo();
      }
   }

   public static void initOptions(Options options) {
      ((IMixinOptions)options)
         .setFov(
            new OptionInstance<>(
               "options.fov",
               OptionInstance.noTooltip(),
               (a, b) -> {
                  Integer n = b;
                  Component component = a;
                  switch (n) {
                     case 70:
                        return Options.genericValueLabel(component, Component.translatable("options.fov.min"));
                     case 110:
                        return Options.genericValueLabel(component, Component.translatable("options.fov.max"));
                     default:
                        return Options.genericValueLabel(component, n);
                  }
               },
               new IntRange(30, 160),
               Codec.DOUBLE.xmap(a2 -> (int)(a2 * 40.0 + 70.0), a3 -> (a3.intValue() - 70.0) / 40.0),
               70,
               a4 -> Minecraft.getInstance().levelRenderer.needsUpdate()
            )
         );
   }

   public static void onMousePress(long l, int n, int n2, int n3, CallbackInfo ci, int n4) {
      EventMouse$Key key = new EventMouse$Key(n, n2, n3);
      RusherHackClient.eventBus.post(key, Stage.getStage(n4));
      if (key.isCancelled()) {
         ci.cancel();
      }
   }

   public static SubmitNodeCollector onRenderEntityMain(Entity entity3, EntityRenderState entityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector) {
      LivingEntityRenderState livingEntityRenderState;
      float f = entityRenderState instanceof LivingEntityRenderState ? (livingEntityRenderState = (LivingEntityRenderState)entityRenderState).yRot : 0.0F;
      ExtEntityRenderState extEntityRenderState;
      float f2 = entityRenderState instanceof ExtEntityRenderState ? (extEntityRenderState = (ExtEntityRenderState)entityRenderState).rusherhack$getPartialTick() : 0.0F;
      EventRenderEntity event = new EventRenderEntity(entity3, entityRenderState, entity3.getX(), entity3.getY(), entity3.getZ(), f, f2, poseStack, submitNodeCollector, entityRenderState.lightCoords);
      RusherHackClient.eventBus.post(event, Stage.ON);
      return event.getNodeCollector() != null ? event.getNodeCollector() : submitNodeCollector;
   }

   public static void onRenderSignText(CallbackInfo ci) {
      if (NoRender.INSTANCE.isToggled()) {
         NoRender.INSTANCE.cancelSignText(ci);
      }
   }

   public static void isPlayerPushedByFluid(Player player, CallbackInfoReturnable<Boolean> cir) {
      if (player.equals(Globals.mc.player)) {
         EventPlayerPush event = new EventPlayerPush(PushType.WATER);
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            cir.setReturnValue(false);
         }
      }
   }

   public static float getLightmapBrightness(float f) {
      if (FullBright.fullBright.isToggled() && !(Boolean)FullBright.fullBright.nightVision.getValue() || Xray.INSTANCE.isToggled()) {
         f = 1.0F;
      }

      return f;
   }

   public static void mayPlaceInShulkerSlot(CallbackInfoReturnable<Boolean> cir) {
      if (ShulkerCeption.INSTANCE != null && ShulkerCeption.INSTANCE.isToggled()) {
         cir.setReturnValue(true);
      }
   }

   public static void onPushOutOfBlocks(LocalPlayer player, CallbackInfo ci) {
      if (player.equals(Globals.mc.player)) {
         EventPlayerPush event = new EventPlayerPush(PushType.BLOCK);
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void postChatEdited(EditBox editBox) {
      Screen screen = Globals.mc.screen;
      EditBox editBox2;
      GuiEventListener guiEventListener;
      if (Globals.mc.screen instanceof ChatScreen && (guiEventListener = screen.getFocused()) instanceof EditBox && (editBox2 = (EditBox)guiEventListener).canConsumeInput()) {
         RusherHackClient.rusherHackClient.getClientCommandManager().getCommandSuggestionPopup().updateSuggestions(editBox2);
      }
   }

   public static void sendChatMessage(String str, CallbackInfo ci, ClientPacketListener clientPacketListener) {
      if (!sendingChatMessage) {
         String str2 = RusherHackClient.rusherHackClient.getClientCommandManager().getPrefix();
         if (str.startsWith(str2)) {
            ci.cancel();
            ClientCommandManager clientCommandManager = RusherHackClient.rusherHackClient.getClientCommandManager();
            String str3 = str.substring(str2.length());
            clientCommandManager.executeCommand(str3, true);
         } else {
            if (!sendingChatMessage) {
               EventChatMessage event = new EventChatMessage(str);
               RusherHackClient.eventBus.post(event);
               if (event.isCancelled()) {
                  ci.cancel();
                  return;
               }

               if (!event.getMessage().equals(str)) {
                  ci.cancel();
                  sendingChatMessage = true;
                  clientPacketListener.sendChat(event.getMessage());
                  sendingChatMessage = false;
               }
            }
         }
      }
   }

   public static int getBlockEntityViewDistance(int n) {
      return ESP.INSTANCE.isToggled() && ESP.INSTANCE.storages.getValue() ? Mth.ceil(ESP.INSTANCE.numberSetting2.getValue()) : n;
   }

   public static void updateMatrices(Camera camera, Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f matrix4f3, Frustum frustum) {
      Renderer3DImpl.renderer3DImpl.setRenderMatrices(camera, matrix4f, matrix4f2, matrix4f3, frustum);
   }

   public static SubmitNodeCollector onRenderHands(
      float f, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, LocalPlayer player, int n, CallbackInfo ci, int n2
   ) {
      EventRenderFirstPerson event = new EventRenderFirstPerson(poseStack, f, submitNodeCollector);
      RusherHackClient.eventBus.post(event, Stage.getStage(n2));
      if (event.isCancelled()) {
         ci.cancel();
      }

      return event.getSubmitNodeCollector();
   }

   private static boolean isEnvironmentWorldEnabled() {
      if (Environment.INSTANCE != null && Environment.INSTANCE.isToggled() && (Boolean)Environment.INSTANCE.world.getValue()) {
         return true;
      } else {
         return false;
      }
   }

   public static void decorateName(PlayerInfo playerInfo, CallbackInfoReturnable<Component> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (ExtraTab.INSTANCE.isToggled()) {
         MutableComponent component = cir2.getReturnValue() != null ? ((Component)cir2.getReturnValue()).copy() : Component.literal(playerInfo.getProfile().name());
         cir2.setReturnValue(ExtraTab.INSTANCE.formatPlayerName(playerInfo, component));
      }
   }

   public static void onClearChatMessages(CallbackInfo ci, boolean flag) {
      if (flag && ExtraChat.INSTANCE.isToggled() && (Boolean)ExtraChat.INSTANCE.preserve.getValue()) {
         ci.cancel();
      }
   }

   public static void onReleaseKey(KeyMapping keyMapping) {
      if (!initialized || InventoryMove.INSTANCE == null || !InventoryMove.INSTANCE.isToggled() || !InventoryMove.INSTANCE.canMoveInCurrentScreen(false) || !InventoryMove.keyMappingList.contains(keyMapping)) {
         ((IMixinKeyMapping)keyMapping).invokeReleaseKey();
      }
   }

   public static void getCameraDistance(Camera camera, CallbackInfoReturnable<Float> cir) {
      EventCameraDistance event = new EventCameraDistance(camera, cir.getReturnValueF());
      RusherHackClient.eventBus.post(event);
      float f;
      if ((f = event.getDistance()) != cir.getReturnValueF()) {
         cir.setReturnValue(f);
      }
   }

   public static void setBlockEntityRenderStateBlockEntity(BlockEntityRenderState blockEntityRenderState, BlockEntity blockEntity, float f) {
      if (blockEntityRenderState instanceof ExtBlockEntityRenderState extBlockEntityRenderState && blockEntity != null) {
         extBlockEntityRenderState.rusherhack$setBlockEntityPos(blockEntity.getBlockPos());
         extBlockEntityRenderState.rusherhack$setPartialTick(f);
      }
   }

   public static void getSkyColor(CallbackInfoReturnable<Integer> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (Environment.INSTANCE.isToggled() && (Boolean)Environment.INSTANCE.sky.getValue()) {
         Dimension dimension;
         if ((dimension = Dimension.getLoaded()) != null) {
            switch (MixinSwitchMap.ints[dimension.ordinal()]) {
               case 1:
                  if ((Boolean)Environment.INSTANCE.overworld2.getValue()) {
                     cir2.setReturnValue(Environment.INSTANCE.color2.getValueRGB());
                     return;
                  }
                  break;
               case 2:
                  if ((Boolean)Environment.INSTANCE.nether2.getValue()) {
                     cir2.setReturnValue(Environment.INSTANCE.color3.getValueRGB());
                     return;
                  }
                  break;
               case 3:
                  if ((Boolean)Environment.INSTANCE.end2.getValue()) {
                     cir2.setReturnValue(Environment.INSTANCE.colorSetting.getValueRGB());
                  }
            }
         }
      }
   }

   public static Vec3 onPlayerMove(LocalPlayer player, Vec3 vec, int n) {
      if (!player.equals(Globals.mc.player)) {
         return vec;
      }

      if (vec == null) {
         return null;
      }

      Stage stage = Stage.getStage(n);
      EventMove event = new EventMove(vec);
      RusherHackClient.eventBus.post(event, stage);
      return event.isCancelled() ? Vec3.ZERO : event.getMotion();
   }

   public static void getBlockFriction(Block block, CallbackInfoReturnable<Float> cir) {
      EventBlockFriction event = new EventBlockFriction(block, (Float)cir.getReturnValue());
      RusherHackClient.eventBus.post(event);
      if (event.getFriction() != cir.getReturnValueF()) {
         cir.setReturnValue(event.getFriction());
      }
   }

   public static void onRenderTablistPingIcon(GuiGraphics graphics, int n, int n2, PlayerInfo playerInfo, CallbackInfo ci) {
      if (ExtraTab.INSTANCE.isToggled()) {
         if (!ExtraTab.INSTANCE.ping.getValue().equals(ExtraTabPingMode.NORMAL)) {
            ci.cancel();
            if (ExtraTab.INSTANCE.ping.getValue().equals(ExtraTabPingMode.NUMBER)) {
               int n3 = playerInfo.getLatency();
               int n4 = ColorUtils.interpolateColor(Color.GREEN.getRGB(), Color.RED.getRGB(), MathUtils.clamp(n3, 0, 200) / 200.0F);
               String str = String.valueOf(n3);
               graphics.drawString(Globals.mc.font, str, n - Globals.mc.font.width(str), n2, n4);
            }
         }
      }
   }

   public static boolean shouldAddEatEffect() {
      EventEatParticle event = new EventEatParticle();
      RusherHackClient.eventBus.post(event);
      if (!event.isCancelled()) {
         return true;
      } else {
         return false;
      }
   }

   public static boolean isRaining(Level level) {
      if (!level.isRaining() && !(((IMixinLevel)level).getRainLevel() > 0.2)) {
         return false;
      }

      return true;
   }

   public static void onReleaseUseItem(CallbackInfo ci) {
      EventReleaseUseItem event = new EventReleaseUseItem();
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static GuiGraphics unwrapChatGraphics(ChatGraphicsAccess chatGraphicsAccess) {
      if (chatGraphicsAccess instanceof IMixinChatComponent$DrawingBackgroundGraphicsAccess) {
         return ((IMixinChatComponent$DrawingBackgroundGraphicsAccess)chatGraphicsAccess).rusherhack$getGraphics();
      } else {
         return chatGraphicsAccess instanceof IMixinChatComponent$DrawingFocusedGraphicsAccess
            ? ((IMixinChatComponent$DrawingFocusedGraphicsAccess)chatGraphicsAccess).rusherhack$getGraphics()
            : null;
      }
   }

   public static void getSunriseSunsetColor(CallbackInfoReturnable<Integer> cir) {
      if (Environment.INSTANCE.isToggled() && (Boolean)Environment.INSTANCE.sky.getValue()) {
         cir.setReturnValue(0);
      }
   }

   public static EventRenderBlockEntity onRenderBlockEntity(BlockEntity blockEntity, BlockEntityRenderState blockEntityRenderState, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int n) {
      ExtBlockEntityRenderState extBlockEntityRenderState;
      float f = blockEntityRenderState instanceof ExtBlockEntityRenderState ? (extBlockEntityRenderState = (ExtBlockEntityRenderState)blockEntityRenderState).rusherhack$getPartialTick() : 0.0F;
      boolean flag = submitNodeCollector == Globals.mc.gameRenderer.getSubmitNodeStorage();

      EventRenderBlockEntity event = new EventRenderBlockEntity(blockEntity, blockEntityRenderState, f, poseStack, submitNodeCollector, blockEntityRenderState.lightCoords, flag);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      return event;
   }

   public static void onDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      EventDestroyBlock event = new EventDestroyBlock(pos);
      RusherHackClient.eventBus.post(event);
   }

   public static void isElytraFlying(LivingEntity living, CallbackInfoReturnable<Boolean> cir, int n) {
      if (living.equals(Globals.mc.player)) {
         EventPlayerIsUsingItem event = new EventPlayerIsUsingItem(cir.getReturnValueZ());
         RusherHackClient.eventBus.post(event, Stage.getStage(n));
         if (event.isCancelled()) {
            cir.setReturnValue(false);
         } else {
            if (n == 0 && event.isUsingItem() != cir.getReturnValueZ()) {
               cir.setReturnValue(event.isUsingItem());
            }
         }
      }
   }

   public static void onRenderArmorLayer(CallbackInfo ci) {
      EventRenderEntity$Armor armor = new EventRenderEntity$Armor();
      RusherHackClient.eventBus.post(armor);
      if (armor.isCancelled()) {
         ci.cancel();
      }
   }

   private static void startDebugTimer(String str) {
      if (!disableDebugTimers) {
         debugTimers.get(str).getA().run();
      }
   }

   public static float getTimerSpeed() {
      return TimerModule.timerSpeed;
   }

   public static boolean canStartSprintingWhileElytraFlying(boolean flag) {
      if (!flag && !ElytraFly.INSTANCE.isToggled()) {
         return false;
      }

      return true;
   }

   public static int getChatLineLimit(int n) {
      return initialized && ExtraChat.INSTANCE.isToggled() ? ExtraChat.INSTANCE.maxLines.getValue() : n;
   }

   public static void onPlayerTick(LocalPlayer player, int n, CallbackInfo ci) {
      Stage stage = Stage.getStage(n);
      if (Globals.mc.player != null && Globals.mc.level != null) {
         Profiler.get().push("rusherhack_tick_player");
         EventPlayerUpdate event = new EventPlayerUpdate(player);
         RusherHackClient.eventBus.post(event, stage);
         Profiler.get().pop();
         if (event.isCancelled()) {
            ci.cancel();
         } else {
            if (stage.equals(Stage.PRE)) {
               savedYaw = player.getYRot();
               savedPitch = player.getXRot();
               savedX = player.getX();
               savedY = player.getY();
               savedZ = player.getZ();
               savedOnGround = player.onGround();
            }

            switch (MixinSwitchMap.ints2[stage.ordinal()]) {
               case 1:
                  player.setYRot(event.getYaw());
                  player.setXRot(event.getPitch());
                  player.setPos(event.getX(), event.getY(), event.getZ());
                  ((IMixinEntity)player).setOnGround(event.isOnGround());
                  return;
               case 2:
                  player.setYRot(savedYaw);
                  player.setXRot(savedPitch);
                  player.setPos(savedX, savedY, savedZ);
                  ((IMixinEntity)player).setOnGround(savedOnGround);
            }
         }
      }
   }

   public static Object getCameraEntity(Object obj) {
      return Freecam.freecam.isToggled() && Globals.mc.player != null && Globals.mc.player.equals(obj) ? null : obj;
   }

   public static void onHealthUpdate(float f) {
      if (f <= 0.0F) {
         RusherHackClient.eventBus.post(new EventPlayerDeath());
      }
   }

   public static void onDamageBlock(BlockPos pos, Direction dir, CallbackInfoReturnable<Boolean> cir, int n) {
      EventBlockContinueDestroy event = new EventBlockContinueDestroy(pos, dir);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      if (event.isCancelled() && cir.isCancellable()) {
         event.setCancelled(true);
      }
   }

   public static void onDisconnect(int n, CallbackInfo ci) {
      Stage stage = Stage.getStage(n);
      EventQuit event = new EventQuit(EventQuit$Reason.DISCONNECT);
      RusherHackClient.eventBus.post(event, stage);
      if (event.isCancelled() && ci != null) {
         ci.cancel();
      }
   }

   public static Component onAddMessage(Component component) {
      EventAddChat event = new EventAddChat(component);
      RusherHackClient.eventBus.post(event);
      return event.isCancelled() ? null : event.getChatComponent();
   }

   public static void onLoadChunk(int n, int n2, LevelChunk levelChunk, CallbackInfoReturnable<LevelChunk> cir, int n3) {
      EventChunk$Load load = new EventChunk$Load(new ChunkPos(n, n2), levelChunk);
      RusherHackClient.eventBus.post(load, Stage.getStage(n3));
   }

   public static void onRenderItemSlot(GuiGraphics graphics, Slot slot, int n, CallbackInfo ci) {
      EventRenderSlot event = new EventRenderSlot(graphics, slot);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void onRenderLevel(DeltaTracker deltaTracker, LightTexture lightTexture, Operation<Void> operation) {
      boolean flag;
      if (flag = isEnvironmentWorldEnabled()) {
         IMixinLightTexture lightTexture2 = (IMixinLightTexture)lightTexture;
         lightTexture2.setUpdateLightTexture(true);
      }

      overrideLightmapColor = flag;

      try {
         operation.call(new Object[]{deltaTracker});
      } finally {
         overrideLightmapColor = false;
      }

      if (flag) {
         IMixinLightTexture lightTexture3 = (IMixinLightTexture)lightTexture;
         lightTexture3.setUpdateLightTexture(true);
         lightTexture.updateLightTexture(1.0F);
      }
   }

   public static void isPlayerControllingCamera(LocalPlayer player, CallbackInfoReturnable<Boolean> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (player.equals(Globals.mc.player) && Freecam.freecam.isToggled()) {
         cir2.setReturnValue(true);
      }
   }

   public static void onReceivePacket(Packet<?> packet, CallbackInfo ci, boolean flag) {
      Packet packet2 = packet;
      if (packet2 != null && Globals.mc.player != null && Globals.mc.level != null) {
         if (!flag && PingSpoof.INSTANCE != null && PingSpoof.INSTANCE.isToggled() && PingSpoof.INSTANCE.shouldDelayIncoming(packet2)) {
            ci.cancel();
         } else {
            Stage stage = flag ? Stage.POST : Stage.PRE;
            EventPacket$Receive receive = new EventPacket$Receive(packet2);
            RusherHackClient.eventBus.post(receive, stage);
            if (receive.isCancelled()) {
               ci.cancel();
            }
         }
      }
   }

   public static void onRenderChat(GuiGraphics graphics, int n, int n2, int n3, int n4, CallbackInfo ci) {
      if (Globals.mc.options.chatVisibility().get() != ChatVisiblity.HIDDEN) {
         Stage stage = Stage.getStage(n4);
         EventRenderChat event = new EventRenderChat(graphics, n, n2, n3);
         RusherHackClient.eventBus.post(event, stage);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void modifyTridentCollision(Args args, LivingEntity living) {
      if (living instanceof LocalPlayer) {
         if (TridentTweaks.INSTANCE.isToggled()) {
            args.set(0, 1.0);
         }
      }
   }

   public static void onBlockPlacePacket(InteractionHand hand, BlockHitResult hit, InteractionResult interactionResult) {
      if (AirPlace.INSTANCE.isToggled()) {
         AirPlace.INSTANCE.recordPlace(hand, hit, interactionResult);
      }
   }

   public static void getEntityStepHeight(Entity entity3, CallbackInfoReturnable<Float> cir) {
      if (entity3 instanceof LivingEntity living) {
         EventEntityStepHeight event = new EventEntityStepHeight(living, cir.getReturnValueF());
         RusherHackClient.eventBus.post(event);
         cir.setReturnValue(event.getStepHeight());
      }
   }

   private static void stopDebugTimer(String str) {
      if (!disableDebugTimers) {
         debugTimers.get(str).getB().run();
      }
   }

   public static void onHotbarScroll(double d, CallbackInfo ci) {
      EventHotbarScroll event = new EventHotbarScroll(d);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void forcePlaceHook(Player player, CallbackInfoReturnable<Boolean> cir) {
      if (player.equals(Globals.mc.player) && ForcePlace.INSTANCE.isToggled()) {
         HitResult hit = Globals.mc.hitResult;
         if (Globals.mc.hitResult instanceof BlockHitResult) {
            InteractionHand[] interactionHands;
            int n = (interactionHands = InteractionHand.values()).length;

            for (int i = 0; i < n; i++) {
               InteractionHand hand = interactionHands[i];
               ItemStack stack = player.getItemInHand(hand);
               if (ForcePlace.INSTANCE.shouldForcePlace(stack.getItem())) {
                  cir.setReturnValue(true);
                  return;
               }

               if (!stack.isEmpty()) {
                  return;
               }
            }

            return;
         }
      }
   }

   public static boolean onClickCommand(String str) {
      if (str.startsWith("rusherhack.chat:")) {
         ChatUtils.print(str.substring("rusherhack.chat:".length()));
         return true;
      } else {
         return false;
      }
   }

   public static void getCameraFov(Camera camera, float f, boolean flag, CallbackInfoReturnable<Float> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (flag) {
         cir2.setReturnValue((Float)cir2.getReturnValue() / Zoom.INSTANCE.getZoomFactor());
      } else {
         if (ViewModel.INSTANCE.isToggled() && !flag) {
            cir2.setReturnValue(ViewModel.INSTANCE.fOV.getValue());
         }
      }
   }

   public static void isNoGravity(Entity entity3, CallbackInfoReturnable<Boolean> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (Globals.mc.player != null && entity3.equals(Globals.mc.player.getControlledVehicle()) && BoatFly.INSTANCE.isToggled()) {
         cir2.setReturnValue(true);
      }
   }

   public static void onStopDestroyBlock(CallbackInfo ci) {
      if (BlockTweaks.INSTANCE.shouldCancelDestroy()) {
         ci.cancel();
      }
   }

   public static void onRender3D(PoseStack poseStack, float f, int n) {
      Stage stage = Stage.getStage(n);
      Profiler.get().push("rusherhack_render3d_" + stage.name());
      poseStack.pushPose();
      EventRender3D event = new EventRender3D(RusherHackAPI.getRenderer3D(), poseStack, f);
      RusherHackClient.eventBus.post(event, stage);
      poseStack.popPose();
      Profiler.get().pop();
   }

   public static boolean shouldUseStrongGlint() {
      if (RainbowEnchant.INSTANCE != null && RainbowEnchant.INSTANCE.isToggled() && (Boolean)RainbowEnchant.strong.getValue()) {
         return true;
      } else {
         return false;
      }
   }

   public static void onInputTick(ClientInput clientInput, int n) {
      Stage stage = Stage.getStage(n);
      if (clientInput.equals(Globals.mc.player.input)) {
         PlayerInput$Builder builder = new PlayerInput$Builder(clientInput.keyPresses);
         if (n <= 0) {
            builder.forward(Globals.mc.options.keyUp.isDown())
               .backwards(Globals.mc.options.keyDown.isDown())
               .left(Globals.mc.options.keyLeft.isDown())
               .right(Globals.mc.options.keyRight.isDown())
               .jump(Globals.mc.options.keyJump.isDown())
               .sneak(Globals.mc.options.keyShift.isDown());
         }

         PlayerInput playerInput = builder.build();
         EventInputTick event = new EventInputTick(builder);
         RusherHackClient.eventBus.post(event, stage);
         PlayerInput playerInput2 = builder.build();
         if (!playerInput.equals(playerInput2)) {
            boolean flag = playerInput.forward() != playerInput2.forward();

            boolean flag2 = flag;
            if (playerInput.backwards() != playerInput2.backwards()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag3 = flag;
            if (playerInput.left() != playerInput2.left()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag4 = flag;
            if (playerInput.right() != playerInput2.right()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag5 = flag;
            if (playerInput.jumping() != playerInput2.jumping()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag6 = flag;
            if (playerInput.sneaking() != playerInput2.sneaking()) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag7 = flag;
            if (n <= 0) {
               if (flag2) {
                  Globals.mc.options.keyUp.setDown(playerInput2.forward());
               }

               if (flag3) {
                  Globals.mc.options.keyDown.setDown(playerInput2.backwards());
               }

               if (flag4) {
                  Globals.mc.options.keyLeft.setDown(playerInput2.left());
               }

               if (flag5) {
                  Globals.mc.options.keyRight.setDown(playerInput2.right());
               }

               if (flag6) {
                  Globals.mc.options.keyJump.setDown(playerInput2.jumping());
               }

               if (flag7) {
                  Globals.mc.options.keyShift.setDown(playerInput2.sneaking());
                  return;
               }
            } else {
               clientInput.keyPresses = new Input(
                  playerInput2.forward(), playerInput2.backwards(), playerInput2.left(), playerInput2.right(), playerInput2.jumping(), playerInput2.sneaking(), clientInput.keyPresses.sprint()
               );
               ((IMixinClientInput)clientInput).setMoveVector(playerInput2.horizontalVector());
            }
         }
      }
   }

   public static boolean stopFireworkBoost() {
      EventStopFireworkBoost event = new EventStopFireworkBoost();
      RusherHackClient.eventBus.post(event);
      return event.isCancelled();
   }

   public static boolean shouldUseCustomSky() {
      if (Environment.INSTANCE != null && Environment.INSTANCE.isToggled() && (Boolean)Environment.INSTANCE.sky.getValue()) {
         Dimension dimension;
         if ((dimension = Dimension.getLoaded()) == null) {
            return false;
         }

         switch (MixinSwitchMap.ints[dimension.ordinal()]) {
            case 1:
               return (Boolean)Environment.INSTANCE.overworld2.getValue();
            case 2:
               return (Boolean)Environment.INSTANCE.nether2.getValue();
            case 3:
               return (Boolean)Environment.INSTANCE.end2.getValue();
            default:
               throw new MatchException(null, null);
         }
      } else {
         return false;
      }
   }

   public static void shouldShowEntityNametag(Entity entity3, CallbackInfoReturnable<Boolean> cir) {
      EventRenderEntity$Nametag$Check check = new EventRenderEntity$Nametag$Check(entity3, cir.getReturnValueZ());
      RusherHackClient.eventBus.post(check);
      if (check.shouldShowName() != cir.getReturnValueZ()) {
         cir.setReturnValue(check.shouldShowName());
      }
   }

   public static <Value> void getEnvironmentAttribute(EnvironmentAttribute<Value> environmentAttribute, CallbackInfoReturnable<Value> cir) {
      CallbackInfoReturnable cir2 = cir;
      EnvironmentAttribute environmentAttribute2 = environmentAttribute;
      if (Environment.INSTANCE != null) {
         if (environmentAttribute2 == EnvironmentAttributes.SKY_COLOR) {
            getSkyColor(cir2);
         } else if (environmentAttribute2 == EnvironmentAttributes.CLOUD_COLOR) {
            getCloudColor(cir2);
         } else {
            if (environmentAttribute2 == EnvironmentAttributes.SUNRISE_SUNSET_COLOR) {
               getSunriseSunsetColor(cir2);
            }
         }
      }
   }

   public static void onConnectToServer(ServerAddress serverAddress, ServerData serverData) {
      RusherHackClient.eventBus.post(new EventServerConnect(serverAddress, serverData));
   }

   public static double getBlockReach(double d) {
      if (Reach.INSTANCE.isToggled()) {
         switch (MixinSwitchMap.reachModeInts[Reach.INSTANCE.mode.getValue().ordinal()]) {
            case 1:
               return Reach.INSTANCE.blockReach.getValue().floatValue();
            case 2:
               return 128.0;
            default:
               throw new MatchException(null, null);
         }
      } else {
         return d;
      }
   }

   public static boolean shouldCancelElytraSpin() {
      return PlayerViewHud.renderingForward;
   }

   public static void onRenderEffect(CallbackInfo ci, int n) {
      EventTotemParticle event = null;
      switch (n) {
         case 0:
            event = new EventTotemParticle();
         default:
            if (event != null) {
               RusherHackClient.eventBus.post(event);
               if (event.isCancelled()) {
                  ci.cancel();
               }
            }
      }
   }

   public static void onRenderOverlay(CallbackInfo ci, int n) {
      RenderOverlayType renderOverlayType = RenderOverlayType.byId(n);
      EventRenderOverlay event = new EventRenderOverlay(renderOverlayType);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void onKeyPress(long l, int n, int n2, int n3, int n4, CallbackInfo ci, int n5) {
      Stage stage = Stage.getStage(n5);
      EventKeyboard event = new EventKeyboard(n, n2, n3, n4);
      RusherHackClient.eventBus.post(event, stage);
      if (event.isCancelled()) {
         ci.cancel();
      }
   }

   public static void onViewTransform(CallbackInfo ci, int n) {
      EventFogBase event = null;
      EventFogBase event2;
      switch (n) {
         case 1:
            event2 = event = new EventFogColor();
            break;
         case 2:
            event = new EventRenderWeatherEffect();
         default:
            event2 = event;
      }

      if (event2 != null) {
         RusherHackClient.eventBus.post(event);
         if (event.isCancelled()) {
            ci.cancel();
         }
      }
   }

   public static void onAttack(Player player, Entity entity3, CallbackInfo ci, int n) {
      boolean flag = player.isShiftKeyDown();
      EventInteract event = new EventInteract(entity3, InteractionHand.MAIN_HAND, flag, EventInteract$Action.ATTACK, null);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      if (event.isCancelled()) {
         ci.cancel();
      } else if (n == -1 && event.isUsingSecondaryAction() != flag) {
         Globals.mc.player.connection.send(ServerboundInteractPacket.createAttackPacket(entity3, event.isUsingSecondaryAction()));
         if (Globals.mc.gameMode.getPlayerMode() != GameType.SPECTATOR) {
            player.attack(entity3);
            player.resetAttackStrengthTicker();
         }

         ci.cancel();
      }
   }

   public static boolean onRenderChatInput(GuiGraphics graphics, int n, EditBox editBox) {
      Stage stage = Stage.getStage(n);
      EventRenderChatInput event = new EventRenderChatInput(graphics, editBox);
      RusherHackClient.eventBus.post(event, stage);
      return event.isCancelled();
   }

   public static void getLiquidBlockShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext, CallbackInfoReturnable<VoxelShape> cir) {
      CallbackInfoReturnable cir2 = cir;
      if (LiquidInteract.INSTANCE != null && LiquidInteract.INSTANCE.isToggled()) {
         if (!Globals.mc.player.isEyeInFluid(FluidTags.WATER) && !Globals.mc.player.isEyeInFluid(FluidTags.LAVA)) {
            cir2.setReturnValue(Shapes.block());
         }
      }
   }

   public static void onEntityRemove(Entity entity3, RemovalReason removalReason, CallbackInfo ci, int n) {
      EventEntity$Remove remove = new EventEntity$Remove(entity3, removalReason);
      RusherHackClient.eventBus.post(remove, Stage.getStage(n));
      if (remove.isCancelled()) {
         ci.cancel();
      }
   }

   public static void onGameStop(CallbackInfo ci) {
      EventQuit event = new EventQuit(EventQuit$Reason.GAME_QUIT);
      RusherHackClient.eventBus.post(event, Stage.PRE);
      if (event.isCancelled()) {
         GLFW.glfwSetWindowShouldClose(Globals.mc.getWindow().handle(), false);
         ci.cancel();
      }
   }

   public static void getWeatherLevel(CallbackInfoReturnable<Float> cir, int n) {
      CallbackInfoReturnable cir2 = cir;
      WeatherType weatherType = n == 0 ? WeatherType.RAINSNOW : WeatherType.THUNDER;
      EventWeatherLevel event = new EventWeatherLevel(weatherType);
      RusherHackClient.eventBus.post(event);
      if (event.isCancelled()) {
         cir2.setReturnValue(0.0F);
      }
   }

   public static void onBlockChange(BlockPos pos, BlockState state, int n, CallbackInfoReturnable<Boolean> cir, int n2) {
      if (initialized && Globals.mc.level != null && pos != null && state != null) {
         EventBlockUpdate event = new EventBlockUpdate(pos, state, n);
         RusherHackClient.eventBus.post(event, Stage.getStage(n2));
         if (event.isCancelled()) {
            cir.setReturnValue(false);
         }
      }
   }

   public static void setEntityRenderStateEntity(EntityRenderState entityRenderState, Entity entity3, float f) {
      if (entityRenderState instanceof ExtEntityRenderState extEntityRenderState && entity3 != null) {
         extEntityRenderState.rusherhack$setEntityId(entity3.getId());
         extEntityRenderState.rusherhack$setPartialTick(f);
         extEntityRenderState.rusherhack$setShouldRenderModel(true);
      }
   }

   public static void onSocialManagerRemovePlayer(UUID uuid, String str) {
      EventPlayerConnection event = new EventPlayerConnection(EventPlayerConnection$Action.LEAVE, uuid, str != null ? str : uuid.toString(), null);
      RusherHackClient.eventBus.post(event);
   }

   public static int getTabListBackgroundColor(int n) {
      return ExtraTab.INSTANCE.isToggled() && ExtraTab.INSTANCE.colors.getValue() ? ExtraTab.INSTANCE.background.getValueRGB() : n;
   }

   public static void onUpdateHitResult(float f) {
      if (initialized && Globals.mc.player != null) {
         EventFovModifier event = new EventFovModifier(f);
         RusherHackClient.eventBus.post(event);
      }
   }

   public static void onMouseMove(long l, double d, double d2, CallbackInfo ci) {
      EventMouse$Move move = new EventMouse$Move(d, d2);
      RusherHackClient.eventBus.post(move);
      if (move.isCancelled()) {
         ci.cancel();
      }
   }

   public static int getTabListHeight(int n) {
      return ExtraTab.INSTANCE.isToggled() ? ExtraTab.INSTANCE.maxHeight.getValue() : n;
   }

   public static void playerHasForwardImpulse(CallbackInfoReturnable<Boolean> cir) {
      if (Sprint.INSTANCE.isToggled() && (Boolean)Sprint.INSTANCE.omnidirectional.getValue() && Sprint.INSTANCE.shouldSprint()) {
         cir.setReturnValue(true);
      }
   }

   public static boolean isPlayerDestroyingBlock(MultiPlayerGameMode multiPlayerGameMode) {
      return BlockTweaks.INSTANCE.shouldCancelDestroy() ? false : multiPlayerGameMode.isDestroying();
   }

   public static void onSocialManagerAddPlayer(PlayerInfo playerInfo) {
      if (Globals.mc.player != null && Globals.mc.level != null && Globals.mc.player.tickCount >= 20) {
         GameProfile gameProfile = playerInfo.getProfile();
         EventPlayerConnection event = new EventPlayerConnection(EventPlayerConnection$Action.JOIN, gameProfile.id(), gameProfile.name(), playerInfo);
         RusherHackClient.eventBus.post(event);
      }
   }

   public static void canOccludeBlock(CallbackInfoReturnable<Boolean> cir) {
      if (initialized && Xray.INSTANCE != null && Xray.INSTANCE.isToggled()) {
         cir.setReturnValue(false);
      }
   }

   public static void onPlaceBlock(BlockPlaceContext blockPlaceContext, BlockState state, CallbackInfoReturnable<Boolean> cir) {
      EventBlockPlace event = new EventBlockPlace(blockPlaceContext, state);
      RusherHackClient.eventBus.post(event);
   }

   public static Vec2 onPlayerTravel(Vec2 vec2, boolean flag, int n) {
      EventTravel event = new EventTravel(vec2, flag ? EventTravel$Action.JUMP : EventTravel$Action.MOVE);
      RusherHackClient.eventBus.post(event, Stage.getStage(n));
      return event.getRotationVector();
   }

   public static void noSlowHook(int n, CallbackInfo ci) {
      if (NoSlow.INSTANCE.isToggled() && NoSlow.INSTANCE.active) {
         if (n == -1) {
            multiTaskActive = true;
         } else {
            if (n == 1) {
               multiTaskActive = false;
            } else {
               if (n == 0 && multiTaskActive && ci instanceof CallbackInfoReturnable) {
                  ((CallbackInfoReturnable)ci).setReturnValue(false);
               }
            }
         }
      }
   }

   public static void isMobSaddled(CallbackInfoReturnable<Boolean> cir) {
      if (EntityControl.INSTANCE.isToggled() && (Boolean)EntityControl.INSTANCE.control.getValue()) {
         cir.setReturnValue(true);
      }
   }

   public static void getCloudColor(CallbackInfoReturnable<Integer> cir) {
      if (Environment.INSTANCE.isToggled() && (Boolean)Environment.INSTANCE.cloud.getValue()) {
         cir.setReturnValue(Environment.INSTANCE.color7.getValueRGB());
      }
   }

   public static Color getCurrentModelColor() {
      return color;
   }

   public static BlockEntity getBlockEntityRenderStateBlockEntity(BlockEntityRenderState blockEntityRenderState) {
      return blockEntityRenderState instanceof ExtBlockEntityRenderState extBlockEntityRenderState && Globals.mc.level != null
         ? Globals.mc.level.getBlockEntity(extBlockEntityRenderState.rusherhack$getBlockEntityPos())
         : null;
   }

   public static Vec3 onEntityMove(Entity entity3, Vec3 vec) {
      if (Globals.mc.player != null && Globals.mc.player.getControlledVehicle() != null && Globals.mc.player.getControlledVehicle().equals(entity3)) {
         EventMove$Mount mount = new EventMove$Mount(entity3, vec);
         RusherHackClient.eventBus.post(mount, Stage.PRE);
         return mount.isCancelled() ? Vec3.ZERO : mount.getMotion();
      } else {
         return vec;
      }
   }

   public static boolean shouldInstantTrident() {
      if (TridentTweaks.INSTANCE.isToggled() && (Boolean)TridentTweaks.INSTANCE.instant.getValue()) {
         return true;
      } else {
         return false;
      }
   }
}
