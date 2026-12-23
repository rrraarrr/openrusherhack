package org.rusherhack.client;

import com.google.common.collect.UnmodifiableIterator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.loot.packs.VanillaBlockLoot;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ItemSteerable;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.BottleItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.EggItem;
import net.minecraft.world.item.EmptyMapItem;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.EnderpearlItem;
import net.minecraft.world.item.ExperienceBottleItem;
import net.minecraft.world.item.FireworkRocketItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FoodOnAStickItem;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.KnowledgeBookItem;
import net.minecraft.world.item.PlaceOnWaterBlockItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.SpyglassItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.WritableBookItem;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments.Mutable;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.CompositeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.client.IMixinMultiPlayerGameMode;
import org.rusherhack.client.api.accessors.world.IMixinBucketItem;
import org.rusherhack.client.api.accessors.world.IMixinInstrumentItem;
import org.rusherhack.client.api.accessors.world.level.storage.loot.IMixinLootPool;
import org.rusherhack.client.api.accessors.world.level.storage.loot.IMixinLootTable$Builder;
import org.rusherhack.client.api.accessors.world.level.storage.loot.entries.IMixinCompositeEntryBase;
import org.rusherhack.client.api.accessors.world.level.storage.loot.entries.IMixinLootPoolEntryContainer;
import org.rusherhack.client.api.accessors.world.level.storage.loot.entries.IMixinLootPoolSingletonContainer;
import org.rusherhack.client.api.accessors.world.level.storage.loot.functions.IMixinApplyBonusCount;
import org.rusherhack.client.api.accessors.world.level.storage.loot.predicates.IMixinCompositeLootItemCondition;
import org.rusherhack.client.api.utils.InputBuilder;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.api.utils.PlayerUtils;
import org.rusherhack.client.api.utils.WorldUtils;
import org.rusherhack.client.impl.module.player.FastUse;
import org.rusherhack.core.logging.Logger;

public final class InteractionHelper implements Globals {
   private static final HashSet<Block> blockSet = new HashSet<>();
   private static final HashSet<Block> blockSet2 = new HashSet<>();

   public static boolean interactBlock(BlockPos pos, InteractionHand hand, boolean flag, boolean flag2) {
      BlockHitResult hit;
      return (hit = getInteractBlockHit(pos, flag, flag2, PlayerUtils.getBlockReach())) == null ? false : placeBlock(hit, hand, false);
   }

   static {
      VanillaBlockLoot vanillaBlockLoot = new VanillaBlockLoot(VanillaRegistries.createLookup());

      try {
         vanillaBlockLoot.generate((a, b) -> {
            ResourceKey key = a;

            try {
               Block block = BuiltInRegistries.BLOCK.get(key.identifier().withPath(key.identifier().getPath().replace("blocks/", ""))).get().value();
               UnmodifiableIterator it = ((IMixinLootTable$Builder)b).getPools().build().iterator();

               while (it.hasNext()) {
                  LootPool lootPool;
                  if (poolUsesEnchantment(lootPool = (LootPool)it.next(), Enchantments.FORTUNE)) {
                     blockSet.add(block);
                  }

                  if (poolUsesEnchantment(lootPool, Enchantments.SILK_TOUCH)) {
                     blockSet2.add(block);
                  }
               }
            } catch (Throwable e) {
               Logger logger = RusherHackClient.logger;
               String str = "Failed to load data for block: " + key.identifier();
               logger.warn(str, new Object[]{e});
            }
         });
      } catch (Throwable e2) {
         RusherHackClient.logger.warn("Failed to load block data", new Object[]{e2});
      }
   }

   public static boolean canUseItem(ItemStack stack, @Nullable HitResult hit) {
      ItemStack stack2;
      Item item;
      ItemStack stack3;
      label175: {
         stack2 = stack;
         item = stack2.getItem();
         if (hit != null) {
            switch (HitResultSwitchMap.ints[hit.getType().ordinal()]) {
               case 1:
                  EntityHitResult hit2;
                  Entity entity = (hit2 = (EntityHitResult)hit).getEntity();
                  stack3 = stack2;
                  break label175;
               case 2:
                  BlockHitResult hit3;
                  BlockPos pos = (hit3 = (BlockHitResult)hit).getBlockPos();
                  if (!stack2.isEmpty() && Globals.mc.player.isSecondaryUseActive()) {
                     stack3 = stack2;
                     break label175;
                  }

                  BlockState state = Globals.mc.level.getBlockState(pos);
                  if (FastUse.blockSet.contains(state.getBlock())) {
                     return true;
                  }
            }
         }

         stack3 = stack2;
      }

      if (stack3.isEmpty()) {
         return false;
      }

      if (stack2.has(DataComponents.FOOD)) {
         return Globals.mc.player.canEat(stack2.get(DataComponents.FOOD).canAlwaysEat());
      }

      if (ItemUtils.isArmor(stack2) || ItemUtils.isElytra(stack2)) {
         ItemStack stack4;
         if (!ItemEnchantHelper.hasBindingCurse(stack4 = Globals.mc.player.getItemBySlot(Globals.mc.player.getEquipmentSlotForItem(stack2))) && !ItemStack.matches(stack2, stack4)) {
            return true;
         } else {
            return false;
         }
      } else if (item instanceof BoatItem) {
         if (Item.getPlayerPOVHitResult(Globals.mc.level, Globals.mc.player, Fluid.ANY).getType() != Type.MISS) {
            return true;
         } else {
            return false;
         }
      } else {
         if (item instanceof BottleItem) {
            if (!Globals.mc.level.getEntitiesOfClass(AreaEffectCloud.class, Globals.mc.player.getBoundingBox().inflate(2.0), a -> {
               if (a != null && a.isAlive() && a.getOwner() instanceof EnderDragon) {
                  return true;
               } else {
                  return false;
               }
            }).isEmpty()) {
               return true;
            }

            if (Item.getPlayerPOVHitResult(Globals.mc.level, Globals.mc.player, Fluid.SOURCE_ONLY).getType() != Type.MISS) {
               return true;
            }
         }

         if (item instanceof BowItem) {
            if (!Globals.mc.player.getProjectile(stack2).isEmpty()) {
               return true;
            } else {
               return false;
            }
         } else if (item instanceof BucketItem bucketItem) {
            if (Item.getPlayerPOVHitResult(
                     Globals.mc.level, Globals.mc.player, ((IMixinBucketItem)bucketItem).getContent() == Fluids.EMPTY ? Fluid.SOURCE_ONLY : Fluid.NONE
                  )
                  .getType()
               != Type.MISS) {
               return true;
            } else {
               return false;
            }
         } else if (item instanceof BundleItem) {
            BundleContents bundleContents;
            if ((bundleContents = stack2.get(DataComponents.BUNDLE_CONTENTS)) != null && !bundleContents.isEmpty()) {
               return true;
            } else {
               return false;
            }
         } else if (item instanceof CrossbowItem) {
            if (!CrossbowItem.isCharged(stack2) && Globals.mc.player.getProjectile(stack2).isEmpty()) {
               return false;
            }

            return true;
         } else {
            if (item instanceof FireworkRocketItem) {
               return Globals.mc.player.isFallFlying();
            }

            if (item instanceof FoodOnAStickItem) {
               return Globals.mc.player.getControlledVehicle() instanceof ItemSteerable;
            }

            if (item instanceof InstrumentItem) {
               InstrumentItem instrumentItem;
               return ((IMixinInstrumentItem)(instrumentItem = (InstrumentItem)item)).invokeGetInstrument(stack2, Globals.mc.player.registryAccess()).isPresent();
            }

            if (item instanceof KnowledgeBookItem) {
               if (!stack2.getOrDefault(DataComponents.RECIPES, List.of()).isEmpty()) {
                  return true;
               } else {
                  return false;
               }
            } else if (item instanceof PlaceOnWaterBlockItem) {
               if (Item.getPlayerPOVHitResult(Globals.mc.level, Globals.mc.player, Fluid.SOURCE_ONLY).getType() != Type.MISS) {
                  return true;
               } else {
                  return false;
               }
            } else if (item instanceof TridentItem) {
               int n = stack2.getDamageValue();
               int n2 = stack2.getMaxDamage();
               if (n >= n2 - 1 || ItemEnchantHelper.hasRiptide(stack2) && !Globals.mc.player.isInWaterOrRain()) {
                  return false;
               } else {
                  return true;
               }
            } else {
               if (!(item instanceof EggItem)
                  && !(item instanceof EmptyMapItem)
                  && !(item instanceof EnderEyeItem)
                  && !(item instanceof EnderpearlItem)
                  && !(item instanceof ExperienceBottleItem)
                  && !(item instanceof FishingRodItem)
                  && !item.equals(Items.HONEY_BOTTLE)
                  && !(item instanceof PotionItem)
                  && !item.equals(Items.MILK_BUCKET)
                  && !(item instanceof ShieldItem)
                  && !(item instanceof SnowballItem)
                  && !(item instanceof SpyglassItem)
                  && !(item instanceof WritableBookItem)
                  && !(item instanceof WrittenBookItem)) {
                  return false;
               }

               return true;
            }
         }
      }
   }

   @Nullable
   public static BlockHitResult getInteractBlockHit(BlockPos pos, boolean flag, boolean flag2, double d) {
      Vec3 vec = Globals.mc.player.getEyePosition();
      BlockHitResult hit = null;
      double d2 = d;
      BlockState state = Globals.mc.level.getBlockState(pos);
      Direction[] directions;
      int n = (directions = Direction.values()).length;

      for (int i = 0; i < n; i++) {
         Direction dir = directions[i];
         Vec3 vec2 = RaycastHelper.getHitVec(pos, dir, flag2);
         double d3;
         BlockHitResult hit2;
         if (!((d3 = vec.distanceTo(vec2)) > d2)
            && (!flag || RaycastHelper.isFaceVisible(pos, dir))
            && (
                  hit2 = RaycastHelper.clipBlock(
                     vec, vec2, pos, state, net.minecraft.world.level.ClipContext.Block.OUTLINE, Fluid.SOURCE_ONLY, CollisionContext.of(Globals.mc.player)
                  )
               )
               != null) {
            hit = hit2;
            d2 = d3;
         }
      }

      return hit;
   }

   private static boolean poolUsesEnchantment(LootPool lootPool, ResourceKey<Enchantment> key) {
      Iterator it = ((IMixinLootPool)lootPool).getEntries().iterator();

      while (it.hasNext()) {
         if (entryUsesEnchantment((LootPoolEntryContainer)it.next(), key)) {
            return true;
         }
      }

      Iterator it2 = ((IMixinLootPool)lootPool).getConditions().iterator();

      while (it2.hasNext()) {
         if (conditionUsesEnchantment((LootItemCondition)it2.next(), key)) {
            return true;
         }
      }

      return false;
   }

   @Nullable
   public static BlockHitResult findPlacementHit(Vec3 vec, BlockPos pos, VoxelShape shape, boolean flag, double d, double d2) {
      if (WorldUtils.isReplaceble(pos) && WorldUtils.checkCollision(pos, shape, null)) {
         BlockHitResult hit = null;
         double d3 = d;
         Direction[] directions;
         int n = (directions = Direction.values()).length;

         for (int i = 0; i < n; i++) {
            Direction dir = directions[i];
            BlockPos pos2 = pos.relative(dir);
            Direction dir2 = dir.getOpposite();
            BlockState state;
            if (Globals.mc.level.getWorldBorder().isWithinBounds(pos2)
               && (!flag || RaycastHelper.isFaceVisible(pos2, dir2))
               && !(state = Globals.mc.level.getBlockState(pos2)).canBeReplaced()
               && !state.getCollisionShape(Globals.mc.level, pos2).isEmpty()) {
               boolean flag2 = d2 < d;

               Vec3 vec2 = RaycastHelper.getHitVec(pos2, dir2, flag2);
               double d4;
               if (!((d4 = vec.distanceTo(vec2)) > d3)) {
                  if (d4 > d2) {
                     BlockHitResult hit2;
                     boolean flag3;
                     if (!(hit2 = RaycastHelper.raycast(vec, vec2, net.minecraft.world.level.ClipContext.Block.OUTLINE, Fluid.NONE, Globals.mc.player))
                        .getBlockPos()
                        .equals(pos2)) {
                        flag3 = true;
                        flag2 = true;
                     } else {
                        flag3 = false;
                     }

                     boolean flag4 = flag3;
                     if (hit2.getDirection() != dir.getOpposite()) {
                        flag3 = true;
                        flag2 = true;
                     } else {
                        flag3 = false;
                     }

                     boolean flag5 = flag3;
                     if (hit2.getType() == Type.BLOCK && (flag4 || flag5)) {
                        continue;
                     }
                  }

                  hit = new BlockHitResult(vec2, dir2, pos2, false);
                  d3 = d4;
               }
            }
         }

         return hit;
      } else {
         return null;
      }
   }

   @Nullable
   public static BlockHitResult getPlaceBlockHit(BlockPos pos, boolean flag, double d, double d2) {
      return getPlaceBlockHit(pos, Shapes.block(), flag, d, d2);
   }

   public static boolean placeBlock(BlockHitResult hit, InteractionHand hand, boolean flag) {
      return placeBlock(hit, hand, flag, true, 0);
   }

   private static boolean entryUsesEnchantment(LootPoolEntryContainer lootPoolEntryContainer, ResourceKey<Enchantment> key) {
      if (lootPoolEntryContainer instanceof CompositeEntryBase) {
         CompositeEntryBase compositeEntryBase;
         Iterator it = ((IMixinCompositeEntryBase)(compositeEntryBase = (CompositeEntryBase)lootPoolEntryContainer)).getChildren().iterator();

         while (it.hasNext()) {
            if (entryUsesEnchantment((LootPoolEntryContainer)it.next(), key)) {
               return true;
            }
         }
      }

      Iterator it2 = ((IMixinLootPoolEntryContainer)lootPoolEntryContainer).getConditions().iterator();

      while (it2.hasNext()) {
         if (conditionUsesEnchantment((LootItemCondition)it2.next(), key)) {
            return true;
         }
      }

      if (lootPoolEntryContainer instanceof LootPoolSingletonContainer) {
         LootPoolSingletonContainer lootPoolSingletonContainer;
         Iterator it3 = ((IMixinLootPoolSingletonContainer)(lootPoolSingletonContainer = (LootPoolSingletonContainer)lootPoolEntryContainer)).getFunctions().iterator();

         while (it3.hasNext()) {
            LootItemFunction lootItemFunction;
            if ((lootItemFunction = (LootItemFunction)it3.next()) instanceof ApplyBonusCount
               && ((IMixinApplyBonusCount)((ApplyBonusCount)lootItemFunction)).getEnchantment().is(key)) {
               return true;
            }
         }
      }

      return false;
   }

   public static boolean shouldSilkTouch(BlockState state, ItemStack stack) {
      Block block = state.getBlock();
      if (!blockSet2.contains(block)) {
         return false;
      }

      if (state.requiresCorrectToolForDrops() && !ItemUtils.isCorrectToolForDrops(stack, state)) {
         return false;
      }

      return true;
   }

   @Nullable
   public static BlockHitResult getPlaceBlockHit(BlockPos pos, VoxelShape shape, boolean flag, double d, double d2) {
      return findPlacementHit(Globals.mc.player.getEyePosition(), pos, shape, flag, d, d2);
   }

   @Nullable
   public static BlockHitResult getPlaceBlockHit(BlockPos pos, boolean flag, boolean flag2, double d) {
      return getPlaceBlockHit(pos, Shapes.block(), flag, flag2, d);
   }

   public static boolean placeBlock(BlockPos pos, InteractionHand hand, boolean flag, boolean flag2) {
      BlockHitResult hit;
      if ((hit = getPlaceBlockHit(pos, flag, flag2, PlayerUtils.getBlockReach())) == null) {
         return false;
      }

      return placeBlock(hit, hand, true);
   }

   @Nullable
   public static BlockHitResult getPlaceBlockHit(BlockPos pos, VoxelShape shape, boolean flag, boolean flag2, double d) {
      return getPlaceBlockHit(Globals.mc.player.getEyePosition(), pos, shape, flag, flag2, d);
   }

   public static boolean interactEntity(Entity entity, InteractionHand hand) {
      EntityHitResult hit = new EntityHitResult(entity, RaycastHelper.getClosestPointOnEntity(entity, true));
      InteractionResult interactionResult;
      if (!(interactionResult = Globals.mc.gameMode.interactAt(Globals.mc.player, entity, hit, hand)).consumesAction()) {
         interactionResult = Globals.mc.gameMode.interact(Globals.mc.player, entity, hand);
      }

      if (interactionResult instanceof Success && ((Success)interactionResult).swingSource() == SwingSource.CLIENT) {
         Globals.mc.player.swing(hand);
         return true;
      } else {
         return false;
      }
   }

   public static boolean placeBlock(BlockHitResult hit, InteractionHand hand, boolean flag, boolean flag2, int n) {
      boolean flag3 = flag && canUseItem(Globals.mc.player.getItemInHand(hand), hit);

      boolean flag4 = RusherHackAPI.getServerState().isPlayerSneaking();
      Input text = RusherHackAPI.getServerState().getInput();
      if (flag3 && !flag4) {
         ClientPacketListener clientPacketListener = Globals.mc.player.connection;
         InputBuilder inputBuilder = new InputBuilder(text);
         clientPacketListener.send(new ServerboundPlayerInputPacket(inputBuilder.shift(true).build()));
      }

      InteractionResult interactionResult = InteractionResult.SUCCESS;
      InteractionResult interactionResult2;
      if (flag2) {
         interactionResult2 = interactionResult = Globals.mc.gameMode.useItemOn(Globals.mc.player, hand, hit);
      } else {
         ((IMixinMultiPlayerGameMode)Globals.mc.gameMode).invokeEnsureHasSentCarriedItem();
         Globals.mc.player.connection.send(new ServerboundUseItemOnPacket(hand, hit, n));
         interactionResult2 = interactionResult;
      }

      if (interactionResult2 instanceof Success && ((Success)interactionResult).swingSource() == SwingSource.CLIENT) {
         Globals.mc.player.swing(hand);
      }

      if (flag3 && !flag4) {
         Globals.mc.player.connection.send(new ServerboundPlayerInputPacket(text));
      }

      return interactionResult.consumesAction();
   }

   public static boolean shouldFortune(BlockState state, ItemStack stack) {
      Block block = state.getBlock();
      if (!blockSet.contains(block)) {
         return false;
      }

      if (state.requiresCorrectToolForDrops() && !ItemUtils.isCorrectToolForDrops(stack, state)) {
         return false;
      }

      return true;
   }

   @Nullable
   public static BlockHitResult getPlaceBlockHit(Vec3 vec, BlockPos pos, VoxelShape shape, boolean flag, boolean flag2, double d) {
      return findPlacementHit(vec, pos, shape, flag, d, flag2 ? -1.0 : d);
   }

   private static boolean conditionUsesEnchantment(LootItemCondition lootItemCondition, ResourceKey<Enchantment> key) {
      if (lootItemCondition instanceof CompositeLootItemCondition) {
         Iterator it = ((IMixinCompositeLootItemCondition)((CompositeLootItemCondition)lootItemCondition)).getTerms().iterator();

         while (it.hasNext()) {
            if (conditionUsesEnchantment((LootItemCondition)it.next(), key)) {
               return true;
            }
         }
      }

      Optional opt;
      if (lootItemCondition instanceof MatchTool && (opt = ((MatchTool)lootItemCondition).predicate()).isPresent()) {
         ItemPredicate itemPredicate = (ItemPredicate)opt.get();
         Mutable mutable = new Mutable(ItemEnchantments.EMPTY);
         Optional opt2;
         if ((opt2 = ItemEnchantHelper.getEnchantmentHolder(key)).isEmpty()) {
            return false;
         }

         Reference reference = (Reference)opt2.get();
         mutable.set(reference, 1);
         DataComponentMap dataComponentMap = DataComponentMap.builder().set(DataComponents.ENCHANTMENTS, mutable.toImmutable()).build();
         DataComponentMap dataComponentMap2 = DataComponentMap.builder().set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable()).build();
         if (!itemPredicate.components().isEmpty() && itemPredicate.components().test(dataComponentMap)) {
            return true;
         }

         if (!itemPredicate.components().isEmpty()) {
            Optional opt3;
            if ((opt3 = itemPredicate.components().exact().asPatch().get(DataComponents.ENCHANTMENTS)) != null
               && opt3.isPresent()
               && ((ItemEnchantments)opt3.get()).getLevel(reference) > 0) {
               return true;
            }

            Optional opt4;
            if ((opt4 = itemPredicate.components().exact().asPatch().get(DataComponents.STORED_ENCHANTMENTS)) != null
               && opt4.isPresent()
               && ((ItemEnchantments)opt4.get()).getLevel(reference) > 0) {
               return true;
            }

            DataComponentPredicate dataComponentPredicate;
            if ((dataComponentPredicate = itemPredicate.components().partial().get(DataComponentPredicates.ENCHANTMENTS)) != null && dataComponentPredicate.matches(dataComponentMap)) {
               return true;
            }

            DataComponentPredicate dataComponentPredicate2;
            if ((dataComponentPredicate2 = itemPredicate.components().partial().get(DataComponentPredicates.STORED_ENCHANTMENTS)) != null && dataComponentPredicate2.matches(dataComponentMap2)) {
               return true;
            }
         }
      }

      if (lootItemCondition instanceof BonusLevelTableCondition && ((BonusLevelTableCondition)lootItemCondition).enchantment().is(key)) {
         return true;
      } else {
         return false;
      }
   }
}
