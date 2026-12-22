package com.playerapi.hud;

import org.joml.Matrix3x2fStack;

public final class HudTransform {
   public static final float MIN_SCALE = 0.25F;
   public static final float MAX_SCALE = 4.0F;
   private float x;
   private float y;
   private float scale;

   public HudTransform(float x, float y, float scale) {
      this.x = x;
      this.y = y;
      this.scale = clampScale(scale);
   }

   public HudTransform(float x, float y) {
      this(x, y, 1.0F);
   }

   public void applyTo(Matrix3x2fStack pose) {
      pose.translate(this.x, this.y);
      if (this.scale != 1.0F) {
         pose.scale(this.scale, this.scale);
      }
   }

   public boolean contains(double mx, double my, int w, int h) {
      return mx >= this.x && my >= this.y && mx <= this.x + w * this.scale && my <= this.y + h * this.scale;
   }

   public float screenX() {
      return this.x;
   }

   public float screenY() {
      return this.y;
   }

   public float screenWidth(int w) {
      return w * this.scale;
   }

   public float screenHeight(int h) {
      return h * this.scale;
   }

   public void moveTo(float newX, float newY) {
      this.x = newX;
      this.y = newY;
   }

   public void addScale(float delta) {
      this.scale = clampScale(this.scale + delta);
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public float getScale() {
      return this.scale;
   }

   public void setX(float x) {
      this.x = x;
   }

   public void setY(float y) {
      this.y = y;
   }

   public void setScale(float scale) {
      this.scale = clampScale(scale);
   }

   private static float clampScale(float s) {
      return Math.max(0.25F, Math.min(4.0F, s));
   }
}
