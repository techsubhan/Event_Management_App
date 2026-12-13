package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

// Organiser scans a guest's ticket QR code. After a successful scan,
// a receipt sheet shows the guest, seats and booking id.
public class ScanTicketActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseManager.init(this);
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setPrompt("Scan ticket QR code");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(
                requestCode, resultCode, data);
        if (result == null) {
            super.onActivityResult(requestCode, resultCode, data);
            finish();
            return;
        }
        String contents = result.getContents();
        if (contents == null) {
            Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        String bookingId = contents.split("\\|")[0].trim();
        FirebaseManager.verifyTicketOnline(bookingId, (success, message) -> {
            showReceipt(success, message);
        });
    }

    private void showReceipt(boolean success, String message) {
        final com.google.android.material.bottomsheet.BottomSheetDialog sheet =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        android.view.View sheetView = getLayoutInflater()
                .inflate(R.layout.bottom_sheet_delete, null);
        sheet.setContentView(sheetView);
        sheet.setCancelable(false);
        ((android.widget.TextView) sheetView.findViewById(R.id.tvDeleteTitle))
                .setText(success ? "Ticket Verified" : "Ticket Not Verified");
        ((android.widget.TextView) sheetView.findViewById(R.id.tvDeleteMessage))
                .setText(message);
        android.widget.Button btnDone =
                sheetView.findViewById(R.id.btnConfirmDelete);
        btnDone.setText("Done");
        btnDone.setOnClickListener(v -> {
            sheet.dismiss();
            finish();
        });
        android.widget.Button btnShare =
                sheetView.findViewById(R.id.btnCancelDelete);
        btnShare.setText("Share Receipt");
        btnShare.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT,
                    "Event Ticket Receipt\n\n" + message);
            startActivity(Intent.createChooser(share, "Share receipt"));
        });
        sheet.getBehavior().setSkipCollapsed(true);
        sheet.getBehavior().setState(
                com.google.android.material.bottomsheet.BottomSheetBehavior.STATE_EXPANDED);
        sheet.show();
    }
}
