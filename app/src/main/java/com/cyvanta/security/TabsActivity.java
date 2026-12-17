
package com.cyvanta.security;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cyvanta.security.R;
import com.google.android.material.tabs.TabLayout;

public class TabsActivity extends AppCompatActivity {

    TabLayout tabLayout;
    TextView tvTabTitle, tvTabDescription;
    Button btnOpenTab;

    String[] titles = {
            "Home", "Statistics", "History", "Profile"
    };

    String[] descriptions = {
            "Access your Cyvanta security tools and dashboard.",
            "View your total scans and security statistics.",
            "View and manage your previous scan records.",
            "View your personal account information."
    };

    Class<?>[] activities = {
            MainActivity.class,
            StatisticsActivity.class,
            ScanHistoryActivity.class,
            ProfileActivity.class
    };

    int selectedTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabs);

        tabLayout = findViewById(R.id.tabLayout);
        tvTabTitle = findViewById(R.id.tvTabTitle);
        tvTabDescription = findViewById(R.id.tvTabDescription);
        btnOpenTab = findViewById(R.id.btnOpenTab);

        for (String title : titles) {
            tabLayout.addTab(tabLayout.newTab().setText(title));
        }

        updateTab(0);

        tabLayout.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {

                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        updateTab(tab.getPosition());
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                        updateTab(tab.getPosition());
                    }
                });

        btnOpenTab.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TabsActivity.this,
                    activities[selectedTab]
            );

            startActivity(intent);
        });
    }

    private void updateTab(int position) {

        selectedTab = position;

        tvTabTitle.setText(titles[position]);
        tvTabDescription.setText(descriptions[position]);

        btnOpenTab.setText("Open " + titles[position]);
    }
}
