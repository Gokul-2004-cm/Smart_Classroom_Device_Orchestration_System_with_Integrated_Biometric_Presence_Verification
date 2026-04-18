package com.activeclassroom.app.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class FaceRecognitionHelper {

    private static final String TAG = "FaceRecognitionHelper";

    // Model file names (must match files in assets/)
    private static final String ARCFACE_MODEL = "arcface.tflite";
    private static final String SILENT_FACE_MODEL = "silent_face.tflite";

    // Model input sizes
    private static final int ARCFACE_INPUT_SIZE = 112;
    private static final int SILENT_FACE_INPUT_SIZE = 80;

    // Thresholds
    private static final float MATCH_THRESHOLD = 0.50f;
    private static final float LIVENESS_THRESHOLD = 0.50f;

    private Interpreter arcfaceInterpreter;
    private Interpreter silentFaceInterpreter;
    private boolean isLoaded = false;

    // ─── Constructor ──────────────────────────────────────────
    public FaceRecognitionHelper(Context context) {
        try {
            arcfaceInterpreter = new Interpreter(
                    loadModelFile(context, ARCFACE_MODEL));
            silentFaceInterpreter = new Interpreter(
                    loadModelFile(context, SILENT_FACE_MODEL));
            isLoaded = true;
            Log.d(TAG, "✅ Both models loaded successfully");
        } catch (IOException e) {
            Log.e(TAG, "❌ Failed to load models: " + e.getMessage());
            isLoaded = false;
        }
    }

    // ─── Load model from assets ────────────────────────────────
    private MappedByteBuffer loadModelFile(
            Context context, String modelName) throws IOException {
        android.content.res.AssetFileDescriptor fileDescriptor =
                context.getAssets().openFd(modelName);
        FileInputStream inputStream =
                new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        return fileChannel.map(
                FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    // ─── Check if models loaded ────────────────────────────────
    public boolean isLoaded() {
        return isLoaded;
    }

    // ─── LIVENESS CHECK ───────────────────────────────────────
    // Returns true if face is REAL, false if FAKE
    public boolean isRealFace(Bitmap faceBitmap) {
        if (!isLoaded) {
            Log.e(TAG, "Models not loaded!");
            return false;
        }

        // Resize to 80x80
        Bitmap resized = Bitmap.createScaledBitmap(
                faceBitmap, SILENT_FACE_INPUT_SIZE,
                SILENT_FACE_INPUT_SIZE, true);

        // Convert to ByteBuffer
        ByteBuffer inputBuffer = bitmapToByteBuffer(
                resized, SILENT_FACE_INPUT_SIZE);

        // Output: [1, 3] → [FAKE, REAL, UNKNOWN]
        float[][] output = new float[1][3];
        silentFaceInterpreter.run(inputBuffer, output);

        float fakeScore  = output[0][0];
        float realScore  = output[0][1];
        float unknScore  = output[0][2];

        Log.d(TAG, "Liveness → FAKE:" + fakeScore
                + " REAL:" + realScore + " UNK:" + unknScore);

        // REAL if realScore > threshold AND realScore is highest
        boolean isReal = (realScore > LIVENESS_THRESHOLD)
                && (realScore > fakeScore);
        Log.d(TAG, isReal ? "✅ REAL face" : "❌ FAKE face");
        return isReal;
    }

    // ─── EXTRACT FACE EMBEDDING ───────────────────────────────
    // Returns 512-D float array
    public float[] extractEmbedding(Bitmap faceBitmap) {
        if (!isLoaded) {
            Log.e(TAG, "Models not loaded!");
            return null;
        }

        // Resize to 112x112
        Bitmap resized = Bitmap.createScaledBitmap(
                faceBitmap, ARCFACE_INPUT_SIZE,
                ARCFACE_INPUT_SIZE, true);

        // Convert to ByteBuffer
        ByteBuffer inputBuffer = bitmapToByteBuffer(
                resized, ARCFACE_INPUT_SIZE);

        // Output: [1, 512]
        float[][] output = new float[1][512];
        arcfaceInterpreter.run(inputBuffer, output);

        Log.d(TAG, "✅ Embedding extracted, size: "
                + output[0].length);
        return output[0];
    }

    // ─── COSINE SIMILARITY ────────────────────────────────────
    // Compare two embeddings, returns 0.0 to 1.0
    public float cosineSimilarity(float[] emb1, float[] emb2) {
        if (emb1 == null || emb2 == null
                || emb1.length != emb2.length) {
            return 0f;
        }

        double dot = 0, norm1 = 0, norm2 = 0;
        for (int i = 0; i < emb1.length; i++) {
            dot   += emb1[i] * emb2[i];
            norm1 += emb1[i] * emb1[i];
            norm2 += emb2[i] * emb2[i];
        }

        if (norm1 == 0 || norm2 == 0) return 0f;

        float similarity = (float)(dot /
                (Math.sqrt(norm1) * Math.sqrt(norm2)));
        Log.d(TAG, "Cosine similarity: " + similarity);
        return similarity;
    }

    // ─── IS MATCH ─────────────────────────────────────────────
    // Returns true if similarity > threshold
    public boolean isMatch(float[] emb1, float[] emb2) {
        float similarity = cosineSimilarity(emb1, emb2);
        boolean matched = similarity > MATCH_THRESHOLD;
        Log.d(TAG, matched
                ? "✅ MATCH (" + similarity + ")"
                : "❌ NO MATCH (" + similarity + ")");
        return matched;
    }

    // ─── BITMAP TO BYTEBUFFER ─────────────────────────────────
    private ByteBuffer bitmapToByteBuffer(
            Bitmap bitmap, int inputSize) {

        // 4 bytes per float, 3 channels (RGB)
        ByteBuffer buffer = ByteBuffer.allocateDirect(
                4 * inputSize * inputSize * 3);
        buffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[inputSize * inputSize];
        bitmap.getPixels(pixels, 0, inputSize, 0, 0,
                inputSize, inputSize);

        for (int pixel : pixels) {
            // Extract RGB, normalize to [-1, 1]
            float r = ((pixel >> 16) & 0xFF) / 127.5f - 1.0f;
            float g = ((pixel >> 8)  & 0xFF) / 127.5f - 1.0f;
            float b = ( pixel        & 0xFF) / 127.5f - 1.0f;
            buffer.putFloat(r);
            buffer.putFloat(g);
            buffer.putFloat(b);
        }

        buffer.rewind();
        return buffer;
    }

    // ─── CLEANUP ──────────────────────────────────────────────
    public void close() {
        if (arcfaceInterpreter != null) {
            arcfaceInterpreter.close();
        }
        if (silentFaceInterpreter != null) {
            silentFaceInterpreter.close();
        }
        Log.d(TAG, "Models closed");
    }
}