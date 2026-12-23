package org.rusherhack.client.impl.hud;
import org.rusherhack.client.impl.setting.DubCounterColorSetting;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.hud.ShortListHudElement;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;

public final class DubCounterHud extends ShortListHudElement {
   private final ColorSetting colorSetting;
   private double chestCount;
   private BooleanSetting singles = new BooleanSetting("Singles", true);
   private final BooleanSetting colon = new BooleanSetting("Colon", true);
   private int shulkerCount;
   private final BooleanSetting label = new BooleanSetting("Label", true);
   private BooleanSetting shulkers = new BooleanSetting("Shulkers", false);

   @Override
   public void tick() {
      this.chestCount = 0.0;
      this.shulkerCount = 0;
      Iterator it = WorldUtils.getBlockEntities(false).iterator();

      while (it.hasNext()) {
         BlockEntity blockEntity;
         if ((blockEntity = (BlockEntity)it.next()) instanceof ChestBlockEntity) {
            if (((ChestBlockEntity)blockEntity).getBlockState().getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
               this.chestCount += 0.5;
            } else if ((Boolean)this.singles.getValue()) {
               this.chestCount += 0.5;
            }
         } else if (blockEntity instanceof BarrelBlockEntity) {
            this.chestCount += 0.5;
         } else if (blockEntity instanceof ShulkerBoxBlockEntity) {
            this.shulkerCount++;
         }
      }

      super.tick();
   }

   @Override
   public Component[] getComponents() {
      ArrayList list = new ArrayList();
      Style style = Style.EMPTY.withColor(this.colorSetting.getValueRGB());
      String str = this.colon.getValue() ? ": " : " ";
      MutableComponent component = Component.empty();
      if ((Boolean)this.label.getValue()) {
         component.append(Component.literal("Chests" + str).withStyle(style));
      }

      list.add(component.append(String.valueOf(this.chestCount)));
      if ((Boolean)this.shulkers.getValue()) {
         MutableComponent component2 = Component.empty();
         if ((Boolean)this.label.getValue()) {
            component2.append(Component.literal("Shulkers" + str).withStyle(style));
         }

         list.add(component2.append(String.valueOf(this.shulkerCount)));
      }

      return (Component[])list.toArray(new Component[0]);
   }

   public DubCounterHud() {
      super("DubCounter");
      this.colorSetting = new DubCounterColorSetting(this, "Color", new Color(0, 100, 255)).setVisibility(() -> !RusherHackAPI.getHudManager().isThemeColorSynced()).setAlphaAllowed(false);
      this.setDescription("Counts the number of chests in the render distance");
      this.label.addSubSettings(this.colorSetting, this.colon);
      this.registerSettings(this.label, this.singles, this.shulkers);
   }
}
