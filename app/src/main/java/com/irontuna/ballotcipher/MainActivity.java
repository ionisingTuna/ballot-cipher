package com.irontuna.ballotcipher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;

public class MainActivity extends Activity {
    static final String QUESTION = "question";
    static final String OPTIONS = "options";
    static final String COUNTS = "counts";

    private Poll poll;
    private boolean ready;
    private String question;
    private View setup;
    private View empty;
    private EditText questionInput;
    private EditText optionInput;
    private EditText voterInput;
    private TextView status;
    private Button primary;
    private ListView choices;

    private static final class Session {
        final Poll poll;
        final String question;
        final String optionDraft;
        final String voterDraft;

        Session(Poll poll, String question, String optionDraft, String voterDraft) {
            this.poll = poll;
            this.question = question;
            this.optionDraft = optionDraft;
            this.voterDraft = voterDraft;
        }
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        setContentView(R.layout.main);
        applyInsets(findViewById(R.id.root));
        setup = findViewById(R.id.setup);
        empty = findViewById(R.id.empty);
        questionInput = findViewById(R.id.questionEdit);
        optionInput = findViewById(R.id.nameEdit);
        voterInput = findViewById(R.id.voters);
        status = findViewById(R.id.status);
        primary = findViewById(R.id.primary);
        choices = findViewById(R.id.nameList);
        Session previous = (Session) getLastNonConfigurationInstance();
        poll = previous == null ? new Poll() : previous.poll;
        if (previous != null) {
            question = previous.question;
            questionInput.setText(question);
            optionInput.setText(previous.optionDraft);
            voterInput.setText(previous.voterDraft);
        }
        findViewById(R.id.add).setOnClickListener(v -> addChoice());
        optionInput.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            addChoice();
            return true;
        });
        choices.setOnItemClickListener((parent, view, index, id) -> {
            if (poll.started()) return;
            new AlertDialog.Builder(this).setTitle(R.string.remove_title)
                .setMessage(poll.options().get(index))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.remove, (d, w) -> {
                    poll.remove(index);
                    render();
                }).show();
        });
        primary.setOnClickListener(v -> advance());
        findViewById(R.id.cancelPoll).setOnClickListener(v -> discard());
        findViewById(R.id.finishEarly).setOnClickListener(v -> confirmFinishEarly());
        render();
    }

    @Override public Object onRetainNonConfigurationInstance() {
        return new Session(poll, poll.started() ? question : questionInput.getText().toString(),
            optionInput.getText().toString(), voterInput.getText().toString());
    }

    static void applyInsets(View root) {
        final int left = root.getPaddingLeft(), top = root.getPaddingTop();
        final int right = root.getPaddingRight(), bottom = root.getPaddingBottom();
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets safe = insets.getInsets(android.view.WindowInsets.Type.systemBars()
                    | android.view.WindowInsets.Type.displayCutout() | android.view.WindowInsets.Type.ime());
                v.setPadding(left + safe.left, top + safe.top, right + safe.right, bottom + safe.bottom);
            }
            return insets;
        });
    }

    private void addChoice() {
        if (!poll.add(optionInput.getText().toString())) {
            optionInput.setError(getString(R.string.option_error));
            return;
        }
        optionInput.setText("");
        render();
    }

    private void advance() {
        if (!poll.started()) {
            question = questionInput.getText().toString().trim();
            if (question.isEmpty()) {
                questionInput.setError(getString(R.string.question_error));
                return;
            }
            if (poll.options().size() < 2) {
                optionInput.setError(getString(R.string.minimum_options));
                return;
            }
            int voters;
            try { voters = Integer.parseInt(voterInput.getText().toString()); }
            catch (NumberFormatException e) { voters = 0; }
            if (voters < 1 || voters > 100) {
                voterInput.setError(getString(R.string.voter_error));
                return;
            }
            View focus = getCurrentFocus();
            if (focus != null) {
                ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(focus.getWindowToken(), 0);
                focus.clearFocus();
            }
            poll.start(voters);
        } else if (!ready) {
            ready = true;
        } else {
            int selected = choices.getCheckedItemPosition();
            if (selected == ListView.INVALID_POSITION) {
                Toast.makeText(this, R.string.choose, Toast.LENGTH_SHORT).show();
                return;
            }
            poll.vote(selected);
            ready = false;
            if (poll.complete()) {
                showResults();
                return;
            }
        }
        render();
    }

    private void render() {
        boolean voting = poll.started();
        setup.setVisibility(voting ? View.GONE : View.VISIBLE);
        findViewById(R.id.finishEarly).setVisibility(!ready && poll.canFinishEarly() ? View.VISIBLE : View.GONE);
        findViewById(R.id.cancelPoll).setVisibility(voting ? View.VISIBLE : View.GONE);
        empty.setVisibility(!voting && poll.options().isEmpty() ? View.VISIBLE : View.GONE);
        choices.setVisibility(!voting || ready ? View.VISIBLE : View.INVISIBLE);
        choices.setChoiceMode(voting ? ListView.CHOICE_MODE_SINGLE : ListView.CHOICE_MODE_NONE);
        choices.clearChoices();
        choices.setAdapter(new ArrayAdapter<>(this, voting ? android.R.layout.simple_list_item_single_choice
            : android.R.layout.simple_list_item_1, new ArrayList<>(poll.options())));
        if (voting) {
            String progress = getString(R.string.progress, poll.cast() + 1, poll.total());
            status.setText(getString(R.string.voting_status, progress, ready ? question : getString(R.string.pass_phone)));
        } else {
            status.setText(R.string.setup_intro);
        }
        primary.setText(!voting ? R.string.start : ready ? R.string.cast : R.string.ready);
    }

    private void confirmFinishEarly() {
        if (ready || !poll.canFinishEarly()) return;
        new AlertDialog.Builder(this).setTitle(R.string.finish_early_title)
            .setMessage(getString(R.string.finish_early_message, poll.cast(), poll.total()))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.show_results, (dialog, which) -> {
                poll.finishEarly();
                showResults();
            }).show();
    }

    private void showResults() {
        Intent results = new Intent(this, ResultActivity.class);
        results.putExtra(QUESTION, question);
        results.putStringArrayListExtra(OPTIONS, new ArrayList<>(poll.options()));
        results.putExtra(COUNTS, poll.counts());
        startActivity(results);
        finish();
    }

    private void discard() {
        new AlertDialog.Builder(this).setTitle(R.string.cancel_poll)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.discard, (dialog, which) -> {
                poll = new Poll();
                ready = false;
                render();
            }).show();
    }
}
