package com.example.currencyrates;

import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.text.Editable;
import android.text.TextWatcher;
import java.util.Locale;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private EditText txtCurrencyFilter;
    private Button btnRefresh;
    private ListView listCurrencyRates;

    private ArrayAdapter<String> adapter;
    private ArrayList<String> currencyRates = new ArrayList<>();

    private final DataLoader dataLoader = new DataLoader();
    private final Parser parser = new Parser();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate() called");

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        int padding = (int) (16 * getResources()
                .getDisplayMetrics().density);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left + padding,
                            systemBars.top + padding,
                            systemBars.right + padding,
                            systemBars.bottom + padding);

                    return insets;
                });

        initializeViews();
        loadCurrencyRates();
    }

    private void initializeViews() {
        Log.d(TAG, "initializeViews() called");

        txtCurrencyFilter = findViewById(R.id.txtCurrencyFilter);
        btnRefresh = findViewById(R.id.btnRefresh);
        listCurrencyRates = findViewById(R.id.listCurrencyRates);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                new ArrayList<>());

        listCurrencyRates.setAdapter(adapter);

        btnRefresh.setOnClickListener(v -> loadCurrencyRates());
        txtCurrencyFilter.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
                Log.d(TAG, "beforeTextChanged() called");
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                Log.d(TAG, "onTextChanged() called");

                filterCurrencyRates(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
                Log.d(TAG, "afterTextChanged() called");
            }
        });
    }

    private void loadCurrencyRates() {
        Log.d(TAG, "loadCurrencyRates() called");

        btnRefresh.setEnabled(false);

        dataLoader.loadData(new DataLoader.DataCallback() {

            @Override
            public void onSuccess(String data) {
                Log.d(TAG, "onSuccess() called");

                try {
                    currencyRates = parser.parseData(data);

                    filterCurrencyRates(txtCurrencyFilter.getText().toString());

                    Toast.makeText(
                            MainActivity.this,
                            "Duomenys nuskaityti",
                            Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Log.e(TAG, "Error parsing data", e);

                    Toast.makeText(
                            MainActivity.this,
                            "Duomenų apdorojimo klaida",
                            Toast.LENGTH_SHORT).show();

                } finally {
                    btnRefresh.setEnabled(true);
                }
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "onError() called: " + error);

                btnRefresh.setEnabled(true);

                Toast.makeText(
                        MainActivity.this,
                        "Nepavyko nuskaityti duomenų",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void filterCurrencyRates(String filter) {
        Log.d(TAG, "filterCurrencyRates() called");

        String searchText = filter.trim().toUpperCase(Locale.ROOT);

        ArrayList<String> filteredRates = new ArrayList<>();

        for (String currency : currencyRates) {
            if (currency.startsWith(searchText)) {
                filteredRates.add(currency);
            }
        }

        adapter.clear();
        adapter.addAll(filteredRates);
        adapter.notifyDataSetChanged();
    }
}
