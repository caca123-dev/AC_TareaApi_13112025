package com.example.ac_tareaapi_13112025;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ac_tareaapi_13112025.api.MeowApi;
import com.example.ac_tareaapi_13112025.api.RetrofitClient;
import com.example.ac_tareaapi_13112025.model.MeowResponse;
import com.example.ac_tareaapi_13112025.db.AppDatabase;
import com.example.ac_tareaapi_13112025.db.CatFactEntity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private Button btnFetch;
    private Button btnHistory;
    private TextView tvFact;
    private AppDatabase db;
    private ExecutorService ioExecutor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnFetch = findViewById(R.id.btnFetch);
        btnHistory = findViewById(R.id.btnHistory);
        tvFact = findViewById(R.id.tvFact);
        db = AppDatabase.getInstance(this);
        ioExecutor = Executors.newSingleThreadExecutor();

        btnFetch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                fetchFact();
            }
        });
        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
        });
    }

    private void fetchFact() {
        tvFact.setText("Cargando...");
        MeowApi api = RetrofitClient.getInstance().create(MeowApi.class);
        // Ejemplos de parámetros:
        // count: cantidad de datos (null para 1 por defecto)
        // id: obtener un id específico (null si no aplica)
        // lang: idioma (p. ej. "esp-mx" o "esp-es"); null para inglés por defecto
        Call<MeowResponse> call = api.getFacts(1, null, "esp-mx");
        call.enqueue(new Callback<MeowResponse>() {
            @Override
            public void onResponse(Call<MeowResponse> call, Response<MeowResponse> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    tvFact.setText("Error: respuesta no válida");
                    return;
                }
                MeowResponse body = response.body();
                if (body.getData() != null && !body.getData().isEmpty()) {
                    String fact = body.getData().get(0);
                    tvFact.setText(fact);
                    // Guardar en la base de datos en hilo de IO
                    ioExecutor.execute(() -> {
                        db.catFactDao().insert(new CatFactEntity(fact, System.currentTimeMillis()));
                        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Guardado en historial", Toast.LENGTH_SHORT).show());
                    });
                } else {
                    tvFact.setText("Sin datos");
                }
            }

            @Override
            public void onFailure(Call<MeowResponse> call, Throwable t) {
                tvFact.setText("Error de red");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ioExecutor != null) {
            ioExecutor.shutdown();
        }
    }
}