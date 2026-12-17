
package com.cyvanta.security;

import android.os.Bundle;
import android.view.View;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.AdapterView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.example.cyvanta.security.R;

import java.util.ArrayList;

public class ScanHistoryActivity extends AppCompatActivity {

    ListView listScanHistory;
    TextView tvEmptyHistory;
    Button btnClearHistory;

    ArrayList<String> history;
    ScanHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan_history);

        listScanHistory = findViewById(R.id.listScanHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        loadHistory();

        // Enable long-press Context Menu
        registerForContextMenu(listScanHistory);

        // Clear complete history
        btnClearHistory.setOnClickListener(v -> {

            new AlertDialog.Builder(this)
                    .setTitle("Clear History")
                    .setMessage("Delete all scan records?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Clear", (dialog, which) -> {

                        ScanHistoryManager.clearHistory(this);
                        loadHistory();

                        Toast.makeText(
                                this,
                                "Scan history cleared",
                                Toast.LENGTH_SHORT
                        ).show();
                    })
                    .show();
        });
    }

    // Create Context Menu
    @Override
    public void onCreateContextMenu(
            ContextMenu menu,
            View v,
            ContextMenu.ContextMenuInfo menuInfo) {

        super.onCreateContextMenu(menu, v, menuInfo);

        menu.setHeaderTitle("Scan Options");

        menu.add(Menu.NONE, 1, Menu.NONE, "View Details");
        menu.add(Menu.NONE, 2, Menu.NONE, "Delete Scan");
    }

    // Handle Context Menu clicks
    @Override
    public boolean onContextItemSelected(MenuItem item) {

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();

        if (info == null) {
            return super.onContextItemSelected(item);
        }

        int position = info.position;

        if (position < 0 || position >= history.size()) {
            return super.onContextItemSelected(item);
        }

        if (item.getItemId() == 1) {

            String record = history.get(position);

            new AlertDialog.Builder(this)
                    .setTitle("Scan Details")
                    .setMessage(record)
                    .setPositiveButton("OK", null)
                    .show();

            return true;

        } else if (item.getItemId() == 2) {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Scan")
                    .setMessage("Are you sure you want to delete this scan?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dialog, which) -> {

                        ScanHistoryManager.deleteScan(this, position);

                        Toast.makeText(
                                this,
                                "Scan deleted successfully",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadHistory();
                    })
                    .show();

            return true;
        }

        return super.onContextItemSelected(item);
    }

    // Load saved scan records
    private void loadHistory() {

        history = ScanHistoryManager.getHistory(this);

        adapter = new ScanHistoryAdapter(this, history);

        listScanHistory.setAdapter(adapter);

        if (history.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            listScanHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            listScanHistory.setVisibility(View.VISIBLE);
        }
    }
}
