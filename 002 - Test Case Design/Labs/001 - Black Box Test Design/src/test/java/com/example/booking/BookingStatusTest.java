package com.example.booking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.example.booking.BookingStatus.Event;
import org.junit.jupiter.api.Test;

class BookingStatusTest {

    // Each cell of the state table: the state the booking moves to, or INVALID
    enum Cell { BOOKED, SEATED, FINISHED, CANCELLED, INVALID }

    // ---- Our values: replace each null with a Cell, such as Cell.SEATED ----
    // Each name is the starting state, then the event.

    static final Cell BOOKED_SEAT = Cell.SEATED;
    static final Cell BOOKED_FINISH = Cell.INVALID;
    static final Cell BOOKED_CANCEL = Cell.CANCELLED;

    static final Cell SEATED_SEAT = Cell.INVALID;
    static final Cell SEATED_FINISH = Cell.FINISHED;
    static final Cell SEATED_CANCEL = Cell.INVALID;

    static final Cell FINISHED_SEAT = Cell.INVALID;
    static final Cell FINISHED_FINISH = Cell.INVALID;
    static final Cell FINISHED_CANCEL = Cell.INVALID;

    static final Cell CANCELLED_SEAT = Cell.INVALID;
    static final Cell CANCELLED_FINISH = Cell.INVALID;
    static final Cell CANCELLED_CANCEL = Cell.INVALID;

    // ---- Provided checks: nothing below this line needs to change ----

    @Test
    void bookedSeat() {
        skipIfEmpty(BOOKED_SEAT);
        assertEquals(BOOKED_SEAT, attempt(BookingStatus.BOOKED, Event.SEAT), "BOOKED_SEAT");
    }

    @Test
    void bookedFinish() {
        skipIfEmpty(BOOKED_FINISH);
        assertEquals(BOOKED_FINISH, attempt(BookingStatus.BOOKED, Event.FINISH), "BOOKED_FINISH");
    }

    @Test
    void bookedCancel() {
        skipIfEmpty(BOOKED_CANCEL);
        assertEquals(BOOKED_CANCEL, attempt(BookingStatus.BOOKED, Event.CANCEL), "BOOKED_CANCEL");
    }

    @Test
    void seatedSeat() {
        skipIfEmpty(SEATED_SEAT);
        assertEquals(SEATED_SEAT, attempt(BookingStatus.SEATED, Event.SEAT), "SEATED_SEAT");
    }

    @Test
    void seatedFinish() {
        skipIfEmpty(SEATED_FINISH);
        assertEquals(SEATED_FINISH, attempt(BookingStatus.SEATED, Event.FINISH), "SEATED_FINISH");
    }

    @Test
    void seatedCancel() {
        skipIfEmpty(SEATED_CANCEL);
        assertEquals(SEATED_CANCEL, attempt(BookingStatus.SEATED, Event.CANCEL), "SEATED_CANCEL");
    }

    @Test
    void finishedSeat() {
        skipIfEmpty(FINISHED_SEAT);
        assertEquals(FINISHED_SEAT, attempt(BookingStatus.FINISHED, Event.SEAT), "FINISHED_SEAT");
    }

    @Test
    void finishedFinish() {
        skipIfEmpty(FINISHED_FINISH);
        assertEquals(FINISHED_FINISH, attempt(BookingStatus.FINISHED, Event.FINISH), "FINISHED_FINISH");
    }

    @Test
    void finishedCancel() {
        skipIfEmpty(FINISHED_CANCEL);
        assertEquals(FINISHED_CANCEL, attempt(BookingStatus.FINISHED, Event.CANCEL), "FINISHED_CANCEL");
    }

    @Test
    void cancelledSeat() {
        skipIfEmpty(CANCELLED_SEAT);
        assertEquals(CANCELLED_SEAT, attempt(BookingStatus.CANCELLED, Event.SEAT), "CANCELLED_SEAT");
    }

    @Test
    void cancelledFinish() {
        skipIfEmpty(CANCELLED_FINISH);
        assertEquals(CANCELLED_FINISH, attempt(BookingStatus.CANCELLED, Event.FINISH), "CANCELLED_FINISH");
    }

    @Test
    void cancelledCancel() {
        skipIfEmpty(CANCELLED_CANCEL);
        assertEquals(CANCELLED_CANCEL, attempt(BookingStatus.CANCELLED, Event.CANCEL), "CANCELLED_CANCEL");
    }

    // Sends the event to a booking in the starting state and reports which cell that is
    private static Cell attempt(BookingStatus start, Event event) {
        try {
            return Cell.valueOf(start.next(event).name());
        } catch (IllegalStateException refused) {
            return Cell.INVALID;
        }
    }

    private static void skipIfEmpty(Object value) {
        assumeTrue(value != null, "not filled in yet");
    }
}
