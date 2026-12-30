package com.mo.pathtree.app.ui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.view.View;

public class BlurHelper {

    public static Bitmap captureAndBlur(Activity activity, float radius) {
        try {
            View rootView = activity.getWindow().getDecorView().getRootView();

            // تأكد من أن الـ view جاهز
            if (rootView.getWidth() <= 0 || rootView.getHeight() <= 0) return null;

            // بناء cache
            rootView.setDrawingCacheEnabled(true);
            rootView.buildDrawingCache(true);

            Bitmap original = rootView.getDrawingCache();
            if (original == null) {
                // fallback
                original = Bitmap.createBitmap(rootView.getWidth(), rootView.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(original);
                rootView.draw(c);
            }

            // تصغير للسرعة
            float scale = 0.4f;
            int width = (int) (original.getWidth() * scale);
            int height = (int) (original.getHeight() * scale);
            if (width <= 0 || height <= 0) return null;

            Bitmap scaled = Bitmap.createScaledBitmap(original, width, height, true);
            rootView.setDrawingCacheEnabled(false);

            // تطبيق blur
            if (Build.VERSION.SDK_INT >= 17) {
                try {
                    scaled = renderScriptBlur(activity, scaled, Math.min(radius, 25f));
                } catch (Exception e) {
                    scaled = stackBlur(scaled, (int) radius);
                }
            } else {
                scaled = stackBlur(scaled, (int) radius);
            }

            return scaled;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @android.annotation.TargetApi(17)
    private static Bitmap renderScriptBlur(Activity activity, Bitmap bitmap, float radius) {
        android.renderscript.RenderScript rs = android.renderscript.RenderScript.create(activity);
        android.renderscript.Allocation input = android.renderscript.Allocation.createFromBitmap(rs, bitmap);
        android.renderscript.Allocation output = android.renderscript.Allocation.createTyped(rs, input.getType());
        android.renderscript.ScriptIntrinsicBlur blur = android.renderscript.ScriptIntrinsicBlur.create(
            rs, android.renderscript.Element.U8_4(rs));
        blur.setRadius(radius);
        blur.setInput(input);
        blur.forEach(output);
        output.copyTo(bitmap);
        input.destroy();
        output.destroy();
        blur.destroy();
        rs.destroy();
        return bitmap;
    }

    private static Bitmap stackBlur(Bitmap src, int radius) {
        if (radius < 1) return src;
        Bitmap bitmap = src.copy(src.getConfig(), true);
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        int[] pix = new int[w * h];
        bitmap.getPixels(pix, 0, w, 0, 0, w, h);

        int wm = w - 1, hm = h - 1;
        int wh = w * h;
        int div = radius + radius + 1;

        int[] r = new int[wh], g = new int[wh], b = new int[wh];
        int rsum, gsum, bsum, x, y, i, p, yp, yi, yw;
        int[] vmin = new int[Math.max(w, h)];
        int divsum = (div + 1) >> 1;
        divsum *= divsum;
        int[] dv = new int[256 * divsum];
        for (i = 0; i < 256 * divsum; i++) dv[i] = (i / divsum);

        yw = yi = 0;
        int[][] stack = new int[div][3];
        int stackpointer, stackstart, rbs;
        int[] sir;
        int r1 = radius + 1;
        int routsum, goutsum, boutsum, rinsum, ginsum, binsum;

        for (y = 0; y < h; y++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            for (i = -radius; i <= radius; i++) {
                p = pix[yi + Math.min(wm, Math.max(i, 0))];
                sir = stack[i + radius];
                sir[0] = (p & 0xff0000) >> 16; sir[1] = (p & 0x00ff00) >> 8; sir[2] = (p & 0x0000ff);
                rbs = r1 - Math.abs(i);
                rsum += sir[0] * rbs; gsum += sir[1] * rbs; bsum += sir[2] * rbs;
                if (i > 0) { rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]; }
                else { routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]; }
            }
            stackpointer = radius;
            for (x = 0; x < w; x++) {
                r[yi] = dv[rsum]; g[yi] = dv[gsum]; b[yi] = dv[bsum];
                rsum -= routsum; gsum -= goutsum; bsum -= boutsum;
                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];
                routsum -= sir[0]; goutsum -= sir[1]; boutsum -= sir[2];
                if (y == 0) vmin[x] = Math.min(x + radius + 1, wm);
                p = pix[yw + vmin[x]];
                sir[0] = (p & 0xff0000) >> 16; sir[1] = (p & 0x00ff00) >> 8; sir[2] = (p & 0x0000ff);
                rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2];
                rsum += rinsum; gsum += ginsum; bsum += binsum;
                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer % div];
                routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2];
                rinsum -= sir[0]; ginsum -= sir[1]; binsum -= sir[2];
                yi++;
            }
            yw += w;
        }
        for (x = 0; x < w; x++) {
            rinsum = ginsum = binsum = routsum = goutsum = boutsum = rsum = gsum = bsum = 0;
            yp = -radius * w;
            for (i = -radius; i <= radius; i++) {
                yi = Math.max(0, yp) + x;
                sir = stack[i + radius];
                sir[0] = r[yi]; sir[1] = g[yi]; sir[2] = b[yi];
                rbs = r1 - Math.abs(i);
                rsum += r[yi] * rbs; gsum += g[yi] * rbs; bsum += b[yi] * rbs;
                if (i > 0) { rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2]; }
                else { routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2]; }
                if (i < hm) yp += w;
            }
            yi = x;
            stackpointer = radius;
            for (y = 0; y < h; y++) {
                pix[yi] = (0xff000000 & pix[yi]) | (dv[rsum] << 16) | (dv[gsum] << 8) | dv[bsum];
                rsum -= routsum; gsum -= goutsum; bsum -= boutsum;
                stackstart = stackpointer - radius + div;
                sir = stack[stackstart % div];
                routsum -= sir[0]; goutsum -= sir[1]; boutsum -= sir[2];
                if (x == 0) vmin[y] = Math.min(y + r1, hm) * w;
                p = x + vmin[y];
                sir[0] = r[p]; sir[1] = g[p]; sir[2] = b[p];
                rinsum += sir[0]; ginsum += sir[1]; binsum += sir[2];
                rsum += rinsum; gsum += ginsum; bsum += binsum;
                stackpointer = (stackpointer + 1) % div;
                sir = stack[stackpointer];
                routsum += sir[0]; goutsum += sir[1]; boutsum += sir[2];
                rinsum -= sir[0]; ginsum -= sir[1]; binsum -= sir[2];
                yi += w;
            }
        }
        bitmap.setPixels(pix, 0, w, 0, 0, w, h);
        return bitmap;
    }
    
    public static Bitmap captureBlurAndDarken(Activity activity, float radius, int darkenAlpha) {
        Bitmap blurred = captureAndBlur(activity, radius);
        if (blurred == null) return null;

        // رسم طبقة تعتيم فوق الـ blur
        Bitmap result = blurred.copy(blurred.getConfig(), true);
        Canvas canvas = new Canvas(result);
        canvas.drawColor((darkenAlpha << 24)); // أسود بشفافية darkenAlpha
        return result;
    }
}
