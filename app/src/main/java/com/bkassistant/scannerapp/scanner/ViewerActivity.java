package com.bkassistant.scannerapp.scanner;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Point;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Parcelable;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bkassistant.scannerapp.R;
import com.bkassistant.scannerapp.scanner.documentfilter.DocumentFilter;
import com.dynamsoft.core.CoreException;
import com.dynamsoft.core.EnumImagePixelFormat;
import com.dynamsoft.core.ImageData;
import com.dynamsoft.core.Quadrilateral;
import com.dynamsoft.ddn.DocumentNormalizer;
import com.dynamsoft.ddn.DocumentNormalizerException;
import com.dynamsoft.ddn.NormalizedImageResult;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.jsibbold.zoomage.ZoomageView;

import net.alhazmy13.imagefilter.ImageFilter;

import org.opencv.android.Utils;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Objects;

public class ViewerActivity extends AppCompatActivity {
    public static String EXTRA_KEY_OPEN_FORM = "open.from.screen";
    public static String OPEN_FROM_DOCUMENT_SCAN  = "document.scan";
    public static String OPEN_FROM_DL_SCAN  = "dl.scan";

    public static String EXTRA_KEY_DOC_NAME = "key.doc.name";

    private ZoomageView normalizedImageView;
    private Point[] points;
    private Bitmap rawImage;
    private Bitmap normalized;
    private DocumentNormalizer ddn;
    private int rotation = 0;

    private static final String[] WRITE_EXTERNAL_STORAGE_PERMISSION = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE};
    private static final String[] WRITE_EXTERNAL_STORAGE_PERMISSION2 = new String[]{Manifest.permission.READ_MEDIA_IMAGES};
    private static final int WRITE_EXTERNAL_STORAGE_REQUEST_CODE = 10;
    DocumentFilter documentFilter;
    TextView g1, g2, g3, g4;
    Bitmap gb1;
    ImageView imageView;
    TextInputEditText docNameEditText;
    private boolean isFiltered = false;

    private boolean isDocumentNameRequired = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewer);

        g1 = findViewById(R.id.g1);
        g2 = findViewById(R.id.g2);
        g3 = findViewById(R.id.g3);
        g4 = findViewById(R.id.g4);
        docNameEditText = findViewById(R.id.docNameEditText);
        imageView = findViewById(R.id.image);
        TextView doneTextView = findViewById(R.id.doneTextView);
        TextView filterTextView = findViewById(R.id.filterTextView);
        AppCompatImageView back = findViewById(R.id.back);

        back.setOnClickListener(v -> {
            setResult(RESULT_FIRST_USER);
            finish();
        });

        documentFilter = new DocumentFilter();

        if(getIntent().hasExtra(EXTRA_KEY_OPEN_FORM)){
            if(Objects.equals(getIntent().getStringExtra(EXTRA_KEY_OPEN_FORM), OPEN_FROM_DOCUMENT_SCAN)){
                isDocumentNameRequired = true;
                ((TextInputLayout)findViewById(R.id.docNameEditTextContainer)).setVisibility(View.VISIBLE);
            }
        }


        Uri fileUri = Uri.parse(getIntent().getStringExtra("fileUri"));
        gb1 = getBitmapFromUri(this, fileUri);

        g1.setOnClickListener(v -> {
            setPosition(1);
            documentFilter.getLightenFilter(gb1, bitmap -> {
                normalized = bitmap;
                imageView.setImageBitmap(bitmap);
            });
        });
        g2.setOnClickListener(v -> {
            setPosition(2);
            documentFilter.getGreyScaleFilter(gb1, bitmap -> {
                normalized = bitmap;
                imageView.setImageBitmap(bitmap);
            });
        });
        g3.setOnClickListener(v -> {
            setPosition(3);
            documentFilter.getBlackAndWhiteFilter(gb1, bitmap -> {
                normalized = bitmap;
                imageView.setImageBitmap(bitmap);
            });
        });
        g4.setOnClickListener(v -> {
            setPosition(4);
            documentFilter.getMagicFilter(gb1, bitmap -> {
                normalized = bitmap;
                imageView.setImageBitmap(bitmap);
            });
        });
        //g5.setOnClickListener(v -> documentFilter.getShadowRemoval(gb1, bitmap -> imageView.setImageBitmap(bitmap)));

        doneTextView.setOnClickListener(v -> {
            String docName = docNameEditText.getText().toString();
            if(docName.trim().isEmpty() && isDocumentNameRequired){
                Toast.makeText(this, "Please add document name.", Toast.LENGTH_SHORT).show();
                return;
            }
            if(isDocumentNameRequired && docName.length() < 3){
                Toast.makeText(this, "Minimum 3 characters required.", Toast.LENGTH_SHORT).show();
                return;
            }


            if (hasStoragePermission()) {
                if (isFiltered) {
                    saveImage(normalized);
                } else {
                    saveImage(gb1);
                }
            } else {
                requestPermission();
            }
        });

        filterTextView.setOnClickListener(v -> {
            if (isFiltered) {
                isFiltered = false;
                imageView.setImageBitmap(gb1);
                filterTextView.setText("APPLY FILTER");
            } else {
                filterTextView.setText("SHOW ORIGINAL");
                isFiltered = true;

                /*normalized = ImageFilter.applyFilter(gb1, ImageFilter.Filter.SOFT_GLOW);
                imageView.setImageBitmap(normalized);*/

                documentFilter.getGreyScaleFilter(gb1, bitmap -> {
                    documentFilter.getMagicFilter(bitmap, bitmap2 -> {
                        normalized = bitmap2;
                        imageView.setImageBitmap(bitmap2);
                    });
                });
            }
        });

        /*
//Button rotateButton = findViewById(R.id.rotateButton);
        TextView saveImageButton = findViewById(R.id.saveImageButton);

        *//*rotateButton.setOnClickListener(v -> {
            rotation = rotation + 90;
            if (rotation == 360) {
                rotation = 0;
            }
            normalizedImageView.setRotation(rotation);
        });*//*

        saveImageButton.setOnClickListener(v -> {
            if (hasStoragePermission()) {
                saveImage(normalized);
            } else {
                requestPermission();
            }
        });

        RadioGroup filterRadioGroup = findViewById(R.id.filterRadioGroup);
        filterRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.binaryRadioButton) {
                updateSettings(R.raw.binary_template);
            } else if (checkedId == R.id.grayscaleRadioButton) {
                updateSettings(R.raw.gray_template);
            } else {
                updateSettings(R.raw.color_template);
            }
            normalize();
        });

        normalizedImageView = findViewById(R.id.normalizedImageView);
        try {
            ddn = new DocumentNormalizer();
        } catch (DocumentNormalizerException e) {
            e.printStackTrace();
        }
        loadImageAndPoints();*/

        //g1.performClick();


        /*normalized = gb1;
        imageView.setImageBitmap(gb1);*/
        imageView.setImageBitmap(gb1);
    }

    public void setPosition(int position) {
        g1.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E1DFDF")));
        g2.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E1DFDF")));
        g3.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E1DFDF")));
        g4.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E1DFDF")));

        g1.setTextColor(ColorStateList.valueOf(Color.parseColor("#000000")));
        g2.setTextColor(ColorStateList.valueOf(Color.parseColor("#000000")));
        g3.setTextColor(ColorStateList.valueOf(Color.parseColor("#000000")));
        g4.setTextColor(ColorStateList.valueOf(Color.parseColor("#000000")));

        if (position == 1) {
            g1.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1935CF")));
            g1.setTextColor(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        } else if (position == 2) {
            g2.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1935CF")));
            g2.setTextColor(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        } else if (position == 3) {
            g3.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1935CF")));
            g3.setTextColor(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        } else if (position == 4) {
            g4.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#1935CF")));
            g4.setTextColor(ColorStateList.valueOf(Color.parseColor("#FFFFFF")));
        }
    }

    private void loadImageAndPoints() {
        Uri uri = Uri.parse(getIntent().getStringExtra("filepath"));
        try {
            rawImage = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        int bitmapWidth = getIntent().getIntExtra("bitmapWidth", 720);
        int bitmapHeight = getIntent().getIntExtra("bitmapHeight", 1280);
        Parcelable[] parcelables = getIntent().getParcelableArrayExtra("points");
        if (parcelables != null) {
            points = new Point[parcelables.length];
            for (int i = 0; i < parcelables.length; i++) {
                points[i] = (Point) parcelables[i];
                points[i].x = points[i].x * rawImage.getWidth() / bitmapWidth;
                points[i].y = points[i].y * rawImage.getHeight() / bitmapHeight;
            }
        }

        normalize();
    }

    private void normalize() {
        Quadrilateral quad = new Quadrilateral();
        quad.points = points;
        try {
            //NormalizedImageResult result = ddn.normalize(rawImage,quad);
            int bytes = rawImage.getByteCount();
            ByteBuffer buf = ByteBuffer.allocate(bytes);
            rawImage.copyPixelsToBuffer(buf);
            ImageData imageData = new ImageData();
            imageData.bytes = buf.array();
            imageData.width = rawImage.getWidth();
            imageData.height = rawImage.getHeight();
            imageData.stride = rawImage.getRowBytes();
            imageData.format = EnumImagePixelFormat.IPF_ABGR_8888;
            NormalizedImageResult result = ddn.normalize(imageData, quad);
            normalized = result.image.toBitmap();
            normalizedImageView.setImageBitmap(normalized);
        } catch (DocumentNormalizerException | CoreException e) {
            e.printStackTrace();
        }
    }

    private void updateSettings(int id) {
        try {
            ddn.initRuntimeSettingsFromString(readTemplate(id));
        } catch (DocumentNormalizerException e) {
            e.printStackTrace();
        }
    }

    private String readTemplate(int id) {
        Resources resources = this.getResources();
        InputStream is = resources.openRawResource(id);
        byte[] buffer;
        try {
            buffer = new byte[is.available()];
            is.read(buffer);
            return new String(buffer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return "";
    }

    private void convertBitmapToImageData() {
        ImageData data = new ImageData();
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        rawImage.compress(Bitmap.CompressFormat.JPEG, 100, stream);
        byte[] byteArray = stream.toByteArray();
        data.format = EnumImagePixelFormat.IPF_RGB_888;
        data.orientation = 0;
        data.width = rawImage.getWidth();
        data.height = rawImage.getHeight();
        data.bytes = byteArray;
        data.stride = 4 * ((rawImage.getWidth() * 3 + 31) / 32);
    }

    public void saveImage(Bitmap bmp) {
        File appDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "BkAssistance");
        if (!appDir.exists()) {
            appDir.mkdir();
        }
        String fileName = System.currentTimeMillis() + ".jpg";
        File file = new File(appDir, fileName);
        try {
            FileOutputStream fos = new FileOutputStream(file);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();

            Intent returnIntent = new Intent();
            returnIntent.putExtra("filepath", file.getAbsolutePath());
            returnIntent.putExtra(EXTRA_KEY_DOC_NAME,docNameEditText.getText().toString());
            setResult(RESULT_OK, returnIntent);
            finish();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean hasStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED;
        } else {
            return (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.requestPermissions(this, WRITE_EXTERNAL_STORAGE_PERMISSION2, WRITE_EXTERNAL_STORAGE_REQUEST_CODE);
        } else {
            ActivityCompat.requestPermissions(this, WRITE_EXTERNAL_STORAGE_PERMISSION, WRITE_EXTERNAL_STORAGE_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == WRITE_EXTERNAL_STORAGE_REQUEST_CODE) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveImage(normalized);
            } else {
                Toast.makeText(this, "Please grant the permission to write external storage.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public static Bitmap getBitmapFromUri(Context context, Uri uri) {
        try {
            ContentResolver contentResolver = context.getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(uri);
            if (inputStream != null) {
                return BitmapFactory.decodeStream(inputStream);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void onBackPressed() {
        setResult(RESULT_FIRST_USER);
        finish();
    }
}