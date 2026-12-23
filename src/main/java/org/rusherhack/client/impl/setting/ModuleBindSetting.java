package org.rusherhack.client.impl.setting;
import org.rusherhack.client.impl.gui.panel.ModulePanelItem;

import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.feature.module.ToggleableModule;
import org.rusherhack.client.api.setting.BindSetting;
import org.rusherhack.core.bind.key.IKey;

public final class ModuleBindSetting extends BindSetting {
   public final ToggleableModule toggleableModule;

   public IKey getBind() {
      return (IKey)RusherHackAPI.getBindManager().getBindRegistry().get(this.toggleableModule);
   }

   public ModuleBindSetting(ModulePanelItem modulePanelItem, String str, String str2, IKey key, ToggleableModule module) {
      super(str, str2, key);
      this.toggleableModule = module;
   }

   public void setBind(IKey key) {
      RusherHackAPI.getBindManager().setBind(this.toggleableModule, key);
      super.setValue(key);
   }

   @Override
   public org.rusherhack.core.bind.key.IKey getValue() { return this.getBind(); }
   @Override
   public void setValue(org.rusherhack.core.bind.key.IKey key) { this.setBind(key); }
}
