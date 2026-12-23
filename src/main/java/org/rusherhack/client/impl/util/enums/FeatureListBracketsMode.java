package org.rusherhack.client.impl.util.enums;

public enum FeatureListBracketsMode {
   BRACKETS,
   NORMAL,
   OFF;

   private static final FeatureListBracketsMode[] $VALUES = $values();

   private static FeatureListBracketsMode[] $values() {
      FeatureListBracketsMode[] featureListBracketsModes = new FeatureListBracketsMode[]{BRACKETS, null, null};
      featureListBracketsModes[1] = NORMAL;
      featureListBracketsModes[2] = OFF;
      return featureListBracketsModes;
   }

   static {
   }
}
