package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop;

import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.widget.FrameLayout;

import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.config.ConfigChangeListener;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.config.CropIwaImageViewConfig;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.config.CropIwaOverlayConfig;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.config.CropIwaSaveConfig;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image.CropArea;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image.CropIwaBitmapManager;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.image.CropIwaResultReceiver;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.shape.CropIwaShapeMask;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.util.CropIwaLog;
import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.NormalCrop.util.LoadBitmapCommand;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;


public class CropIwaView extends FrameLayout {

    private CropIwaImageView imageView;
    private CropIwaOverlayView overlayView;

    private CropIwaOverlayConfig overlayConfig;
    private CropIwaImageViewConfig imageConfig;

    private CropIwaImageView.GestureProcessor gestureDetector;

    private Uri imageUri;
    private LoadBitmapCommand loadBitmapCommand;

    private ErrorListener errorListener;
    private CropSaveCompleteListener cropSaveCompleteListener;

    private CropIwaResultReceiver cropIwaResultReceiver;

    private int rotateAngle = 0;

    private boolean flipHorizontal = false;

    private boolean flipVertical = false;

    public CropIwaView(Context context) {
        super(context);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(context));
        init(null);
    }

    public CropIwaView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public CropIwaView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(attrs);
    }

    @TargetApi(Build.VERSION_CODES.LOLLIPOP)
    public CropIwaView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init(attrs);
    }

    private void init(AttributeSet attrs) {
        imageConfig = CropIwaImageViewConfig.createFromAttributes(getContext(), attrs);
        initImageView();

        overlayConfig = CropIwaOverlayConfig.createFromAttributes(getContext(), attrs);
        overlayConfig.addConfigChangeListener(new ReInitOverlayOnResizeModeChange());
        initOverlayView();

        cropIwaResultReceiver = new CropIwaResultReceiver();
        cropIwaResultReceiver.register(getContext());
        cropIwaResultReceiver.setListener(new CropResultRouter());
    }

    private void initImageView() {
        if (imageConfig == null) {
            throw new IllegalStateException("imageConfig must be initialized before calling this method");
        }
        imageView = new CropIwaImageView(getContext(), imageConfig);
        imageView.setBackgroundColor(Color.BLACK);
        gestureDetector = imageView.getImageTransformGestureDetector();
        addView(imageView);
    }

    public void RotateBitmap(float angle) {
        rotateAngle += 90;
        Matrix matrix = new Matrix();
        matrix.postRotate(angle);
        BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
        Bitmap source = drawable.getBitmap();
        imageView.setImageBitmap(Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true));
    }

    public void flipHorizontalBitmap() {
        flipHorizontal = !flipHorizontal;
        Matrix matrix = new Matrix();
        matrix.preScale(-1.0f, 1.0f);
        BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
        Bitmap source = drawable.getBitmap();
        imageView.setImageBitmap(Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true));
    }

    public void flipVerticalBitmap() {
        flipVertical = !flipVertical;
        Matrix matrix = new Matrix();
        matrix.preScale(1.0f, -1.0f);
        BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
        Bitmap source = drawable.getBitmap();
        imageView.setImageBitmap(Bitmap.createBitmap(source, 0, 0, source.getWidth(), source.getHeight(), matrix, true));
    }


    private void initOverlayView() {
        if (imageView == null || overlayConfig == null) {
            throw new IllegalStateException("imageView and overlayConfig must be initialized before calling this method");
        }
        overlayView = overlayConfig.isDynamicCrop() ?
                new CropIwaDynamicOverlayView(getContext(), overlayConfig) :
                new CropIwaOverlayView(getContext(), overlayConfig);
        overlayView.setNewBoundsListener(imageView);
        imageView.setImagePositionedListener(overlayView);
        addView(overlayView);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (loadBitmapCommand != null) {
            loadBitmapCommand.setDimensions(w, h);
            loadBitmapCommand.tryExecute(getContext());
        }
    }

    @Override
    @SuppressWarnings("RedundantIfStatement")
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        //I think this "redundant" if statements improve code readability
        try {
            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                gestureDetector.onDown(ev);
                return false;
            }
            if (overlayView.isResizing() || overlayView.isDraggingCropArea()) {
                return false;
            }
            return true;
        } catch (IllegalArgumentException e) {
            //e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            gestureDetector.onTouchEvent(event);
            return super.onTouchEvent(event);
        } catch (IllegalArgumentException e) {
            //e.printStackTrace();
            return false;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        imageView.measure(widthMeasureSpec, heightMeasureSpec);
        overlayView.measure(
                imageView.getMeasuredWidthAndState(),
                imageView.getMeasuredHeightAndState());
        imageView.notifyImagePositioned();
        setMeasuredDimension(
                imageView.getMeasuredWidthAndState(),
                imageView.getMeasuredHeightAndState());
    }

    @Override
    public void invalidate() {
        imageView.invalidate();
        overlayView.invalidate();
    }

    public CropIwaOverlayConfig configureOverlay() {
        return overlayConfig;
    }

    public CropIwaImageViewConfig configureImage() {
        return imageConfig;
    }

    public void setImageUri(Uri uri) {
        imageUri = uri;
        loadBitmapCommand = new LoadBitmapCommand(
                uri, getWidth(), getHeight(),
                new BitmapLoadListener());
        loadBitmapCommand.tryExecute(getContext());
    }

    public void setImage(Bitmap bitmap) {
        imageView.setImageBitmap(bitmap);
        overlayView.setDrawOverlay(true);
    }

    public void crop(CropIwaSaveConfig saveConfig) {
        CropArea cropArea = CropArea.create(
                imageView.getImageRect(),
                imageView.getImageRect(),
                overlayView.getCropRect());
        CropIwaShapeMask mask = overlayConfig.getCropShape().getMask();
        CropIwaBitmapManager.get().crop(
                getContext(), cropArea, mask,
                imageUri, saveConfig, rotateAngle, flipHorizontal, flipVertical);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (imageUri != null) {
            CropIwaBitmapManager loader = CropIwaBitmapManager.get();
            loader.unregisterLoadListenerFor(imageUri);
            loader.removeIfCached(imageUri);
        }
        if (cropIwaResultReceiver != null) {
            cropIwaResultReceiver.unregister(getContext());
        }
    }

    public void setErrorListener(ErrorListener errorListener) {
        this.errorListener = errorListener;
    }

    public void setCropSaveCompleteListener(CropSaveCompleteListener cropSaveCompleteListener) {
        this.cropSaveCompleteListener = cropSaveCompleteListener;
    }

    private class BitmapLoadListener implements CropIwaBitmapManager.BitmapLoadListener {

        @Override
        public void onBitmapLoaded(Uri imageUri, Bitmap bitmap) {
            setImage(bitmap);
        }

        @Override
        public void onLoadFailed(Throwable e) {
            CropIwaLog.e("CropIwa Image loading from [" + imageUri + "] failed", e);
            overlayView.setDrawOverlay(false);
            if (errorListener != null) {
                errorListener.onError(e);
            }
        }
    }

    private class CropResultRouter implements CropIwaResultReceiver.Listener {

        @Override
        public void onCropSuccess(Uri croppedUri) {
            if (cropSaveCompleteListener != null) {
                cropSaveCompleteListener.onCroppedRegionSaved(croppedUri);
            }
        }

        @Override
        public void onCropFailed(Throwable e) {
            if (errorListener != null) {
                errorListener.onError(e);
            }
        }
    }

    private class ReInitOverlayOnResizeModeChange implements ConfigChangeListener {

        @Override
        public void onConfigChanged() {
            if (shouldReInit()) {
                overlayConfig.removeConfigChangeListener(overlayView);
                boolean shouldDrawOverlay = overlayView.isDrawn();
                removeView(overlayView);

                initOverlayView();
                overlayView.setDrawOverlay(shouldDrawOverlay);

                invalidate();
            }
        }

        private boolean shouldReInit() {
            return overlayConfig.isDynamicCrop() != (overlayView instanceof CropIwaDynamicOverlayView);
        }
    }

    public interface CropSaveCompleteListener {
        void onCroppedRegionSaved(Uri bitmapUri);
    }

    public interface ErrorListener {
        void onError(Throwable e);
    }


}
