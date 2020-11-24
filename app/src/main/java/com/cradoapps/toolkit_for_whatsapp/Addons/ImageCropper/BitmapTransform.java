package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper;

import android.graphics.Bitmap;
import android.graphics.BlurMaskFilter;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LightingColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;

public class BitmapTransform {

    public static Bitmap trim(Bitmap source) {
        int firstX = 0, firstY = 0;
        int lastX = source.getWidth();
        int lastY = source.getHeight();
        int[] pixels = new int[source.getWidth() * source.getHeight()];
        source.getPixels(pixels, 0, source.getWidth(), 0, 0, source.getWidth(), source.getHeight());
        loop:
        for (int x = 0; x < source.getWidth(); x++) {
            for (int y = 0; y < source.getHeight(); y++) {
                if (pixels[x + (y * source.getWidth())] != Color.TRANSPARENT) {
                    firstX = x;
                    break loop;
                }
            }
        }
        loop:
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = firstX; x < source.getWidth(); x++) {
                if (pixels[x + (y * source.getWidth())] != Color.TRANSPARENT) {
                    firstY = y;
                    break loop;
                }
            }
        }
        loop:
        for (int x = source.getWidth() - 1; x >= firstX; x--) {
            for (int y = source.getHeight() - 1; y >= firstY; y--) {
                if (pixels[x + (y * source.getWidth())] != Color.TRANSPARENT) {
                    lastX = x;
                    break loop;
                }
            }
        }
        loop:
        for (int y = source.getHeight() - 1; y >= firstY; y--) {
            for (int x = source.getWidth() - 1; x >= firstX; x--) {
                if (pixels[x + (y * source.getWidth())] != Color.TRANSPARENT) {
                    lastY = y;
                    break loop;
                }
            }
        }
        return Bitmap.createBitmap(source, firstX, firstY, lastX - firstX, lastY - firstY);
    }

    public static Bitmap addBorder(Bitmap source, int borderSize) {
        Bitmap borderBitmap = resizeBitmap(source, source.getWidth() + borderSize, source.getHeight() + borderSize);
        //Bitmap tempBitmap=resizeBitmap(source,source.getWidth(),source.getHeight());
        Paint paint = new Paint();
        Paint p = new Paint();
        paint.setAntiAlias(true);
        ColorFilter filter = new LightingColorFilter(Color.parseColor("#519c3f"), 1);
        p.setColorFilter(filter);
//        image.setImageBitmap(resultBitmap);
        Canvas canvas = new Canvas(borderBitmap);
        canvas.drawBitmap(borderBitmap, 0, 0, p);

        canvas.drawBitmap(source, 0, 0, new Paint());
        return borderBitmap;
    }

    public static Bitmap resizeBitmap(Bitmap bm, float newWidth, float newHeight) {
        int width = bm.getWidth();
        int height = bm.getHeight();
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        // CREATE A MATRIX FOR THE MANIPULATION
        Matrix matrix = new Matrix();
        // RESIZE THE BIT MAP
        matrix.postScale(scaleWidth, scaleHeight);

        // "RECREATE" THE NEW BITMAP
        Bitmap resizedBitmap = Bitmap.createBitmap(
                bm, 0, 0, width, height, matrix, false);
        // bm.recycle();
        return resizedBitmap;
    }

    public static Bitmap addWhiteBorder(Bitmap bmp, int borderSize) {
        Bitmap bmpWithBorder = Bitmap.createBitmap(bmp.getWidth() + borderSize * 2, bmp.getHeight() + borderSize * 2, bmp.getConfig());
        Canvas canvas = new Canvas(bmpWithBorder);
        canvas.drawColor(Color.BLACK);
        canvas.drawBitmap(bmp, borderSize, borderSize, null);
        return bmpWithBorder;
    }

    public static Bitmap addBackgroundNew(Bitmap originalBitmap, int strokeWidth) {
        Bitmap newStrokedBitmap = Bitmap.createBitmap(originalBitmap.getWidth() + 2 * strokeWidth, originalBitmap.getHeight() + 2 * strokeWidth, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(newStrokedBitmap);
        float scaleX = (originalBitmap.getWidth() + 2.0f * strokeWidth) / originalBitmap.getWidth();
        float scaleY = (originalBitmap.getHeight() + 2.0f * strokeWidth) / originalBitmap.getHeight();
        Matrix matrix = new Matrix();
        matrix.setScale(scaleX, scaleY);
        canvas.drawBitmap(originalBitmap, matrix, null);
        canvas.drawColor(Color.BLACK, PorterDuff.Mode.SRC_ATOP); //Color.WHITE is stroke color
        canvas.drawBitmap(originalBitmap, strokeWidth, strokeWidth, null);
        return newStrokedBitmap;
    }

    public static Bitmap addShadow(final Bitmap bm, final int dstHeight, final int dstWidth, int color, int size, float dx, float dy) {
        final Bitmap mask = Bitmap.createBitmap(dstWidth, dstHeight, Bitmap.Config.ALPHA_8);

        final Matrix scaleToFit = new Matrix();
        final RectF src = new RectF(0, 0, bm.getWidth(), bm.getHeight());
        final RectF dst = new RectF(0, 0, dstWidth - dx, dstHeight - dy);
        scaleToFit.setRectToRect(src, dst, Matrix.ScaleToFit.CENTER);

        final Matrix dropShadow = new Matrix(scaleToFit);
        dropShadow.postTranslate(dx, dy);

        final Canvas maskCanvas = new Canvas(mask);
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        maskCanvas.drawBitmap(bm, scaleToFit, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OUT));
        maskCanvas.drawBitmap(bm, dropShadow, paint);

        final BlurMaskFilter filter = new BlurMaskFilter(size, BlurMaskFilter.Blur.NORMAL);
        paint.reset();
        paint.setAntiAlias(true);
        paint.setColor(color);
        paint.setMaskFilter(filter);
        paint.setFilterBitmap(true);

        final Bitmap ret = Bitmap.createBitmap(dstWidth, dstHeight, Bitmap.Config.ARGB_8888);
        final Canvas retCanvas = new Canvas(ret);
        retCanvas.drawBitmap(mask, 0, 0, paint);
        retCanvas.drawBitmap(bm, scaleToFit, null);
        mask.recycle();
        return ret;
    }

    public static Bitmap addBorderCustom(Bitmap source, int borderSize, int selectedStickerOutlineColorFromColorPalette) {
        int size = source.getWidth() > source.getHeight() ? source.getWidth() : source.getHeight();
        borderSize = (int) (((float) size / 350) * borderSize);

//        int color = Color.argb(255, StickerOutline_r, StickerOutline_g, StickerOutline_b);
        int StickerOutline_r = 0;
        int StickerOutline_g = 0;
        int StickerOutline_b = 0;
        int StickerOutline_a = 0;
        StickerOutline_r = (selectedStickerOutlineColorFromColorPalette >> 16) & 0xFF;
        StickerOutline_g = (selectedStickerOutlineColorFromColorPalette >> 8) & 0xFF;
        StickerOutline_b = (selectedStickerOutlineColorFromColorPalette) & 0xFF;
        StickerOutline_a = (selectedStickerOutlineColorFromColorPalette >> 24) & 0xFF;
        //int color=selectedStickerOutlineColorFromColorPalette;
        int color = Color.argb(StickerOutline_a, StickerOutline_r, StickerOutline_g, StickerOutline_b);
        //int color=Color.parseColor(hexColor);
        Bitmap resultBitmap = Bitmap.createBitmap(source.getWidth() + (2 * borderSize), source.getHeight() + (2 * borderSize), Bitmap.Config.ARGB_8888);

        System.out.println(" abcdef" + borderSize + " " + source.getWidth() + " " + source.getHeight() + " " + resultBitmap.getWidth() + " " + resultBitmap.getHeight());
        Canvas canvas = new Canvas();
        canvas.setBitmap(resultBitmap);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        //canvas.drawBitmap(source,5,5,paint);
        Bitmap colorBitmap = Bitmap.createBitmap(source);
        Canvas colorCanvas = new Canvas(colorBitmap);
        colorCanvas.drawColor(color);
        Paint colorPaint = new Paint();
        colorPaint.setAntiAlias(true);
        colorPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        colorCanvas.drawBitmap(source, 0, 0, colorPaint);

        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_OVER));
        for (int i = 0; i < borderSize; i++) {
//            canvas.drawBitmap(colorBitmap,i,borderSize,paint);
//            canvas.drawBitmap(colorBitmap,borderSize,i,paint);
//            canvas.drawBitmap(colorBitmap,borderSize+i,borderSize,paint);
//            canvas.drawBitmap(colorBitmap,borderSize,borderSize+i,paint);


//            canvas.drawBitmap(colorBitmap,i,(2*borderSize-i),paint);
//            canvas.drawBitmap(colorBitmap,(2*borderSize-i),i,paint);
            canvas.drawBitmap(colorBitmap, 0, i, paint);
            canvas.drawBitmap(colorBitmap, i, 0, paint);
            canvas.drawBitmap(colorBitmap, 0, borderSize + i, paint);
            canvas.drawBitmap(colorBitmap, i, 2 * borderSize, paint);
            canvas.drawBitmap(colorBitmap, borderSize + i, 0, paint);
            canvas.drawBitmap(colorBitmap, 2 * borderSize, i, paint);

            canvas.drawBitmap(colorBitmap, 2 * borderSize, borderSize + i, paint);
            canvas.drawBitmap(colorBitmap, borderSize + i, 2 * borderSize, paint);
//            canvas.drawBitmap(colorBitmap,(2*borderSize-i),(2*borderSize-i),paint);

//            canvas.drawBitmap(colorBitmap,i,(2*borderSize-i),paint);
//            canvas.drawBitmap(colorBitmap,  i,i,paint);
        }
        canvas.drawBitmap(source, borderSize, borderSize, paint);

//        for(int i=0;i<resultBitmap.getWidth();i++){
//            for(int j=0;j<resultBitmap.getHeight();j++){
//                if(i+5<resultBitmap.getWidth() && refBitmap.getPixel(i+5,j)!=Color.TRANSPARENT){
//                    resultBitmap.setPixel(i,j,color);
//                }
//            }
//        }
//
//        for(int i=0;i<resultBitmap.getWidth();i++){
//            for(int j=0;j<resultBitmap.getHeight();j++){
//                if(i-5>=0 && refBitmap.getPixel(i-5,j)!=Color.TRANSPARENT){
//                    resultBitmap.setPixel(i,j,color);
//                }
//
//            }
//        }
//
//        for(int i=0;i<resultBitmap.getWidth();i++){
//            for(int j=0;j<resultBitmap.getHeight();j++){
//                if(j+5<resultBitmap.getHeight() && refBitmap.getPixel(i,j+5)!=Color.TRANSPARENT){
//                    resultBitmap.setPixel(i,j,color);
//                }
//
//            }
//        }
//
//        for(int i=0;i<resultBitmap.getWidth();i++){
//            for(int j=0;j<resultBitmap.getHeight();j++){
//                if(j-5>=0 && refBitmap.getPixel(i,j-5)!=Color.TRANSPARENT){
//                    resultBitmap.setPixel(i,j,color);
//                }
//            }
//        }
//
//        for(int i=0;i<resultBitmap.getWidth();i++){
//            for(int j=0;j<resultBitmap.getHeight();j++){
//                if(i-5>=0 && j-5>=0  && refBitmap.getPixel(i-5,j-5)!=Color.TRANSPARENT){
//                    resultBitmap.setPixel(i,j,color);
//                }
//            }
//        }
//
//        for(int i=0;i<resultBitmap.getWidth();i++){
//            for(int j=0;j<resultBitmap.getHeight();j++){
//                if(i+5 < resultBitmap.getWidth() && j+5 < resultBitmap.getHeight()  && refBitmap.getPixel(i+5,j+5)!=Color.TRANSPARENT){
//                    resultBitmap.setPixel(i,j,color);
//                }
//            }
//        }

        return resultBitmap;

    }


    public static Bitmap getBorderedBitmap(Bitmap image, int borderColor, int borderSize) {

        // Creating a canvas with an empty bitmap, this is the bitmap that gonna store the final canvas changes
        Bitmap finalImage = Bitmap.createBitmap(image.getWidth(), image.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(finalImage);

        // Make a smaller copy of the image to draw on top of original
        Bitmap imageCopy = Bitmap.createScaledBitmap(image, image.getWidth() - borderSize, image.getHeight() - borderSize, true);

        // Let's draw the bigger image using a white paint brush
        Paint paint = new Paint();
        paint.setColorFilter(new PorterDuffColorFilter(borderColor, PorterDuff.Mode.SRC_ATOP));
        canvas.drawBitmap(image, 0, 0, paint);

        int width = image.getWidth();
        int height = image.getHeight();
        float centerX = (width - imageCopy.getWidth()) * 0.5f;
        float centerY = (height - imageCopy.getHeight()) * 0.5f;
        // Now let's draw the original image on top of the white image, passing a null paint because we want to keep it original
        canvas.drawBitmap(imageCopy, centerX, centerY, null);

        // Returning the image with the final results
        return finalImage;
    }


}
