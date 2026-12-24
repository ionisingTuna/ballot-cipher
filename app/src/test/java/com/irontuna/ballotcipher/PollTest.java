package com.irontuna.ballotcipher;

import org.junit.Test;
import static org.junit.Assert.*;

public class PollTest {
    @Test public void rejectsBlankAndDuplicateChoices() {
        Poll poll = new Poll();
        assertFalse(poll.add("  "));
        assertTrue(poll.add(" Tea "));
        assertFalse(poll.add("tea"));
        assertEquals("Tea", poll.options().get(0));
    }

    @Test public void aggregatesVotesIncludingZeroVoteChoices() {
        Poll poll = new Poll();
        poll.add("Tea");
        poll.add("Coffee");
        poll.add("Water");
        poll.start(3);
        poll.vote(1);
        poll.vote(0);
        poll.vote(1);
        assertEquals(3, poll.cast());
        assertArrayEquals(new int[]{1, 2, 0}, poll.counts());
        assertTrue(poll.complete());
        assertThrows(IllegalStateException.class, () -> poll.vote(0));
    }

    @Test public void validatesSetupAndLocksChoicesDuringVoting() {
        Poll poll = new Poll();
        poll.add("Tea");
        assertThrows(IllegalStateException.class, () -> poll.start(1));
        poll.add("Coffee");
        assertThrows(IllegalStateException.class, () -> poll.start(101));
        poll.start(1);
        assertFalse(poll.add("Water"));
        poll.remove(0);
        assertEquals(2, poll.options().size());
        poll.vote(0);
        assertArrayEquals(new int[]{1, 0}, poll.counts());
    }
    @Test public void closesEarlyOnlyOnceAtLeastOneVoteWasCast() {
        Poll poll = new Poll();
        poll.add("Tea");
        poll.add("Coffee");
        poll.start(4);
        assertFalse(poll.canFinishEarly());
        assertThrows(IllegalStateException.class, poll::finishEarly);
        assertThrows(IllegalArgumentException.class, () -> poll.vote(-1));
        assertEquals(0, poll.cast());
        poll.vote(1);
        assertTrue(poll.canFinishEarly());
        poll.finishEarly();
        assertTrue(poll.complete());
        assertFalse(poll.canFinishEarly());
        assertArrayEquals(new int[]{0, 1}, poll.counts());
        assertThrows(IllegalStateException.class, () -> poll.vote(0));
        assertThrows(IllegalStateException.class, poll::finishEarly);
    }
}
