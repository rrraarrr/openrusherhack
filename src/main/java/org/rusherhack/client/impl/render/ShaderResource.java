package org.rusherhack.client.impl.render;

import com.mojang.blaze3d.shaders.ShaderType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.rusherhack.core.feature.IFeature;

public record ShaderResource(String name, Identifier id, Resource Y, ShaderType shaderType) implements IFeature {

   @Override
   public String getDescription() {
      return "";
   }

   public String getResourceName() {
      return this.name;
   }

   public Resource getResource() {
      return this.Y;
   }

   public ShaderType getShaderType() {
      return this.shaderType;
   }

   public Identifier getId() {
      return this.id;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String getDisplayName() {
      int n;
      if ((n = this.name.indexOf("/")) != -1) {
         return this.name.substring(n + 1);
      } else {
         return IFeature.super.getDisplayName();
      }
   }
}
