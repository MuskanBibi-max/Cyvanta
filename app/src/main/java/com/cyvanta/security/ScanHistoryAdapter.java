
package com.cyvanta.security;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.example.cyvanta.security.R;

import java.util.ArrayList;

public class ScanHistoryAdapter extends ArrayAdapter<String> {

    private final Context context;
    private final ArrayList<String> records;

    public ScanHistoryAdapter(Context context, ArrayList<String> records) {
        super(context, 0, records);
        this.context = context;
        this.records = records;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_scan_history, parent, false);
        }

        TextView tvScanRecord =
                convertView.findViewById(R.id.tvScanRecord);

        ImageButton btnScanMenu =
                convertView.findViewById(R.id.btnScanMenu);

        String record = records.get(position);

        tvScanRecord.setText(record);
        tvScanRecord.setTextColor(Color.BLACK);

        String lowerRecord = record.toLowerCase();

        if (lowerRecord.contains("risk: high") ||
                lowerRecord.contains("risk: critical")) {
            tvScanRecord.setTextColor(Color.RED);
        } else if (lowerRecord.contains("risk: suspicious") ||
                lowerRecord.contains("risk: medium")) {
            tvScanRecord.setTextColor(Color.rgb(200, 120, 0));
        }

        btnScanMenu.setOnClickListener(v -> {

            PopupMenu popupMenu = new PopupMenu(context, btnScanMenu);

            popupMenu.getMenu().add("View Details");
            popupMenu.getMenu().add("Delete Scan");

            popupMenu.setOnMenuItemClickListener(item -> {

                if (item.getTitle().equals("View Details")) {

                    new AlertDialog.Builder(context)
                            .setTitle("Scan Details")
                            .setMessage(record)
                            .setPositiveButton("OK", null)
                            .show();

                    return true;

                } else if (item.getTitle().equals("Delete Scan")) {

                    new AlertDialog.Builder(context)
                            .setTitle("Delete Scan")
                            .setMessage("Delete this scan record?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Delete", (dialog, which) -> {

                                ScanHistoryManager.deleteScan(
                                        context,
                                        position
                                );

                                records.remove(position);
                                notifyDataSetChanged();

                                Toast.makeText(
                                        context,
                                        "Scan deleted successfully",
                                        Toast.LENGTH_SHORT
                                ).show();
                            })
                            .show();

                    return true;
                }

                return false;
            });

            popupMenu.show();
        });

        return convertView;
    }
}


