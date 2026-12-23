package org.rusherhack.client.impl.util.enums;

public enum FeatureListCaseMode {
   NORMAL,
   LOWER_CASE,
   UPPER_CASE;

   private static final FeatureListCaseMode[] $VALUES = $values();

   static {
   }

   private static FeatureListCaseMode[] $values() {
      FeatureListCaseMode[] featureListCaseModes = new FeatureListCaseMode[]{NORMAL, null, null};
      featureListCaseModes[1] = LOWER_CASE;
      featureListCaseModes[2] = UPPER_CASE;
      return featureListCaseModes;
   }
}
