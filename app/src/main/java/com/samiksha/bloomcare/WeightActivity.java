
package com.samiksha.bloomcare;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WeightActivity extends AppCompatActivity {

    private DatabaseReference userRef;
    private DatabaseReference weightRef;

    private Query historyQuery;

    private ValueEventListener weightListener;
    private ValueEventListener historyListener;

    private TextView btnBack;
    private TextView tvCurrentWeight;
    private TextView tvWeightChange;
    private TextView tvPreviousWeight;
    private TextView tvDifference;
    private TextView tvWeightHistory;

    private TextInputEditText etWeight;
    private MaterialButton btnSaveWeight;

    private Double currentWeight;
    private Double previousWeight;

    private boolean dataLoaded = false;
    private boolean saving = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_weight);

        connectViews();

        if (!setupFirebase()) {
            return;
        }

        setupSaveButton();
        setupBackButton();

        updateWeightUI();
        loadWeightFromFirebase();
        loadWeightHistory();
    }

    // ---------------------------------------------------------
    // CONNECT XML
    // ---------------------------------------------------------

    private void connectViews() {

        btnBack = findViewById(R.id.btnBack);

        tvCurrentWeight = findViewById(R.id.tvCurrentWeight);
        tvWeightChange = findViewById(R.id.tvWeightChange);
        tvPreviousWeight = findViewById(R.id.tvPreviousWeight);
        tvDifference = findViewById(R.id.tvDifference);
        tvWeightHistory = findViewById(R.id.tvWeightHistory);

        etWeight = findViewById(R.id.etWeight);
        btnSaveWeight = findViewById(R.id.btnSaveWeight);

        btnSaveWeight.setEnabled(false);
    }

    // ---------------------------------------------------------
    // FIREBASE - USER SPECIFIC
    // ---------------------------------------------------------

    private boolean setupFirebase() {

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {

            Toast.makeText(
                    this,
                    "Please login first.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return false;
        }

        userRef = FirebaseDatabase
                .getInstance(
                        "https://bloomcare-e5438-default-rtdb.asia-southeast1.firebasedatabase.app"
                )
                .getReference("users")
                .child(currentUser.getUid());

        weightRef = userRef.child("weight");

        historyQuery = userRef
                .child("history")
                .child("weight")
                .orderByKey()
                .limitToLast(10);

        return true;
    }

    // ---------------------------------------------------------
    // SAVE BUTTON
    // ---------------------------------------------------------

    private void setupSaveButton() {

        btnSaveWeight.setOnClickListener(v -> {

            if (!dataLoaded || saving) {
                return;
            }

            String input = etWeight.getText() == null
                    ? ""
                    : etWeight.getText().toString().trim();

            if (input.isEmpty()) {

                etWeight.setError("Please enter your weight.");
                return;
            }

            double newWeight;

            try {

                newWeight = Double.parseDouble(input);

            } catch (NumberFormatException e) {

                etWeight.setError("Please enter a valid weight.");
                return;
            }

            if (Double.isNaN(newWeight)
                    || Double.isInfinite(newWeight)
                    || newWeight <= 0
                    || newWeight > 500) {

                etWeight.setError("Please enter a realistic weight.");
                return;
            }

            saveWeightToFirebase(newWeight);
        });
    }

    // ---------------------------------------------------------
    // SAVE CURRENT WEIGHT AND HISTORY
    // ---------------------------------------------------------

    private void saveWeightToFirebase(double newWeight) {

        if (userRef == null) {
            return;
        }

        String historyId = userRef
                .child("history")
                .child("weight")
                .push()
                .getKey();

        if (historyId == null) {

            Toast.makeText(
                    this,
                    "Could not create weight entry.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Double oldWeight = currentWeight;

        Map<String, Object> updates = new HashMap<>();

        // Current weight data

        updates.put("weight/currentWeight", newWeight);
        updates.put("weight/previousWeight", oldWeight);

        // Historical weight data

        String historyPath = "history/weight/" + historyId;

        updates.put(
                historyPath + "/currentWeight",
                newWeight
        );

        if (oldWeight != null) {

            updates.put(
                    historyPath + "/previousWeight",
                    oldWeight
            );

            updates.put(
                    historyPath + "/change",
                    newWeight - oldWeight
            );
        }

        updates.put(
                historyPath + "/timestamp",
                ServerValue.TIMESTAMP
        );

        saving = true;
        btnSaveWeight.setEnabled(false);

        // Atomic multi-location Firebase update

        userRef.updateChildren(updates)

                .addOnSuccessListener(unused -> {

                    saving = false;
                    btnSaveWeight.setEnabled(dataLoaded);

                    etWeight.setText("");

                    Toast.makeText(
                            WeightActivity.this,
                            "Weight saved successfully ♡",
                            Toast.LENGTH_SHORT
                    ).show();
                })

                .addOnFailureListener(e -> {

                    saving = false;
                    btnSaveWeight.setEnabled(dataLoaded);

                    Toast.makeText(
                            WeightActivity.this,
                            "Could not save weight. Please try again.",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    // ---------------------------------------------------------
    // LOAD CURRENT WEIGHT
    // ---------------------------------------------------------

    private void loadWeightFromFirebase() {

        weightListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                currentWeight = snapshot
                        .child("currentWeight")
                        .getValue(Double.class);

                previousWeight = snapshot
                        .child("previousWeight")
                        .getValue(Double.class);

                dataLoaded = true;

                btnSaveWeight.setEnabled(!saving);

                updateWeightUI();
            }

            @Override
            public void onCancelled(DatabaseError error) {

                dataLoaded = false;

                btnSaveWeight.setEnabled(false);

                Toast.makeText(
                        WeightActivity.this,
                        "Could not load weight data.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        weightRef.addValueEventListener(weightListener);
    }

    // ---------------------------------------------------------
    // LOAD WEIGHT HISTORY
    // ---------------------------------------------------------

    private void loadWeightHistory() {

        tvWeightHistory.setText("Loading weight history...");

        historyListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                if (!snapshot.exists()) {

                    tvWeightHistory.setText(
                            "No weight history yet.\n"
                                    + "Save a weight entry to begin tracking ♡"
                    );

                    return;
                }

                List<DataSnapshot> records = new ArrayList<>();

                for (DataSnapshot entry : snapshot.getChildren()) {
                    records.add(entry);
                }

                StringBuilder history = new StringBuilder();

                // Most recent entries first

                for (int i = records.size() - 1; i >= 0; i--) {

                    DataSnapshot entry = records.get(i);

                    Double weight = entry
                            .child("currentWeight")
                            .getValue(Double.class);

                    Double previous = entry
                            .child("previousWeight")
                            .getValue(Double.class);

                    Long timestamp = entry
                            .child("timestamp")
                            .getValue(Long.class);

                    if (weight == null) {
                        continue;
                    }

                    if (history.length() > 0) {

                        history.append(
                                "\n\n────────────────\n\n"
                        );
                    }

                    history.append(formatTimestamp(timestamp))
                            .append("\n")
                            .append("Weight: ")
                            .append(formatWeight(weight))
                            .append(" kg");

                    if (previous != null) {

                        history.append("\nPrevious: ")
                                .append(formatWeight(previous))
                                .append(" kg");

                        history.append("\nChange: ")
                                .append(formatChange(weight - previous))
                                .append(" kg");

                    } else {

                        history.append("\nFirst recorded entry");
                    }
                }

                tvWeightHistory.setText(
                        history.length() == 0
                                ? "No valid weight entries yet."
                                : history.toString()
                );
            }

            @Override
            public void onCancelled(DatabaseError error) {

                tvWeightHistory.setText(
                        "Unable to load weight history. Please try again."
                );
            }
        };

        historyQuery.addValueEventListener(historyListener);
    }

    // ---------------------------------------------------------
    // UPDATE UI
    // ---------------------------------------------------------

    private void updateWeightUI() {

        tvCurrentWeight.setText(
                currentWeight == null
                        ? "-- kg"
                        : formatWeight(currentWeight) + " kg"
        );

        tvPreviousWeight.setText(
                previousWeight == null
                        ? "Previous: -- kg"
                        : "Previous: "
                          + formatWeight(previousWeight)
                          + " kg"
        );

        if (currentWeight == null) {

            tvWeightChange.setText("No weight recorded yet");
            tvDifference.setText("Change: -- kg");
            return;
        }

        if (previousWeight == null) {

            tvWeightChange.setText("First recorded weight");
            tvDifference.setText("Change: -- kg");
            return;
        }

        double difference = currentWeight - previousWeight;

        tvDifference.setText(
                "Change: " + formatChange(difference) + " kg"
        );

        if (difference == 0) {

            tvWeightChange.setText(
                    "No change from previous entry"
            );

        } else {

            tvWeightChange.setText(
                    formatChange(difference)
                            + " kg from previous entry"
            );
        }
    }

    // ---------------------------------------------------------
    // FORMATTING
    // ---------------------------------------------------------

    private String formatWeight(double weight) {

        return String.format(
                Locale.US,
                "%.1f",
                weight
        );
    }

    private String formatChange(double change) {

        return String.format(
                Locale.US,
                "%+.1f",
                change
        );
    }

    private String formatTimestamp(Long timestamp) {

        if (timestamp == null) {
            return "Time unavailable";
        }

        return new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
        ).format(new Date(timestamp));
    }

    // ---------------------------------------------------------
    // BACK
    // ---------------------------------------------------------

    private void setupBackButton() {

        btnBack.setOnClickListener(v -> finish());
    }

    // ---------------------------------------------------------
    // REMOVE FIREBASE LISTENERS
    // ---------------------------------------------------------

    @Override
    protected void onDestroy() {

        if (weightRef != null && weightListener != null) {

            weightRef.removeEventListener(weightListener);
        }

        if (historyQuery != null && historyListener != null) {

            historyQuery.removeEventListener(historyListener);
        }

        super.onDestroy();
    }
}
