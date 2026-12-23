package org.rusherhack.client.impl.gui.panel;
import org.rusherhack.client.impl.gui.setting.BindSettingRow;
import org.rusherhack.client.impl.setting.ModuleBindSetting;

import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.core.bind.key.NullKey;

public final class ModulePanelItem extends FeaturePanelItemBase {
   public ModulePanelItem(PanelBase<?> panelBase, Module module) {
      super(panelBase, module);
      if (module instanceof ToggleableModule module2) {
         this.addSubItem(new BindSettingRow(panelBase, this, new ModuleBindSetting(this, "Bind", "Keybind to toggle this module", NullKey.INSTANCE, module2)));
      }
   }
}
