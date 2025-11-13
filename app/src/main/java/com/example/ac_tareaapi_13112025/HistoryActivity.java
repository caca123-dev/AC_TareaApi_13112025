package com.example.ac_tareaapi_13112025;

import android.os.Bundle;
import android.app.AlertDialog;
import android.widget.EditText;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;

import com.example.ac_tareaapi_13112025.db.AppDatabase;
import com.example.ac_tareaapi_13112025.db.CatFactEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CatFactAdapter adapter;
    private AppDatabase db;
    private ExecutorService ioExecutor;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.history_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        recyclerView = findViewById(R.id.rvFacts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new CatFactAdapter(new ArrayList<>());
        adapter.setOnItemInteraction(new CatFactAdapter.OnItemInteraction() {
            @Override
            public void onClick(CatFactEntity item) {
                showEditDialog(item);
            }

            @Override
            public void onLongClick(CatFactEntity item) {
                confirmDelete(item);
            }
        });
        recyclerView.setAdapter(adapter);

        db = AppDatabase.getInstance(this);
        ioExecutor = Executors.newSingleThreadExecutor();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        ioExecutor.execute(() -> {
            List<CatFactEntity> list = db.catFactDao().getAll();
            runOnUiThread(() -> adapter.submitList(list));
        });
    }

    private void showEditDialog(CatFactEntity item) {
        final EditText input = new EditText(this);
        input.setText(item.text);
        new AlertDialog.Builder(this)
                .setTitle("Editar frase")
                .setView(input)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String newText = input.getText().toString().trim();
                    if (newText.isEmpty()) {
                        Toast.makeText(this, "Texto vacío", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ioExecutor.execute(() -> {
                        item.text = newText;
                        db.catFactDao().update(item);
                        runOnUiThread(this::loadData);
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmDelete(CatFactEntity item) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Eliminar esta frase?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    ioExecutor.execute(() -> {
                        db.catFactDao().deleteById(item.id);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Eliminado", Toast.LENGTH_SHORT).show();
                            loadData();
                        });
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_history, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_clear_all) {
            new AlertDialog.Builder(this)
                    .setTitle("Borrar todo")
                    .setMessage("¿Eliminar todo el historial?")
                    .setPositiveButton("Eliminar", (d, w) -> {
                        ioExecutor.execute(() -> {
                            db.catFactDao().clear();
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Historial borrado", Toast.LENGTH_SHORT).show();
                                loadData();
                            });
                        });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ioExecutor != null) ioExecutor.shutdown();
    }
}


