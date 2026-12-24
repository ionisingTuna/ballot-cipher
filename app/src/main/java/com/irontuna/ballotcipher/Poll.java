package com.irontuna.ballotcipher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class Poll {
    private final List<String> options = new ArrayList<>();
    private int[] counts;
    private int total;
    private int cast;
    private boolean closed;

    List<String> options() { return Collections.unmodifiableList(options); }
    int total() { return total; }
    int cast() { return cast; }
    boolean started() { return counts != null; }
    boolean complete() { return started() && (closed || cast == total); }
    int[] counts() { return counts.clone(); }

    boolean add(String raw) {
        String name = raw.trim();
        if (started() || options.size() >= 20 || name.isEmpty()) return false;
        for (String option : options) if (option.equalsIgnoreCase(name)) return false;
        return options.add(name);
    }

    void remove(int index) {
        if (!started()) options.remove(index);
    }

    void start(int voters) {
        if (started() || voters < 1 || voters > 100 || options.size() < 2) {
            throw new IllegalStateException("Invalid poll setup");
        }
        counts = new int[options.size()];
        total = voters;
    }

    boolean canFinishEarly() { return started() && !complete() && cast > 0; }

    void finishEarly() {
        if (!canFinishEarly()) throw new IllegalStateException("No open poll with votes");
        closed = true;
    }

    void vote(int option) {
        if (!started() || complete()) throw new IllegalStateException("Poll is not open");
        if (option < 0 || option >= counts.length) throw new IllegalArgumentException("Invalid choice");
        counts[option]++;
        cast++;
    }
}
