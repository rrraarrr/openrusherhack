package org.rusherhack.client;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.RegistryLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.effects.EnchantmentValueEffect;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.utils.PlayerUtils;

public final class ItemEnchantHelper implements Globals {
   private static RegistryLookup<Enchantment> enchantmentRegistry;

   public static LootContext createDamageLootContext(int n, Entity entity, DamageSource damageSource) {
      LootParams lootParams = new Builder(null)
         .withParameter(LootContextParams.THIS_ENTITY, entity)
         .withParameter(LootContextParams.ENCHANTMENT_LEVEL, n)
         .withParameter(LootContextParams.ORIGIN, entity.position())
         .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
         .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
         .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity())
         .create(LootContextParamSets.ENCHANTED_DAMAGE);
      return new LootContext(lootParams, Globals.mc.level.random, Globals.mc.level.registryAccess());
   }

   public static int getLevel(Holder<Enchantment> holder, ItemStack stack) {
      Holder holder2 = holder;
      return EnchantmentHelper.getItemEnchantmentLevel(holder2, stack);
   }

   public static int getEnchantmentLevel(ResourceKey<Enchantment> key, LivingEntity living) {
      return Globals.mc.level == null ? 0 : getEnchantmentHolder(key).map(a -> {
         Reference reference = (Reference)a;
         return EnchantmentHelper.getEnchantmentLevel(reference, living);
      }).orElse(0);
   }

   public static float getDamageProtection(LivingEntity living, DamageSource damageSource) {
      float f = 0.0F;
      Iterator it = PlayerUtils.getArmorStacks(living).iterator();

      label52:
      while (true) {
         for (Iterator it2 = it; it2.hasNext(); it2 = it) {
            ItemStack stack;
            if ((stack = (ItemStack)it.next()).has(DataComponents.EQUIPPABLE)) {
               Iterator it3;
               it2 = it3 = stack.getEnchantments().entrySet().iterator();

               while (it2.hasNext()) {
                  Entry entry;
                  Holder holder = (Holder)(entry = (Entry)it3.next()).getKey();
                  int n = entry.getIntValue();
                  if (!stack.is(ItemTags.HEAD_ARMOR) && !stack.is(ItemTags.CHEST_ARMOR) && !stack.is(ItemTags.LEG_ARMOR) && !stack.is(ItemTags.FOOT_ARMOR)) {
                     it2 = it3;
                  } else if (!EnchantmentHelper.has(stack, EnchantmentEffectComponents.DAMAGE_PROTECTION)) {
                     it2 = it3;
                  } else {
                     if (holder.is(Enchantments.PROTECTION) && n == 0) {
                        Optional opt = getEnchantmentHolder(Enchantments.BLAST_PROTECTION);
                        if (stack.get(DataComponents.EQUIPPABLE).slot().equals(EquipmentSlot.LEGS) && opt.isPresent()) {
                           holder = (Holder)opt.get();
                        }

                        n = 4;
                     }

                     f += getProtectionValue(holder, n, damageSource);
                     it2 = it3;
                  }
               }
               continue label52;
            }
         }

         return f;
      }
   }

   public static float getSwiftSneakBonus(LivingEntity living) {
      return getEnchantmentLevel(Enchantments.SWIFT_SNEAK, living) * 0.15F;
   }

   private static int getProtectionValue(Holder<Enchantment> holder, int n, DamageSource damageSource) {
      Holder holder2 = holder;
      if (damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return 0;
      } else if (holder2.is(Enchantments.PROTECTION)) {
         return n;
      } else if (holder2.is(Enchantments.FIRE_PROTECTION) && damageSource.is(DamageTypeTags.IS_FIRE)) {
         return n * 2;
      } else if (holder2.is(Enchantments.FEATHER_FALLING) && damageSource.is(DamageTypeTags.IS_FALL)) {
         return n * 3;
      } else if (holder2.is(Enchantments.BLAST_PROTECTION) && damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
         return n * 2;
      } else {
         return holder2.is(Enchantments.PROJECTILE_PROTECTION) && damageSource.is(DamageTypeTags.IS_PROJECTILE) ? n * 2 : 0;
      }
   }

   public static boolean hasDepthStrider(LivingEntity living) {
      if (getEnchantmentLevel(Enchantments.DEPTH_STRIDER, living) > 0) {
         return true;
      } else {
         return false;
      }
   }

   public static int getLevel(ResourceKey<Enchantment> key, ItemStack stack) {
      return getEnchantmentHolder(key).map(a -> {
         Reference reference = (Reference)a;
         return getLevel(reference, stack);
      }).orElse(0);
   }

   public static float calculateAttackDamage(ItemStack stack, LivingEntity living, float f) {
      if (!stack.has(DataComponents.ENCHANTMENTS)) {
         return f;
      }

      Iterator it = stack.getEnchantments().entrySet().iterator();

      while (it.hasNext()) {
         Entry entry;
         Enchantment enchantment = (Enchantment)((Holder)(entry = (Entry)it.next()).getKey()).value();
         int n;
         LootContext lootContext = createDamageLootContext(n = entry.getIntValue(), living, Globals.mc.level.damageSources().playerAttack(Globals.mc.player));
         Iterator it2 = enchantment.getEffects(EnchantmentEffectComponents.DAMAGE).iterator();

         while (it2.hasNext()) {
            ConditionalEffect conditionalEffect;
            if ((conditionalEffect = (ConditionalEffect)it2.next()).matches(lootContext)) {
               f = ((EnchantmentValueEffect)conditionalEffect.effect()).process(n, Globals.mc.player.getRandom(), f);
            }
         }
      }

      return f;
   }

   public static Optional<Reference<Enchantment>> getEnchantmentHolder(ResourceKey<Enchantment> key) {
      ResourceKey key2 = key;
      Optional opt;
      if (Globals.mc.level != null && (opt = Globals.mc.level.registryAccess().lookup(Registries.ENCHANTMENT)).isPresent()) {
         return ((Registry)opt.get()).get(key2);
      } else {
         return getEnchantmentRegistry() == null ? Optional.empty() : getEnchantmentRegistry().get(key2);
      }
   }

   public static boolean hasRiptide(ItemStack stack) {
      if (getLevel(Enchantments.RIPTIDE, stack) > 0) {
         return true;
      } else {
         return false;
      }
   }

   public static boolean hasAquaAffinity(LivingEntity living) {
      if (getEnchantmentLevel(Enchantments.AQUA_AFFINITY, living) > 0) {
         return true;
      } else {
         return false;
      }
   }

   public static RegistryLookup<Enchantment> getEnchantmentRegistry() {
      if (enchantmentRegistry == null) {
         enchantmentRegistry = VanillaRegistries.createLookup().lookupOrThrow(Registries.ENCHANTMENT);
      }

      return enchantmentRegistry;
   }

   public static boolean hasBindingCurse(ItemStack stack) {
      if (getLevel(Enchantments.BINDING_CURSE, stack) > 0) {
         return true;
      } else {
         return false;
      }
   }
}