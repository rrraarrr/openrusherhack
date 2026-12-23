package org.rusherhack.client.impl.module.render;
import org.rusherhack.client.impl.gui.component.NametagsDisplayGroup;
import org.rusherhack.client.impl.setting.CollapsibleSettingGroup;
import org.rusherhack.client.impl.util.switchmap.NametagsSwitchMap;
import org.rusherhack.client.impl.module.client.Background;
import org.rusherhack.client.impl.module.client.CustomFont;
import org.rusherhack.client.impl.module.misc.Gamemode;
import org.rusherhack.client.impl.module.movement.Speed;

import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Lists;
import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.NametagUtils;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.render.EventRender2D;
import org.rusherhack.client.api.events.render.EventRenderEntity$Nametag;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.IRenderer3D;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.system.Colors$ColorMode;
import org.rusherhack.client.api.utils.EntityUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.render.CustomFontRenderer;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.ColorUtils;
import org.rusherhack.core.utils.MathUtils;

public final class Nametags extends ToggleableModule {
   private final BooleanSetting rounded = new BooleanSetting("Rounded", false);
   private final EnumSetting<NametagsHealth> health = new EnumSetting<>("Health", NametagsHealth.HP);
   private final NumberSetting<Float> scale = new NumberSetting<>("Scale", 0.5F, 0.25F, 1.0F).incremental(0.05F);
   private final NumberSetting<Float> alpha = new NumberSetting<>("Alpha", 1.0F, 0.0F, 1.0F).incremental(0.01F);
   private final BooleanSetting gamemode = new BooleanSetting("Gamemode", true);
   private final BooleanSetting customFont = new BooleanSetting("CustomFont", true);
   private final BooleanSetting ping = new BooleanSetting("Ping", true);
   private final BooleanSetting simple = new BooleanSetting("Simple", true);
   private final BooleanSetting background = new BooleanSetting("Background", true);
   private final BooleanSetting durability = new BooleanSetting("Durability", true);
   private final EnumSetting<NametagsColorMode> colorMode = new EnumSetting<>("ColorMode", NametagsColorMode.STATIC);
   private final BooleanSetting distanceScaling = new BooleanSetting("DistanceScaling", "Scale larger when you move closer to the entity", true);
   private final ColorSetting color = new ColorSetting("Color", Color.WHITE).setVisibility(() -> !this.textColorMode.getValue().equals(NametagsColorMode.DYNAMIC)).setAlphaAllowed(false);
   private final EnumSetting<NametagsColorMode> colorMode2 = new EnumSetting<>("ColorMode", NametagsColorMode.DYNAMIC);
   private final ChatFormatting[] healthColors;
   private final NumberSetting<Float> scale2 = new NumberSetting<>("Scale", 0.5F, 0.25F, 1.0F).incremental(0.05F);
   private final BooleanSetting enchants = new BooleanSetting("Enchants", true);
   private final BooleanSetting itemName = new BooleanSetting("ItemName", true);
   private final BooleanSetting entityID = new BooleanSetting("EntityID", false);
   private final ColorSetting color2 = new ColorSetting("Color", Color.BLACK).setVisibility(() -> !this.colorMode2.getValue().equals(NametagsColorMode.DYNAMIC));
   private final BooleanSetting reversed = new BooleanSetting("Reversed", false);
   private final NumberSetting<Float> scale3 = new NumberSetting<>("Scale", 0.5F, 0.25F, 1.0F).incremental(0.05F);
   private final BooleanSetting outline = new BooleanSetting("Outline", true);
   private final EnumSetting<NametagsMode> mode = new EnumSetting<>("Mode", NametagsMode.BELOW);
   private final ColorSetting color3 = new ColorSetting("Color", Color.RED);
   private final EnumSetting<NametagsColorMode> textColorMode = new EnumSetting<>("TextColorMode", NametagsColorMode.STATIC);
   private final ColorSetting color4 = new ColorSetting("Color", ColorUtils.transparency(Color.BLACK, 100)).setVisibility(() -> !this.colorMode.getValue().equals(NametagsColorMode.DYNAMIC));
   private final NumberSetting<Float> width = new NumberSetting<>("Width", 2.0F, 1.0F, 5.0F).incremental(0.5);
   public final BooleanSetting armorStands = new BooleanSetting("ArmorStands", false);
   private final NumberSetting<Float> alpha2 = new NumberSetting<>("Alpha", 0.4F, 0.0F, 1.0F).incremental(0.01F);
   private final BooleanSetting multiLine = new BooleanSetting("MultiLine", false);
   private final BooleanSetting totemPops = new BooleanSetting("TotemPops", false);
   private final BooleanSetting armor = new BooleanSetting("Armor", true);
   private final CollapsibleSettingGroup collapsibleSettingGroup;
   private final BooleanSetting mainHand = new BooleanSetting("MainHand", true);
   private final NumberSetting<Integer> radius = new NumberSetting<>("Radius", 3, 0, 10);
   private final BooleanSetting horseInfo = new BooleanSetting("HorseInfo", true);
   private final BooleanSetting offHand = new BooleanSetting("OffHand", true);
   private final BooleanSetting items = new BooleanSetting("Items", true);
   private final BooleanSetting nameplate = new BooleanSetting("Nameplate", true);
   private final NumberSetting<Double> scale4 = new NumberSetting<>("Scale", 1.5, 0.5, 10.0).incremental(0.1);

   private void renderNametag(Entity entity, IRenderer2D renderer, IFontRenderer font, GuiGraphics graphics) {
      double d = 0.0;
      if ((Boolean)this.nameplate.getValue()) {
         d += this.renderNameplate(entity, renderer, font, d);
      }

      if (entity instanceof LivingEntity living) {
         if ((Boolean)this.items.getValue()) {
            d += this.renderEquipment(living, renderer, font, graphics, d);
         }

         if ((Boolean)this.itemName.getValue() && !living.getMainHandItem().isEmpty()) {
            Matrix3x2fStack pose = graphics.pose();
            float value = this.scale3.getValue();
            double d2 = font.getFontHeight();
            String str;
            double d3 = font.getStringWidth(str = living.getMainHandItem().getHoverName().getString());
            pose.pushMatrix();
            pose.translate(0.0F, (float)(-d));
            pose.scale(value, value);
            font.drawString(str, -(d3 / 2.0), -d2, -1);
            pose.popMatrix();
            double d4 = d + (d2 * value + 1.0);
         }
      }
   }

   private String[] buildTagLines(Entity entity) {
      boolean flag = (Boolean)this.multiLine.getValue();
      ArrayList list;
      (list = new ArrayList()).add(EntityUtils.getNameForEntity(entity));
      StringBuilder sb = new StringBuilder();
      if (entity instanceof Player) {
         PlayerInfo playerInfo = Globals.mc.player.connection.getPlayerInfo(entity.getUUID());
         if ((Boolean)this.gamemode.getValue() && playerInfo != null) {
            String str = switch (NametagsSwitchMap.ints[playerInfo.getGameMode().ordinal()]) {
               case 1 -> " [S]";
               case 2 -> " [C]";
               case 3 -> " [A]";
               case 4 -> " [SP]";
               default -> throw new MatchException(null, null);
            };
            sb.append(str);
         }

         if ((Boolean)this.ping.getValue()) {
            int n = playerInfo != null ? playerInfo.getLatency() : -1;
            sb.append(" ").append(n).append("ms");
         }

         if ((Boolean)this.totemPops.getValue() && NametagUtils.nametagUtils.getTotemPops(entity) > 0) {
            sb.append(" ").append(ChatFormatting.RED).append("-").append(NametagUtils.nametagUtils.getTotemPops(entity)).append(ChatFormatting.RESET);
         }
      }

      if ((Boolean)this.entityID.getValue()) {
         sb.append(" ID:").append(entity.getId());
      }

      if (entity instanceof LivingEntity living && !this.health.getValue().equals(NametagsHealth.OFF)) {
         ChatFormatting chatFormatting = this.getHealthColor(living);
         sb.append(" ")
            .append(chatFormatting)
            .append(
               this.health.getValue() == NametagsHealth.HP
                  ? (int)(living.getHealth() + living.getAbsorptionAmount())
                  : (int)((living.getHealth() + living.getAbsorptionAmount()) / living.getMaxHealth() * 100.0F) + "%"
            )
            .append(ChatFormatting.RESET);
      }

      if (!sb.toString().isBlank()) {
         list.add(sb.toString().trim());
      }

      if (entity instanceof AbstractHorse && (Boolean)this.horseInfo.getValue()) {
         double d = ((AbstractHorse)entity).getAttributeValue(Attributes.MOVEMENT_SPEED) * 43.05;
         double d2 = 0.0;
         double d3;
         double d4 = d3 = ((AbstractHorse)entity).getAttributeValue(Attributes.JUMP_STRENGTH);

         while (d4 > 0.0) {
            d2 += d3;
            double d5;
            d4 = d3 = (d5 = d3 - 0.08) * 0.98;
         }

         String str2 = "Speed: " + MathUtils.round(d, 2);
         String str3 = "JumpHeight: " + MathUtils.round(d2, 2);
         list.add(str2 + " " + str3);
      }

      if (flag) {
         return (String[])list.toArray(new String[0]);
      }

      return new String[]{String.join(" ", list)};
   }

   private double renderEquipment(LivingEntity living, IRenderer2D renderer, IFontRenderer font, GuiGraphics graphics, double d) {
      long l = 47958041663548L;
      NametagsMode nametagsMode = this.mode.getValue();
      boolean flag = (Boolean)this.durability.getValue();
      double d2 = font.getFontHeight() * this.scale.getValue().floatValue() + 1.0;
      LinkedListMultimap linkedListMultimap = LinkedListMultimap.create();
      if ((Boolean)this.mainHand.getValue()) {
         ItemStack stack = living.getMainHandItem();
         this.collectEnchants(linkedListMultimap, stack);
      }

      if ((Boolean)this.armor.getValue()) {
         Iterator it = (!this.reversed.getValue() ? PlayerUtils.getArmorStacks(living) : Lists.reverse(PlayerUtils.getArmorStacks(living))).iterator();

         while (it.hasNext()) {
            ItemStack stack2 = (ItemStack)it.next();
            this.collectEnchants(linkedListMultimap, stack2);
         }
      }

      if ((Boolean)this.offHand.getValue()) {
         ItemStack stack3 = living.getOffhandItem();
         this.collectEnchants(linkedListMultimap, stack3);
      }

      boolean flag2 = true;
      Iterator it2 = linkedListMultimap.keySet().iterator();

      boolean flag3;
      while (true) {
         if (it2.hasNext()) {
            if (((ItemStack)it2.next()).isEmpty()) {
               continue;
            }

            boolean flag4;
            flag3 = flag4 = false;
            break;
         }

         flag3 = flag2;
         break;
      }

      if (flag3) {
         return 0.0;
      }

      int n = 0;
      Iterator it3 = linkedListMultimap.values().iterator();

      while (it3.hasNext()) {
         int n2;
         if ((n2 = (int)(((String[])it3.next()).length * (font.getFontHeight() * this.scale2.getValue().floatValue()))) > n) {
            n = n2;
         }
      }

      if (nametagsMode.equals(NametagsMode.ON)) {
         n -= 16;
      }

      Matrix3x2fStack pose = graphics.pose();
      long l2 = 7808525453304396740L ^ l;
      int n3 = 18 + Math.max(n, 0);
      pose.pushMatrix();
      pose.translate(-(linkedListMultimap.size() * 16 / 2.0F), (float)(-d - n3));
      Iterator it4 = linkedListMultimap.entries().iterator();
      Iterator it5 = it4;

      while (it5.hasNext()) {
         Entry entry;
         ItemStack stack4;
         if ((stack4 = (ItemStack)(entry = (Entry)it4.next()).getKey()).isEmpty()) {
            it5 = it4;
            pose.translate(16.0F, 0.0F);
         } else {
            graphics.renderItem(stack4, 0, 0);
            Font font2;
            ItemStack stack5;
            if (font instanceof CustomFontRenderer) {
               CustomFontRenderer customFontRenderer;
               font2 = (customFontRenderer = (CustomFontRenderer)font).getActiveFont();
               stack5 = stack4;
            } else {
               font2 = Globals.mc.font;
               stack5 = stack4;
            }

            graphics.renderItemDecorations(font2, stack5, 0, 0);
            if ((Boolean)this.enchants.getValue()) {
               double d3 = font.getStringWidth("max");
               double d4 = 0.0;
               pose.pushMatrix();
               pose.translate(0.0F, this.mode.getValue().equals(NametagsMode.BELOW) ? 16.0F : 0.0F);
               pose.scale(this.scale2.getValue(), this.scale2.getValue());
               String[] strings;
               int n4 = (strings = (String[])entry.getValue()).length;

               for (int i = 0; i < n4; ) {
                  String str = strings[i];
                  boolean flag5 = str.equals("max");
                  double d5;
                  double d6;
                  if (flag5) {
                     d5 = d3 / 2.0;
                     d6 = d4;
                  } else {
                     d5 = 0.0;
                     d6 = d4;
                  }

                  int n5 = flag5 ? this.color3.getValueRGB() : -1;
                  font.drawString(str, d5, d6, n5, true);
                  i++;
                  d4 += font.getFontHeight();
               }

               pose.popMatrix();
            }

            if (stack4.isDamageableItem() && (Boolean)this.durability.getValue()) {
               pose.pushMatrix();
               pose.translate(8.0F, 0.0F);
               pose.scale(this.scale.getValue(), this.scale.getValue());
               int n6 = (int)(ItemUtils.getDurability(stack4) * 100.0F);
               String str2;
               String str3 = str2 = n6 + "%";
               double d7 = -(font.getStringWidth(str2) / 2.0);
               double d8 = -d2;
               int n7 = stack4.isBarVisible() ? stack4.getBarColor() : 65280;
               font.drawString(str3, d7, d8, n7, true);
               pose.popMatrix();
            }

            pose.translate(16.0F, 0.0F);
            it5 = it4;
         }
      }

      pose.popMatrix();
      if (flag) {
         n3 += (int)(d2 * this.scale.getValue().floatValue() + 1.0);
      }

      return n3;
   }

   private double renderNameplate(Entity entity, IRenderer2D renderer, IFontRenderer font, double d) {
      Nametags nametags = null;
      int n;
      if (!(entity instanceof Player) || !RusherHackAPI.getRelationManager().isFriend(entity) && !RusherHackAPI.getRelationManager().isEnemy(entity)) {
         n = 0;
      } else {
         n = 1;
      }

      boolean flag = n != 0;
      int n2 = RusherHackAPI.colors().getEntityColor(entity, Colors$ColorMode.STATIC).getRGB();
      String[] strings = this.buildTagLines(entity);
      double d2 = 0.0;
      int n3 = strings.length;

      for (int i = 0; i < n3; ) {
         String str = strings[i];
         i++;
         d2 = Math.max(d2, font.getStringWidth(str));
      }

      double d3;
      double d4;
      double d5;
      double d6;
      label61: {
         d4 = d2 + 4.0;
         d5 = 2.0 + (font.getFontHeight() + 1.0) * strings.length;
         d6 = -d4 / 2.0;
         d3 = d - d5;
         if ((Boolean)this.background.getValue()) {
            int n4 = ColorUtils.transparency(n, (switch (this.colorMode.getValue().ordinal()) {
               case 0 -> {
                  n = this.color4.getValueRGB();
                  yield this;
               }
               case 1 -> {
                  n = n2;
                  yield this;
               }
               case 2 -> {
                  if (flag) {
                     n = n2;
                     yield this;
                  } else {
                     n = this.color4.getValueRGB();
                     yield this;
                  }
               }
               default -> throw new MatchException(null, null);
            }).alpha2.getValue());
            boolean flag2 = (Boolean)this.outline.getValue();
            float f = this.width.getValue() / 2.0F;
            Nametags nametags2;
            switch (this.colorMode2.getValue().ordinal()) {
               case 0:
                  n = this.color2.getValueRGB();
                  nametags2 = this;
                  break;
               case 1:
                  n = n2;
                  nametags2 = this;
                  break;
               case 2:
                  if (flag) {
                     n = n2;
                     nametags2 = this;
                  } else {
                     n = this.color2.getValueRGB();
                     nametags2 = this;
                  }
                  break;
               default:
                  throw new MatchException(null, null);
            }

            int n5 = ColorUtils.transparency(n, nametags2.alpha.getValue());
            if ((Boolean)this.rounded.getValue()) {
               double d7 = this.radius.getValue().intValue();
               nametags = this;
               renderer.drawRoundedRectangle(d6, d3, d4, d5, d7, f, n4, n5);
               break label61;
            }

            renderer.drawRectangle(d6, d3, d4, d5, f, n4, n5);
         }

         nametags = this;
      }
      int n6 = switch ((NametagsColorMode)this.textColorMode.getValue()) {
         case STATIC -> this.color.getValueRGB();
         case DYNAMIC -> n2;
         case RELATIONS -> flag ? n2 : this.color.getValueRGB();
      };

      for (int j = 0; j < strings.length; ) {
         String str2 = strings[j];
         double d8 = d6 + d4 / 2.0 - font.getStringWidth(str2) / 2.0;
         double d9 = d3 + j * (font.getFontHeight() + 1.0) + 2.0;
         j++;
         font.drawString(str2, d8, d9, n6);
      }

      return d5;
   }

   @Subscribe
   private void onRenderEntityNametag(EventRenderEntity$Nametag nametag) {
      if ((Boolean)this.nameplate.getValue()) {
         Entity entity = nametag.getEntity();
         if (this.collapsibleSettingGroup.matches(entity)) {
            nametag.setCancelled(true);
         }
      }
   }

   private ChatFormatting getHealthColor(LivingEntity living) {
      double d = living.getHealth() + living.getAbsorptionAmount();
      double d2 = living.getMaxHealth() / this.healthColors.length;
      double d3 = living.getMaxHealth();
      ChatFormatting[] chatFormattings = this.healthColors;
      int n = this.healthColors.length;

      for (int i = 0; i < n; ) {
         ChatFormatting chatFormatting = chatFormattings[i];
         if (d >= d3) {
            return chatFormatting;
         }

         i++;
         d3 -= d2;
      }

      return ChatFormatting.DARK_RED;
   }

   @Subscribe
   private void onRender2D(EventRender2D event) {
      GuiGraphics graphics;
      Matrix3x2fStack pose = (graphics = event.getGraphics()).pose();
      IRenderer3D renderer = RusherHackAPI.getRenderer3D();
      IRenderer2D renderer2 = RusherHackAPI.getRenderer2D();
      IFontRenderer font = this.customFont.getValue() ? RusherHackAPI.fonts().getCustomFontRenderer() : RusherHackAPI.fonts().getVanillaFontRenderer();
      Iterator it = Lists.reverse(WorldUtils.getEntitiesSorted()).iterator();

      while (it.hasNext()) {
         Entity entity = (Entity)it.next();
         if (!this.collapsibleSettingGroup.matches(entity)) {
         } else {
            Vec3 vec = EntityUtils.interpolateEntityVec(entity, event.getPartialTicks()).add(0.0, entity.getBbHeight() + 0.5, 0.0);
            Vec2 vec2;
            if ((vec2 = renderer.projectToScreen(vec)) == null) {
            } else {
               double d = Globals.mc.gameRenderer.getMainCamera().position().distanceTo(vec);
               double d2 = Math.max(this.scale4.getValue() / 1.5, this.distanceScaling.getValue() ? this.scale4.getValue() / 1.5 * (8.0 / d) : 0.0)
                  * Zoom.INSTANCE.getZoomFactor();
               renderer2.begin(graphics, font);
               pose.pushMatrix();
               pose.translate(vec2.x, vec2.y);
               pose.scale((float)d2, (float)d2);
               this.renderNametag(entity, renderer2, font, graphics);
               pose.popMatrix();
               renderer2.end();
            }
         }
      }
   }

   public static int getDurabilityColor(ItemStack stack) {
      return stack.isBarVisible() ? stack.getBarColor() | 0xFF000000 : -16711936;
   }

   private void collectEnchants(LinkedListMultimap<ItemStack, String[]> linkedListMultimap, ItemStack stack) {
      if (!(Boolean)this.enchants.getValue()) {
         linkedListMultimap.put(stack, new String[0]);
      } else {
         ItemEnchantments itemEnchantments = stack.getEnchantments();
         ArrayList list = new ArrayList();
         int n = 0;

         for (Iterator it2 = itemEnchantments.entrySet().iterator(); it2.hasNext(); ) {
            Holder holder;
            Enchantment enchantment;
            int n2;
            label89: {
               it.unimi.dsi.fastutil.objects.Object2IntMap.Entry entry;
               Enchantment enchantment2 = (Enchantment)(holder = (Holder)(entry = (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry)it2.next()).getKey()).value();
               n2 = entry.getIntValue();
               if ((Boolean)this.simple.getValue()) {
                  if (holder.is(Enchantments.PROTECTION) && n2 == enchantment2.getMaxLevel() && ItemUtils.isArmor(stack)) {
                     enchantment = enchantment2;
                     n++;
                     break label89;
                  }

                  if (holder.is(Enchantments.BLAST_PROTECTION)
                     && n2 == enchantment2.getMaxLevel()
                     && ItemUtils.isArmor(stack)
                     && stack.has(DataComponents.EQUIPPABLE)
                     && stack.get(DataComponents.EQUIPPABLE).slot() == EquipmentSlot.LEGS) {
                     enchantment = enchantment2;
                     n++;
                     break label89;
                  }

                  if (holder.is(Enchantments.SHARPNESS) && n2 == enchantment2.getMaxLevel()) {
                     enchantment = enchantment2;
                     n++;
                     break label89;
                  }

                  if (holder.is(Enchantments.EFFICIENCY) && n2 == enchantment2.getMaxLevel()) {
                     enchantment = enchantment2;
                     n++;
                     break label89;
                  }

                  if (holder.is(Enchantments.UNBREAKING) && n2 == enchantment2.getMaxLevel()) {
                     enchantment = enchantment2;
                     n++;
                     break label89;
                  }

                  if (holder.is(Enchantments.PUNCH) && n2 == enchantment2.getMaxLevel()) {
                     enchantment = enchantment2;
                     n++;
                     break label89;
                  }

                  if (holder.is(Enchantments.MENDING)) {
                     n++;
                  }
               }

               enchantment = enchantment2;
            }

            String str = enchantment.description().getString(2).toLowerCase() + n2;
            list.add(holder.is(EnchantmentTags.CURSE) ? ChatFormatting.DARK_RED + str : str);
         }

         boolean flag;
         if ((Boolean)this.simple.getValue() && ItemUtils.isElytra(stack)) {
            if (n >= 2) {
               flag = true;
            } else {
               flag = false;
            }
         } else if (n >= 3) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag2 = flag;
         if (flag2) {
            linkedListMultimap.put(stack, new String[]{"max"});
         } else {
            linkedListMultimap.put(stack, (String[])list.toArray(new String[0]));
         }
      }
   }

   public Nametags() {
      super("Nametags", "Renders nametags above entities", ModuleCategory.RENDER);
      NametagsDisplayGroup nametagsDisplayGroup = new NametagsDisplayGroup(this);
      this.collapsibleSettingGroup = nametagsDisplayGroup.withPlayers(true, true, false, false, false).withHostiles(false).withPassives(false, false).withNeutrals(false).withItems(false);
      ChatFormatting[] chatFormattings = new ChatFormatting[]{ChatFormatting.GREEN, null, null, null, null, null};
      chatFormattings[1] = ChatFormatting.DARK_GREEN;
      chatFormattings[2] = ChatFormatting.YELLOW;
      chatFormattings[3] = ChatFormatting.GOLD;
      chatFormattings[4] = ChatFormatting.RED;
      chatFormattings[5] = ChatFormatting.DARK_RED;
      this.healthColors = chatFormattings;
      this.nameplate.addSubSettings(this.background, this.health, this.gamemode, this.ping, this.totemPops, this.entityID, this.horseInfo, this.textColorMode, this.color);
      this.background.addSubSettings(this.rounded, this.colorMode, this.color4, this.alpha2, this.outline);
      this.rounded.addSubSettings(new Setting[]{this.radius});
      this.outline.addSubSettings(this.colorMode2, this.color2, this.alpha, this.width);
      this.items.addSubSettings(this.armor, this.mainHand, this.offHand, this.durability, this.enchants);
      this.armor.addSubSettings(new Setting[]{this.reversed});
      this.durability.addSubSettings(new Setting[]{this.scale});
      this.enchants.addSubSettings(this.mode, this.simple, this.scale2);
      this.simple.addSubSettings(new Setting[]{this.color3});
      this.itemName.addSubSettings(new Setting[]{this.scale3});
      this.collapsibleSettingGroup.addSubSettings(new Setting[]{this.armorStands});
      this.registerSettings(this.nameplate, this.items, this.itemName, this.scale4, this.distanceScaling, this.customFont, this.multiLine, this.collapsibleSettingGroup);
   }
}
