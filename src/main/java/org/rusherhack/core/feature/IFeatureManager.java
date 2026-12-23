package org.rusherhack.core.feature;

import java.util.Optional;

public interface IFeatureManager<T extends IFeature> {
   Iterable<T> getFeatures();

   Optional<T> getFeature(String str);

   void registerFeature(T t);
}
