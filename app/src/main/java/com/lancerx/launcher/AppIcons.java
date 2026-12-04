package com.lancerx.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import com.lancerx.launcher.gfx.CarRenderer;

public final class AppIcons {
    private AppIcons() {
    }

    public static Bitmap rounded(Drawable drawable, int i) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        drawable.setBounds(0, 0, i, i);
        drawable.draw(canvas);
        return mask(createBitmap, i, 0.22f);
    }

    public static Bitmap roundedBitmap(Bitmap bitmap, int i, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int min = Math.min(width, height);
        canvas.drawBitmap(bitmap, new Rect((width - min) / 2, (height - min) / 2, ((width - min) / 2) + min, ((height - min) / 2) + min), new RectF(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i), new Paint(3));
        return mask(createBitmap, i, f);
    }

    private static Bitmap mask(Bitmap bitmap, int i, float f) {
        Bitmap createBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(createBitmap);
        Paint paint = new Paint(1);
        paint.setColor(-1);
        float f2 = i * f;
        canvas.drawRoundRect(new RectF(CarRenderer.EXT_T, CarRenderer.EXT_T, i, i), f2, f2, paint);
        Paint paint2 = new Paint(1);
        paint2.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        new Canvas(bitmap).drawBitmap(createBitmap, CarRenderer.EXT_T, CarRenderer.EXT_T, paint2);
        createBitmap.recycle();
        return bitmap;
    }

    public static Bitmap plain(Drawable drawable, int i) {
        if ((drawable instanceof BitmapDrawable) && ((BitmapDrawable) drawable).getBitmap() != null) {
            Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
            if (bitmap.getWidth() == i) {
                return bitmap;
            }
        }
        Bitmap createBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        drawable.setBounds(0, 0, i, i);
        drawable.draw(new Canvas(createBitmap));
        return createBitmap;
    }
}
