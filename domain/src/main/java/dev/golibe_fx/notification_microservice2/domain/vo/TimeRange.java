package dev.golibe_fx.notification_microservice2.domain.vo;

import java.time.Instant;
import java.util.Objects;

public class TimeRange {

    private final Instant start;
    private final Instant end;

    private TimeRange(Instant start, Instant end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("Start and end time cannot be null");
        }
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End time cannot be before start time");
        }
        this.start = start;
        this.end = end;
    }

    public static TimeRange of(Instant start, Instant end) {
        return new TimeRange(start, end);
    }

    public Instant getStart() {
        return start;
    }

    public Instant getEnd() {
        return end;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeRange)) return false;
        TimeRange that = (TimeRange) o;
        return start.equals(that.start) && end.equals(that.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return "TimeRange{" +
                "start=" + start +
                ", end=" + end +
                '}';
    }
}
