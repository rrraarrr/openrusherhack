package org.rusherhack.client.impl.module.misc;
import org.rusherhack.client.impl.gui.tooltip.ExtraTooltipsBundlePreview;
import org.rusherhack.client.impl.gui.tooltip.ExtraTooltipsComponentBase;
import org.rusherhack.client.impl.gui.tooltip.ExtraTooltipsContainerComponent;
import org.rusherhack.client.impl.gui.tooltip.ExtraTooltipsEnderChestComponent;
import org.rusherhack.client.impl.gui.tooltip.ExtraTooltipsMapComponent;
import org.rusherhack.client.impl.gui.tooltip.ExtraTooltipsShulkerPreview;
import org.rusherhack.client.impl.util.ExtraTooltipsMapCache;
import org.rusherhack.client.impl.util.ExtraTooltipsShulkerCache;
import org.rusherhack.client.impl.util.enums.TooltipPosition;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DataResult.Success;
import java.awt.Color;
import java.io.File;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.WeakHashMap;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientBundleTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2ic;
import org.rusherhack.client.TooltipDataOutput;
import org.rusherhack.client.CryptoUtils;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.accessors.gui.IMixinAbstractContainerScreen;
import org.rusherhack.client.api.bind.key.KeyboardKey;
import org.rusherhack.client.api.config.Configuration;
import org.rusherhack.client.api.events.client.EventQuit;
import org.rusherhack.client.api.events.client.EventUpdate;
import org.rusherhack.client.api.events.client.input.EventMouse$Key;
import org.rusherhack.client.api.events.client.input.EventMouse$Move;
import org.rusherhack.client.api.events.client.screen.EventScreen$Change;
import org.rusherhack.client.api.events.network.EventPacket$Send;
import org.rusherhack.client.api.events.render.EventRenderScreen;
import org.rusherhack.client.api.events.world.EventEntity$Add;
import org.rusherhack.client.api.events.world.EventLoadWorld;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.client.api.setting.ColorSetting;
import org.rusherhack.client.api.utils.InputUtils;
import org.rusherhack.client.api.utils.ItemUtils;
import org.rusherhack.client.impl.events.game.EventItemTooltip;
import org.rusherhack.client.impl.events.game.render.EventRenderItemDecorations;
import org.rusherhack.client.impl.events.game.render.EventRenderTooltip;
import org.rusherhack.client.impl.events.game.render.EventRenderSlot;
import org.rusherhack.core.bind.key.IKey;
import org.rusherhack.core.event.stage.Stage;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.EnumSetting;
import org.rusherhack.core.setting.NumberSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.core.utils.Pair;

public final class ExtraTooltips extends ToggleableModule {
   public ItemStack itemStack;
   private final BooleanSetting componentData;
   public Slot slot;
   private final BooleanSetting size;
   public final NumberSetting<Float> scale;
   public final BooleanSetting enderChests;
   private final EnumSetting<TooltipPosition> positioning;
   public final BooleanSetting books;
   private final WeakHashMap<ItemStack, Pair<ItemStack, Boolean>> shulkerSummaryCache;
   private double lockedMouseY;
   private boolean openedEnderChest;
   public ItemStack itemStack2;
   public final ColorSetting color;
   public final BooleanSetting maps;
   private final BooleanSetting bees;
   public static final Identifier identifier = Identifier.withDefaultNamespace("textures/map/map_background_checkerboard.png");
   private final BooleanSetting locking;
   public boolean tooltipLocked;
   private final HashSet<ExtraTooltipsComponentBase> extraTooltipsComponentBaseSet;
   private double lockedMouseX;
   private final BooleanSetting all;
   public final BooleanSetting showRevertedIllegals;
   public final ColorSetting color2;
   public final BooleanSetting cache;
   public final BooleanSetting summary;
   public final ExtraTooltipsShulkerCache extraTooltipsShulkerCache;
   public final NumberSetting<Float> scale2;
   public final ColorSetting color3;
   public final BooleanSetting dynamicColor;
   public static final File file = RusherHackAPI.getPath().resolve("cache").resolve("extratooltips").resolve("maps").toFile();
   public static final File file2 = RusherHackAPI.getPath().resolve("cache").resolve("extratooltips").resolve("enderchests").toFile();
   private boolean mouseMovedInScreen;
   public final NumberSetting<Float> scale3;
   private boolean cancelBundleRelease;
   public final BooleanSetting bundles;
   private final BindSetting bind;
   public final BooleanSetting slot2;
   public final HashMap<String, ExtraTooltipsMapCache> hashMap;
   public static ExtraTooltips INSTANCE;
   public final BooleanSetting shulkers;
   private boolean pendingEnderChestLoad;

   @Subscribe(stage = Stage.PRE)
   private void onMouseKey(EventMouse$Key key) {
      if (this.cancelBundleRelease) {
         if (key.getAction() == 0) {
            key.setCancelled(true);
         }

         this.cancelBundleRelease = false;
      } else if ((Boolean)this.bundles.getValue() && this.itemStack != null) {
         Screen screen = Globals.mc.screen;
         if (Globals.mc.screen instanceof AbstractContainerScreen) {
            var val = (AbstractContainerScreen & IMixinAbstractContainerScreen)screen;
            int action = key.getAction();
            if (action == 1 && val.getHoveredSlot().getItem().is(Items.BUNDLE)) {
               key.setCancelled(true);
               int n = val.getHoveredSlot().index;
               Globals.mc.gameMode.handleInventoryMouseClick(Globals.mc.player.containerMenu.containerId, n, 1, ClickType.PICKUP, Globals.mc.player);
               this.cancelBundleRelease = true;
            }
         }
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onRenderItemDecorations(EventRenderItemDecorations event) {
      GuiGraphics graphics = event.getGuiGraphics();
      ItemStack stack = event.getItemStack();
      if ((Boolean)this.shulkers.getValue() && (Boolean)this.summary.getValue() && Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
         this.renderShulkerSummary(stack, graphics, event.getX(), event.getY());
      }
   }

   private void renderPart(GuiGraphics graphics, ItemStack stack, double d, double d2, double d3, double d4) {
      Matrix3x2fStack pose = graphics.pose();
      Iterator it = this.extraTooltipsComponentBaseSet.iterator();

      while (it.hasNext()) {
         ExtraTooltipsComponentBase extraTooltipsComponentBase;
         if ((extraTooltipsComponentBase = (ExtraTooltipsComponentBase)it.next()).matchesAndSelect(stack)) {
            pose.pushMatrix();
            extraTooltipsComponentBase.renderTooltipContent(graphics, pose, d, d2 - extraTooltipsComponentBase.getHeight(Globals.mc.font), d3, d4);
            pose.popMatrix();
            return;
         }
      }
   }

   @Subscribe(stage = Stage.PRE)
   private void onUpdate(EventUpdate event) {
      if (Globals.mc.screen == null) {
         this.slot = null;
         this.lockedMouseX = 0.0;
         this.lockedMouseY = 0.0;
         this.mouseMovedInScreen = false;
      }

      if (this.pendingEnderChestLoad && Globals.mc.player != null) {
         this.pendingEnderChestLoad = false;
         String str = (Globals.mc.getCurrentServer() == null ? "singleplayer" : Globals.mc.getCurrentServer().ip).replace(":", "_");
         this.openedEnderChest = false;
         if (!new File(file2, str + "__" + Globals.mc.player.getUUID() + ".json").exists()) {
            return;
         }

         this.extraTooltipsShulkerCache.load();
      }
   }

   @Subscribe
   private void onMouseMove(EventMouse$Move move) {
      if (Globals.mc.screen != null) {
         this.mouseMovedInScreen = true;
      }
   }

   public void renderShulkerSummary(ItemStack stack, GuiGraphics graphics, int n, int n2) {
      if ((Boolean)this.shulkers.getValue() && (Boolean)this.summary.getValue()) {
         List list = ItemUtils.getContainerItemsFromStack(stack);
         Pair pair;
         if ((pair = this.shulkerSummaryCache.get(stack)) == null) {
            ItemStack stack2 = null;
            HashMap map = new HashMap();
            Iterator it = list.iterator();

            label46:
            while (true) {
               for (Iterator it2 = it; it2.hasNext(); it2 = it) {
                  ItemStack stack3;
                  if (!(stack3 = (ItemStack)it.next()).isEmpty()) {
                     Item item;
                     Item item2 = item = stack3.getItem();
                     int n3 = (Integer)map.getOrDefault(item, 0);
                     map.put(item2, n3 + 1);
                     if (stack2 == null || (Integer)map.get(item) > (Integer)map.get(stack2.getItem())) {
                        stack2 = stack3;
                     }
                     continue label46;
                  }
               }

               if (stack2 != null) {
                  WeakHashMap map2 = this.shulkerSummaryCache;
                  pair = (Pair)map2.put(stack, new Pair(stack2, map.size() > 1));
               }
               break;
            }
         }

         if (pair != null) {
            Matrix3x2fStack pose = graphics.pose();
            pose.pushMatrix();
            pose.translate(n, n2);
            pose.pushMatrix();
            pose.scale(0.7F, 0.7F);
            graphics.renderItem((ItemStack)pair.getA(), 4, 4);
            pose.popMatrix();
            if ((Boolean)pair.getB()) {
               pose.translate(0.0F, 0.0F);
               graphics.drawString(Globals.mc.font, "+", 12, 0, Color.WHITE.getRGB());
            }

            pose.popMatrix();
         }
      }
   }

   @Subscribe(stage = Stage.ALL)
   private void onRenderSlot(EventRenderSlot event) {
      GuiGraphics graphics = event.getGuiGraphics();
      Slot slot3;
      ItemStack stack = (slot3 = event.getSlot()).getItem();
      if (event.getStage().equals(Stage.PRE) && (Boolean)this.maps.getValue() && (Boolean)this.slot2.getValue() && stack.is(Items.FILLED_MAP)) {
         if (this.renderMapSlotPreview(graphics, stack, slot3.x, slot3.y)) {
            event.setCancelled(true);
         }
      } else {
         if (event.getStage().equals(Stage.POST)
            && (Boolean)this.shulkers.getValue()
            && (Boolean)this.summary.getValue()
            && Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock) {
            this.renderShulkerSummary(stack, graphics, slot3.x, slot3.y);
         }
      }
   }

   public NonNullList<ItemStack> getCachedEnderChestItems() {
      return Globals.mc.player != null && Globals.mc.level != null ? this.extraTooltipsShulkerCache.load() : null;
   }

   @Subscribe(stage = Stage.PRE)
   private void onRenderTooltip(EventRenderTooltip event) {
      byte b = 29;
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen instanceof AbstractContainerScreen) {
         AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)screen;
         if (!this.mouseMovedInScreen) {
            event.setCancelled(true);
         } else {
            List list;
            ExtraTooltips extraTooltips;
            label106: {
               list = event.getClientTooltipComponentList();
               label105:
               if ((Boolean)this.bundles.getValue()) {
                  try {
                     list.removeIf(a -> a instanceof ClientBundleTooltip);
                  } catch (Exception e) {
                     break label105;
                  }

                  extraTooltips = this;
                  break label106;
               }

               extraTooltips = this;
            }

            if (!extraTooltips.positioning.getValue().equals(TooltipPosition.ABOVE)) {
               ItemStack stack;
               ItemStack stack2 = null;
               label98: {
                  label97: {
                     label96: {
                        IMixinAbstractContainerScreen abstractContainerScreen2 = (IMixinAbstractContainerScreen)abstractContainerScreen;
                        stack = null;
                        boolean flag = this.tooltipLocked;
                        if (b != 0) {
                           if (this.tooltipLocked) {
                              stack2 = this.itemStack2;
                              if (b == 0) {
                                 break label97;
                              }

                              if (this.itemStack2 != null) {
                                 stack2 = this.itemStack2;
                                 break label97;
                              }
                              break label96;
                           }

                           flag = abstractContainerScreen.getMenu().getCarried().isEmpty();
                        }

                        label87:
                        if (flag) {
                           Slot slot3 = abstractContainerScreen2.getHoveredSlot();
                           if (b != 0) {
                              if (slot3 == null) {
                                 break label87;
                              }

                              slot3 = abstractContainerScreen2.getHoveredSlot();
                           }

                           if (b != 0) {
                              if (!slot3.hasItem()) {
                                 break label87;
                              }

                              slot3 = abstractContainerScreen2.getHoveredSlot();
                           }

                           stack = slot3.getItem();
                        }
                     }

                     stack2 = stack;
                     break label98;
                  }

                  stack = stack2;
               }

               if (stack2 != null) {
                  List list2 = list;
                  Iterator it = this.extraTooltipsComponentBaseSet.iterator();

                  while (it.hasNext()) {
                     ExtraTooltipsComponentBase extraTooltipsComponentBase;
                     boolean flag2 = (extraTooltipsComponentBase = (ExtraTooltipsComponentBase)it.next()).matchesAndSelect(stack);

                     while (flag2) {
                        flag2 = this.positioning.getValue().equals(TooltipPosition.TOP);
                        if (b != 0) {
                           if (b != 0) {
                              if (flag2) {
                                 byte b2;
                                 ExtraTooltipsComponentBase extraTooltipsComponentBase2;
                                 label62: {
                                    b2 = (byte)(list2.isEmpty() ? 1 : 0);
                                    if (b != 0) {
                                       if (b2 != 0) {
                                          b2 = 0;
                                          extraTooltipsComponentBase2 = extraTooltipsComponentBase;
                                          break label62;
                                       }

                                       b2 = 1;
                                    }

                                    extraTooltipsComponentBase2 = extraTooltipsComponentBase;
                                 }

                                 list2.add(b2, extraTooltipsComponentBase2);
                                 return;
                              }

                              list2.add(extraTooltipsComponentBase);
                           }

                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe(stage = Stage.POST)
   private void onRenderTooltip2(EventRenderTooltip event) {
      Screen screen = Globals.mc.screen;
      if (Globals.mc.screen instanceof AbstractContainerScreen) {
         AbstractContainerScreen abstractContainerScreen = (AbstractContainerScreen)screen;
         if (this.positioning.getValue().equals(TooltipPosition.ABOVE)) {
            ItemStack stack;
            int n;
            int n2;
            ItemStack stack2;
            label29: {
               IMixinAbstractContainerScreen abstractContainerScreen2 = (IMixinAbstractContainerScreen)abstractContainerScreen;
               float mouseX = event.getMouseX();
               float mouseY = event.getMouseY();
               Vector2ic vector2ic = event.getClientTooltipPositioner().positionTooltip(event.getGuiGraphics().guiWidth(), event.getGuiGraphics().guiHeight(), (int)mouseX, (int)mouseY, 0, 0);
               n = vector2ic.x() - 4;
               n2 = vector2ic.y() - 4;
               stack = null;
               if (this.tooltipLocked) {
                  if (this.itemStack2 != null) {
                     stack2 = stack = this.itemStack2;
                     break label29;
                  }
               } else if (abstractContainerScreen.getMenu().getCarried().isEmpty() && abstractContainerScreen2.getHoveredSlot() != null && abstractContainerScreen2.getHoveredSlot().hasItem()) {
                  stack = abstractContainerScreen2.getHoveredSlot().getItem();
               }

               stack2 = stack;
            }

            if (stack2 != null) {
               this.renderPart(event.getGuiGraphics(), stack, n, n2, InputUtils.getMouseX(), InputUtils.getMouseY());
            }
         }
      }
   }

   @Subscribe
   private void onItemTooltip(EventItemTooltip event) {
      List list = event.getComponentList();
      ItemStack stack = event.getItemStack();
      byte b = 29;
      Iterator it;
      if ((Boolean)this.componentData.getValue()) {
         for (it = stack.getComponents().iterator(); it.hasNext(); ) {
            TypedDataComponent typedDataComponent = (TypedDataComponent)it.next();
            MutableComponent component = Component.literal(Util.getRegisteredName(BuiltInRegistries.DATA_COMPONENT_TYPE, typedDataComponent.type()));
            String str = typedDataComponent.value().toString();
            component.append(": " + str);
            list.add(component);
         }
      }

      if ((Boolean)this.bees.getValue()) {
         if (stack.has(DataComponents.BEES)) {
            list.add(Component.literal("Bees: " + stack.get(DataComponents.BEES).bees().size()));
         }

         BlockItemStateProperties blockItemStateProperties;
         if (stack.has(DataComponents.BLOCK_STATE) && (blockItemStateProperties = stack.get(DataComponents.BLOCK_STATE)).get(BeehiveBlock.HONEY_LEVEL) != null) {
            int n = blockItemStateProperties.get(BeehiveBlock.HONEY_LEVEL);
            list.add(Component.literal("Bees: " + n));
         }
      }

      if ((Boolean)this.size.getValue()) {
         try {
            DataResult dataResult;
            if ((dataResult = ItemStack.CODEC.encodeStart(Globals.mc.player.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack)) instanceof Success) {
               Success success;
               ((Tag)(success = (Success)dataResult).value()).write(TooltipDataOutput.tooltipDataOutput);
               int n2 = TooltipDataOutput.tooltipDataOutput.getByteCount();
               list.add(Component.literal("Size: " + n2 + " bytes"));
            } else {
               list.add(Component.literal("Size: Error"));
            }
         } catch (Exception e) {
            list.add(Component.literal("Size: Error"));
         }

         TooltipDataOutput.tooltipDataOutput.reset();
      }

      boolean flag = (Boolean)this.shulkers.getValue();
      if (b != 0) {
         if (!flag) {
            return;
         }

         flag = Block.byItem(stack.getItem()) instanceof ShulkerBoxBlock;
      }

      if (b != 0 && flag) {
         list.removeIf(
            a -> {
               Component component2 = (Component)a;
               ComponentContents componentContents2;
               if ((
                     !((componentContents2 = component2.getContents()) instanceof TranslatableContents)
                        || !((TranslatableContents)componentContents2).getKey().equalsIgnoreCase("item.container.item_count")
                  )
                  && !component2.getString().matches("^.*\\sx\\d+$")) {
                  return false;
               }

               return true;
            }
         );
         list.removeIf(
            a2 -> {
               Component component3 = (Component)a2;
               TranslatableContents translatableContents;
               ComponentContents componentContents;
               if (!((componentContents = component3.getContents()) instanceof TranslatableContents)
                  || !(translatableContents = (TranslatableContents)componentContents).getKey().equalsIgnoreCase("container.shulkerBox.more")
                     && !translatableContents.getKey().equalsIgnoreCase("item.container.more_items")) {
                  return false;
               }

               return true;
            }
         );
      }
   }

   public boolean renderMapSlotPreview(GuiGraphics graphics, ItemStack stack, double d, double d2) {
      if (!stack.is(Items.FILLED_MAP)) {
         return false;
      }

      String name = stack.getHoverName().getString();
      if (stack.has(DataComponents.CUSTOM_NAME)) {
         this.hashMap.putIfAbsent(name, new ExtraTooltipsMapCache(this, stack));
      }

      ExtraTooltipsMapCache extraTooltipsMapCache;
      if (!(extraTooltipsMapCache = this.hashMap.getOrDefault(name, new ExtraTooltipsMapCache(this, stack))).hasTexture(this.hashMap.containsKey(name))) {
         return false;
      }

      Matrix3x2fStack pose = graphics.pose();
      pose.pushMatrix();
      pose.translate((float)(d - 1.0), (float)(d2 - 1.0));
      graphics.blit(RenderPipelines.GUI_TEXTURED, identifier, 0, 0, 10.0F, 10.0F, 18, 18, 18, 18, 128, 128);
      pose.translate(0.0F, 0.0F);
      pose.pushMatrix();
      pose.scale(0.14F, 0.14F);
      extraTooltipsMapCache.renderPart(graphics, 0.0, 0.0);
      pose.popMatrix();
      int count = stack.getCount();
      int n = 1;
      if (count > 1) {
         String str = String.valueOf(stack.getCount());
         Font font = Globals.mc.font;
         n = 18 - Globals.mc.font.width(str);
         Objects.requireNonNull(Globals.mc.font);
         graphics.drawString(font, str, n, 19 - 9, Color.WHITE.getRGB());
      }

      pose.popMatrix();
      return true;
   }

   @Subscribe
   private void onLoadWorld(EventLoadWorld event) {
      this.pendingEnderChestLoad = true;
   }

   @Subscribe
   private void onQuit(EventQuit event) {
      if (Globals.mc.level != null) {
         this.shulkerSummaryCache.clear();
         this.hashMap.values().removeIf(a -> {
            a.saveToCache();
            a.close();
            return true;
         });
      }
   }

   @Subscribe
   private void onScreenChange(EventScreen$Change change) {
      Screen screen;
      if ((screen = change.getFrom()) instanceof ContainerScreen) {
         ContainerScreen containerScreen;
         ChestMenu chestMenu;
         if ((chestMenu = (containerScreen = (ContainerScreen)screen).getMenu()).getType().equals(MenuType.GENERIC_9x3)) {
            if (this.openedEnderChest) {
               this.openedEnderChest = false;

               try {
                  for (int i = 0; i < chestMenu.getContainer().getContainerSize(); ) {
                     ItemStack stack = chestMenu.getContainer().getItem(i);
                     this.extraTooltipsShulkerCache.items.set(i++, stack);
                  }

                  this.extraTooltipsShulkerCache.save();
               } catch (Throwable e) {
                  ILogger logger = this.getLogger();
                  logger.warn("Failed to save enderchest cache", new Object[]{e});
               }
            }
         }
      }
   }

   @Subscribe
   private void onEntityAdd(EventEntity$Add add) {
      Entity entity;
      if ((entity = add.getEntity()) instanceof ItemFrame) {
         ItemFrame itemFrame = (ItemFrame)entity;
         if ((Boolean)this.cache.getValue()) {
            CryptoUtils.scheduledThreadPoolExecutor.schedule(() -> {
               if (itemFrame.getItem().is(Items.FILLED_MAP) && itemFrame.getItem().has(DataComponents.CUSTOM_NAME)) {
                  RusherHackAPI.schedule(() -> this.hashMap.putIfAbsent(itemFrame.getItem().getHoverName().getString(), new ExtraTooltipsMapCache(this, itemFrame.getItem())));
               }
            }, 3L, TimeUnit.SECONDS);
            return;
         }
      }
   }

   public ExtraTooltips() {
      super("ExtraTooltips", "Adds better item tooltips to the game", ModuleCategory.MISC);
      byte b;
      File file3;
      File file4;
      label44: {
         this.positioning = new EnumSetting<>("Positioning", "Where the tooltip should be rendered", TooltipPosition.ABOVE);
         this.locking = new BooleanSetting("Locking", "Lock the tooltip in place while holding a key so that you can hover over it", true);
         this.all = new BooleanSetting("All", "Lock all tooltips, even those without extra components", false);
         this.bind = new BindSetting("Bind", new KeyboardKey(340));
         this.maps = new BooleanSetting("Maps", true);
         this.slot2 = new BooleanSetting("Slot", "Render map preview in the slot of the item", true);
         this.cache = new BooleanSetting("Cache", "Save map images to a file", false);
         this.scale = new NumberSetting<>("Scale", 1.0F, 0.0F, 2.0F).incremental(0.1);
         this.shulkers = new BooleanSetting("Shulkers", true);
         this.summary = new BooleanSetting("Summary", false);
         this.scale2 = new NumberSetting<>("Scale", 1.0F, 0.0F, 2.0F).incremental(0.1);
         this.dynamicColor = new BooleanSetting("DynamicColor", false);
         this.color = new ColorSetting("Color", Color.WHITE).setAlphaAllowed(false);
         this.showRevertedIllegals = new BooleanSetting("ShowRevertedIllegals", false);
         this.enderChests = new BooleanSetting("EnderChests", true);
         this.color2 = new ColorSetting("Color", Color.WHITE).setAlphaAllowed(false);
         this.bundles = new BooleanSetting("Bundles", true);
         this.color3 = new ColorSetting("Color", Color.WHITE).setAlphaAllowed(false);
         this.books = new BooleanSetting("Books", false);
         this.scale3 = new NumberSetting<>("Scale", 1.0F, 0.1F, 2.0F).incremental(0.1);
         this.bees = new BooleanSetting("Bees", false);
         this.componentData = new BooleanSetting("ComponentData", false);
         this.size = new BooleanSetting("Size", false);
         this.extraTooltipsComponentBaseSet = new HashSet<>();
         this.pendingEnderChestLoad = false;
         this.mouseMovedInScreen = false;
         this.tooltipLocked = false;
         this.itemStack2 = null;
         this.itemStack = null;
         this.cancelBundleRelease = false;
         this.slot = null;
         this.lockedMouseX = 0.0;
         this.lockedMouseY = 0.0;
         this.shulkerSummaryCache = new WeakHashMap<>();
         this.extraTooltipsShulkerCache = new ExtraTooltipsShulkerCache(this);
         this.openedEnderChest = false;
         this.hashMap = new HashMap<>();
         INSTANCE = this;
         this.maps.addSubSettings(this.slot2, this.cache, this.scale);
         this.enderChests.addSubSettings(new Setting[]{this.color2});
         this.locking.addSubSettings(this.all, this.bind);
         b = 29;
         this.shulkers.addSubSettings(this.summary, this.scale2, this.dynamicColor, this.color, this.showRevertedIllegals);
         this.books.addSubSettings(new Setting[]{this.scale3});
         this.bundles.addSubSettings(new Setting[]{this.color3});
         this.registerSettings(this.positioning, this.locking, this.maps, this.shulkers, this.enderChests, this.bundles, this.books, this.bees, this.componentData, this.size);
         file2.mkdirs();
         file.mkdirs();
         File file5 = Configuration.CONFIG_DIRECTORY.resolve("extratooltips").resolve("enderchests").toFile();
         file3 = Configuration.CONFIG_DIRECTORY.resolve("extratooltips").resolve("maps").toFile();
         label43:
         if (file5.exists() && file5.isDirectory()) {
            try {
               Path path = file5.toPath();
               Path path2 = file2.toPath();
               Files.move(path, path2, new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
            } catch (Throwable e) {
               ILogger logger = this.getLogger();
               logger.warn("Failed to move old enderchest cache directory", new Object[]{e});
               break label43;
            }

            file4 = file3;
            break label44;
         }

         file4 = file3;
      }

      label36: {
         label47: {
            boolean flag = file4.exists();
            if (b != 0) {
               if (!flag) {
                  break label36;
               }

               file4 = file3;
               if (b == 0) {
                  break label47;
               }

               flag = file3.isDirectory();
            }

            if (!flag) {
               break label36;
            }

            try {
               file4 = file3;
            } catch (Throwable e2) {
               ILogger logger2 = this.getLogger();
               logger2.warn("Failed to move old map cache directory", new Object[]{e2});
               break label36;
            }
         }

         try {
            Path path3 = file4.toPath();
            Path path4 = file.toPath();
            Files.move(path3, path4, new CopyOption[]{StandardCopyOption.REPLACE_EXISTING});
         } catch (Throwable e3) {
            ILogger logger3 = this.getLogger();
            logger3.warn("Failed to move old map cache directory", new Object[]{e3});
         }
      }

      CryptoUtils.scheduledThreadPoolExecutor.scheduleAtFixedRate(() -> {
         if (Globals.mc.level != null) {
            this.hashMap.values().removeIf(a -> {
               if (System.currentTimeMillis() - a.lastRenderTime > TimeUnit.MINUTES.toMillis(3L)) {
                  a.saveToCache();
                  a.close();
                  return true;
               } else {
                  return false;
               }
            });
         }
      }, 1L, 1L, TimeUnit.MINUTES);
      this.extraTooltipsComponentBaseSet.add(new ExtraTooltipsContainerComponent(this));
      this.extraTooltipsComponentBaseSet.add(new ExtraTooltipsBundlePreview(this));
      this.extraTooltipsComponentBaseSet.add(new ExtraTooltipsMapComponent(this));
      this.extraTooltipsComponentBaseSet.add(new ExtraTooltipsEnderChestComponent(this));
      this.extraTooltipsComponentBaseSet.add(new ExtraTooltipsShulkerPreview(this));
   }

   @Subscribe(stage = Stage.PRE)
   private void onRenderScreen(EventRenderScreen event) {
      this.itemStack = null;
      Screen screen;
      if (!((screen = event.getScreen()) instanceof AbstractContainerScreen)) {
         this.slot = null;
         this.lockedMouseX = 0.0;
         this.lockedMouseY = 0.0;
      } else {
         AbstractContainerScreen abstractContainerScreen;
         IMixinAbstractContainerScreen abstractContainerScreen2 = (IMixinAbstractContainerScreen)(abstractContainerScreen = (AbstractContainerScreen)screen);
         if ((Boolean)this.locking.getValue()
            && ((IKey)this.bind.getValue()).isKeyDown()
            && abstractContainerScreen.getMenu().getCarried().isEmpty()
            && (this.slot == null || this.slot.hasItem())) {
            if (this.slot != null) {
               event.setMouseX((int)this.lockedMouseX);
               event.setMouseY((int)this.lockedMouseY);
            } else if (abstractContainerScreen2.getHoveredSlot() != null && abstractContainerScreen2.getHoveredSlot().hasItem()) {
               if (!(Boolean)this.all.getValue()) {
                  boolean flag = false;
                  Iterator it = this.extraTooltipsComponentBaseSet.iterator();

                  while (it.hasNext()) {
                     if (((ExtraTooltipsComponentBase)it.next()).getPredicate().test(abstractContainerScreen2.getHoveredSlot().getItem())) {
                        flag = true;
                     }
                  }

                  if (!flag) {
                     return;
                  }
               }

               this.slot = abstractContainerScreen2.getHoveredSlot();
               this.lockedMouseX = event.getMouseX();
               this.lockedMouseY = event.getMouseY();
            }
         } else {
            this.slot = null;
            this.lockedMouseX = 0.0;
            this.lockedMouseY = 0.0;
         }
      }
   }

   @Subscribe
   private void onPacketSend(EventPacket$Send send) {
      Packet packet;
      if ((packet = send.getPacket()) instanceof ServerboundUseItemOnPacket) {
         ServerboundUseItemOnPacket packet2;
         if ((packet2 = (ServerboundUseItemOnPacket)packet).getHand() == InteractionHand.MAIN_HAND) {
            BlockHitResult hit;
            if ((hit = packet2.getHitResult()).getType() == Type.BLOCK) {
               BlockPos pos = hit.getBlockPos();
               if (Globals.mc.level.getBlockState(pos).getBlock() instanceof EnderChestBlock) {
                  this.openedEnderChest = true;
               }
            }
         }
      }
   }

   public void renderPart2(GuiGraphics graphics, ItemStack stack, int n, int n2) {
      List list = Screen.getTooltipFromItem(Globals.mc, stack)
         .stream()
         .map(Component::getVisualOrderText)
         .map(ClientTooltipComponent::create)
         .collect(Util.toMutableList());
      stack.getTooltipImage().ifPresent(a -> {
         TooltipComponent tooltipComponent = a;
         byte b;
         TooltipComponent tooltipComponent2;
         if (list.isEmpty()) {
            b = 0;
            tooltipComponent2 = tooltipComponent;
         } else {
            b = 1;
            tooltipComponent2 = tooltipComponent;
         }

         list.add(b, ClientTooltipComponent.create(tooltipComponent2));
      });
      graphics.renderTooltip(Globals.mc.font, list, n, n2, DefaultTooltipPositioner.INSTANCE, stack.get(DataComponents.TOOLTIP_STYLE));
   }
}