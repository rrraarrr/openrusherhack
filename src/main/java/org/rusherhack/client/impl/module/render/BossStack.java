package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.enums.BossStackMode;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import it.unimi.dsi.fastutil.objects.ObjectIntPair;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.BossEvent.BossBarOverlay;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinBossHealthOverlay;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.impl.events.game.render.EventRenderOverlay;
import org.rusherhack.client.impl.events.game.render.RenderOverlayType;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.Setting;

public final class BossStack extends ToggleableModule {
   private final EnumSetting<BossStackMode> mode = new EnumSetting<>("Mode", BossStackMode.STACK);

   @Override
   public String getMetadata() {
      return this.mode.getDisplayValue();
   }

   private void renderPart(GuiGraphics graphics, int n, int n2, BossEvent bossEvent, int n3, Identifier[] identifiers, Identifier[] identifiers2) {
      graphics.blitSprite(RenderPipelines.GUI_TEXTURED, identifiers[bossEvent.getColor().ordinal()], 182, 5, 0, 0, n, n2, n3, 5);
      if (bossEvent.getOverlay() != BossBarOverlay.PROGRESS) {
         RenderPipeline renderPipeline = RenderPipelines.GUI_TEXTURED;
         int n4 = bossEvent.getOverlay().ordinal();
         graphics.blitSprite(renderPipeline, identifiers2[n4 - 1], 182, 5, 0, 0, n, n2, n3, 5);
      }
   }

   @Subscribe
   private void onRenderOverlay(EventRenderOverlay event) {
      if (event.getRenderOverlayType().equals(RenderOverlayType.BOSS_HEALTH)) {
         event.setCancelled(true);
      }
   }

   private void renderPart2(GuiGraphics graphics, int n, int n2, BossEvent bossEvent) {
      Identifier[] identifiers = BossHealthOverlay.OVERLAY_BACKGROUND_SPRITES;
      this.renderPart(graphics, n, n2, bossEvent, 182, BossHealthOverlay.BAR_BACKGROUND_SPRITES, identifiers);
      int n3;
      if ((n3 = Mth.lerpDiscrete(bossEvent.getProgress(), 0, 182)) > 0) {
         Identifier[] identifiers2 = BossHealthOverlay.OVERLAY_PROGRESS_SPRITES;
         this.renderPart(graphics, n, n2, bossEvent, n3, BossHealthOverlay.BAR_PROGRESS_SPRITES, identifiers2);
      }
   }

   @Subscribe
   private void onRender2D(EventRender2D event) {
      long l = 111476036223784L;
      if (this.mode.getValue() != BossStackMode.HIDE) {
         HashMap map = new HashMap();

         for (Iterator it = ((IMixinBossHealthOverlay)Globals.mc.gui.getBossOverlay()).getEvents().entrySet().iterator();
            it.hasNext();
            
         ) {
            Entry entry;
            String name = ((LerpingBossEvent)(entry = (Entry)it.next()).getValue()).getName().getString();
            map.compute(name, (a, b) -> {
               ObjectIntPair objectIntPair = (ObjectIntPair)b;
               Entry entry2 = entry;
               LerpingBossEvent lerpingBossEvent = (LerpingBossEvent)entry2.getValue();
               int n;
               if (objectIntPair != null) {
                  n = objectIntPair.secondInt();
                  n += 1;
               } else {
                  n = 1;
               }

               return ObjectIntPair.of(lerpingBossEvent, n);
            });
         }

         if (!map.isEmpty()) {
            int n2 = event.getGraphics().guiWidth();
            long l2 = 2583104697104310285L ^ l;
            int n3 = 12;

            for (Iterator it2 = map.entrySet().iterator(); it2.hasNext(); ) {
               Entry entry3 = (Entry)it2.next();
               int n4 = n2 / 2 - 91;
               int n5 = n3;
               LerpingBossEvent lerpingBossEvent2 = (LerpingBossEvent)((ObjectIntPair)entry3.getValue()).first();
               int n6 = ((ObjectIntPair)entry3.getValue()).secondInt();
               this.renderPart2(event.getGraphics(), n4, n5, lerpingBossEvent2);
               String str = (String)entry3.getKey();
               String str2;
               if (n6 != 1) {
                  str2 = String.format(" (x%d)", new Object[]{n6});
               } else {
                  str2 = "";
               }

               MutableComponent component = Component.literal(str + str2);
               int n7 = Globals.mc.font.width(component);
               int n8 = n2 / 2 - n7 / 2;
               int n9 = n5 - 9;
               event.getGraphics().drawString(Globals.mc.font, component, n8, n9, 16777215);
               Objects.requireNonNull(Globals.mc.font);
               if ((n3 += 10 + 9) >= event.getGraphics().guiHeight() / 3) {
                  break;
               }
            }
         }
      }
   }

   public BossStack() {
      super("BossStack", "Modify the boss bars", ModuleCategory.RENDER);
      this.registerSettings(new Setting[]{this.mode});
   }
}