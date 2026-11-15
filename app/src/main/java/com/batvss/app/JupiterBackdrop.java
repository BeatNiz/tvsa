package com.batvss.app;
import android.graphics.*;
import android.graphics.drawable.Drawable;
/** Quiet, static atmospheric bands. Drawn at viewport size without bitmap allocations. */
final class JupiterBackdrop extends Drawable {
 private final boolean dark;private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 JupiterBackdrop(boolean dark){this.dark=dark;}
 @Override public void draw(Canvas c){
  paint.setColor(Color.WHITE);paint.setStyle(Paint.Style.FILL);
  Rect b=getBounds();float w=b.width(),h=b.height();
  paint.setShader(new LinearGradient(0,0,w,h,dark?new int[]{0xff162735,0xff1c2029,0xff111822}:new int[]{0xfff6e8da,0xfff5f3ef,0xffe9f0f4},null,Shader.TileMode.CLAMP));c.drawRect(b,paint);
  paint.setShader(new RadialGradient(w*.95f,h*.12f,w*.85f,dark?0x356dc9ed:0x45ffffff,Color.TRANSPARENT,Shader.TileMode.CLAMP));c.drawRect(b,paint);paint.setShader(null);
  paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1,w*.002f));paint.setColor(dark?0x14e8b486:0x20b67e50);
  for(int i=0;i<4;i++){float offset=i*w*.085f;c.drawOval(-w*.8f,-h*.65f+offset,w*1.45f,h*.48f+offset,paint);}paint.setStyle(Paint.Style.FILL);
 }
 @Override public void setAlpha(int alpha){} @Override public void setColorFilter(ColorFilter filter){} @Override public int getOpacity(){return PixelFormat.OPAQUE;}
}
