package com.example.event_management_app;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

// Events screen with working search, category filter and price filter.
public class EventListActivity extends AppCompatActivity {

    private EventsAdapter adapter;
    private TextView tvNoEvents;
    private TextView[] chips;
    private String selectedCategory = "All";
    private String searchText = "";
    private int priceFilter = 0; // 0 = all, 1 = free, 2 = under 1000, 3 = 1000-2000, 4 = above 2000
    private int sortMode = 0; // 0 = date, 1 = price low to high, 2 = price high to low

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventData.init(this);
        TicketData.init(this);
        setContentView(R.layout.activity_event_list);

        RecyclerView rvEventsList = findViewById(R.id.rvEventsList);
        rvEventsList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventsAdapter(this, EventData.getAll());
        rvEventsList.setAdapter(adapter);
        tvNoEvents = findViewById(R.id.tvNoEvents);

        // Category chips
        chips = new TextView[]{
                findViewById(R.id.chipAll),
                findViewById(R.id.chipMusic),
                findViewById(R.id.chipTech),
                findViewById(R.id.chipFood),
                findViewById(R.id.chipSports),
                findViewById(R.id.chipFavourites)
        };
        final String[] categories = {"All", "Music", "Tech", "Food", "Sports", "Favourites"};
        for (int i = 0; i < chips.length; i++) {
            final int index = i;
            chips[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedCategory = categories[index];
                    updateChips(index);
                    applyFilter();
                }
            });
        }

        // If Dashboard sent a category, select that chip
        String startCategory = getIntent().getStringExtra("category");
        if (startCategory != null) {
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(startCategory)) {
                    selectedCategory = startCategory;
                    updateChips(i);
                }
            }
        }

        // Search box: filter while typing
        final EditText etSearch = findViewById(R.id.etSearch);
        if (getIntent().getBooleanExtra("focusSearch", false)) {
            etSearch.requestFocus();
            etSearch.postDelayed(new Runnable() {
                @Override
                public void run() {
                    android.view.inputmethod.InputMethodManager keyboard =
                            (android.view.inputmethod.InputMethodManager)
                                    getSystemService(INPUT_METHOD_SERVICE);
                    if (keyboard != null) {
                        keyboard.showSoftInput(etSearch,
                                android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                    }
                }
            }, 300);
        }
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchText = s.toString().trim().toLowerCase();
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Filter button: price filter and sorting options
        findViewById(R.id.btnFilter).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showFilterDialog();
            }
        });

        applyFilter();

        // Bottom navigation
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_events);
        bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_events) {
                    return true;
                } else if (id == R.id.nav_home) {
                    startActivity(new Intent(EventListActivity.this, DashboardActivity.class));
                    finish();
                } else if (id == R.id.nav_tickets) {
                    startActivity(new Intent(EventListActivity.this, MyTicketsActivity.class));
                    finish();
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(EventListActivity.this, ProfileActivity.class));
                    finish();
                }
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the list, for example after creating a new event
        applyFilter();
        FirebaseManager.init(this);
        if (FirebaseManager.isLoggedIn() && !FirebaseManager.eventsLoadedOnline) {
            FirebaseManager.loadEventsOnline((success, message) -> {
                if (success) {
                    applyFilter();
                }
            });
        }
    }

    // Make the selected chip coral and the others grey.
    private void updateChips(int selectedIndex) {
        for (int i = 0; i < chips.length; i++) {
            if (i == selectedIndex) {
                chips[i].setBackgroundResource(R.drawable.bg_chip_selected);
                chips[i].setTextColor(ContextCompat.getColor(this, R.color.white));
            } else {
                chips[i].setBackgroundResource(R.drawable.bg_chip_unselected);
                chips[i].setTextColor(ContextCompat.getColor(this, R.color.chip_text_unselected));
            }
        }
    }

    // Filter opens as a bottom sheet sliding up from the bottom.
    private void showFilterDialog() {
        final BottomSheetDialog sheet = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_filter, null);
        sheet.setContentView(sheetView);

        final android.widget.RadioGroup rgPrice = sheetView.findViewById(R.id.rgPrice);
        final android.widget.RadioGroup rgSort = sheetView.findViewById(R.id.rgSort);
        int[] priceIds = {R.id.rbPriceAll, R.id.rbPriceFree, R.id.rbPriceUnder1000,
                R.id.rbPriceMid, R.id.rbPriceAbove};
        int[] sortIds = {R.id.rbSortDate, R.id.rbSortLowHigh, R.id.rbSortHighLow};
        rgPrice.check(priceIds[priceFilter]);
        rgSort.check(sortIds[sortMode]);

        sheetView.findViewById(R.id.btnApplyFilter).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int checkedPrice = rgPrice.getCheckedRadioButtonId();
                if (checkedPrice == R.id.rbPriceFree) priceFilter = 1;
                else if (checkedPrice == R.id.rbPriceUnder1000) priceFilter = 2;
                else if (checkedPrice == R.id.rbPriceMid) priceFilter = 3;
                else if (checkedPrice == R.id.rbPriceAbove) priceFilter = 4;
                else priceFilter = 0;

                int checkedSort = rgSort.getCheckedRadioButtonId();
                if (checkedSort == R.id.rbSortLowHigh) sortMode = 1;
                else if (checkedSort == R.id.rbSortHighLow) sortMode = 2;
                else sortMode = 0;

                applyFilter();
                sheet.dismiss();
            }
        });
        sheet.show();
    }

    // Show only events that match search text, category and price.
    private void applyFilter() {
        List<EventItem> result = new ArrayList<>();
        for (EventItem event : EventData.getAll()) {
            boolean categoryOk = selectedCategory.equals("All")
                    || event.category.equals(selectedCategory)
                    || (selectedCategory.equals("Favourites")
                            && FavouriteData.isFavourite(this, event.title));
            boolean searchOk = searchText.isEmpty()
                    || event.title.toLowerCase().contains(searchText)
                    || event.venue.toLowerCase().contains(searchText)
                    || event.category.toLowerCase().contains(searchText);
            boolean priceOk = true;
            if (priceFilter == 1) {
                priceOk = event.price == 0;
            } else if (priceFilter == 2) {
                priceOk = event.price > 0 && event.price < 1000;
            } else if (priceFilter == 3) {
                priceOk = event.price >= 1000 && event.price <= 2000;
            } else if (priceFilter == 4) {
                priceOk = event.price > 2000;
            }
            if (categoryOk && searchOk && priceOk) {
                result.add(event);
            }
        }
        if (sortMode != 0) {
            final boolean lowToHigh = sortMode == 1;
            Collections.sort(result, new Comparator<EventItem>() {
                @Override
                public int compare(EventItem a, EventItem b) {
                    int priceA = a.price < 0 ? Integer.MAX_VALUE : a.price;
                    int priceB = b.price < 0 ? Integer.MAX_VALUE : b.price;
                    return lowToHigh ? priceA - priceB : priceB - priceA;
                }
            });
        }
        adapter.setEvents(result);
        tvNoEvents.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
