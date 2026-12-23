package org.rusherhack.client.impl.util;
import org.rusherhack.client.impl.manager.ResourceCacheManager;

import net.minecraft.core.ClientAsset.Texture;
import net.minecraft.resources.Identifier;

public final class CachedTexture implements Texture {
   public final Identifier identifier;

   public CachedTexture(ResourceCacheManager resourceCacheManager, Identifier id) {
      this.identifier = id;
   }

   @Override
   public Identifier id() {
      return this.identifier;
   }

   @Override
   public Identifier texturePath() {
      return this.identifier;
   }
}
