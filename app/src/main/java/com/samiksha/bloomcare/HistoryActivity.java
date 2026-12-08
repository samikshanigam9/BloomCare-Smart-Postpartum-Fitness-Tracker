package com.samiksha.bloomcare;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    // ---------------------------------------------------------
    // FIREBASE
    // ---------------------------------------------------------

    private DatabaseReference userRef;

    private DatabaseReference hydrationRef;
    private DatabaseReference weightRef;
    private DatabaseReference workoutRef;
    private DatabaseReference recoveryRef;

    private DatabaseReference hydrationHistoryRef;
    private DatabaseReference weightHistoryRef;
    private DatabaseReference workoutHistoryRef;
    private DatabaseReference recoveryHistoryRef;


    // ---------------------------------------------------------
    // VIEWS
    // ---------------------------------------------------------

    private TextView btnBack;

    private TextView tvLatestRecovery;
    private TextView tvLatestHydration;
    private TextView tvLatestWeight;
    private TextView tvLatestWorkout;

    private LinearLayout layoutRecoveryHistory;
    private LinearLayout layoutWeightHistory;
    private LinearLayout layoutWorkoutHistory;
    private LinearLayout layoutHydrationHistory;


    // ---------------------------------------------------------
    // ON CREATE
    // ---------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        connectViews();

        if (!setupFirebase()) {
            return;
        }

        setupBackButton();

        loadLatestSummary();

        loadRecoveryHistory();
        loadWeightHistory();
        loadWorkoutHistory();
        loadHydrationHistory();
    }


    // ---------------------------------------------------------
    // CONNECT XML
    // ---------------------------------------------------------

    private void connectViews() {

        btnBack =
                findViewById(R.id.btnBack);

        tvLatestRecovery =
                findViewById(R.id.tvLatestRecovery);

        tvLatestHydration =
                findViewById(R.id.tvLatestHydration);

        tvLatestWeight =
                findViewById(R.id.tvLatestWeight);

        tvLatestWorkout =
                findViewById(R.id.tvLatestWorkout);


        layoutRecoveryHistory =
                findViewById(R.id.layoutRecoveryHistory);

        layoutWeightHistory =
                findViewById(R.id.layoutWeightHistory);

        layoutWorkoutHistory =
                findViewById(R.id.layoutWorkoutHistory);

        layoutHydrationHistory =
                findViewById(R.id.layoutHydrationHistory);
    }


    // ---------------------------------------------------------
    // FIREBASE SETUP
    // ---------------------------------------------------------

    private boolean setupFirebase() {

        FirebaseUser currentUser =
                FirebaseAuth
                        .getInstance()
                        .getCurrentUser();

        if (currentUser == null) {

            Toast.makeText(
                    HistoryActivity.this,
                    "Please login first.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

            return false;
        }

        String userId =
                currentUser.getUid();

        userRef = FirebaseDatabase
                .getInstance(
                        "https://bloomcare-e5438-default-rtdb.asia-southeast1.firebasedatabase.app"
                )
                .getReference("users")
                .child(userId);


        hydrationRef =
                userRef.child("hydration");

        weightRef =
                userRef.child("weight");

        workoutRef =
                userRef.child("workout");

        recoveryRef =
                userRef.child("recovery");


        hydrationHistoryRef =
                userRef
                        .child("history")
                        .child("hydration");

        weightHistoryRef =
                userRef
                        .child("history")
                        .child("weight");

        workoutHistoryRef =
                userRef
                        .child("history")
                        .child("workout");

        recoveryHistoryRef =
                userRef
                        .child("history")
                        .child("recovery");

        return true;
    }


    // ---------------------------------------------------------
    // LATEST SUMMARY
    // ---------------------------------------------------------

    private void loadLatestSummary() {

        // Hydration
        hydrationRef
                .child("currentGlasses")
                .addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    DataSnapshot snapshot
                            ) {

                                Long value =
                                        snapshot.getValue(Long.class);

                                if (value != null) {

                                    tvLatestHydration.setText(
                                            value.intValue() + " / 8"
                                    );

                                } else {

                                    tvLatestHydration.setText("-- / 8");
                                }
                            }

                            @Override
                            public void onCancelled(
                                    DatabaseError error
                            ) {
                            }
                        }
                );


        // Weight
        weightRef
                .child("currentWeight")
                .addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    DataSnapshot snapshot
                            ) {

                                Double weight =
                                        snapshot.getValue(Double.class);

                                if (weight != null) {

                                    tvLatestWeight.setText(
                                            String.format(
                                                    Locale.US,
                                                    "%.1f kg",
                                                    weight
                                            )
                                    );

                                } else {

                                    tvLatestWeight.setText("-- kg");
                                }
                            }

                            @Override
                            public void onCancelled(
                                    DatabaseError error
                            ) {
                            }
                        }
                );


        // Workout
        workoutRef.addValueEventListener(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            DataSnapshot snapshot
                    ) {

                        String name =
                                snapshot
                                        .child("selectedWorkout")
                                        .getValue(String.class);

                        String details =
                                snapshot
                                        .child("selectedDetails")
                                        .getValue(String.class);

                        if (name != null) {

                            if (details != null) {

                                tvLatestWorkout.setText(
                                        name + " • " + details
                                );

                            } else {

                                tvLatestWorkout.setText(name);
                            }

                        } else {

                            tvLatestWorkout.setText(
                                    "No workout saved yet"
                            );
                        }
                    }

                    @Override
                    public void onCancelled(
                            DatabaseError error
                    ) {
                    }
                }
        );


        // Recovery
        recoveryRef.addValueEventListener(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            DataSnapshot snapshot
                    ) {

                        Long score =
                                snapshot
                                        .child("recoveryScore")
                                        .getValue(Long.class);

                        if (score != null) {

                            int value = score.intValue();

                            tvLatestRecovery.setText(
                                    value
                                            + "/100 • "
                                            + getRecoveryStatus(value)
                            );

                        } else {

                            tvLatestRecovery.setText(
                                    "No recovery data yet"
                            );
                        }
                    }

                    @Override
                    public void onCancelled(
                            DatabaseError error
                    ) {
                    }
                }
        );
    }


    // ---------------------------------------------------------
    // RECOVERY HISTORY
    // ---------------------------------------------------------

    private void loadRecoveryHistory() {

        recoveryHistoryRef
                .orderByChild("timestamp")
                .limitToLast(10)
                .addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    DataSnapshot snapshot
                            ) {

                                layoutRecoveryHistory.removeAllViews();

                                List<DataSnapshot> entries =
                                        snapshotToList(snapshot);

                                if (entries.isEmpty()) {

                                    addEmptyMessage(
                                            layoutRecoveryHistory,
                                            "No recovery history yet."
                                    );

                                    return;
                                }


                                for (int i = entries.size() - 1;
                                     i >= 0;
                                     i--) {

                                    DataSnapshot item =
                                            entries.get(i);

                                    Long score =
                                            item.child("recoveryScore")
                                                    .getValue(Long.class);

                                    Double sleep =
                                            item.child("sleepHours")
                                                    .getValue(Double.class);

                                    Long energy =
                                            item.child("energyLevel")
                                                    .getValue(Long.class);

                                    Long timestamp =
                                            item.child("timestamp")
                                                    .getValue(Long.class);


                                    String title =
                                            score == null
                                                    ? "Recovery check-in"
                                                    : score.intValue()
                                                      + "/100 • "
                                                      + getRecoveryStatus(
                                                    score.intValue()
                                            );


                                    StringBuilder details =
                                            new StringBuilder();

                                    if (sleep != null) {

                                        details.append(
                                                String.format(
                                                        Locale.US,
                                                        "%.1f hrs sleep",
                                                        sleep
                                                )
                                        );
                                    }

                                    if (energy != null) {

                                        if (details.length() > 0) {
                                            details.append(" • ");
                                        }

                                        details.append(
                                                "Energy "
                                                        + energy.intValue()
                                                        + "/10"
                                        );
                                    }


                                    addHistoryCard(
                                            layoutRecoveryHistory,
                                            title,
                                            details.toString(),
                                            formatTimestamp(timestamp)
                                    );
                                }
                            }


                            @Override
                            public void onCancelled(
                                    DatabaseError error
                            ) {

                                showHistoryError();
                            }
                        }
                );
    }


    // ---------------------------------------------------------
    // WEIGHT HISTORY
    // ---------------------------------------------------------

    private void loadWeightHistory() {

        weightHistoryRef
                .orderByChild("timestamp")
                .limitToLast(10)
                .addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    DataSnapshot snapshot
                            ) {

                                layoutWeightHistory.removeAllViews();

                                List<DataSnapshot> entries =
                                        snapshotToList(snapshot);

                                if (entries.isEmpty()) {

                                    addEmptyMessage(
                                            layoutWeightHistory,
                                            "No weight history yet."
                                    );

                                    return;
                                }


                                for (int i = entries.size() - 1;
                                     i >= 0;
                                     i--) {

                                    DataSnapshot item =
                                            entries.get(i);

                                    Double current =
                                            item.child("currentWeight")
                                                    .getValue(Double.class);

                                    Double previous =
                                            item.child("previousWeight")
                                                    .getValue(Double.class);

                                    Long timestamp =
                                            item.child("timestamp")
                                                    .getValue(Long.class);


                                    String title =
                                            current == null
                                                    ? "Weight entry"
                                                    : String.format(
                                                    Locale.US,
                                                    "%.1f kg",
                                                    current
                                            );


                                    String details = "";

                                    if (previous != null) {

                                        details =
                                                String.format(
                                                        Locale.US,
                                                        "Previous: %.1f kg",
                                                        previous
                                                );
                                    }


                                    addHistoryCard(
                                            layoutWeightHistory,
                                            title,
                                            details,
                                            formatTimestamp(timestamp)
                                    );
                                }
                            }


                            @Override
                            public void onCancelled(
                                    DatabaseError error
                            ) {

                                showHistoryError();
                            }
                        }
                );
    }


    // ---------------------------------------------------------
    // WORKOUT HISTORY
    // ---------------------------------------------------------

    private void loadWorkoutHistory() {

        workoutHistoryRef
                .orderByChild("timestamp")
                .limitToLast(10)
                .addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    DataSnapshot snapshot
                            ) {

                                layoutWorkoutHistory.removeAllViews();

                                List<DataSnapshot> entries =
                                        snapshotToList(snapshot);

                                if (entries.isEmpty()) {

                                    addEmptyMessage(
                                            layoutWorkoutHistory,
                                            "No workout history yet."
                                    );

                                    return;
                                }


                                for (int i = entries.size() - 1;
                                     i >= 0;
                                     i--) {

                                    DataSnapshot item =
                                            entries.get(i);

                                    String workout =
                                            item.child("selectedWorkout")
                                                    .getValue(String.class);

                                    String details =
                                            item.child("selectedDetails")
                                                    .getValue(String.class);

                                    Long timestamp =
                                            item.child("timestamp")
                                                    .getValue(Long.class);


                                    addHistoryCard(
                                            layoutWorkoutHistory,

                                            workout == null
                                                    ? "Workout"
                                                    : workout,

                                            details == null
                                                    ? ""
                                                    : details,

                                            formatTimestamp(timestamp)
                                    );
                                }
                            }


                            @Override
                            public void onCancelled(
                                    DatabaseError error
                            ) {

                                showHistoryError();
                            }
                        }
                );
    }


    // ---------------------------------------------------------
    // HYDRATION HISTORY
    // ---------------------------------------------------------

    private void loadHydrationHistory() {

        hydrationHistoryRef
                .orderByChild("timestamp")
                .limitToLast(10)
                .addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(
                                    DataSnapshot snapshot
                            ) {

                                layoutHydrationHistory.removeAllViews();

                                List<DataSnapshot> entries =
                                        snapshotToList(snapshot);

                                if (entries.isEmpty()) {

                                    addEmptyMessage(
                                            layoutHydrationHistory,
                                            "No hydration history yet."
                                    );

                                    return;
                                }


                                for (int i = entries.size() - 1;
                                     i >= 0;
                                     i--) {

                                    DataSnapshot item =
                                            entries.get(i);

                                    Long glasses =
                                            item.child("currentGlasses")
                                                    .getValue(Long.class);

                                    Long timestamp =
                                            item.child("timestamp")
                                                    .getValue(Long.class);


                                    String title =
                                            glasses == null
                                                    ? "Hydration entry"
                                                    : glasses.intValue()
                                                      + " / 8 glasses";


                                    int percentage = 0;

                                    if (glasses != null) {

                                        percentage =
                                                (glasses.intValue() * 100)
                                                        / 8;
                                    }


                                    addHistoryCard(
                                            layoutHydrationHistory,
                                            title,
                                            percentage + "% of daily goal",
                                            formatTimestamp(timestamp)
                                    );
                                }
                            }


                            @Override
                            public void onCancelled(
                                    DatabaseError error
                            ) {

                                showHistoryError();
                            }
                        }
                );
    }


    // ---------------------------------------------------------
    // HISTORY CARD
    // ---------------------------------------------------------

    private void addHistoryCard(
            LinearLayout container,
            String title,
            String details,
            String date
    ) {

        MaterialCardView card =
                new MaterialCardView(this);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(
                0,
                0,
                0,
                dpToPx(10)
        );

        card.setLayoutParams(cardParams);

        card.setRadius(
                dpToPx(18)
        );

        card.setCardElevation(
                dpToPx(1)
        );

        card.setCardBackgroundColor(
                ContextCompat.getColor(
                        this,
                        R.color.white
                )
        );

        card.setStrokeWidth(
                dpToPx(1)
        );

        card.setStrokeColor(
                ContextCompat.getColor(
                        this,
                        R.color.blush_200
                )
        );


        LinearLayout content =
                new LinearLayout(this);

        content.setOrientation(
                LinearLayout.VERTICAL
        );

        content.setPadding(
                dpToPx(18),
                dpToPx(15),
                dpToPx(18),
                dpToPx(15)
        );


        TextView titleView =
                new TextView(this);

        titleView.setText(title);

        titleView.setTextSize(15);

        titleView.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.text_primary
                )
        );


        TextView detailsView =
                new TextView(this);

        detailsView.setText(details);

        detailsView.setTextSize(12);

        detailsView.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.text_secondary
                )
        );

        detailsView.setPadding(
                0,
                dpToPx(4),
                0,
                0
        );


        TextView dateView =
                new TextView(this);

        dateView.setText(date);

        dateView.setTextSize(11);

        dateView.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.rose_dark
                )
        );

        dateView.setPadding(
                0,
                dpToPx(7),
                0,
                0
        );


        content.addView(titleView);

        if (!details.isEmpty()) {
            content.addView(detailsView);
        }

        content.addView(dateView);

        card.addView(content);

        container.addView(card);
    }


    // ---------------------------------------------------------
    // EMPTY MESSAGE
    // ---------------------------------------------------------

    private void addEmptyMessage(
            LinearLayout container,
            String message
    ) {

        TextView text =
                new TextView(this);

        text.setText(message);

        text.setTextSize(13);

        text.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.text_secondary
                )
        );

        text.setPadding(
                dpToPx(10),
                dpToPx(18),
                dpToPx(10),
                dpToPx(18)
        );

        container.addView(text);
    }


    // ---------------------------------------------------------
    // SNAPSHOT → LIST
    // ---------------------------------------------------------

    private List<DataSnapshot> snapshotToList(
            DataSnapshot snapshot
    ) {

        List<DataSnapshot> list =
                new ArrayList<>();

        for (DataSnapshot child :
                snapshot.getChildren()) {

            list.add(child);
        }

        return list;
    }


    // ---------------------------------------------------------
    // DATE FORMAT
    // ---------------------------------------------------------

    private String formatTimestamp(
            Long timestamp
    ) {

        if (timestamp == null) {
            return "Date unavailable";
        }

        SimpleDateFormat formatter =
                new SimpleDateFormat(
                        "dd MMM yyyy, hh:mm a",
                        Locale.getDefault()
                );

        return formatter.format(
                new Date(timestamp)
        );
    }


    // ---------------------------------------------------------
    // RECOVERY STATUS
    // ---------------------------------------------------------

    private String getRecoveryStatus(
            int score
    ) {

        if (score >= 80) {

            return "Good Recovery";

        } else if (score >= 60) {

            return "Moderate Recovery";

        } else {

            return "Prioritize Rest";
        }
    }


    // ---------------------------------------------------------
    // DP → PX
    // ---------------------------------------------------------

    private int dpToPx(
            int dp
    ) {

        return Math.round(
                dp
                        * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }


    // ---------------------------------------------------------
    // ERROR
    // ---------------------------------------------------------

    private void showHistoryError() {

        Toast.makeText(
                HistoryActivity.this,
                "Could not load history.",
                Toast.LENGTH_SHORT
        ).show();
    }


    // ---------------------------------------------------------
    // BACK
    // ---------------------------------------------------------

    private void setupBackButton() {

        btnBack.setOnClickListener(
                v -> finish()
        );
    }
}