package org.rusherhack.client.impl.events.game.render;

import net.minecraft.client.renderer.fog.FogRenderer.FogMode;
import org.rusherhack.core.event.type.Event;

public final class EventRenderFog extends Event {
   private float cloudEnd;
   private float alpha;
   private float green;
   private float red;
   private float renderDistanceEnd;
   private float environmentalStart;
   private float environmentalEnd;
   private float blue;
   private float skyEnd;
   private float renderDistanceStart;
   private final FogMode fogMode;

   public float getSkyEnd() {
      return this.skyEnd;
   }

   public float getEnvironmentalStart() {
      return this.environmentalStart;
   }

   public float getRed() {
      return this.red;
   }

   public float getRenderDistanceStart() {
      return this.renderDistanceStart;
   }

   public float getStartDistance() {
      return this.environmentalStart;
   }

   public void setSkyEnd(float f) {
      this.skyEnd = f;
   }

   public float getGreen() {
      return this.green;
   }

   public float getAlpha() {
      return this.alpha;
   }

   public void setAlpha(float f) {
      this.alpha = f;
   }

   public void setRed(float f) {
      this.red = f;
   }

   public FogMode getFogMode() {
      return this.fogMode;
   }

   public void setGreen(float f) {
      this.green = f;
   }

   public void setAllEndDistances(float f) {
      this.environmentalEnd = f;
      this.renderDistanceEnd = f;
      this.skyEnd = f;
      this.cloudEnd = f;
   }

   public void setEnvironmentalEnd(float f) {
      this.environmentalEnd = f;
   }

   public float getRenderDistanceEnd() {
      return this.renderDistanceEnd;
   }

   public void setRenderDistanceEnd(float f) {
      this.renderDistanceEnd = f;
   }

   public float getBlue() {
      return this.blue;
   }

   public float getEndDistance() {
      return this.environmentalEnd;
   }

   public void setBlue(float f) {
      this.blue = f;
   }

   public float getEnvironmentalEnd() {
      return this.environmentalEnd;
   }

   public float getCloudEnd() {
      return this.cloudEnd;
   }

   public EventRenderFog(FogMode fogMode2, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
      super();

      this.fogMode = fogMode2;
      this.environmentalStart = f;
      this.environmentalEnd = f2;
      this.renderDistanceStart = f3;
      this.renderDistanceEnd = f4;
      this.skyEnd = f5;
      this.cloudEnd = f6;
      this.red = f7;
      this.green = f8;
      this.blue = f9;
      this.alpha = f10;
   }

   public void setRenderDistanceStart(float f) {
      this.renderDistanceStart = f;
   }

   public void setCloudEnd(float f) {
      this.cloudEnd = f;
   }

   public void setEnvironmentalStart(float f) {
      this.environmentalStart = f;
   }

   public void setAllStartDistances(float f) {
      this.environmentalStart = f;
      this.renderDistanceStart = f;
   }
}
