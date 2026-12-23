package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.module.client.MainMenuModule;

import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MainMenuShaderPreprocessor extends GlslPreprocessor {
   public MainMenuShaderPreprocessor(MainMenuModule mainMenuModule) {
   }

   @Override
   public List<String> process(String str) {
      List list;
      int size = (list = super.process(str)).size();
      if (size == 1) {
         list = new ArrayList<>(((String)list.getFirst()).lines().toList());
      }

      for (int i = 0; i < list.size(); ) {
         String str2 = ((String)list.get(i)).replaceAll("\\s+", " ");
         int n = i;
         String str3 = str2.replace("uniform float time;", "").replace("uniform vec2 resolution;", "");
         i++;
         list.set(n, str3.replace("uniform vec2 mouse;", ""));
      }

      list.add(1, "layout(std140) uniform MainMenuUniforms {");
      list.add(2, "    float time;");
      list.add(3, "    vec2 resolution;");
      list.add(4, "    vec2 mouse;");
      list.add(5, "};");
      return Collections.singletonList(String.join("\n", list));
   }

   @Override
   public String applyImport(boolean flag, String str) {
      return "";
   }
}
