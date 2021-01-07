package com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.FreeHandCrop;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Point;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.cradoapps.toolkit_for_whatsapp.Addons.ImageCropper.BitmapTransform;
import com.cradoapps.toolkit_for_whatsapp.Addons.PhotoEditor.MainCode.EditImageActivity;
import com.cradoapps.toolkit_for_whatsapp.Utils.Constants;
import com.cradoapps.toolkit_for_whatsapp.Listeners.CrashReportListener;
import com.cradoapps.whatsapp_toolkit.R;
import com.cradoapps.toolkit_for_whatsapp.activity.CrashReport;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import static com.google.common.base.Ascii.FF;


public class FreeHandCropActivity extends AppCompatActivity {
    public Bitmap mBitmap;
    private SomeView mSomeView;
    private Uri imageUri;
    public static Bitmap publicBitmap, fullBitmap;
    double POINTS_DISTANCE = 3;
    TextView headerText;
    Typeface customFont, sans;
    int VIEW_WIDTH, VIEW_HEIGHT;
    String IDENTIFIER = "IDENTIFIER";
    public String identifier_data;
    public float bitmapLeftAdjust = 0;
    public float bitmapTopAdjust = 0;
    public static float bitmapLeftAdjustTemp = 0;
    public static float bitmapTopAdjustTemp = 0;

    TextView infoTv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Thread.setDefaultUncaughtExceptionHandler(new CrashReportListener(this));


        setContentView(R.layout.crp_activity_free_hand_crop);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        mSomeView = findViewById(R.id.someViewLayout);

        mSomeView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                mSomeView.getViewTreeObserver().removeOnGlobalLayoutListener(this);

                VIEW_HEIGHT = mSomeView.getHeight();
                VIEW_WIDTH = mSomeView.getWidth();
                //System.out.println("VIEW_HEIGHT "+mSomeView.getHeight()+" VIEW_WIDTH "+mSomeView.getWidth());
                System.out.println("WINDOW_HEIGHT " + getScreenHeight() + " WINDOW_WIDTH " + getScreenWidth());

                getIntentData(VIEW_WIDTH, VIEW_HEIGHT);
                mSomeView.addResizedBitmap(mBitmap);
            }
        });

        // getIntentData1();
        //  mSomeView.addResizedBitmap(mBitmap,VIEW_WIDTH,VIEW_HEIGHT);


        identifier_data = getIntent().getStringExtra(IDENTIFIER);


        headerText = findViewById(R.id.header_text);
        customFont = Typeface.createFromAsset(getAssets(), "fonts/GOTHICB.TTF");
        sans = Typeface.createFromAsset(getAssets(), "fonts/googlesans_regular.ttf");
        infoTv = findViewById(R.id.infoTv);
        infoTv.setTypeface(sans);
        headerText.setTypeface(customFont);


    }


    void getIntentData(float _width, float _height) {
        Intent intent = getIntent();
        imageUri = null;
        if (intent != null) {
            imageUri = intent.getParcelableExtra("imgUri");
            if (imageUri != null) {
                Log.d("EditImageActivity", "Success");
//                    source.setImageURI(imageUri);
            }
        }
        try {
            Bitmap tempBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            float width = tempBitmap.getWidth();
            float height = tempBitmap.getHeight();
            float bitmapRatio = width / height;
            float viewRatio = _width / _height;
            float widthToWidthRatio = _width / width;
            float heightToHeightRatio = _height / height;
            if (bitmapRatio > viewRatio) {
                bitmapTopAdjust = (_height - (height * widthToWidthRatio)) / 2;
                System.out.println("BitmapTopAdjust:" + bitmapTopAdjust);
                mBitmap = getResizedBitmap(tempBitmap, _width, height * widthToWidthRatio);
            } else {
                bitmapLeftAdjust = (_width - (width * heightToHeightRatio)) / 2;
                System.out.println("BitmapLeftAdjust:" + bitmapLeftAdjust);
                mBitmap = getResizedBitmap(tempBitmap, width * heightToHeightRatio, _height);
//                mBitmap = getResizedBitmap(tempBitmap,100,100);
            }


//            mPhotoEditor.addImage(bitmap);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Log.d("EditImageActivity", e.toString());
        }
    }


    void getIntentData1() {
        Intent intent = getIntent();
        imageUri = null;
        if (intent != null) {
            imageUri = intent.getParcelableExtra("imgUri");
            if (imageUri != null) {
                Log.d("EditImageActivity", "Success");
//                    source.setImageURI(imageUri);
            }
        }
        try {
            Bitmap tempBitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            float width = tempBitmap.getWidth();
            float height = tempBitmap.getHeight();
            float bitmapRatio = width / height;
            //mBitmap = getResizedBitmap(tempBitmap,getScreenWidth()-100,(getScreenWidth()-100)/bitmapRatio);
//            mBitmap = getResizedBitmap(tempBitmap,VIEW_WIDTH,VIEW_HEIGHT);
            mBitmap = getResizedBitmap(tempBitmap, width, height);


//            mPhotoEditor.addImage(bitmap);
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            Log.d("EditImageActivity", e.toString());
        }
    }

    //new
    public static int getScreenWidth() {
        return Resources.getSystem().getDisplayMetrics().widthPixels;
    }

    public static int getScreenHeight() {
        return Resources.getSystem().getDisplayMetrics().heightPixels;
    }

    public Bitmap getResizedBitmap(Bitmap bm, float newWidth, float newHeight) {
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
        bm.recycle();
        return resizedBitmap;
    }

    //new

    public Bitmap getCroppedImageBitmap() {
//        setContentView(R.layout.activity_picture_preview);
//        ImageView imageView = findViewById(R.id.image);
//
//        Bitmap fullScreenBitmap =
//                Bitmap.createBitmap(mSomeView.getWidth(), mSomeView.getHeight(), mBitmap.getConfig());
//
//        Canvas canvas = new Canvas(fullScreenBitmap);
//
//        Path path = new Path();
//        List<Point> points = mSomeView.getPoints();
//        for (int i = 0; i < points.size(); i++) {
//            path.lineTo(points.get(i).x, points.get(i).y);
//        }
//
//        // Cut out the selected portion of the image...
//        Paint paint = new Paint();
//        canvas.drawPath(path, paint);
//        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
//        canvas.drawBitmap(mBitmap, 0, 0, paint);
//
//        // Frame the cut out portion...
//        paint.setColor(Color.WHITE);
//        paint.setStyle(Paint.Style.STROKE);
//        paint.setStrokeWidth(0.001f);
//        canvas.drawPath(path, paint);
//
//        // Create a bitmap with just the cropped area.
//        Region region = new Region();
//        Region clip = new Region(0, 0, fullScreenBitmap.getWidth(), fullScreenBitmap.getHeight());
//        region.setPath(path, clip);
//        Rect bounds = region.getBounds();
//        Bitmap croppedBitmap =
//                Bitmap.createBitmap(fullScreenBitmap, bounds.left, bounds.top,
//                        bounds.width(), bounds.height());

//        setContentView(R.layout.activity_picture_preview);

//        ImageView imageView = findViewById(R.id.image);

        int widthOfscreen = 0;
        int heightOfScreen = 0;

        DisplayMetrics dm = new DisplayMetrics();
        try {
            getWindowManager().getDefaultDisplay().getMetrics(dm);
        } catch (Exception ex) {
            CrashReport.convertAndWriteExceptionToCrashReport(ex, getApplicationContext());
        }
        widthOfscreen = dm.widthPixels;
        heightOfScreen = dm.heightPixels;

        Bitmap bitmap2 = mBitmap;
        fullBitmap = mBitmap;
//    Uri uri=getImageUri(getApplicationContext(),mBitmap);

        Bitmap resultingImage = Bitmap.createBitmap(widthOfscreen,
                heightOfScreen, Bitmap.Config.ARGB_8888);

        resultingImage.setHasAlpha(true);

        Canvas canvas = new Canvas(resultingImage);
        canvas.drawColor(Color.TRANSPARENT);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setColor(getResources().getColor(R.color.lightRed));
        Path path = new Path();

        List<Point> points = mSomeView.getPoints();

        Log.d("pointsSize", "" + points.size());

//        draw path
        Point prevPoint = points.get(0);
        path.lineTo(prevPoint.x, prevPoint.y);

        Point[] prevPoints=new Point[3];
//        for (int i = 2; i < points.size(); i+=3) {
//                path.cubicTo(points.get(i-2).x, points.get(i-2).y,points.get(i-1).x, points.get(i-1).y,points.get(i).x, points.get(i).y);
//        }


        int i=1;
        int pointCount=1;
        prevPoint=points.get(0);
        prevPoints[0]=prevPoint;
        while(i<points.size()) {
            if (getDistanceBetweenPoints(prevPoint, points.get(i)) > POINTS_DISTANCE) {
                prevPoint=points.get(i);
                prevPoints[pointCount]=prevPoint;
                pointCount++;
                if(pointCount==3){
                    pointCount=0;
                    path.cubicTo(prevPoints[0].x, prevPoints[0].y,prevPoints[1].x, prevPoints[1].y,prevPoints[2].x, prevPoints[2].y);
                }
            }
            i++;
        }

//        switch (pointCount){
//            case 1:path.lineTo(prevPoints[0].x,prevPoints[0].y);
//        }
        path.lineTo(points.get(points.size() - 1).x, points.get(points.size() - 1).y);

        canvas.drawPath(path, paint);
        Canvas tempCanvas = new Canvas(bitmap2);

        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        publicBitmap = resultingImage;
//        canvas.drawBitmap(bitmap2, 0, 0, paint);
        canvas.drawBitmap(bitmap2, bitmapLeftAdjust, bitmapTopAdjust, paint);


        Paint transparentPaint = new Paint();
//        transparentPaint.setColor(Color.TRANSPARENT);
        transparentPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
//        Remove extra red background
        if (bitmapTopAdjust != 0) {
            canvas.drawRect(0, 0, resultingImage.getWidth(), bitmapTopAdjust, transparentPaint);
            canvas.drawRect(0, VIEW_HEIGHT - bitmapTopAdjust, resultingImage.getWidth(), resultingImage.getHeight(), transparentPaint);
//            canvas.drawRect(0,0,bitmapLeftAdjust,resultingImage.getHeight(),transparentPaint);
            canvas.drawRect(mBitmap.getWidth(), 0, mBitmap.getWidth() + 600, resultingImage.getHeight(), transparentPaint);
            System.out.println(resultingImage.getHeight() + " " + bitmapTopAdjust + " LOG!@#");
        } else {
            canvas.drawRect(0, 0, bitmapLeftAdjust, resultingImage.getHeight(), transparentPaint);
            canvas.drawRect(VIEW_WIDTH - bitmapLeftAdjust, 0, resultingImage.getWidth(), resultingImage.getHeight(), transparentPaint);
            canvas.drawRect(0, mBitmap.getHeight(), resultingImage.getWidth(), mBitmap.getHeight() + 600, transparentPaint);
        }
//        canvas.drawBitmap(bitmap2,bitmapLeftAdjust, bitmapTopAdjust, paint);


//         Create a bitmap with just the cropped area.
//        Region region = new Region();
//        Region clip = new Region(0, 0, resultingImage.getWidth(), resultingImage.getHeight());
//        region.setPath(path, clip);
//        Rect bounds = region.getBounds();
//        Bitmap croppedBitmap =
//                Bitmap.createBitmap(resultingImage, bounds.left, bounds.top,
//                        bounds.width(), bounds.height());

        Bitmap croppedBitmap = BitmapTransform.trim(resultingImage);
        // return BitmapTransform.addBorderCustom(croppedBitmap,20,"#ff0000");
//        publicBitmap=resultingImage;

        return croppedBitmap;
    }


    public void makeIntentToEditor(Bitmap croppedBitmap) {

        File dir = new File(Constants.FREEHANDCROP_OUTPUT_TEMP);
        if (!dir.exists()) {
            dir.mkdir();
        }

        File file = null;
        try {
            file = new File(Constants.FREEHANDCROP_OUTPUT_TEMP + "DUMMY.png");
            FileOutputStream out = new FileOutputStream(file);
            croppedBitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
        } catch (Exception e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());

        }


        if (identifier_data == null) {
            //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            Intent in = new Intent(FreeHandCropActivity.this, EditImageActivity.class);
            //Log.d("SENDING", " "+uri.getPath());
            in.setData(Uri.fromFile(file));
            // in.putExtra("URI", imageUri);
            startActivity(in);
        } else {
            Intent in = new Intent(FreeHandCropActivity.this, EditImageActivity.class);
            in.setData(Uri.fromFile(file));
            // in.putExtra("URI", imageUri);
            in.putExtra(IDENTIFIER, identifier_data);
            startActivity(in);
        }

        // file.delete();   delete this folder in sticker list and details method name = deleteTempDataOfFreeHandCrop


    }


    public void makeIntentToAdjust(Bitmap croppedBitmap) {
//        Intent intent = new Intent(getApplicationContext(), FreeHandCropAdjust.class);
//        intent.putExtra("CroppedUri", getImageUri(getApplicationContext(),croppedBitmap));
//        intent.putExtra("OriginalImageUri",imageUri);
//        startActivity(intent);
//        setContentView(R.layout.activity_free_hand_crop_adjust);
//        FreeHandCropAdjustView freeHandCropAdjustView=new FreeHandCropAdjustView(FreeHandCropActivity.this);
//        RelativeLayout rootLayout=(RelativeLayout) findViewById(R.id.activityMain);
//        rootLayout.addView(freeHandCropAdjustView);

        bitmapLeftAdjustTemp = this.bitmapLeftAdjust;
        bitmapTopAdjustTemp = this.bitmapTopAdjust;
        File dir = new File(Constants.FREEHANDCROP_OUTPUT_TEMP);
        if (!dir.exists()) {
            dir.mkdir();
        }

        File file = null;
        try {
            file = new File(Constants.FREEHANDCROP_OUTPUT_TEMP + "DUMMY12345.png");
            FileOutputStream out = new FileOutputStream(file);
            croppedBitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.flush();
            out.close();
        } catch (Exception e) {

            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
        }


        if (identifier_data == null) {
            //Intent in=new Intent(EditMode.this,StickerPackListActivity.class);
            Intent in = new Intent(FreeHandCropActivity.this, FreeHandCropAdjust.class);
            //Log.d("SENDING", " "+uri.getPath());
            in.putExtra("CroppedUri", Uri.fromFile(file));
            in.putExtra("OriginalImageUri", imageUri);
            // in.putExtra("URI", imageUri);
            startActivity(in);
        } else {
            Intent in = new Intent(FreeHandCropActivity.this, FreeHandCropAdjust.class);
            in.putExtra("CroppedUri", Uri.fromFile(file));
            in.putExtra("OriginalImageUri", imageUri);
            // in.putExtra("URI", imageUri);
            in.putExtra(IDENTIFIER, identifier_data);
            startActivity(in);
        }


    }


    public Uri getImageUri(Context inContext, Bitmap inImage) {
//        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

//        String root = Environment.getExternalStorageDirectory().getPath();
        try {
            File file = File.createTempFile("cutout_tmp", "png", Environment.getExternalStorageDirectory());
            FileOutputStream out = new FileOutputStream(file);
            inImage.compress(Bitmap.CompressFormat.PNG, 95, out);

        } catch (IOException e) {
            CrashReport.convertAndWriteExceptionToCrashReport(e, getApplicationContext());
            e.printStackTrace();
        }
        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
//
//        String root = Environment.getExternalStorageDirectory().getPath();
//        String fname = "Image4.png";
//        File file = new File (root, fname);
//        FileOutputStream out=null;
//        try {
//            out = new FileOutputStream(file);
//        } catch (FileNotFoundException e) {
//            e.printStackTrace();
//        }
//        mBitmap.setHasAlpha(true);
//
//        inImage.compress(Bitmap.CompressFormat.PNG, 100, out);
//        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
//        return Uri.parse(path);

    }


    public double getDistanceBetweenPoints(Point point1, Point point2) {
        double distance = Math.sqrt((point2.x - point1.x) * (point2.x - point1.x) + (point2.y - point1.y) * (point2.y - point1.y));
        return distance;
    }


    public void goBack(View view) {
        super.onBackPressed();
    }

    public void resetView() {
        mSomeView.resetView();
    }

//    private Bitmap addWhiteBorder(Bitmap bmp, int borderSize) {
//        Bitmap bmpWithBorder = Bitmap.createBitmap(bmp.getWidth() + borderSize * 2, bmp.getHeight() + borderSize * 2, bmp.getConfig());
//        Canvas canvas = new Canvas(bmpWithBorder);
//        canvas.drawColor(Color.BLUE);
//        canvas.drawBitmap(bmp, borderSize, borderSize, null);
//        return bmpWithBorder;
//    }

    public Bitmap addWhiteBorder(Bitmap Src, int padding_x) {
        int padding_y=padding_x;
        Bitmap outputimage = Bitmap.createBitmap(Src.getWidth() + padding_x,Src.getHeight() + padding_y, Bitmap.Config.ARGB_8888);
        Canvas can = new Canvas(outputimage);
        can.drawARGB(FF,FF,FF,00); //This represents White color
        can.drawBitmap(Src, padding_x, padding_y, null);
        return outputimage;
    }

}

