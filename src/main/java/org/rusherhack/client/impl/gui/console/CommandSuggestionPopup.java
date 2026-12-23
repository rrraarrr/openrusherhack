package org.rusherhack.client.impl.gui.console;
import org.rusherhack.client.impl.manager.ClientCommandManager;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.joml.Matrix3x2fStack;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.render.IRenderable2D;
import org.rusherhack.client.api.render.IRenderer2D;
import org.rusherhack.client.api.render.RenderContext;
import org.rusherhack.client.api.render.font.IFontRenderer;
import org.rusherhack.client.api.utils.objects.Scrollbar;
import org.rusherhack.client.impl.render.CustomFontRenderer;
import org.rusherhack.core.animation.Animation;
import org.rusherhack.core.animation.Easing;
import org.rusherhack.core.command.AbstractCommand;
import org.rusherhack.core.command.CommandData;
import org.rusherhack.core.command.CommandData$ArgumentData;
import org.rusherhack.core.command.CommandData$MethodData;
import org.rusherhack.core.command.CommandUtils;
import org.rusherhack.core.command.argument.parser.IArg;
import org.rusherhack.core.command.exceptions.ArgumentException;
import org.rusherhack.core.command.exceptions.BadSyntaxException;
import org.rusherhack.core.command.exceptions.CommandException;
import org.rusherhack.core.command.processing.CommandProcessingSink;
import org.rusherhack.core.command.processing.CommandProcessingSink$MethodProcessor;
import org.rusherhack.core.interfaces.IClickable;
import org.rusherhack.core.interfaces.IScrollable;
import org.rusherhack.core.logging.Logger;

public final class CommandSuggestionPopup implements IRenderable2D, IClickable, IScrollable {
   private boolean invalidInput;
   private double y;
   private int tokenStartIndex;
   private final List<String> stringList = new CopyOnWriteArrayList<>();
   private Scrollbar scrollbar;
   private final ClientCommandManager clientCommandManager;
   private double renderX;
   private int selectedIndex;
   private int errorTokenIndex;
   private final List<String> stringList2 = new CopyOnWriteArrayList<>();
   private static final long i = 300L;

   public List<String> getSuggestions() {
      return !this.stringList2.isEmpty() ? this.stringList2 : this.stringList;
   }

   public String getSelectedSuggestion() {
      List list = this.getSuggestions();
      if (this.selectedIndex >= 0 && this.selectedIndex < list.size()) {
         String str = (String)list.get(this.selectedIndex);
         if (this.stringList2.isEmpty() && str.contains(" ")) {
            str = "\"" + str + "\"";
         }

         return str;
      } else {
         return "";
      }
   }

   public double getHeight(boolean flag) {
      double d = this.getSuggestions().size() * (this.getFontRenderer().getFontHeight() + 1.0) + 3.0;
      return flag ? d : Math.min(d, 100.0);
   }

   public void computeSuggestions(String str) {
      CommandProcessingSink sink = null;
      Object obj = null;
      if (!CommandSuggestionItem.suppressNext) {
         String str2 = this.clientCommandManager.getPrefix();
         this.stringList.clear();
         this.stringList2.clear();
         this.invalidInput = false;
         this.errorTokenIndex = -1;
         CommandData data = null;
         byte b = 0;
         boolean flag = true;
         if (str.startsWith(str2)) {
            String str3;
            String str4 = str3 = str.substring(str2.length());
            int n = str2.length();
            int n2;
            if (str4.isEmpty()) {
               n2 = b;
               this.stringList.add("help");
            } else {
               String[] strings;
               String str5 = (strings = CommandUtils.processArguments(str3, false).toArray(new String[0]))[0];
               if ((data = this.clientCommandManager.getCommandData(str5)) == null) {
                  int n3 = strings.length;
                  if (n3 == 1 && !str3.endsWith(" ")) {
                     ArrayList list = new ArrayList();
                     Iterator it = this.clientCommandManager.getFeatures().iterator();

                     while (it.hasNext()) {
                        String[] strings2;
                        int n4 = (strings2 = ((AbstractCommand)it.next()).getAliases()).length;

                        for (int j = 0; j < n4; j++) {
                           String str6;
                           if ((str6 = strings2[j]).toLowerCase().startsWith(str5.toLowerCase())) {
                              list.add(str6.toLowerCase());
                              break;
                           }
                        }
                     }

                     this.stringList.addAll(list);
                     n2 = b;
                  } else {
                     this.errorTokenIndex = 0;
                     n2 = b;
                  }
               } else {
                  int n5 = strings.length;
                  if (n5 == 1 && !str3.endsWith(" ")) {
                     byte b2;
                     n2 = b2 = 1;
                  } else {
                     int n6 = str5.length();
                     n += n6 + 1;
                     byte b3 = 1;
                     boolean flag2 = false;
                     boolean flag3 = false;
                     CommandData data2 = data;
                     int n7;
                     int n8 = n7 = 1;

                     label211:
                     while (true) {
                        n6 = strings.length;
                        if (str3.endsWith(" ")) {
                           b3 = 1;
                        } else {
                           b3 = 0;
                        }

                        if (n8 >= n6 + b3) {
                           break;
                        }

                        String str7 = n7 >= strings.length ? "" : strings[n7];
                        CommandData data3;
                        if ((data3 = data2.findSubCommand(str7)) == null) {
                           Iterator it2 = data2.getSubCommands().iterator();

                           while (true) {
                              if (!it2.hasNext()) {
                                 break label211;
                              }

                              String[] strings3;
                              int n9 = (strings3 = ((CommandData)it2.next()).getAliases()).length;

                              for (int k = 0; k < n9; k++) {
                                 String str8;
                                 if ((str8 = strings3[k]).toLowerCase().contains(str7.toLowerCase())) {
                                    this.stringList.add(str8.toLowerCase());
                                    flag2 = true;
                                    break;
                                 }
                              }
                           }
                        }

                        data2 = data3;
                        n6 = str7.length();
                        n += n6 + 1;
                        flag3 = true;
                        n8 = ++n7;
                     }

                     if (flag2) {
                        n2 = b;
                     } else {
                        label264: {

                           CommandProcessingSink sink2;
                           label187: {
                              try {
                                 CommandProcessingSink sink3 = sink2 = this.clientCommandManager.getCommandProcessor().processCommand(this.clientCommandManager, str3);
                                 sink3.finish(true);
                              } catch (Throwable e) {
                                 if (e instanceof BadSyntaxException badSyntax) {
                                    sink = sink2 = badSyntax.getContext();
                                    break label187;
                                 } else if (e instanceof ArgumentException argEx) {
                                    sink = sink2 = argEx.getContext();
                                    break label187;
                                 } else if (e instanceof CommandException) {
                                    n2 = b;
                                    break label264;
                                 } else {
                                    throw e;
                                 }
                              }

                              sink = sink2;
                           }

                           CommandProcessingSink$MethodProcessor methodProcessor;
                           CommandProcessingSink$MethodProcessor methodProcessor2 = methodProcessor = sink.getCurrentEntry();
                           if (obj == null) {
                              if (methodProcessor2 == null) {
                                 byte b4;
                                 n2 = b4 = 1;
                                 this.invalidInput = true;
                                 break label264;
                              }

                              methodProcessor2 = methodProcessor;
                           }

                           CommandData$MethodData methodData;
                           label176: {
                              label175: {
                                 methodData = methodProcessor2.getMethodData();
                                 boolean flag4 = flag3;
                                 if (obj == null) {
                                    if (!flag3) {
                                       break label175;
                                    }

                                    str4 = str3;
                                    if (obj != null) {
                                       break label176;
                                    }

                                    flag4 = str3.endsWith(" ");
                                 }

                                 if (!flag4) {
                                    n2 = n - 1;
                                    n6 = str3.length();
                                    if (obj != null) {
                                       break label264;
                                    }

                                    if (n2 >= n6) {
                                       n2 = 1;
                                       break label264;
                                    }
                                 }
                              }

                              str4 = str3.substring(n - 1);
                           }

                           String[] strings4 = CommandUtils.processArguments(str4, false).toArray(new String[0]);
                           List list2 = methodData.arguments();
                           int n10 = strings4.length;
                           int n11 = str3.endsWith(" ") ? 1 : 0;
                           if (obj == null) {
                              if (n11 != 0) {
                                 n11 = 1;
                              } else {
                                 n11 = 0;
                              }
                           }

                           int n12;
                           label159: {
                              label254: {
                                 int n13 = n12 = n10 + n11;
                                 n11 = list2.size();
                                 if (obj == null) {
                                    if (n13 > n11) {
                                       n2 = b;
                                       break label264;
                                    }

                                    if (obj != null) {
                                       break label254;
                                    }

                                    n13 = strings4.length;
                                    n11 = n12;
                                 }

                                 if (n13 < n11) {
                                    str4 = "";
                                    break label159;
                                 }

                              }

                              str4 = strings4[n12 - 1];
                           }

                           String str9 = str4;
                           CommandData$ArgumentData argumentData = (CommandData$ArgumentData)list2.get(n12 - 1);
                           int n14;
                           n2 = n14 = 0;

                           do {
                              if (n2 >= n12 - 1) {
                                 IArg arg;
                                 IArg arg2 = arg = this.clientCommandManager.getCommandProcessor().getArgumentParser(argumentData.type());
                                 if (obj == null) {
                                    if (arg2 == null) {
                                       n2 = b;
                                       break;
                                    }

                                    arg2 = arg;
                                 }

                                 List list3;
                                 boolean flag5 = (list3 = arg2.getSuggestions(sink2, argumentData, str9.replace("\"", ""))).isEmpty();
                                 if (obj == null) {
                                    if (flag5) {
                                       this.stringList2.add(argumentData.name());
                                       n2 = str9.isEmpty() ? 1 : 0;
                                       if (obj != null) {
                                          break;
                                       }

                                       if (n2 == 0) {
                                          n2 = b;
                                          this.invalidInput = true;
                                          break;
                                       }
                                    } else {
                                       this.stringList.addAll(list3);
                                    }
                                 }

                                 n2 = b;
                                 break;
                              }

                              n11 = strings4[n14].length();
                              n14++;
                              n += n11 + 1;
                              n2 = n14;
                           } while (obj == null);
                        }
                     }
                  }
               }
            }

            if (n2 != 0) {
               try {
                  CommandProcessingSink sink4 = this.clientCommandManager.getCommandProcessor().processCommand(this.clientCommandManager, str3);
                  throw new BadSyntaxException("dummy", sink4);
               } catch (CommandException e2) {
                  List list4 = CommandUtils.generateSyntaxList(data, true, true);
                  label119:
                  if (obj == null) {
                     if (flag) {
                        String str10 = str3;
                        boolean flag6 = list4.stream().anyMatch(a -> {
                           String str11 = (String)a;
                           String str12 = str10;
                           return str11.toLowerCase().startsWith(str12.toLowerCase());
                        });
                        if (obj != null) {
                           break label119;
                        }

                        if (flag6) {
                           list4.removeIf(a2 -> {
                              String str13 = (String)a2;
                              String str14 = str10;
                              if (!str13.toLowerCase().startsWith(str14.toLowerCase())) {
                                 return true;
                              } else {
                                 return false;
                              }
                           });
                        }
                     }

                     this.stringList2.addAll(list4);
                     n = str2.length();
                  }
               }
            }

            this.stringList.sort(String::compareTo);
            this.stringList2.sort(String::compareTo);
            int n15 = 5 >> 3;
            this.tokenStartIndex = n;
            this.selectedIndex = n15;
         }
      }
   }

   public boolean handleKeyPressed(EditBox editBox, int n, int n2, int n3) {
      if (this.hasSuggestions()) {
         switch (n) {
            case 258:
               if (!this.stringList2.isEmpty()) {
                  return true;
               }

               String str;
               String str2 = (str = editBox.getValue()).substring(0, this.tokenStartIndex) + this.getSelectedSuggestion();
               CommandSuggestionItem.suppressNext = true;
               if (str.equalsIgnoreCase(str2)) {
                  this.selectedIndex++;
                  String str3;
                  if (this.selectedIndex >= this.getSuggestions().size()) {
                     str3 = str;
                     this.selectedIndex = 0;
                     this.scrollbar.setScrollOffset(0.0);
                  } else {
                     this.scrollbar.scroll(this.getFontRenderer().getFontHeight() + 1.0);
                     str3 = str;
                  }

                  String str4 = str3.substring(0, this.tokenStartIndex) + this.getSelectedSuggestion();
                  editBox.setValue(str4);
                  return true;
               }

               editBox.setValue(str2);
               return true;
            case 264:
               this.selectedIndex++;
               if (this.selectedIndex >= this.getSuggestions().size()) {
                  this.selectedIndex = 0;
                  this.scrollbar.setScrollOffset(0.0);
               } else {
                  this.scrollbar.scroll(this.getFontRenderer().getFontHeight() + 1.0);
               }

               CommandSuggestionItem.suppressNext = true;
               String str5 = editBox.getValue().substring(0, this.tokenStartIndex) + this.getSelectedSuggestion();
               editBox.setValue(str5);
               return true;
            case 265:
               this.selectedIndex--;
               if (this.selectedIndex < 0) {
                  int size = this.getSuggestions().size();
                  this.selectedIndex = size - 1;
                  this.scrollbar.setScrollOffset(this.getHeight(true));
               } else {
                  this.scrollbar.scroll(-(this.getFontRenderer().getFontHeight() + 1.0));
               }

               CommandSuggestionItem.suppressNext = true;
               String str6 = editBox.getValue().substring(0, this.tokenStartIndex) + this.getSelectedSuggestion();
               editBox.setValue(str6);
               return true;
         }
      }

      if (n == 256 || n == 257 || n == 335) {
         this.stringList.clear();
         this.stringList2.clear();
      }

      this.selectedIndex = 0;
      return false;
   }

   @Override
   public IFontRenderer getFontRenderer() {
      return Globals.mc.screen instanceof ChatScreen ? CustomFontRenderer.ALT : IRenderable2D.super.getFontRenderer();
   }

   public void updateSuggestions(EditBox editBox) {
      Object obj = null;

      CommandSuggestionPopup commandSuggestionPopup;
      label49: {
         try {
            this.computeSuggestions(editBox.getValue());
         } catch (Throwable e) {
            Logger logger = RusherHackClient.logger;
            Object[] args = new Object[]{e.getMessage(), null};
            args[1] = e;
            logger.warn("Failed to update command suggestions: {0}", args);
            commandSuggestionPopup = this;
            break label49;
         }

         commandSuggestionPopup = this;
      }

      String str = commandSuggestionPopup.getSelectedSuggestion();
      String str2 = editBox.getValue();
      boolean flag = str.isEmpty();
      label44:
      if (obj == null) {
         if (!flag) {
            flag = str2.endsWith(str);
            if (obj != null) {
               break label44;
            }

            if (!flag) {
               flag = this.invalidInput;
               if (obj != null) {
                  break label44;
               }

               if (!this.invalidInput) {
                  try {
                     String str3 = str2.substring(this.tokenStartIndex);
                     String str4 = str.toLowerCase();
                     String str5 = str3.toLowerCase();
                     if (obj == null) {
                        if (!str4.startsWith(str5)) {
                           return;
                        }

                        str4 = str2.substring(0, this.tokenStartIndex);
                        str5 = str;
                     }

                     String str6 = str4 + str5;
                     editBox.setSuggestion(str6.substring(str2.length()));
                     return;
                  } catch (Throwable e2) {
                     Logger logger2 = RusherHackClient.logger;
                     Object[] args2 = new Object[]{e2.getMessage(), null};
                     args2[1] = e2;
                     logger2.warn("Failed to update textbox suggestion: {0}", args2);
                     return;
                  }
               }
            }
         }

         flag = str2.startsWith(this.clientCommandManager.getPrefix());
      }

      if (flag) {
         editBox.setSuggestion("");
      }
   }

   public CommandSuggestionPopup(ClientCommandManager clientCommandManager2) {
      this.tokenStartIndex = -1;
      this.selectedIndex = 0;
      this.scrollbar = new Scrollbar(new Animation(Easing.LINEAR, i).play());
      this.errorTokenIndex = -1;
      this.invalidInput = false;
      this.clientCommandManager = clientCommandManager2;
      RusherHackClient.eventBus.subscribe(new CommandSuggestionItem(this));
   }

   public double getWidth() {
      double d = 0.0;

      for (Iterator it = this.getSuggestions().iterator(); it.hasNext(); ) {
         String str = (String)it.next();
         d = Math.max(d, this.getFontRenderer().getStringWidth(str));
      }

      return d + 5.0;
   }

   public boolean hasSuggestions() {
      if (!this.getSuggestions().isEmpty()) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void render(RenderContext context, double d, double d2) {
      List list = this.getSuggestions();
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      double height = this.getHeight(true);
      double width = this.getWidth();
      double d3 = Math.min(height, 100.0);
      this.scrollbar.update();
      this.scrollbar.clamp(true, 0.0, height - d3);
      double d4 = this.scrollbar.getScrollOffset();
      renderer.drawRectangle(0.0, 0.0, width, d3, -805306368);
      renderer.scissorBox(0.0, 0.0, width, d3);
      int n;
      if (!this.stringList2.isEmpty()) {
         n = 1;
      } else {
         n = 0;
      }

      boolean flag = n != 0;
      double d5 = 2.0 - d4;

      int n2;
      for (n = n2 = 0; n < list.size(); n = n2) {
         if (!flag && n2 == this.selectedIndex) {
            n = 1;
         } else {
            n = 0;
         }

         boolean flag2 = n != 0;
         String str = (String)list.get(n2);
         font.drawString(str, 1.0, d5, flag2 ? -256 : -1);
         double d6 = font.getFontHeight();
         n2++;
         d5 += d6 + 1.0;
      }

      if (height > d3) {
         renderer.drawRectangle(width - 1.0, this.scrollbar.getRenderOffset(d3, height), 1.0, this.scrollbar.getRenderHeight(d3, height), Color.WHITE.getRGB());
      }

      renderer.popScissorBox();
   }

   @Override
   public boolean mouseClicked(double d, double d2, int n) {
      if (this.isHovered(d, d2)) {
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3) {
      if (this.isHovered(d, d2)) {
         this.scrollbar.scroll(-d3 * 20.0);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean isHovered(double d, double d2) {
      if (d >= this.renderX && d <= this.renderX + this.getWidth() && d2 >= this.y && d2 <= this.y + this.getHeight(false)) {
         return true;
      } else {
         return false;
      }
   }

   public void renderPart(GuiGraphics graphics, EditBox editBox) {
      Matrix3x2fStack pose = graphics.pose();
      List list = this.getSuggestions();
      IRenderer2D renderer = this.getRenderer();
      IFontRenderer font = this.getFontRenderer();
      if (this.errorTokenIndex != -1) {
         String[] strings = editBox.getValue().split(" ");
         int n = 0;
         double d = 0.0;

         for (int j = 0; j <= this.errorTokenIndex; j++) {
            String str = strings[j];
            if (j == this.errorTokenIndex) {
               d = font.getStringWidth(str);
            } else {
               int n2 = str.length();
               n += n2 + 1;
            }
         }

         int n3 = editBox.getScreenX(n);
         renderer.begin(graphics, font);
         renderer.drawRectangle(n3 - 1, editBox.getY(), d + 2.0, editBox.getHeight() - 2, Color.RED.getRGB());
         renderer.end();
      }

      if (!list.isEmpty() && this.tokenStartIndex != -1) {
         int n4 = editBox.getScreenX(this.tokenStartIndex);
         this.renderX = n4 - 1;
         this.y = editBox.getY() - this.getHeight(false) - 1.0;
         pose.pushMatrix();
         pose.translate((float)this.renderX, (float)this.y);
         renderer.begin(graphics, font);
         this.render(new RenderContext(graphics, 1.0F));
         renderer.end();
         pose.popMatrix();
      }
   }
}