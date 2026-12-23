package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.setting.ExtraCraftRecipeSetting;
import org.rusherhack.client.impl.util.ExtraCraftRecipeOutput;
import org.rusherhack.client.impl.command.ExtraCraftCommand;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiFunction;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ServerboundPlaceRecipePacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Tuple;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern.Data;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.Composite;
import net.minecraft.world.item.crafting.display.SlotDisplay.Empty;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay.TagSlotDisplay;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.accessors.gui.IMixinAbstractCraftingMenu;
import org.rusherhack.client.api.accessors.world.item.crafting.IMixinShapedRecipe;
import org.rusherhack.client.api.accessors.world.item.crafting.IMixinShapedRecipePattern;
import org.rusherhack.client.api.accessors.world.item.crafting.IMixinShapelessRecipe;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.network.EventPacket$Receive;
import org.rusherhack.client.api.feature.command.ModuleCommand;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.utils.ContainerUtils;
import org.rusherhack.client.api.utils.InventoryUtils;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.setting.StringSetting;
import org.rusherhack.core.utils.Timer;

public final class ExtraCraft extends ToggleableModule {
   private final NumberSetting<Integer> delay = new NumberSetting<>("Delay", 5, 0, 20);
   public static ExtraCraft INSTANCE;
   private final BooleanSetting autoCraft = new BooleanSetting("AutoCraft", false);
   private final BooleanSetting fastCraft = new BooleanSetting("FastCraft", true);
   public final HashMap<String, RecipeHolder<?>> recipes;
   private final Queue<Runnable> runnableQueue;
   private final StringSetting stringSetting = new ExtraCraftRecipeSetting(this, "Recipe", "minecraft:map");
   private final BooleanSetting inventory = new BooleanSetting("Inventory", false);
   private final Timer timer = new Timer();

   public static NonNullList<Optional<Ingredient>> extractRecipeIngredients(Recipe<?> recipe, int n, int n2) {
      Recipe recipe2 = recipe;
      NonNullList nonNullList = NonNullList.withSize(n * n2, Optional.empty());
      if (recipe2 instanceof ShapelessRecipe shapelessRecipe) {
         int n3 = 0;

         for (Iterator it = ((IMixinShapelessRecipe)shapelessRecipe).getIngredients().iterator(); it.hasNext(); n3++) {
            Ingredient ingredient = (Ingredient)it.next();
            nonNullList.set(n3, Optional.of(ingredient));
         }
      } else if (recipe2 instanceof ShapedRecipe) {
         Data data = ((IMixinShapedRecipePattern)(Object)((IMixinShapedRecipe)((ShapedRecipe)recipe2)).getPattern()).getData().get();
         Map map = data.key();
         int n4 = 0;

         for (Iterator it2 = data.pattern().iterator(); it2.hasNext(); ) {
            char[] chars = ((String)it2.next()).toCharArray();

            for (int i = 0; i < chars.length; ) {
               char ch = chars[i];
               int n5 = n4 * n + i;
               Object obj = map.get(ch);
               i++;
               nonNullList.set(n5, Optional.ofNullable((Ingredient)obj));
            }

            n4++;
         }
      }

      return nonNullList;
   }

   @Subscribe
   private void onUpdate(EventUpdate event) {
      HashMap map = null;
      if ((Boolean)this.autoCraft.getValue() && !Globals.mc.player.isCreative() && Globals.mc.screen instanceof RecipeUpdateListener) {
         boolean flag = !this.runnableQueue.isEmpty();

         boolean flag2 = (boolean)flag;
         flag = flag2;

         Runnable task;
         while (flag && this.timer.ticksPassed(this.delay.getValue()) && (task = this.runnableQueue.poll()) != null) {
            flag = flag2;
            task.run();
            this.timer.reset();
         }

         if (!flag2) {
            if (this.recipes.containsKey(this.stringSetting.getValue())) {
               RecipeHolder recipeHolder = this.recipes.get(this.stringSetting.getValue());
               AbstractContainerMenu abstractContainerMenu = Globals.mc.player.containerMenu;
               AbstractCraftingMenu abstractCraftingMenu;
               if (Globals.mc.player.containerMenu instanceof AbstractCraftingMenu
                  && (!(abstractCraftingMenu = (AbstractCraftingMenu)abstractContainerMenu).equals(Globals.mc.player.inventoryMenu) || (Boolean)this.inventory.getValue())) {
                  ItemStack stack = abstractCraftingMenu.getSlot(abstractCraftingMenu.getResultSlot().index).getItem();
                  if (recipeHolder != null) {
                     Recipe recipe;
                     if ((recipe = recipeHolder.value()) instanceof CraftingRecipe) {
                        CraftingRecipe craftingRecipe = (CraftingRecipe)recipe;
                        boolean flag3 = false;
                        Iterator it = craftingRecipe.display().iterator();

                        while (it.hasNext()) {
                           RecipeDisplay recipeDisplay;
                           SlotDisplay slotDisplay;
                           label174: {
                              if ((slotDisplay = (recipeDisplay = (RecipeDisplay)it.next()).result()) instanceof ItemSlotDisplay) {
                                 ItemSlotDisplay itemSlotDisplay = (ItemSlotDisplay)slotDisplay;
                                 if (stack.is(itemSlotDisplay.item())) {
                                    flag = true;
                                    break label174;
                                 }
                              }

                              flag = false;
                           }

                           boolean flag4 = flag;
                           if (slotDisplay instanceof ItemStackSlotDisplay itemStackSlotDisplay && stack.is(itemStackSlotDisplay.stack().getItem())) {
                              flag = true;
                           } else {
                              flag = false;
                           }

                           boolean flag5 = flag;
                           if (flag4 || flag5) {
                              this.runnableQueue.offer(() -> {
                                 boolean flag6 = true;
                                 InventoryUtils.clickSlot(0, true);
                              });
                              return;
                           }

                           RecipeDisplay recipeDisplay2 = recipeDisplay;

                           List list = switch (recipeDisplay2) {
                              case ShapedCraftingRecipeDisplay shapedCraftingRecipeDisplay -> {
                                 ShapedCraftingRecipeDisplay shapedCraftingRecipeDisplay2;
                                 yield (shapedCraftingRecipeDisplay2 = (ShapedCraftingRecipeDisplay)recipeDisplay2).height() <= abstractCraftingMenu.getGridHeight() && shapedCraftingRecipeDisplay2.width() <= abstractCraftingMenu.getGridWidth()
                                    ? shapedCraftingRecipeDisplay2.ingredients()
                                    : null;
                              }
                              case ShapelessCraftingRecipeDisplay shapelessCraftingRecipeDisplay -> {
                                 ShapelessCraftingRecipeDisplay shapelessCraftingRecipeDisplay2;
                                 yield (shapelessCraftingRecipeDisplay2 = (ShapelessCraftingRecipeDisplay)recipeDisplay2).ingredients().size() <= abstractCraftingMenu.getGridHeight() * abstractCraftingMenu.getGridWidth()
                                    ? shapelessCraftingRecipeDisplay2.ingredients()
                                    : null;
                              }
                              default -> null;
                           };
                           if (list == null) {
                           } else {
                              HashMap<SlotDisplay, Integer> map2 = new HashMap<>();
                              Iterator it2 = list.iterator();

                              while (it2.hasNext()) {
                                 SlotDisplay slotDisplay2;
                                 if ((slotDisplay2 = (SlotDisplay)it2.next()) instanceof Empty) {
                                 } else {
                                    map2.compute(slotDisplay2, (a, b3) -> {
                                       Integer n8 = (Integer)b3;
                                       int n9;
                                       if (n8 == null) {
                                          n9 = 1;
                                          boolean flag7 = true;
                                       } else {
                                          n9 = n8;
                                          boolean flag8 = true;
                                          n9 += 1;
                                       }

                                       return n9;
                                    });
                                 }
                              }

                              int n;
                              int n2 = n = 1;

                              while (true) {
                                 HashMap<SlotDisplay, Integer> map3;
                                 if (n2 < ContainerUtils.getMenuSize(abstractCraftingMenu)) {
                                    ItemStack stack2 = abstractCraftingMenu.getSlot(n).getItem();
                                    Iterator it3 = map2.keySet().iterator();

                                    while (true) {
                                       if (!it3.hasNext()) {
                                          map = map2;
                                          break;
                                       }

                                       SlotDisplay slotDisplay3 = (SlotDisplay)it3.next();
                                       if (matchesSlotDisplay(stack2, slotDisplay3)) {
                                          map2.compute(slotDisplay3, (a2, b4) -> {
                                             Integer n10 = (Integer)b4;
                                             int n11 = n10;
                                             boolean flag9 = true;
                                             return Math.max(n11 - 1, 0);
                                          });
                                          map = map2;
                                          break;
                                       }
                                    }

                                    map.values().removeIf(a3 -> {
                                       if ((Integer)a3 <= 0) {
                                          boolean flag10 = true;
                                          return true;
                                       } else {
                                          return false;
                                       }
                                    });
                                    if (!map2.isEmpty()) {
                                       n2 = ++n;
                                       continue;
                                    }

                                    map3 = map2;
                                 } else {
                                    map3 = map2;
                                 }

                                 BiFunction<Integer, ItemStack, Boolean> biFunction = (a4, b5) -> {
                                    HashMap<SlotDisplay, Integer> map4 = map3;
                                    Iterator it4 = map4.keySet().iterator();

                                    HashMap map5;
                                    while (true) {
                                       if (it4.hasNext()) {
                                          SlotDisplay slotDisplay4 = (SlotDisplay)it4.next();
                                          if (!matchesSlotDisplay(b5, slotDisplay4)) {
                                             continue;
                                          }

                                          map4.compute(slotDisplay4, (a5, b) -> {
                                             Integer n3 = (Integer)b;
                                             int n4 = n3;
                                             boolean flag11 = true;
                                             return n4 - 1;
                                          });
                                          map5 = map4;
                                          break;
                                       }

                                       map5 = map4;
                                       break;
                                    }

                                    map5.values().removeIf(a6 -> {
                                       if ((Integer)a6 <= 0) {
                                          boolean flag12 = true;
                                          return true;
                                       } else {
                                          return false;
                                       }
                                    });
                                    return map4.isEmpty();
                                 };
                                 InventoryUtils.loopInventory(biFunction, true, false, true, false);
                                 if (!map2.isEmpty()) {
                                 } else {
                                    flag3 = true;
                                 }
                                 break;
                              }
                           }
                        }

                        if (flag3) {
                           Iterator it5 = Globals.mc.player.getRecipeBook().getCollection(craftingRecipe.recipeBookCategory()).iterator();

                           while (it5.hasNext()) {
                              for (RecipeDisplayEntry recipeDisplayEntry : ((RecipeCollection)it5.next()).getRecipes()) {
                                 if (craftingRecipe.display().contains(recipeDisplayEntry.display())) {
                                    this.runnableQueue.offer(() -> {
                                       ClientPacketListener clientPacketListener = Globals.mc.player.connection;
                                       int n12 = Globals.mc.player.containerMenu.containerId;
                                       RecipeDisplayId recipeDisplayId = recipeDisplayEntry.id();
                                       clientPacketListener.send(new ServerboundPlaceRecipePacket(n12, recipeDisplayId, true));
                                    });
                                    return;
                                 }
                              }
                           }

                           if (this.runnableQueue.isEmpty()) {
                              NonNullList nonNullList = extractRecipeLayout(craftingRecipe, abstractCraftingMenu.getGridWidth(), abstractCraftingMenu.getGridHeight()).getA();
                              CraftingContainer craftingContainer = null;
                              if (abstractCraftingMenu instanceof AbstractCraftingMenu) {
                                 craftingContainer = ((IMixinAbstractCraftingMenu)abstractCraftingMenu).getCraftSlots();
                              }

                              HashSet set = new HashSet();

                              for (int i = 0; i < nonNullList.size(); i++) {
                                 int n5;
                                 ItemStack stack3;
                                 if (!(stack3 = (ItemStack)nonNullList.get(i)).isEmpty()) {
                                    for (n5 = 0; n5 < craftingContainer.getItems().size(); n5++) {
                                       if (!set.contains(n5) && ItemStack.isSameItem(craftingContainer.getItem(n5), stack3)) {
                                          nonNullList.set(n5, ItemStack.EMPTY);
                                          set.add(n5);
                                          break;
                                       }
                                    }
                                 }
                              }

                              if (!nonNullList.stream().allMatch(x -> ((ItemStack)x).isEmpty())) {
                                 for (int j = 9; j < 45; j++) {
                                    ItemStack stack4 = Globals.mc.player.inventoryMenu.getSlot(j).getItem();

                                    for (int k = 0; k < nonNullList.size(); k++) {
                                       ItemStack stack5;
                                       if (!(stack5 = (ItemStack)nonNullList.get(k)).isEmpty() && ItemStack.isSameItem(stack4, stack5)) {
                                          nonNullList.set(k, ItemStack.EMPTY);
                                          byte b2;
                                          if (Globals.mc.screen instanceof CraftingScreen) {
                                             b2 = 1;
                                          } else {
                                             b2 = 0;
                                          }

                                          int n6 = j + b2;
                                          int n7 = k;
                                          this.runnableQueue.offer(() -> InventoryUtils.clickSlot(n6, false));
                                          this.runnableQueue.offer(() -> {
                                             boolean flag13 = true;
                                             InventoryUtils.clickSlot(n7 + 1, false);
                                          });
                                          break;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.runnableQueue.clear();
      }
   }

   private static ItemStack getRepresentativeStack(SlotDisplay slotDisplay) {
      if (slotDisplay instanceof ItemSlotDisplay) {
         return ((ItemSlotDisplay)slotDisplay).item().value().getDefaultInstance();
      } else if (slotDisplay instanceof ItemStackSlotDisplay) {
         return ((ItemStackSlotDisplay)slotDisplay).stack();
      } else if (slotDisplay instanceof TagSlotDisplay tagSlotDisplay) {
         return BuiltInRegistries.ITEM.get(tagSlotDisplay.tag()).get().stream().findFirst().get().value().getDefaultInstance();
      } else {
         if (slotDisplay instanceof Composite) {
            Iterator it = ((Composite)slotDisplay).contents().iterator();

            while (it.hasNext()) {
               ItemStack stack;
               if (!(stack = getRepresentativeStack((SlotDisplay)it.next())).isEmpty()) {
                  return stack;
               }
            }
         }

         return ItemStack.EMPTY;
      }
   }

   @Subscribe
   private void onPacketReceive(EventPacket$Receive receive) {
      Packet packet;
      if ((packet = receive.getPacket()) instanceof ClientboundContainerSetSlotPacket) {
         ClientboundContainerSetSlotPacket packet2 = (ClientboundContainerSetSlotPacket)packet;
         if ((Boolean)this.fastCraft.getValue() && this.runnableQueue.isEmpty()) {
            if (this.timer.ticksPassed(this.delay.getValue())) {
               if ((Boolean)this.autoCraft.getValue()) {
                  RecipeHolder recipeHolder = this.recipes.get(this.stringSetting.getValue());
                  AbstractContainerMenu abstractContainerMenu = Globals.mc.player.containerMenu;
                  if (Globals.mc.player.containerMenu instanceof AbstractCraftingMenu) {
                     AbstractCraftingMenu abstractCraftingMenu = (AbstractCraftingMenu)abstractContainerMenu;
                     if (recipeHolder != null) {
                        Iterator it = recipeHolder.value().display().iterator();

                        while (it.hasNext()) {
                           SlotDisplay slotDisplay;
                           boolean flag;
                           label65: {
                              if ((slotDisplay = ((RecipeDisplay)it.next()).result()) instanceof ItemSlotDisplay) {
                                 ItemSlotDisplay itemSlotDisplay = (ItemSlotDisplay)slotDisplay;
                                 if (abstractCraftingMenu.getResultSlot().getItem().is(itemSlotDisplay.item())) {
                                    flag = true;
                                    break label65;
                                 }
                              }

                              flag = false;
                           }

                           boolean flag2 = flag;
                           if (slotDisplay instanceof ItemStackSlotDisplay itemStackSlotDisplay && abstractCraftingMenu.getResultSlot().getItem().is(itemStackSlotDisplay.stack().getItem())) {
                              flag = true;
                           } else {
                              flag = false;
                           }

                           boolean flag3 = flag;
                           if (flag2 || flag3) {
                              return;
                           }
                        }
                     }
                  }
               }

               if (Globals.mc.screen instanceof InventoryScreen && (Boolean)this.inventory.getValue()
                  || Globals.mc.screen instanceof CraftingScreen && packet2.getSlot() == 0 && packet2.getItem().getItem() != Items.AIR) {
                  Globals.mc.gameMode.handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, 0, 0, ClickType.QUICK_MOVE, Globals.mc.player);
                  this.timer.reset();
               }
            }
         }
      }
   }

   public static Tuple<NonNullList<ItemStack>, ItemStack> extractRecipeLayout(Recipe<?> recipe, int n, int n2) {
      NonNullList nonNullList = NonNullList.withSize(n * n2, ItemStack.EMPTY);
      int n3 = 0;

      for (Iterator it = extractRecipeIngredients(recipe, n, n2).iterator(); it.hasNext(); ) {
         Optional opt;
         if ((opt = (Optional)it.next()).isPresent()) {
            nonNullList.set(n3, getRepresentativeStack(((Ingredient)opt.get()).display()));
         }

         n3++;
      }

      ItemStack stack = getRepresentativeStack(recipe.display().getFirst().result());
      return new Tuple<>(nonNullList, stack);
   }

   public ModuleCommand buildCommand() {
      return new ExtraCraftCommand(this, this);
   }

   private static boolean matchesSlotDisplay(ItemStack stack, SlotDisplay slotDisplay) {
      boolean flag = false;
      if (slotDisplay instanceof ItemSlotDisplay itemSlotDisplay) {
         return stack.is(itemSlotDisplay.item());
      } else if (slotDisplay instanceof ItemStackSlotDisplay itemStackSlotDisplay) {
         return ItemStack.matches(stack, itemStackSlotDisplay.stack());
      } else if (slotDisplay instanceof TagSlotDisplay tagSlotDisplay) {
         return stack.is(tagSlotDisplay.tag());
      } else {
         if (slotDisplay instanceof Composite) {
            for (SlotDisplay slotDisplay2 : ((Composite)slotDisplay).contents()) {
               if (matchesSlotDisplay(stack, slotDisplay2)) {
                  return true;
               }
            }
         }

         return flag;
      }
   }

   public ExtraCraft() {
      super("ExtraCraft", "Modifications to crafting", ModuleCategory.MISC);
      this.runnableQueue = new ConcurrentLinkedQueue<>();
      this.recipes = new HashMap<>();
      INSTANCE = this;
      this.recipes
         .put(
            "fd3fireworks",
            new RecipeHolder<>(
               ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath("rusherhack", "fd3fireworks")),
               new ShapelessRecipe(
                  "fd3fireworks",
                  CraftingBookCategory.MISC,
                  new ItemStack(Items.FIREWORK_ROCKET),
                  List.of(Ingredient.of(Items.PAPER), Ingredient.of(Items.GUNPOWDER), Ingredient.of(Items.GUNPOWDER), Ingredient.of(Items.GUNPOWDER))
               )
            )
         );
      new VanillaRecipeProvider(VanillaRegistries.createLookup(), new ExtraCraftRecipeOutput(this)).buildRecipes();
      Iterator it = this.recipes.keySet().iterator();

      for (Iterator it2 = it; it2.hasNext(); it2 = it) {
         String str = (String)it.next();
         this.stringSetting.addOptions(new String[]{str});
      }

      this.autoCraft.addSubSettings(new Setting[]{this.stringSetting});
      this.registerSettings(this.autoCraft, this.fastCraft, this.inventory, this.delay);
   }

   @Override
   public org.rusherhack.client.api.feature.command.ModuleCommand createCommand() { return this.buildCommand(); }
}
