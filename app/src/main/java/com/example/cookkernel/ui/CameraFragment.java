package com.example.cookkernel.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import com.example.cookkernel.R;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

 /**
 * @author Omar Mohamed
 */
public class CameraFragment extends Fragment {

    private PreviewView viewFinder;
    private ExecutorService cameraExecutor;
    private androidx.camera.core.ImageCapture imageCapture;
    private java.util.Set<String> collectedIngredients = new java.util.HashSet<>();

    private com.google.android.material.chip.ChipGroup chipGroup;
    private android.widget.Button btnDone;
    private android.widget.ImageButton btnTakePhoto;
    private android.widget.ProgressBar progressBar;
    private android.widget.TextView tvStatusHint;

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startCamera();
                } else {
                    Toast.makeText(getContext(), "Camera permission required", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).navigateUp();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_camera, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewFinder = view.findViewById(R.id.viewFinder);
        chipGroup = view.findViewById(R.id.chip_group_scanned);
        btnDone = view.findViewById(R.id.btn_done_scanning);
        btnTakePhoto = view.findViewById(R.id.btn_take_photo);
        progressBar = view.findViewById(R.id.progress_bar_analysis);
        tvStatusHint = view.findViewById(R.id.tv_status_hint);

        cameraExecutor = Executors.newSingleThreadExecutor();

        view.findViewById(R.id.btn_close_camera)
                .setOnClickListener(v -> Navigation.findNavController(view).navigateUp());

        // Done Button finishes scanning and returns list
        btnDone.setOnClickListener(v -> {
            navigateBackWithResult(new java.util.ArrayList<>(collectedIngredients));
        });

        btnTakePhoto.setOnClickListener(v -> takePhoto());

        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider
                .getInstance(requireContext());

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                imageCapture = new androidx.camera.core.ImageCapture.Builder()
                        .setCaptureMode(androidx.camera.core.ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(getViewLifecycleOwner(), cameraSelector, preview, imageCapture);

            } catch (ExecutionException | InterruptedException e) {
                Log.e("CameraFragment", "Use case binding failed", e);
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void takePhoto() {
        if (imageCapture == null)
            return;

        // Show loading state
        btnTakePhoto.setEnabled(false);
        btnTakePhoto.setAlpha(0.5f);
        progressBar.setVisibility(View.VISIBLE);
        tvStatusHint.setText("Analyzing...");

        // Create temporary file
        java.io.File photoFile = new java.io.File(requireContext().getCacheDir(), "ingredient_analyis.jpg");
        androidx.camera.core.ImageCapture.OutputFileOptions outputOptions = new androidx.camera.core.ImageCapture.OutputFileOptions.Builder(
                photoFile).build();

        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(requireContext()),
                new androidx.camera.core.ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(
                            @NonNull androidx.camera.core.ImageCapture.OutputFileResults outputFileResults) {
                        uploadImageForAnalysis(photoFile);
                    }

                    @Override
                    public void onError(@NonNull androidx.camera.core.ImageCaptureException exception) {
                        Log.e("CameraFragment", "Photo capture failed: " + exception.getMessage(), exception);
                        resetUI();
                        Toast.makeText(requireContext(), "Capture failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void uploadImageForAnalysis(java.io.File photoFile) {
        // Convert file to Base64
        String base64Image = null;
        try {
            java.io.FileInputStream fileInputStream = new java.io.FileInputStream(photoFile);
            byte[] bytes = new byte[(int) photoFile.length()];
            fileInputStream.read(bytes);
            fileInputStream.close();
            base64Image = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP);
        } catch (java.io.IOException e) {
            Log.e("CameraFragment", "File read failed", e);
            resetUI();
            tvStatusHint.setText("Error reading file");
            return;
        }

        // Construct Request
        com.example.cookkernel.data.model.ClarifaiRequest.Image image = new com.example.cookkernel.data.model.ClarifaiRequest.Image(
                base64Image);
        com.example.cookkernel.data.model.ClarifaiRequest.Data data = new com.example.cookkernel.data.model.ClarifaiRequest.Data(
                image);
        com.example.cookkernel.data.model.ClarifaiRequest.Input input = new com.example.cookkernel.data.model.ClarifaiRequest.Input(
                data);
        java.util.List<com.example.cookkernel.data.model.ClarifaiRequest.Input> inputs = new java.util.ArrayList<>();
        inputs.add(input);

        com.example.cookkernel.data.model.ClarifaiRequest requestBody = new com.example.cookkernel.data.model.ClarifaiRequest(
                inputs);

        // Call API
        com.example.cookkernel.network.ApiClient.getClarifaiService()
                .predictFood("Key 961c494c08ef47ea9f01bbc27b7b0ffa", requestBody)
                .enqueue(new retrofit2.Callback<com.example.cookkernel.data.model.ClarifaiResponse>() {
                    @Override
                    public void onResponse(retrofit2.Call<com.example.cookkernel.data.model.ClarifaiResponse> call,
                            retrofit2.Response<com.example.cookkernel.data.model.ClarifaiResponse> response) {
                        resetUI();
                        if (response.isSuccessful() && response.body() != null) {
                            java.util.List<com.example.cookkernel.data.model.ClarifaiResponse.Output> outputs = response
                                    .body().getOutputs();
                            if (outputs != null && !outputs.isEmpty()) {
                                java.util.List<com.example.cookkernel.data.model.ClarifaiResponse.Concept> concepts = outputs
                                        .get(0).getData().getConcepts();

                                int foundCount = 0;
                                StringBuilder foundText = new StringBuilder("Found: ");

                                for (com.example.cookkernel.data.model.ClarifaiResponse.Concept concept : concepts) {
                                    if (concept.getValue() > 0.90) { // Strict 90% confidence
                                        addIngredientChip(concept.getName());
                                        if (foundCount > 0)
                                            foundText.append(", ");
                                        foundText.append(concept.getName());
                                        foundCount++;
                                        break; // Strict Limit: Top 1 Best Match only
                                    }
                                }

                                if (foundCount > 0) {
                                    tvStatusHint.setText(foundText.toString());
                                } else {
                                    tvStatusHint.setText("No clear food match.");
                                }
                            } else {
                                tvStatusHint.setText("No output data.");
                            }
                        } else {
                            try {
                                String errorBody = response.errorBody() != null ? response.errorBody().string()
                                        : "Unknown error";
                                Log.e("CameraFragment", "API Error: " + response.code() + " " + errorBody);
                                tvStatusHint.setText("Error: " + response.code());
                            } catch (Exception e) {
                                tvStatusHint.setText("Error: " + response.code());
                            }
                        }
                    }

                    @Override
                    public void onFailure(retrofit2.Call<com.example.cookkernel.data.model.ClarifaiResponse> call,
                            Throwable t) {
                        resetUI();
                        Log.e("CameraFragment", "API call failed", t);
                        tvStatusHint.setText("Fail: " + t.getMessage());
                    }
                });
    }

    private void resetUI() {
        if (getContext() == null)
            return;
        btnTakePhoto.setEnabled(true);
        btnTakePhoto.setAlpha(1.0f);
        progressBar.setVisibility(View.GONE);
    }

    // Helper to add chip on UI thread
    private void addIngredientChip(String text) {
        // Capitalize first letter
        String formattedText = text.substring(0, 1).toUpperCase() + text.substring(1);

        if (collectedIngredients.contains(formattedText.toLowerCase()))
            return;
        collectedIngredients.add(formattedText.toLowerCase());

        com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(getContext());
        chip.setText(formattedText);
        chip.setCloseIconVisible(true);
        chip.setOnCloseIconClickListener(v -> {
            chipGroup.removeView(chip);
            collectedIngredients.remove(formattedText.toLowerCase());
            btnDone.setText("Done (" + collectedIngredients.size() + ")");
        });
        chipGroup.addView(chip);
        btnDone.setText("Done (" + collectedIngredients.size() + ")");
    }

    private void navigateBackWithResult(java.util.ArrayList<String> ingredients) {
        viewFinder.post(() -> {
            NavController navController = Navigation.findNavController(requireView());
            navController.getPreviousBackStackEntry().getSavedStateHandle().set("scanned_ingredients_list",
                    ingredients);
            navController.navigateUp();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
    }
}
