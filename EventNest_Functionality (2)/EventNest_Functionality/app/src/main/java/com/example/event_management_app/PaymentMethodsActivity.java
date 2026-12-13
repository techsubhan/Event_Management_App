package com.example.event_management_app;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

// Payment Methods screen: add or change how you pay for tickets.
public class PaymentMethodsActivity extends AppCompatActivity {

    private final int[] radioIds = {
            R.id.rbJazzCash, R.id.rbEasypaisa, R.id.rbBank, R.id.rbVenue
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PaymentData.init(this);
        setContentView(R.layout.activity_payment_methods);

        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        final RadioGroup rg = findViewById(R.id.rgPaymentMethods);
        final EditText etAccount = findViewById(R.id.etPaymentAccount);
        final TextView tvLabel = findViewById(R.id.tvAccountLabel);

        rg.check(radioIds[PaymentData.getMethodIndex()]);
        etAccount.setText(PaymentData.getAccount());
        updateAccountField(rg, etAccount, tvLabel);

        rg.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                updateAccountField(rg, etAccount, tvLabel);
            }
        });

        findViewById(R.id.btnSavePayment).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int index = selectedIndex(rg);
                String account = etAccount.getText().toString().trim();
                if (index != 3 && account.isEmpty()) {
                    etAccount.setError("Please enter your account number");
                    etAccount.requestFocus();
                    return;
                }
                PaymentData.save(index, account);
                Toast.makeText(PaymentMethodsActivity.this,
                        "Payment method saved: " + PaymentData.METHODS[index],
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private int selectedIndex(RadioGroup rg) {
        int checked = rg.getCheckedRadioButtonId();
        for (int i = 0; i < radioIds.length; i++) {
            if (radioIds[i] == checked) return i;
        }
        return 3;
    }

    private void updateAccountField(RadioGroup rg, EditText etAccount, TextView tvLabel) {
        int index = selectedIndex(rg);
        if (index == 3) {
            tvLabel.setVisibility(View.GONE);
            etAccount.setVisibility(View.GONE);
        } else {
            tvLabel.setVisibility(View.VISIBLE);
            etAccount.setVisibility(View.VISIBLE);
            tvLabel.setText(index == 2 ? "Bank account number" : "Mobile number");
            etAccount.setHint(index == 2 ? "PK00 BANK 0000 0000" : "03xx xxxxxxx");
        }
    }
}
