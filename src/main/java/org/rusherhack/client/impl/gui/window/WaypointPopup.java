package org.rusherhack.client.impl.gui.window;
import org.rusherhack.client.impl.manager.ServerState;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.rusherhack.client.RusherHackClient;
import org.rusherhack.client.api.Globals;
import org.rusherhack.client.api.feature.window.PopupWindow;
import org.rusherhack.client.api.feature.window.Window;
import org.rusherhack.client.api.system.waypoint.Waypoint;
import org.rusherhack.client.api.ui.window.content.ComboContent;
import org.rusherhack.client.api.ui.window.content.PaddingContent;
import org.rusherhack.client.api.ui.window.content.component.ButtonComponent;
import org.rusherhack.client.api.ui.window.content.component.ComboBoxComponent;
import org.rusherhack.client.api.ui.window.content.component.TextComponent;
import org.rusherhack.client.api.ui.window.content.component.TextFieldComponent;
import org.rusherhack.client.api.utils.objects.Dimension;
import org.rusherhack.core.utils.MathUtils;

public final class WaypointPopup extends PopupWindow {
   public WaypointPopup(Window window, @Nullable Waypoint waypoint) {
      super(waypoint != null ? "Edit " + waypoint.getName() : "New Waypoint", window, 150.0, 120.0);
      ComboContent comboContent = new ComboContent(this);
      TextFieldComponent textFieldComponent = new TextFieldComponent(this, 100.0);
      comboContent.addContent(new TextComponent(this, "Name: "));
      comboContent.addContent(textFieldComponent);
      this.addContent(comboContent);
      ComboContent comboContent2 = new ComboContent(this);
      TextFieldComponent textFieldComponent2;
      TextFieldComponent textFieldComponent3 = textFieldComponent2 = new TextFieldComponent(this, 100.0);
      comboContent2.addContent(new TextComponent(this, "Server: "));
      comboContent2.addContent(textFieldComponent3);
      this.addContent(comboContent2);
      Predicate<Character> predicate = a -> {
         if (!Character.isDigit(a) && a != '.' && a != '-') {
            return false;
         } else {
            boolean flag = true;
            return true;
         }
      };
      ComboContent comboContent3 = new ComboContent(this);
      TextFieldComponent textFieldComponent4 = new TextFieldComponent(this, 100.0);
      textFieldComponent4.setCharacterFilter(predicate);
      comboContent3.addContent(new TextComponent(this, "X: "));
      comboContent3.addContent(textFieldComponent4);
      this.addContent(comboContent3);
      ComboContent comboContent4 = new ComboContent(this);
      TextFieldComponent textFieldComponent5;
      (textFieldComponent5 = new TextFieldComponent(this, 100.0)).setCharacterFilter(predicate);
      comboContent4.addContent(new TextComponent(this, "Y: "));
      comboContent4.addContent(textFieldComponent5);
      this.addContent(comboContent4);
      ComboContent comboContent5 = new ComboContent(this);
      TextFieldComponent textFieldComponent6;
      (textFieldComponent6 = new TextFieldComponent(this, 100.0)).setCharacterFilter(predicate);
      comboContent5.addContent(new TextComponent(this, "Z: "));
      comboContent5.addContent(textFieldComponent6);
      this.addContent(comboContent5);
      ComboContent comboContent6 = new ComboContent(this);
      String[] strings = new String[]{"Overworld", null, null};
      strings[1] = "Nether";
      strings[2] = "End";
      ComboBoxComponent comboBoxComponent = new ComboBoxComponent(this, strings);
      comboContent6.addContent(new TextComponent(this, "Dimension: "));
      comboContent6.addContent(comboBoxComponent);
      this.addContent(comboContent6);
      this.addContent(new PaddingContent(this, 5.0, 8.0));
      if (waypoint != null) {
         Vec3 vec = waypoint.getPos();
         textFieldComponent.setValue(waypoint.getName());
         textFieldComponent2.setValue(waypoint.getServer());
         textFieldComponent4.setValue(String.valueOf(MathUtils.round(vec.x, 2)));
         textFieldComponent5.setValue(String.valueOf(MathUtils.round(vec.y, 2)));
         textFieldComponent6.setValue(String.valueOf(MathUtils.round(vec.z, 2)));
         comboBoxComponent.setSelected(waypoint.getDimension().name());
         ButtonComponent buttonComponent = new ButtonComponent(this, "Confirm Edit", () -> {
            if (!textFieldComponent.getValue().isBlank() && !textFieldComponent2.getValue().isBlank()) {
               try {
                  waypoint.setName(textFieldComponent.getValue());
                  waypoint.setServer(textFieldComponent2.getValue());
                  waypoint.setPos(new Vec3(Double.parseDouble(textFieldComponent4.getValue()), Double.parseDouble(textFieldComponent5.getValue()), Double.parseDouble(textFieldComponent6.getValue())));
                  waypoint.setDimension(Dimension.valueOf(comboBoxComponent.getSelected()));
                  RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
                  this.onClose();
               } catch (Throwable e) {
               }
            }
         });
         buttonComponent.setWidth(100.0);
         buttonComponent.setHeight(14.0);
         this.addContent(buttonComponent);
      } else {
         if (Globals.mc.player != null && Globals.mc.level != null) {
            BlockPos pos = Globals.mc.player.blockPosition();
            textFieldComponent2.setValue(ServerState.serverState.getServerIP());
            textFieldComponent4.setValue(String.valueOf(pos.getX()));
            textFieldComponent5.setValue(String.valueOf(pos.getY()));
            textFieldComponent6.setValue(String.valueOf(pos.getZ()));
            comboBoxComponent.setSelected(Dimension.getLoaded().name());
         }

         ButtonComponent buttonComponent2;
         (buttonComponent2 = new ButtonComponent(
               this,
               "Add",
               () -> {
                  if (!textFieldComponent.getValue().isBlank() && !textFieldComponent2.getValue().isBlank()) {
                     try {
                        Waypoint waypoint2 = new Waypoint(
                           textFieldComponent.getValue(),
                           textFieldComponent2.getValue(),
                           new Vec3(Double.parseDouble(textFieldComponent4.getValue()), Double.parseDouble(textFieldComponent5.getValue()), Double.parseDouble(textFieldComponent6.getValue())),
                           Dimension.valueOf(comboBoxComponent.getSelected().toUpperCase())
                        );
                        RusherHackClient.rusherHackClient.getWaypointManager().addWaypoint(waypoint2);
                        RusherHackClient.rusherHackClient.getWaypointManager().saveAndRefresh();
                        this.onClose();
                     } catch (Throwable e2) {
                        RusherHackClient.logger.error("Failed to add waypoint!", new Object[]{e2});
                     }
                  }
               }
            ))
            .setPredicate(a2 -> {
               TextFieldComponent textFieldComponent7 = textFieldComponent2;
               if (!textFieldComponent.getValue().isBlank() && !textFieldComponent7.getValue().isBlank()) {
                  boolean flag2 = true;
                  return true;
               } else {
                  return false;
               }
            });
         buttonComponent2.setHeight(14.0);
         buttonComponent2.setWidth(100.0);
         this.addContent(buttonComponent2);
      }
   }
}
