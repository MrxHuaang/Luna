package co.luna.intercom;

import android.content.Context;
import android.widget.ImageView;

/** Sky above the Pereira and Dosquebradas. The surrounding frame controls the panel size. */
final class Night extends ImageView {
 Night(Context context){
  super(context);
  setScaleType(ScaleType.FIT_XY);
  setImageResource(R.drawable.valle);
  setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
 }
 protected void onMeasure(int w,int h){
  setMeasuredDimension(MeasureSpec.getSize(w),MeasureSpec.getMode(h)==MeasureSpec.EXACTLY?MeasureSpec.getSize(h):0);
 }
}

