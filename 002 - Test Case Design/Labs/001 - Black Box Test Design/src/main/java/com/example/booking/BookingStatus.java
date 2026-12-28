package com.example.booking;

public enum BookingStatus {
    BOOKED, SEATED, FINISHED, CANCELLED;

    public enum Event { SEAT, FINISH, CANCEL }

    public BookingStatus next(Event event) {
        if (this == BOOKED && event == Event.SEAT) {
            return SEATED;
        }
        if (this == BOOKED && event == Event.CANCEL) {
            return CANCELLED;
        }
        if (this == SEATED && event == Event.FINISH) {
            return FINISHED;
        }
        throw new IllegalStateException(event + " isn't allowed when the booking is " + this);
    }
}
