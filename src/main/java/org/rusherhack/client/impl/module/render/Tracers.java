package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.module.client.EntitiesModule;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.function.BiConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.render.IMixinGameRenderer;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NullSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class Tracers extends ToggleableModule {
   private final BooleanSetting spine = new BooleanSetting("Spine", false).setVisibility(() -> this.mode.getValue().equals(TracersMode.THREE_DIMENSIONAL));
   private final EnumSetting<TracersMode> mode = new EnumSetting<>("Mode", TracersMode.THREE_DIMENSIONAL);
   private final EnumSetting<TracersTarget> target = new EnumSetting<>("Target", TracersTarget.FEET).setVisibility(() -> this.mode.getValue().equals(TracersMode.THREE_DIMENSIONAL));
   private final NullSetting targets = new NullSetting("Targets");
   private final EnumSetting<Colors$ColorMode> colorMode = new EnumSetting<>("ColorMode", Colors$ColorMode.DISTANCE);
   private final BooleanSetting hideF1 = new BooleanSetting("HideF1", true);
   private final BooleanSetting vehicles = new BooleanSetting("Vehicles", false);
   public final NumberSetting<Float> thickness = new NumberSetting<>("Thickness", 1.0F, 0.1F, 5.0F) .incremental(0.1F) .setVisibility(() -> this.mode.getValue().equals(TracersMode.THREE_DIMENSIONAL));
   private final BooleanSetting items = new BooleanSetting("Items", false);
   public static Tracers INSTANCE;
   public final NumberSetting<Integer> transparency = new NumberSetting<>("Transparency", 255, 0, 255);
   private final BooleanSetting enemies = new BooleanSetting("Enemies", true);
   private final BooleanSetting players = new BooleanSetting("Players", true);
   private final BooleanSetting friends = new BooleanSetting("Friends", true);
   private final BooleanSetting passives = new BooleanSetting("Passives", true);
   private final BooleanSetting self = new BooleanSetting("Self", false);
   private final BooleanSetting hostiles = new BooleanSetting("Hostiles", true);
   private final BooleanSetting neutrals = new BooleanSetting("Neutrals", true);
   private final BooleanSetting crystals = new BooleanSetting("Crystals", false);
   private static PerspectiveProjectionMatrixBuffer perspectiveProjectionMatrixBuffer = null;

   private boolean shouldRenderEntity(Entity entity) {
      if (entity.equals(Globals.mc.getCameraEntity())) {
         return false;
      }

      if (entity instanceof Player) {
         if (entity instanceof LocalPlayer) {
            return (Boolean)this.self.getValue();
         } else if (RusherHackClient.rusherHackClient.getRelationManager().isFriend(entity.getName().getString())) {
            return (Boolean)this.friends.getValue();
         } else {
            return RusherHackClient.rusherHackClient.getRelationManager().isEnemy(entity.getName().getString()) ? (Boolean)this.enemies.getValue() : (Boolean)this.players.getValue();
         }
      } else if (EntitiesModule.INSTANCE.isHostileMob(entity)) {
         return (Boolean)this.hostiles.getValue();
      } else if (EntitiesModule.INSTANCE.isNeutralMob(entity)) {
         return (Boolean)this.neutrals.getValue();
      } else if (EntitiesModule.INSTANCE.isPassiveMob(entity)) {
         return (Boolean)this.passives.getValue();
      } else if (EntitiesModule.INSTANCE.isVehicleEntity(entity)) {
         return (Boolean)this.vehicles.getValue();
      } else if (entity instanceof EndCrystal) {
         return (Boolean)this.crystals.getValue();
      } else {
         return entity instanceof ItemEntity ? (Boolean)this.items.getValue() : false;
      }
   }

   private static PerspectiveProjectionMatrixBuffer getUnbobbedProjectionBuffer() {
      if (perspectiveProjectionMatrixBuffer == null) {
         perspectiveProjectionMatrixBuffer = new PerspectiveProjectionMatrixBuffer("rusherhack_tracers_unbobbed");
      }

      return perspectiveProjectionMatrixBuffer;
   }

   public Tracers() {
      super("Tracers", "Draws lines to entities", ModuleCategory.RENDER);
      INSTANCE = this;
      this.players.addSubSettings(new Setting[]{this.self});
      this.targets.addSubSettings(this.players, this.friends, this.enemies, this.hostiles, this.passives, this.neutrals, this.vehicles, this.crystals, this.items);
      this.registerSettings(this.colorMode, this.transparency, this.hideF1, this.targets, this.spine, this.thickness, this.target);
   }

   public static Vec3 getCameraLookPoint() {
      Camera camera = Globals.mc.gameRenderer.getMainCamera();
      return new Vec3(0.0, 0.0, 1.0).xRot(-((float)Math.toRadians(camera.xRot()))).yRot(-((float)Math.toRadians(camera.yRot()))).add(camera.position());
   }

   private float getTargetYOffset(Entity entity) {
      switch ((TracersTarget)this.target.getValue()) {
         case BODY:
            return entity.getEyeHeight() / 2.0F;
         case HEAD:
            return entity.getEyeHeight();
         default:
            return 0.0F;
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      if (!Globals.mc.options.hideGui || !(Boolean)this.hideF1.getValue()) {
         IRenderer3D renderer = event.getRenderer();
         PoseStack pose = event.getMatrixStack();
         float partialTicks = event.getPartialTicks();
         Vec3 vec = getCameraLookPoint();
         RenderSystem.backupProjectionMatrix();
         applyUnbobbedProjection();

         try {
            renderer.begin(pose);
            this.forEachTarget((a, b) -> {
               Vec3 vec2 = EntityUtils.interpolateEntityVec(a, partialTicks);
               renderer.drawLine(vec, vec2.add(0.0, this.getTargetYOffset(a), 0.0), this.thickness.getValue(), b);
               if ((Boolean)this.spine.getValue()) {
                  renderer.drawLine(vec2, vec2.add(0.0, a.getEyeHeight(), 0.0), this.thickness.getValue(), b);
               }
            });
            renderer.end();
         } finally {
            RenderSystem.restoreProjectionMatrix();
         }
      }
   }

   public static void applyUnbobbedProjection() {
      Camera camera;
      float f = (camera = Globals.mc.gameRenderer.getMainCamera()).getPartialTickTime();
      IMixinGameRenderer gameRenderer = (IMixinGameRenderer)Globals.mc.gameRenderer;
      float f2 = gameRenderer.invokeGetFov(camera, f, true);
      Matrix4f matrix4f = Globals.mc.gameRenderer.getProjectionMatrix(f2);
      RenderSystem.setProjectionMatrix(getUnbobbedProjectionBuffer().getBuffer(matrix4f), ProjectionType.PERSPECTIVE);
   }

   private void forEachTarget(BiConsumer<Entity, Integer> biConsumer) {
      Iterator it = WorldUtils.getEntities().iterator();

      while (it.hasNext()) {
         Entity entity = (Entity)it.next();
         if (!this.shouldRenderEntity(entity)) {
         } else {
            int n = ColorUtils.transparency(RusherHackAPI.colors().getEntityColor(entity, this.colorMode.getValue()).getRGB(), this.transparency.getValue());
            biConsumer.accept(entity, n);
         }
      }
   }
}
