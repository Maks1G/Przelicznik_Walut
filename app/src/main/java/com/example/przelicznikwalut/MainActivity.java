package com.example.przelicznikwalut;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

public class MainActivity extends AppCompatActivity {

    private Spinner fromCurrencySpinner, toCurrencySpinner;
    private EditText inputAmount, outputAmount;
    private ImageView fromFlag, toFlag;


    private final double EUR_TO_PLN = 4.30;
    private final double USD_TO_PLN = 4.00;
    private final double GBP_TO_PLN = 5.00;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        fromCurrencySpinner = findViewById(R.id.fromSpinner);
        toCurrencySpinner = findViewById(R.id.toSpinner);
        inputAmount = findViewById(R.id.inputAmount);
        outputAmount = findViewById(R.id.outputAmount);
        fromFlag = findViewById(R.id.fromFlag);
        toFlag = findViewById(R.id.toFlag);

        prefs = getSharedPreferences("currencyPrefs", MODE_PRIVATE);

        setupSpinners();
        loadSavedSpinnerPositions();
        setupListeners();
    }


    private void setupSpinners() {
        String[] currencies = {"PLN", "EUR", "USD", "GBP"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        fromCurrencySpinner.setAdapter(adapter);
        toCurrencySpinner.setAdapter(adapter);
    }

    private void loadSavedSpinnerPositions() {
        int savedFrom = prefs.getInt("fromPos", 0);
        int savedTo = prefs.getInt("toPos", 0);

        fromCurrencySpinner.setSelection(savedFrom);
        toCurrencySpinner.setSelection(savedTo);

        updateFlag(fromFlag, savedFrom);
        updateFlag(toFlag, savedTo);
    }

    private void saveSpinnerPositions() {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("fromPos", fromCurrencySpinner.getSelectedItemPosition());
        editor.putInt("toPos", toCurrencySpinner.getSelectedItemPosition());
        editor.apply();
    }


    private void updateFlag(ImageView img, int pos) {
        switch (pos) {
            case 0: img.setImageResource(R.drawable.flag_pl); break;
            case 1: img.setImageResource(R.drawable.flag_eu); break;
            case 2: img.setImageResource(R.drawable.flag_us); break;
            case 3: img.setImageResource(R.drawable.flag_gb); break;
        }
    }


    private void setupListeners() {

        fromCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFlag(fromFlag, position);
                saveSpinnerPositions();
                convertCurrency();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        toCurrencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFlag(toFlag, position);
                saveSpinnerPositions();
                convertCurrency();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        inputAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                convertCurrency();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }


    private void convertCurrency() {
        String inputText = inputAmount.getText().toString();

        if (inputText.isEmpty()) {
            outputAmount.setText("");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(inputText);
        } catch (Exception e) {
            outputAmount.setText("");
            return;
        }

        String from = fromCurrencySpinner.getSelectedItem().toString();
        String to = toCurrencySpinner.getSelectedItem().toString();


        if (from.equals(to)) {
            outputAmount.setText(String.valueOf(amount));
            return;
        }

        double amountInPLN = convertToPLN(from, amount);
        double result = convertFromPLN(to, amountInPLN);

        outputAmount.setText(String.format("%.2f", result));
    }


    private double convertToPLN(String currency, double amount) {
        switch (currency) {
            case "EUR": return amount * EUR_TO_PLN;
            case "USD": return amount * USD_TO_PLN;
            case "GBP": return amount * GBP_TO_PLN;
            default: return amount;
        }
    }

    private double convertFromPLN(String currency, double amount) {
        switch (currency) {
            case "EUR": return amount / EUR_TO_PLN;
            case "USD": return amount / USD_TO_PLN;
            case "GBP": return amount / GBP_TO_PLN;
            default: return amount;
        }
    }
}
