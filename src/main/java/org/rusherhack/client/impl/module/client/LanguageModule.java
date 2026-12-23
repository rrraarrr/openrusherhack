package org.rusherhack.client.impl.module.client;
import org.rusherhack.client.impl.util.LanguageEntry;
import org.rusherhack.client.impl.module.client.CustomFont;

import java.awt.Font;
import java.io.File;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import org.rusherhack.client.api.RusherHackAPI;
import org.rusherhack.client.api.events.internal.EventRusherHack$PostInit;
import org.rusherhack.client.api.feature.module.Module;
import org.rusherhack.client.api.feature.module.ModuleCategory;
import org.rusherhack.client.api.setting.ModeSetting;
import org.rusherhack.client.api.ui.ElementBase;
import org.rusherhack.client.api.ui.hud.HudHandlerBase;
import org.rusherhack.client.api.ui.panel.PanelBase;
import org.rusherhack.client.api.ui.panel.PanelHandlerBase;
import org.rusherhack.client.api.ui.theme.IThemeManager;
import org.rusherhack.client.impl.render.FontFileEntry;
import org.rusherhack.core.event.subscribe.Subscribe;
import org.rusherhack.core.locale.Language;
import org.rusherhack.core.logging.ILogger;
import org.rusherhack.core.setting.BooleanSetting;
import org.rusherhack.core.setting.Setting;
import org.rusherhack.local.LocalResources;

public final class LanguageModule extends Module {
   private static final boolean BLEEDING_EDGE = System.getProperty("rusherhack.locale.bleedingEdge", "false").equals("true");
   public static final File CACHE_DIR = RusherHackAPI.getPath().resolve("cache").resolve("languages").toFile();
   public static final String LANGUAGES_API_URL = BLEEDING_EDGE
      ? "https://api.github.com/repos/RusherDevelopment/translations/contents/lang?ref=l10n"
      : "https://api.github.com/repos/RusherDevelopment/translations/contents/lang";
   public final ModeSetting<Language> language;
   private final BooleanSetting resortPanels;
   private final HashMap<Language, LanguageEntry> languageMap;
   public static LanguageModule INSTANCE;

   public LanguageModule() {
      super("Language", "Configure the language of RusherHack's interface", ModuleCategory.CLIENT);
      this.language = new ModeSetting<>("Language", new Language(Locale.US)).onChange(this::onLanguageChanged);
      this.resortPanels = new BooleanSetting("ResortPanels", false);
      this.languageMap = new HashMap<>();
      INSTANCE = this;
      CACHE_DIR.mkdirs();

      try {
         this.loadLanguages();
         Iterator it = this.languageMap.keySet().iterator();

         while (it.hasNext()) {
            Language language2 = (Language)it.next();
            this.language.addOption(language2);
         }

         this.language.sort(Comparator.comparing(Language::getDisplayName));
      } catch (Throwable e) {
         ILogger logger = this.getLogger();
         logger.error("Failed to load languages", new Object[]{e});
         return;
      }

      if (!this.languageMap.containsKey(this.language.getValue())) {
         boolean flag = false;
         boolean flag2;
         Iterator it2 = this.languageMap.keySet().iterator();

         while (true) {
            if (!it2.hasNext()) {
               flag2 = flag;
               break;
            }

            Language language3;
            if ((language3 = (Language)it2.next()).getName().split("-")[0].equalsIgnoreCase(this.language.getValue().getName().split("-")[0])) {
               flag2 = true;
               this.language.setValue(language3);
               break;
            }
         }

         if (!flag2) {
            this.language.setValue(new Language(Locale.US));
         }
      }

      this.registerSettings(this.language, this.resortPanels);
   }

   private void loadLanguage(Language language2) {
      LocalResources.loadLanguage(language2);
   }

   private File getLanguageFile(Language language2) {
      return new File(CACHE_DIR, language2.getName() + ".lang");
   }

   private void onLanguageChanged(Language language2) {
      Setting[] settings = new Setting[0];
      if (!this.languageMap.isEmpty()) {
         try {
            this.loadLanguage(language2);
         } catch (Exception e) {
            ILogger logger = this.getLogger();
            Object[] args = new Object[]{language2.getDisplayName(), null};
            args[1] = e;
            logger.error("Failed to load language {0}", args);
         }

         int n;
         label146: {
            label147: {
               CustomFont customFont = CustomFont.INSTANCE;
               if (settings != null) {
                  if (CustomFont.INSTANCE == null) {
                     break label147;
                  }

                  customFont = CustomFont.INSTANCE;
               }

               if (settings != null) {
                  if (!customFont.isToggled()) {
                     break label147;
                  }

                  customFont = CustomFont.INSTANCE;
               }

               FontFileEntry fontFileEntry;
               FontFileEntry fontFileEntry2 = fontFileEntry = customFont.getSelectedFontFile();
               if (settings != null) {
                  if (fontFileEntry2 == null) {
                     break label147;
                  }

                  fontFileEntry2 = fontFileEntry;
               }

               Font font = fontFileEntry2.getFont();
               char[] chars;
               int n2 = (chars = language2.getLocale().getDisplayLanguage(language2.getLocale()).toCharArray()).length;
               int n3;
               n = n3 = 0;

               while (n < n2) {
                  n = font.canDisplay(chars[n3]) ? 1 : 0;
                  if (settings == null) {
                     break label146;
                  }

                  if (settings != null) {
                     if (n == 0) {
                        CustomFont.INSTANCE.toggle();
                        if (settings != null) {
                           break;
                        }
                     }

                     n = ++n3;
                  }
               }
            }

            Object obj = RusherHackAPI.getThemeManager();
            if (settings != null) {
               if (obj == null) {
                  return;
               }

               obj = this.resortPanels.getValue();
            }

            n = (Boolean)obj ? 1 : 0;
         }

         if (n != 0) {
            Iterator it;
            label149: {
               IThemeManager themeManager = RusherHackAPI.getThemeManager();
               if (settings != null) {
                  if (themeManager.getClickGuiHandler() != null) {
                     it = RusherHackAPI.getThemeManager().getClickGuiHandler().getElements().iterator();

                     while (true) {
                        if (!it.hasNext()) {
                           themeManager = RusherHackAPI.getThemeManager();
                           break;
                        }

                        ElementBase elementBase;
                        ElementBase elementBase2 = elementBase = (ElementBase)it.next();
                        if (settings != null) {
                           boolean flag = elementBase2 instanceof PanelBase;
                           if (settings == null) {
                              if (!flag) {
                                 return;
                              }
                              break label149;
                           }

                           if (!flag) {
                              continue;
                           }

                           elementBase2 = elementBase;
                        }

                        ((PanelBase)elementBase2).sort();
                        if (settings == null) {
                           themeManager = RusherHackAPI.getThemeManager();
                           break;
                        }
                     }
                  } else {
                     themeManager = RusherHackAPI.getThemeManager();
                  }
               }

               HudHandlerBase hudHandlerBase = themeManager.getHudHandler();
               if (settings != null) {
                  if (hudHandlerBase == null) {
                     return;
                  }

                  hudHandlerBase = RusherHackAPI.getThemeManager().getHudHandler();
               }

               PanelHandlerBase panelHandlerBase = hudHandlerBase.getHudManagerPanel();
               if (settings != null) {
                  if (panelHandlerBase == null) {
                     return;
                  }

                  panelHandlerBase = RusherHackAPI.getThemeManager().getHudHandler().getHudManagerPanel();
               }

               it = panelHandlerBase.getElements().iterator();
               if (!it.hasNext()) {
                  return;
               }
            }

            do {
               ElementBase elementBase3;
               ElementBase elementBase4 = elementBase3 = (ElementBase)it.next();
               if (settings != null) {
                  if (elementBase4 instanceof PanelBase) {
                     PanelBase panelBase;
                     (panelBase = (PanelBase)elementBase3).sort();
                     if (settings == null) {
                        break;
                     }
                  }
               } else {
                  ((PanelBase)elementBase4).sort();
                  if (settings == null) {
                     break;
                  }
               }
            } while (it.hasNext());
         }
      }
   }

   private void loadLanguages() {
      LocalResources.languages(this.languageMap);
   }

   @Subscribe
   private void onRusherHackPostInit(EventRusherHack$PostInit postInit) {
      try {
         this.loadLanguage(this.language.getValue());
      } catch (Exception e) {
         ILogger logger = this.getLogger();
         Object[] args = new Object[]{this.language.getDisplayValue(), null};
         args[1] = e;
         logger.error("Failed to load language {0}", args);
      }
   }
}
