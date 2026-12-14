package com.irontuna.ballotcipher;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;

public class ResultActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        ArrayList<String> options = getIntent().getStringArrayListExtra(MainActivity.OPTIONS);
        int[] counts = getIntent().getIntArrayExtra(MainActivity.COUNTS);
        if (options == null || counts == null || options.size() != counts.length) {
            finish();
            return;
        }
        setContentView(R.layout.results);
        MainActivity.applyInsets(findViewById(R.id.root));
        TextView question = findViewById(R.id.resultQuestion);
        question.setText(getIntent().getStringExtra(MainActivity.QUESTION));
        ArrayList<String> rows = new ArrayList<>();
        for (int i = 0; i < counts.length; i++) {
            rows.add(getString(R.string.result_row, options.get(i), counts[i]));
        }
        ListView results = findViewById(R.id.resultListView);
        results.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
        findViewById(R.id.newPoll).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
