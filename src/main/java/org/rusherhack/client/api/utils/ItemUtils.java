package org.rusherhack.client.api.utils;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.level.block.state.BlockState;

public final class ItemUtils {
   public static Collection<AttributeModifier> getAttributeModifiers(ItemStack stack, Holder<Attribute> holder, EquipmentSlot equipmentSlot) {
      ArrayList list = new ArrayList();
      Iterator it = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (!(entry = (Entry)it.next()).slot().test(equipmentSlot)) {
         } else if (!entry.attribute().equals(holder)) {
         } else {
            list.add(entry.modifier());
         }
      }

      return list;
   }

   public static List<ItemStack> getContainerItemsFromStack(ItemStack stack) {
      if (stack.has(DataComponents.CONTAINER)) {
         ItemContainerContents itemContainerContents = stack.get(DataComponents.CONTAINER);
         NonNullList nonNullList;
         itemContainerContents.copyInto(nonNullList = NonNullList.withSize(itemContainerContents.items.size(), ItemStack.EMPTY));
         return nonNullList;
      } else {
         return Collections.emptyList();
      }
   }

   public static boolean isArmor(ItemStack stack) {
      if (!stack.is(ItemTags.HEAD_ARMOR) && !stack.is(ItemTags.CHEST_ARMOR) && !stack.is(ItemTags.LEG_ARMOR) && !stack.is(ItemTags.FOOT_ARMOR)) {
         return false;
      }

      return true;
   }

   public static boolean isSword(ItemStack stack) {
      return stack.is(ItemTags.SWORDS);
   }

   public static boolean isRangedWeapon(ItemStack stack, boolean flag, boolean flag2, boolean flag3) {
      if ((!flag || !stack.is(Items.BOW)) && (!flag2 || !stack.is(Items.CROSSBOW)) && (!flag3 || !isTrident(stack))) {
         return false;
      }

      return true;
   }

   public static Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot equipmentSlot) {
      HashMultimap hashMultimap = HashMultimap.create();
      Iterator it = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().iterator();

      while (it.hasNext()) {
         Entry entry;
         if (!(entry = (Entry)it.next()).slot().test(equipmentSlot)) {
         } else {
            hashMultimap.put(entry.attribute(), entry.modifier());
         }
      }

      return hashMultimap;
   }

   public static boolean isAxe(ItemStack stack) {
      return stack.is(ItemTags.AXES);
   }

   public static boolean isPickaxe(ItemStack stack) {
      return stack.is(ItemTags.PICKAXES);
   }

   public static boolean isGlideable(ItemStack stack) {
      if (isElytra(stack) && LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST)) {
         return true;
      } else {
         return false;
      }
   }

   public static boolean isTool(ItemStack stack) {
      return stack.has(DataComponents.TOOL);
   }

   public static boolean isItemEquipableInSlot(ItemStack stack, EquipmentSlot equipmentSlot) {
      if (stack.has(DataComponents.EQUIPPABLE) && stack.get(DataComponents.EQUIPPABLE).slot().equals(equipmentSlot)) {
         return true;
      } else {
         return false;
      }
   }

   public static boolean isMace(ItemStack stack) {
      return stack.is(Items.MACE);
   }

   public static boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
      Tool tool;
      if ((tool = stack.get(DataComponents.TOOL)) != null && tool.isCorrectForDrops(state)) {
         return true;
      } else {
         return false;
      }
   }

   public static boolean isMeleeWeapon(ItemStack stack, boolean flag, boolean flag2, boolean flag3, boolean flag4) {
      if ((!flag || !isSword(stack)) && (!flag2 || !isAxe(stack)) && (!flag3 || !isTrident(stack)) && (!flag4 || !isMace(stack))) {
         return false;
      }

      return true;
   }

   public static boolean isRangedWeapon(ItemStack stack) {
      return isRangedWeapon(stack, true, true, true);
   }

   public static float getDurability(ItemStack stack) {
      return (float)(stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
   }

   public static boolean isMeleeWeapon(ItemStack stack) {
      return isMeleeWeapon(stack, true, true, true, true);
   }

   public static boolean isTrident(ItemStack stack) {
      return stack.is(Items.TRIDENT);
   }

   public static boolean isElytra(ItemStack stack) {
      if (stack.has(DataComponents.EQUIPPABLE) && stack.has(DataComponents.GLIDER)) {
         return true;
      } else {
         return false;
      }
   }
}
