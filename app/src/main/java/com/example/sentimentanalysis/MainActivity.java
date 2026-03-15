package com.example.sentimentanalysis;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private EditText inputText;
    private Button submitButton;
    private TextView emojiResult;

    // THAY API KEY GEMINI CỦA BẠN VÀO ĐÂY (Bắt đầu bằng chữ AIzaSy...)
    private static final String GEMINI_API_KEY = "AIzaSyCwWwGQG_Gnf5rAjo2nU70HT7qbVjvOTlI";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + GEMINI_API_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputText = findViewById(R.id.inputText);
        submitButton = findViewById(R.id.submitButton);
        emojiResult = findViewById(R.id.emojiResult);

        submitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = inputText.getText().toString().trim();
                if (text.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please enter some text", Toast.LENGTH_SHORT).show();
                    return;
                }

                emojiResult.setText("⏳"); // Đang xử lý
                analyzeSentiment(text);
            }
        });
    }

    private void analyzeSentiment(String text) {
        OkHttpClient client = new OkHttpClient();
        MediaType JSON = MediaType.get("application/json; charset=utf-8");

        // Cấu trúc JSON chuẩn của Gemini API
        String jsonPayload = "{\n" +
                "  \"contents\": [{\n" +
                "    \"parts\":[{\"text\": \"You are a sentiment analysis tool. Analyze the following text (which may be in Vietnamese) and respond with EXACTLY ONE WORD: 'POSITIVE', 'NEGATIVE', or 'NEUTRAL'. Text to analyze: " + text + "\"}]\n" +
                "  }]\n" +
                "}";

        RequestBody body = RequestBody.create(jsonPayload, JSON);
        Request request = new Request.Builder()
                .url(API_URL)
                .post(body)
                .build();

        Log.e("API_DEBUG", "Đường link đang gọi là: " + request.url().toString());

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                updateUI("❌"); // Lỗi mạng (Không có internet)
                Log.e("API_ERROR", "Lỗi kết nối mạng: " + e.getMessage());
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    try {
                        String responseData = response.body().string();
                        JSONObject jsonObject = new JSONObject(responseData);

                        // Bóc tách JSON theo chuẩn của Gemini
                        String sentiment = jsonObject.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text").trim();

                        // Map kết quả ra emoji
                        String emoji;
                        if (sentiment.toUpperCase().contains("POSITIVE")) {
                            emoji = "😃";
                        } else if (sentiment.toUpperCase().contains("NEGATIVE")) {
                            emoji = "😔";
                        } else {
                            emoji = "😐";
                        }
                        updateUI(emoji);

                    } catch (Exception e) {
                        updateUI("⚠️"); // Lỗi parse JSON
                        Log.e("API_ERROR", "Lỗi đọc dữ liệu JSON: " + e.getMessage());
                    }
                } else {
                    updateUI("🚫"); // Server từ chối
                    String errorBody = response.body() != null ? response.body().string() : "Không có chi tiết";
                    Log.e("API_ERROR", "Mã lỗi: " + response.code() + " - Chi tiết từ Google: " + errorBody);
                }
            }
        });
    }

    private void updateUI(final String result) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                emojiResult.setText(result);
            }
        });
    }
}