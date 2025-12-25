package com.fastscan.qrcode.ui.home;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.appcompat.app.AppCompatActivity;

import android.view.ScaleGestureDetector;
import com.google.android.material.textfield.TextInputEditText;
import com.google.common.util.concurrent.ListenableFuture;

import com.fastscan.qrcode.databinding.FragmentHomeBinding;
import com.fastscan.qrcode.permission.HandlerPermission;
import com.fastscan.qrcode.permission.Permission;
import android.widget.Button;

import com.fastscan.qrcode.R;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import android.annotation.SuppressLint;
import android.widget.ImageButton;
import java.util.List;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.widget.Toast;
import java.io.IOException;
import com.fastscan.qrcode.qrcode.QRCode;
import com.fastscan.qrcode.qrcode.QRCodeData;
import com.fastscan.qrcode.qrcode.CustomType;
import com.fastscan.qrcode.storage.GlobalVariables;


public class HomeFragment extends Fragment implements HandlerPermission.PermissionCallback  {
    private static final String TAG = "HomeFragment.qrcode";
    private static final int PICK_IMAGE = 102;
    private FragmentHomeBinding binding;

    private Camera camera;
    private Preview preview;
    private ProcessCameraProvider cameraProvider;
    private ScaleGestureDetector scaleGestureDetector;
    private HandlerPermission permissionHandler; 
    private Permission permission;
    private float scaleFactor = 1f;
    private boolean isFlashOn = false;
    private ImageButton flashImageButton;
    private BarcodeScanner barcodeScanner;
    private boolean isScanning = false;
    private ImageAnalysis imageAnalysis;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);



                // Khởi tạo scanner với các format hỗ trợ
        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_AZTEC,
                Barcode.FORMAT_DATA_MATRIX,
                Barcode.FORMAT_PDF417,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_ITF,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build();
        barcodeScanner = BarcodeScanning.getClient(options);
        
        permissionHandler = HandlerPermission.getInstance();
        permissionHandler.setPermissionCallback(this, this);
        permissionHandler.handleCameraPermission(this);

    }


    private void initBarcodeScanner() {
        if (barcodeScanner == null) {
            BarcodeScannerOptions options = new BarcodeScannerOptions.Builder()
                .setBarcodeFormats(
                    Barcode.FORMAT_QR_CODE,
                    Barcode.FORMAT_AZTEC,
                    Barcode.FORMAT_DATA_MATRIX,
                    Barcode.FORMAT_PDF417,
                    Barcode.FORMAT_CODE_128,
                    Barcode.FORMAT_CODE_39,
                    Barcode.FORMAT_EAN_13,
                    Barcode.FORMAT_EAN_8,
                    Barcode.FORMAT_ITF,
                    Barcode.FORMAT_UPC_A,
                    Barcode.FORMAT_UPC_E
                )
                .build();
            barcodeScanner = BarcodeScanning.getClient(options);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {  // Thêm kiểm tra này
            checkCameraPermission();
        }
    }


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                            ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // Khởi tạo scale gesture detector
        scaleGestureDetector = new ScaleGestureDetector(requireContext(), 
            new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    if (camera != null) {
                        float scale = camera.getCameraInfo().getZoomState().getValue().getZoomRatio();
                        float newScale = scale * detector.getScaleFactor();
                        camera.getCameraControl().setZoomRatio(newScale);
                    }
                    return true;
                }
            });

        // Xử lý touch events cho zoom
        binding.viewFinder.setOnTouchListener((view, event) -> {
            scaleGestureDetector.onTouchEvent(event);
            return true;
        });

        // Set up click listener cho nút mở cài đặt
        binding.openSettingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            Uri uri = Uri.fromParts("package", requireActivity().getPackageName(), null);
            intent.setData(uri);
            startActivity(intent);
        });


        // click vào buttom mã vạch
        binding.manualButton.setOnClickListener(v -> {
            showBarcodeInputDialog();
        });
        flashImageButton = (ImageButton) binding.flashButton.getChildAt(0);
        binding.flashButton.setOnClickListener(v -> toggleFlash());


        // click button chọn ảnh để quét
        binding.galleryButton.setOnClickListener(v -> openGallery());

        // Kiểm tra quyền camera sau khi binding đã được khởi tạo
        checkCameraPermission();

        return root;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            scanQRFromImage(imageUri);
        }
    }

    private void scanQRFromImage(Uri imageUri) {
        try {
            InputImage image = InputImage.fromFilePath(requireContext(), imageUri);
            
            initBarcodeScanner();
            
            barcodeScanner.process(image)
                .addOnSuccessListener(barcodes -> {

                    
                    if (!barcodes.isEmpty()) {
                        Barcode barcode = barcodes.get(0);
                        String qrResultValue = barcode.getRawValue();


                        Log.d(TAG, "========= Barcode Info =========");
                        Log.d(TAG, "Raw Value: " + barcode.getRawValue());
                        Log.d(TAG, "barcode.getValueType()1: " + barcode.getValueType());

                   

                        if (qrResultValue != null && !qrResultValue.isEmpty()) {

                                    QRCode qrCode = new QRCode(barcode);
                                    handleScannedResult(qrCode);
                        } else {
                            Toast.makeText(requireContext(), 
                                getString(R.string.qr_not_found), 
                                Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(requireContext(), 
                            getString(R.string.qr_not_found), 
                            Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error scanning QR from image", e);
                    Toast.makeText(requireContext(), 
                        getString(R.string.scan_error), 
                        Toast.LENGTH_SHORT).show();
                });
        } catch (IOException e) {
            Log.e(TAG, "Error creating input image", e);
            Toast.makeText(requireContext(), 
                getString(R.string.read_error), 
                Toast.LENGTH_SHORT).show();
        }
    }


    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }
    private void toggleFlash() {
        if (camera != null && camera.getCameraInfo().hasFlashUnit()) {
            isFlashOn = !isFlashOn;
            camera.getCameraControl().enableTorch(isFlashOn);
            
            // Cập nhật UI của nút flash
            updateFlashButtonUI();
        }
    }

    private void updateFlashButtonUI() {
        if (isFlashOn) {
            flashImageButton.setImageResource(R.drawable.ic_flash_on);
        } else {
            flashImageButton.setImageResource(R.drawable.ic_flash_off);
        }
    }


    private void startCamera() {

        // Đảm bảo scanner được khởi tạo
        initBarcodeScanner();

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = 
            ProcessCameraProvider.getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                
                // Cấu hình preview để full màn hình
                preview = new Preview.Builder()
                    .setTargetRotation(binding.viewFinder.getDisplay().getRotation())
                    .build();

                preview.setSurfaceProvider(binding.viewFinder.getSurfaceProvider());


                // Thêm ImageAnalysis để quét mã
                imageAnalysis = new ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build();

                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(requireContext()), 
                    new BarcodeAnalyzer());


                CameraSelector cameraSelector = new CameraSelector.Builder()
                    .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                    .build();

                try {
                    // Unbind use cases trước khi rebind
                    cameraProvider.unbindAll();

                    // Bind use cases vào camera
                    camera = cameraProvider.bindToLifecycle(
                        getViewLifecycleOwner(),
                        cameraSelector,
                        preview,
                        imageAnalysis
                    );

                    // Kiểm tra và cập nhật trạng thái flash khi camera được khởi tạo
                    if (camera.getCameraInfo().hasFlashUnit()) {
                        binding.flashButton.setVisibility(View.VISIBLE);
                        camera.getCameraControl().enableTorch(isFlashOn);
                        updateFlashButtonUI();
                    } else {
                        binding.flashButton.setVisibility(View.GONE);
                    }


                    // Cấu hình camera để full màn hình
                    binding.viewFinder.setImplementationMode(PreviewView.ImplementationMode.PERFORMANCE);
                    binding.viewFinder.setScaleType(PreviewView.ScaleType.FILL_CENTER);

                } catch (Exception e) {
                    Log.e(TAG, "Use case binding failed", e);
                }

            } catch (Exception e) {
                Log.e(TAG, "Error starting camera", e);
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

     // Analyzer class để quét mã
    private class BarcodeAnalyzer implements ImageAnalysis.Analyzer {
        @Override
        public void analyze(@NonNull ImageProxy imageProxy) {
            if (isScanning) {
                imageProxy.close();
                return;
            }

            @SuppressLint("UnsafeOptInUsageError")
            InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(),
                imageProxy.getImageInfo().getRotationDegrees()
            );

            isScanning = true;
          barcodeScanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    if (!barcodes.isEmpty()) {
                        Barcode barcode = barcodes.get(0);
                        QRCode qrCode = new QRCode(barcode);
                        handleScannedResult(qrCode);
                    }
                })
                .addOnFailureListener(e -> Log.e(TAG, "Barcode scanning failed", e))
                .addOnCompleteListener(task -> {
                    isScanning = false;
                    imageProxy.close();
                });
            }
    }

    // Helper method để chuyển đổi format code thành string
    private String getBarcodeFormat(int format) {
        switch (format) {
            case Barcode.FORMAT_QR_CODE: return "QR_CODE";
            case Barcode.FORMAT_AZTEC: return "AZTEC";
            case Barcode.FORMAT_CODABAR: return "CODABAR";
            case Barcode.FORMAT_CODE_39: return "CODE_39";
            case Barcode.FORMAT_CODE_93: return "CODE_93";
            case Barcode.FORMAT_CODE_128: return "CODE_128";
            case Barcode.FORMAT_DATA_MATRIX: return "DATA_MATRIX";
            case Barcode.FORMAT_EAN_8: return "EAN_8";
            case Barcode.FORMAT_EAN_13: return "EAN_13";
            case Barcode.FORMAT_ITF: return "ITF";
            case Barcode.FORMAT_PDF417: return "PDF417";
            case Barcode.FORMAT_UPC_A: return "UPC_A";
            case Barcode.FORMAT_UPC_E: return "UPC_E";
            default: return "UNKNOWN";
        }
    }

    private void handleScannedResult(QRCode qrCode) {
        requireActivity().runOnUiThread(() -> {
            if (barcodeScanner != null) {
                barcodeScanner.close();
                barcodeScanner = null;
            }
                   // Lưu kết quả vào GlobalVariables
            GlobalVariables.getInstance().addScannedQRCode(qrCode);
            HomeFragmentDirections.ActionHomeToQrResult action = 
                HomeFragmentDirections.actionHomeToQrResult(qrCode);
            Navigation.findNavController(requireView()).navigate(action);
        });
    }



    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (barcodeScanner != null) {
            barcodeScanner.close();
            barcodeScanner = null;
        }
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        permissionHandler.removePermissionCallback(this);
        binding = null;
        isScanning = false;
    }

    @Override
    public void onPermissionGranted(int requestCode) {
        if (requestCode == Permission.CAMERA_PERMISSION_CODE) {
            checkCameraPermission();
        }
    }

    @Override
    public void onPermissionDenied(int requestCode) {
        Log.d(TAG,"onPermissionDenied" + requestCode);

        if (requestCode == Permission.CAMERA_PERMISSION_CODE) {
            // Toast.makeText(requireContext(), "Camera permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        Log.d(TAG,"onRequestPermissionsResult" + requestCode);
        permissionHandler.handlePermissionResult(requireContext(),requestCode, grantResults);
    }

    @Override
    public void onPause() {
        super.onPause();
        // Đóng scanner và unbind camera khi pause
        if (barcodeScanner != null) {
            barcodeScanner.close();
            barcodeScanner = null;
        }
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
        isScanning = false;
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
        }
    }


    private void checkCameraPermission() {
        if (binding == null) return;
        
        if (permission.hasCameraPermission(requireContext())) {
            // Có quyền camera
            binding.cameraPermissionLayout.setVisibility(View.GONE);
            binding.cameraPreviewContainer.setVisibility(View.VISIBLE);
            startCamera();
        } else {
            // Chưa có quyền camera
            binding.cameraPermissionLayout.setVisibility(View.VISIBLE);
            binding.cameraPreviewContainer.setVisibility(View.GONE);
        }
    }


    private void showBarcodeInputDialog() {
        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.dialog_manual_barcode);
        
        Button cancelButton = dialog.findViewById(R.id.cancelButton);
        Button searchButton = dialog.findViewById(R.id.searchButton);
        TextInputEditText barcodeInput = dialog.findViewById(R.id.barcodeInput);
        
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        
        searchButton.setOnClickListener(v -> {
            String inputValue = barcodeInput.getText().toString();
            if (!inputValue.isEmpty()) {
                dialog.dismiss();
                
                // Tạo QRCode object với type là BAR_CODE
                QRCodeData data = new QRCodeData();
                data.setRawValue(inputValue);
                data.setValueType(Barcode.TYPE_TEXT);
  
                QRCode qrCode = new QRCode(
                    CustomType.BAR_CODE,
                    Barcode.TYPE_TEXT,
                    inputValue,
                    data
                );

                Log.d(TAG, "qrCode data" +qrCode.getQrCodeData().getRawValue() );
                // Log.d(TAG, "Before navigation - QR Code type: " + qrCode.getCustomType());
                // Log.d(TAG, "Before navigation - QR Code data: " + qrCode.getQrCodeData().toString());
                // Log.d(TAG, "Before navigation - QR Code title: " + qrCode.getTitleView());

                // Navigate sử dụng Safe Args
                HomeFragmentDirections.ActionHomeToQrResult action = 
                    HomeFragmentDirections.actionHomeToQrResult(qrCode);
                Navigation.findNavController(requireView()).navigate(action);
            }
        });
        
        dialog.show();
    }

}