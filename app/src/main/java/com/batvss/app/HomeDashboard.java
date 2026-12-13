package com.batvss.app;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** Keeps the device overview visible while secondary tools scroll independently. */
final class HomeDashboard extends LinearLayout {
 private final ScrollView overview;
 private final int toolsPeek;
 HomeDashboard(Context context,ScrollView overview,View tools){
  super(context);this.overview=overview;toolsPeek=Math.round(76*getResources().getDisplayMetrics().density);
  setOrientation(VERTICAL);
  overview.setFillViewport(false);
  addView(overview,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
  ScrollView toolsScroll=new ScrollView(context);toolsScroll.setFillViewport(false);toolsScroll.addView(tools);
  addView(toolsScroll,new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
 }
 @Override protected void onMeasure(int widthSpec,int heightSpec){
  int width=Math.max(0,MeasureSpec.getSize(widthSpec)-getPaddingLeft()-getPaddingRight());
  View content=overview.getChildAt(0);
  content.measure(MeasureSpec.makeMeasureSpec(width,MeasureSpec.EXACTLY),MeasureSpec.makeMeasureSpec(0,MeasureSpec.UNSPECIFIED));
  int natural=content.getMeasuredHeight();
  int available=Math.max(0,MeasureSpec.getSize(heightSpec)-getPaddingTop()-getPaddingBottom());
  // Native scrolling remains available for landscape, split-screen and large fonts.
  overview.getLayoutParams().height=MeasureSpec.getMode(heightSpec)==MeasureSpec.UNSPECIFIED
   ?natural:Math.min(natural,Math.max(0,available-Math.min(toolsPeek,available/4)));
  super.onMeasure(widthSpec,heightSpec);
 }
}
