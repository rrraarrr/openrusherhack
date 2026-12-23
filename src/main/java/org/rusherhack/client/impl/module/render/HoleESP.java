package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.util.enums.HoleBlockType;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.rusherhack.client.RotationHelper;
import org.rusherhack.client.TargetUtils;
import org.rusherhack.client.ExplosionDamageHelper;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.render.EventRender3D;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.render.Renderer3DImpl;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;

public final class HoleESP extends ToggleableModule {
   private final BooleanSetting doubles = new BooleanSetting("Doubles", false);
   private final NumberSetting<Float> height = new NumberSetting<>("Height", 1.0F, 0.01F, 2.0F);
   private final BooleanSetting glow = new BooleanSetting("Glow", false);
   private final ColorSetting doubleColor;
   private final BooleanSetting cityESP = new BooleanSetting("CityESP", false);
   private final NumberSetting<Float> range = new NumberSetting<>("Range", 6.0F, 1.0F, 10.0F);
   private final ColorSetting bedrockColor = new ColorSetting("BedrockColor", ColorUtils.transparency(Color.GREEN, 35));
   private final List<BlockPos> blockPosList;
   private final NumberSetting<Float> range2 = new NumberSetting<>("Range", 6.0F, 1.0F, 10.0F);
   private final EnumSetting<HoleESPMode> mode = new EnumSetting<>("Mode", HoleESPMode.BOTTOM);
   private final NumberSetting<Float> thickness = new NumberSetting<>("Thickness", 1.0F, 1.0F, 5.0F);
   private final List<BlockPos> blockPosList2;
   private final NumberSetting<Float> range3 = new NumberSetting<>("Range", 6.0F, 1.0F, 10.0F);
   private final ColorSetting obsidianColor = new ColorSetting("ObsidianColor", ColorUtils.transparency(Color.RED, 35));
   private final List<BlockPos> blockPosList3;
   private final ColorSetting color = new ColorSetting("Color", ColorUtils.transparency(Color.MAGENTA, 100));
   private final BooleanSetting voidESP = new BooleanSetting("VoidESP", false);
   private final NumberSetting<Float> height2 = new NumberSetting<>("Height", 0.01F, 0.01F, 1.0F);
   private final ColorSetting color2 = new ColorSetting("Color", ColorUtils.transparency(Color.CYAN, 100));
   private final List<BlockPos> blockPosList4;
   private final BooleanSetting outline = new BooleanSetting("Outline", true);

   @Subscribe
   private void onUpdate(EventUpdate event) {
      this.blockPosList3.removeIf(a -> {
         if (!(RotationHelper.distanceToPlayer(a) > this.range.getValue()) && isSingleHole(a)) {
            return false;
         }

         return true;
      });
      this.blockPosList4.removeIf(a2 -> {
         if ((Boolean)this.doubles.getValue() && !(RotationHelper.distanceToPlayer(a2) > this.range.getValue()) && isDoubleHole(a2)) {
            return false;
         }

         return true;
      });
      Iterator it = WorldUtils.getSphere(Globals.mc.player.blockPosition(), this.range.getValue()).iterator();

      while (it.hasNext()) {
         BlockPos pos;
         if (isSingleHole(pos = (BlockPos)it.next()) && !this.blockPosList3.contains(pos)) {
            this.blockPosList3.add(pos);
         } else if ((Boolean)this.doubles.getValue() && isDoubleHole(pos) && !this.blockPosList4.contains(pos)) {
            this.blockPosList4.add(pos);
         }
      }

      if ((Boolean)this.voidESP.getValue()) {
         List list = TargetUtils.getBlocksInRadius(Globals.mc.player.blockPosition(), this.range3.getValue());
         this.blockPosList.removeIf(a3 -> {
            BlockPos pos2 = a3;
            if (list.contains(pos2) && findVoidY(pos2.mutable()) != -1) {
               return false;
            } else {
               return true;
            }
         });
         Iterator it2 = list.iterator();

         while (it2.hasNext()) {
            BlockPos pos3;
            if (findVoidY((pos3 = (BlockPos)it2.next()).mutable()) != -1 && !this.blockPosList.contains(pos3)) {
               this.blockPosList.add(pos3);
            }
         }
      }
   }

   public static int findVoidY(MutableBlockPos mutableBlockPos) {

      for (int i = WorldUtils.getMinY(); i < 5; i++) {
         mutableBlockPos.setY(i);
         BlockState state;
         Block block = (state = Globals.mc.level.getBlockState(mutableBlockPos)).getBlock();
         if (!state.isAir()) {
            if (i == WorldUtils.getMinY() && block.equals(Blocks.BEDROCK)) {
               return -1;
            }

            return i;
         }
      }

      return 5;
   }

   public static boolean isRaisedHole(BlockPos pos) {
      Block block = Globals.mc.level.getBlockState(pos.below()).getBlock();
      Block block2 = Globals.mc.level.getBlockState(pos.offset(0, 1, -1)).getBlock();
      Block block3 = Globals.mc.level.getBlockState(pos.offset(1, 1, 0)).getBlock();
      Block block4 = Globals.mc.level.getBlockState(pos.offset(0, 1, 1)).getBlock();
      Block block5 = Globals.mc.level.getBlockState(pos.offset(-1, 1, 0)).getBlock();
      if (Globals.mc.level.isEmptyBlock(pos)
         && Globals.mc.level.isEmptyBlock(pos.above())
         && Globals.mc.level.isEmptyBlock(pos.above().above())
         && isSafeWallBlock(block)
         && isSafeWallBlock(block2)
         && isSafeWallBlock(block3)
         && isSafeWallBlock(block4)
         && isSafeWallBlock(block5)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public String getMetadata() {
      return String.format("Holes: %s", new Object[]{this.blockPosList3.size()});
   }

   public HoleESP() {
      super("HoleESP", "ESP for crystal-safe holes", ModuleCategory.RENDER);
      this.doubleColor = new ColorSetting("DoubleColor", ColorUtils.transparency(Color.YELLOW, 35)).setVisibility(this.doubles::getValue);
      this.blockPosList3 = new ArrayList<>();
      this.blockPosList4 = new ArrayList<>();
      this.blockPosList2 = new ArrayList<>();
      this.blockPosList = new ArrayList<>();
      this.outline.addSubSettings(new Setting[]{this.thickness});
      this.glow.addSubSettings(this.mode, this.height);
      this.cityESP.addSubSettings(this.range2, this.color2);
      this.voidESP.addSubSettings(this.range3, this.color);
      this.registerSettings(this.range, this.height2, this.outline, this.glow, this.doubles, this.obsidianColor, this.bedrockColor, this.doubleColor, this.cityESP, this.voidESP);
   }

   public static boolean isSingleHole(BlockPos pos) {
      Block block = Globals.mc.level.getBlockState(pos.below()).getBlock();
      Block block2 = Globals.mc.level.getBlockState(pos.offset(0, 0, -1)).getBlock();
      Block block3 = Globals.mc.level.getBlockState(pos.offset(1, 0, 0)).getBlock();
      Block block4 = Globals.mc.level.getBlockState(pos.offset(0, 0, 1)).getBlock();
      Block block5 = Globals.mc.level.getBlockState(pos.offset(-1, 0, 0)).getBlock();
      if (Globals.mc.level.isEmptyBlock(pos)
         && Globals.mc.level.isEmptyBlock(pos.above())
         && Globals.mc.level.isEmptyBlock(pos.above().above())
         && isSafeWallBlock(block)
         && isSafeWallBlock(block2)
         && isSafeWallBlock(block3)
         && isSafeWallBlock(block4)
         && isSafeWallBlock(block5)) {
         return true;
      } else {
         return false;
      }
   }

   private static boolean isSafeWallBlock(Block block) {
      if (!block.equals(Blocks.OBSIDIAN) && !block.equals(Blocks.BEDROCK)) {
         return false;
      }

      return true;
   }

   public static boolean isDoubleHole(BlockPos pos) {
      if (getDoubleHolePair(pos) != null) {
         return true;
      } else {
         return false;
      }
   }

   @Subscribe
   private void onRender3D(EventRender3D event) {
      IRenderer3D renderer = event.getRenderer();
      renderer.begin(event.getMatrixStack());
      renderer.setLineWidth(this.thickness.getValue());
      if ((Boolean)this.cityESP.getValue()) {
         ArrayList list = new ArrayList();
         Iterator it = WorldUtils.getEntities().iterator();

         label131:
         while (true) {
            Iterator it2 = it;

            while (it2.hasNext()) {
               Entity entity;
               if (!((entity = (Entity)it.next()) instanceof Player)) {
                  continue label131;
               }

               Player player;
               if ((player = (Player)entity).equals(Globals.mc.player)) {
                  it2 = it;
               } else {
                  if (Globals.mc.player.distanceTo(player) > 7.0F) {
                     continue label131;
                  }

                  if (RusherHackAPI.getRelationManager().isFriend(player.getName().getString())) {
                     it2 = it;
                  } else {
                     list.add(player);
                     it2 = it;
                  }
               }
            }

            for (Player player2 : (Iterable<Player>)list) {
               double d = 5.0;
               BlockPos pos = player2.blockPosition();
               BlockPos pos2 = null;
               if (isSingleHole(pos)) {
                  BlockPos[] positions;
                  int n = (positions = ExplosionDamageHelper.getCrystalOffsets(pos, false)).length;

                  for (int i = 0; i < n; i++) {
                     BlockPos pos3 = positions[i];
                     double d2;
                     if (Globals.mc.level.getBlockState(pos3).getBlock().equals(Blocks.OBSIDIAN)
                        && Globals.mc.level.isEmptyBlock(pos3.above())
                        && !((d2 = RotationHelper.distanceToPlayer(pos3)) > this.range2.getValue().floatValue())
                        && d2 < d) {
                        pos2 = pos3;
                        d = d2;
                     }
                  }
               }

               if (pos2 != null) {
                  renderer.drawBox(pos2, true, (Boolean)this.outline.getValue(), this.color2.getValueRGB());
               }
            }
            break;
         }
      }

      Iterator it3;
      if ((Boolean)this.voidESP.getValue()) {
         for (it3 = this.blockPosList.iterator(); it3.hasNext(); ) {
            BlockPos pos4 = (BlockPos)it3.next();
            double x = pos4.getX();
            double d3 = WorldUtils.getMinY();
            double z = pos4.getZ();
            renderer.drawBox(x, d3, z, 1.0, 5.0, 1.0, true, (Boolean)this.outline.getValue(), this.color.getValueRGB());
         }
      }

      Iterator it4 = this.blockPosList3.iterator();

      label97:
      while (true) {
         for (Iterator it5 = it4; it5.hasNext(); it5 = it4) {
            BlockPos pos5;
            Color color3;
            BlockPos pos6;
            if (HoleBlockType.classifyBlock(pos5 = (BlockPos)it4.next()) == HoleBlockType.BEDROCK) {
               color3 = this.bedrockColor.getValue();
               pos6 = pos5;
            } else {
               color3 = this.obsidianColor.getValue();
               pos6 = pos5;
            }

            int x2 = pos6.getX();
            int y = pos5.getY();
            int z2 = pos5.getZ();
            if (!(Boolean)this.glow.getValue()) {
               double d4 = x2;
               double d5 = y;
               double d6 = z2;
               double d7 = this.height2.getValue().floatValue();
               renderer.drawBox(d4, d5, d6, 1.0, d7, 1.0, true, (Boolean)this.outline.getValue(), color3.getRGB());
               continue label97;
            }

            if (Renderer3DImpl.renderer3DImpl.getFrustum().isVisible(AABB.ofSize(Vec3.atCenterOf(pos5), 1.0, this.height.getValue().floatValue(), 1.0))) {
               this.drawGlowBox(x2, y, z2, 1.0, this.height.getValue().floatValue(), 1.0, color3.getRGB());
               continue label97;
            }
         }

         if ((Boolean)this.doubles.getValue()) {
            Iterator it6 = this.blockPosList4.iterator();

            label82:
            while (true) {
               Iterator it7 = it6;

               while (it7.hasNext()) {
                  BlockPos pos7 = (BlockPos)it6.next();
                  if (this.blockPosList2.contains(pos7)) {
                     it7 = it6;
                  } else {
                     BlockPos pos8;
                     if ((pos8 = getDoubleHolePair(pos7)) != null) {
                        this.blockPosList2.add(pos8);
                        Color color4 = this.doubleColor.getValue();
                        int x3 = pos7.getX();
                        int y2 = pos7.getY();
                        int z3 = pos7.getZ();
                        float f = this.glow.getValue() ? this.height.getValue() : this.height2.getValue();
                        double d8 = x3;
                        double d9 = y2;
                        double d10 = z3;
                        double d11 = x3 + 1;
                        double d12 = y2 + f;
                        AABB box = new AABB(d8, d9, d10, d11, d12, z3 + 1);
                        d8 = pos8.getX();
                        d9 = pos8.getY();
                        d10 = pos8.getZ();
                        int x4 = pos8.getX();
                        d11 = x4 + 1;
                        d12 = pos8.getY() + f;
                        int z4 = pos8.getZ();
                        AABB box2 = new AABB(d8, d9, d10, d11, d12, z4 + 1);
                        VoxelShape shape = Shapes.create(box.minmax(box2)).move(-x3, -y2, -z3);
                        if ((Boolean)this.glow.getValue()) {
                           this.drawGlowBox(x3, y2, z3, shape.max(Axis.X), f, shape.max(Axis.Z), color4.getRGB());
                        } else {
                           d8 = x3;
                           d9 = y2;
                           d10 = z3;
                           renderer.drawShape(shape, d8, d9, d10, true, (Boolean)this.outline.getValue(), color4.getRGB());
                        }
                        continue label82;
                     }

                     it7 = it6;
                  }
               }

               this.blockPosList2.clear();
               break;
            }
         }

         renderer.end();
         return;
      }
   }

   private void drawGlowBox(double d, double d2, double d3, double d4, double d5, double d6, int n) {
      Renderer3DImpl renderer3DImpl = Renderer3DImpl.renderer3DImpl;
      boolean flag;
      int n2 = (flag = this.mode.getValue().equals(HoleESPMode.BOTTOM)) ? ColorUtils.transparency(n, 0) : n;
      int n3 = flag ? n : ColorUtils.transparency(n, 0);
      double d7 = d + d4;
      double d8 = d2 + d5;
      double d9 = d3 + d6;
      renderer3DImpl.drawQuad(d, d2, d3, n3, d7, d2, d3, n3, d7, d2, d9, n3, d, d2, d9, n3);
      renderer3DImpl.drawQuad(d, d8, d3, n2, d7, d8, d3, n2, d7, d8, d9, n2, d, d8, d9, n2);
      renderer3DImpl.drawQuad(d, d2, d3, n3, d7, d2, d3, n3, d7, d8, d3, n2, d, d8, d3, n2);
      renderer3DImpl.drawQuad(d7, d2, d3, n3, d7, d2, d9, n3, d7, d8, d9, n2, d7, d8, d3, n2);
      renderer3DImpl.drawQuad(d, d2, d9, n3, d7, d2, d9, n3, d7, d8, d9, n2, d, d8, d9, n2);
      renderer3DImpl.drawQuad(d, d2, d3, n3, d, d2, d9, n3, d, d8, d9, n2, d, d8, d3, n2);
   }

   public static BlockPos getDoubleHolePair(BlockPos pos) {
      Block block = Globals.mc.level.getBlockState(pos.offset(0, -1, 0)).getBlock();
      Block block2 = Globals.mc.level.getBlockState(pos.offset(0, 0, -1)).getBlock();
      Block block3 = Globals.mc.level.getBlockState(pos.offset(1, 0, 0)).getBlock();
      Block block4 = Globals.mc.level.getBlockState(pos.offset(0, 0, 1)).getBlock();
      Block block5 = Globals.mc.level.getBlockState(pos.offset(-1, 0, 0)).getBlock();
      int n = 0;
      BlockPos pos2 = null;
      if (!isSafeWallBlock(block2)) {
         n++;
         pos2 = pos.offset(0, 0, -1);
      }

      if (!isSafeWallBlock(block3)) {
         n++;
         pos2 = pos.offset(1, 0, 0);
      }

      if (!isSafeWallBlock(block4)) {
         n++;
         pos2 = pos.offset(0, 0, 1);
      }

      if (!isSafeWallBlock(block5)) {
         n++;
         pos2 = pos.offset(-1, 0, 0);
      }

      if (n != 1) {
         return null;
      }

      if (!isSafeWallBlock(block)) {
         return null;
      }

      if (!Globals.mc.level.isEmptyBlock(pos)) {
         return null;
      }

      if (!Globals.mc.level.isEmptyBlock(pos.offset(0, 1, 0))) {
         return null;
      }

      if (!Globals.mc.level.isEmptyBlock(pos.offset(0, 2, 0))) {
         return null;
      }

      if (Globals.mc.level.isEmptyBlock(pos2)) {
         if (Globals.mc.level.isEmptyBlock(pos2.offset(0, 1, 0)) && Globals.mc.level.isEmptyBlock(pos2.offset(0, 2, 0))) {
            Block block6 = Globals.mc.level.getBlockState(pos2.offset(0, -1, 0)).getBlock();
            Block block7 = Globals.mc.level.getBlockState(pos2.offset(0, 0, -1)).getBlock();
            Block block8 = Globals.mc.level.getBlockState(pos2.offset(1, 0, 0)).getBlock();
            Block block9 = Globals.mc.level.getBlockState(pos2.offset(0, 0, 1)).getBlock();
            Block block10 = Globals.mc.level.getBlockState(pos2.offset(-1, 0, 0)).getBlock();
            int n2 = 0;
            BlockPos pos3 = null;
            if (!isSafeWallBlock(block7)) {
               n2++;
               pos3 = pos2.offset(0, 0, -1);
            }

            if (!isSafeWallBlock(block8)) {
               n2++;
               pos3 = pos2.offset(1, 0, 0);
            }

            if (!isSafeWallBlock(block9)) {
               n2++;
               pos3 = pos2.offset(0, 0, 1);
            }

            if (!isSafeWallBlock(block10)) {
               n2++;
               pos3 = pos2.offset(-1, 0, 0);
            }

            if (n2 == 1 && pos.equals(pos3) && isSafeWallBlock(block6)) {
               return pos2;
            }
         }
      }

      return null;
   }
}