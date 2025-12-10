package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Event {

    private String myTitle;
    private LocalDateTime myStart;
    private Duration myDuration;
    private Repetition repetition;

    public Event(String title, LocalDateTime start, Duration duration) {
        this.myTitle = title;
        this.myStart = start;
        this.myDuration = duration;
    }

    public void setRepetition(ChronoUnit frequency) {
        this.repetition = new Repetition(frequency);
    }

    public void addException(LocalDate date) {
        if (repetition != null) {
            repetition.addException(date);
        }
    }

    public void setTermination(LocalDate terminationInclusive) {
        if (repetition != null) {
            repetition.setTermination(
                    new Termination(myStart.toLocalDate(), repetition.getFrequency(), terminationInclusive)
            );
        }
    }

    public void setTermination(long numberOfOccurrences) {
        if (repetition != null) {
            repetition.setTermination(
                    new Termination(myStart.toLocalDate(), repetition.getFrequency(), numberOfOccurrences)
            );
        }
    }

    public int getNumberOfOccurrences() {
        if (repetition == null || repetition.getTermination() == null) {
            return 0;
        }
        return (int) repetition.getTermination().numberOfOccurrences();
    }

    public LocalDate getTerminationDate() {
        if (repetition == null || repetition.getTermination() == null) {
            return null;
        }
        return repetition.getTermination().terminationDateInclusive();
    }

    /**
     * Main logic: checks if event occurs on a given day
     */
    public boolean isInDay(LocalDate aDay) {

        LocalDate startDate = myStart.toLocalDate();
        LocalDate simpleEnd = myStart.plus(myDuration).toLocalDate();

        // SIMPLE EVENT
        if (repetition == null) {
            return !aDay.isBefore(startDate) && !aDay.isAfter(simpleEnd);
        }

        // BEFORE START
        if (aDay.isBefore(startDate)) {
            return false;
        }

        // CHECK TERMINATION LIMIT
        if (repetition.getTermination() != null) {
            LocalDate limit = repetition.getTermination().terminationDateInclusive();
            if (limit != null) {
                LocalDate limitEnd =
                        LocalDateTime.of(limit, myStart.toLocalTime())
                                .plus(myDuration)
                                .toLocalDate();

                if (aDay.isAfter(limitEnd)) {
                    return false;
                }
            }
        }

        // COMPUTE OCCURRENCE START
        long diff = repetition.getFrequency().between(startDate, aDay);
        if (diff < 0) return false;

        LocalDate occurrenceStart = startDate.plus(diff, repetition.getFrequency());

        // EXCEPTION CHECK
        if (repetition.getExceptions().contains(occurrenceStart)) {
            return false;
        }

        // OCCURRENCE END (OVERLAP SUPPORT)
        LocalDate occurrenceEnd =
                LocalDateTime.of(occurrenceStart, myStart.toLocalTime())
                        .plus(myDuration)
                        .toLocalDate();

        return !aDay.isBefore(occurrenceStart) && !aDay.isAfter(occurrenceEnd);
    }

    public String getTitle() {
        return myTitle;
    }

    public LocalDateTime getStart() {
        return myStart;
    }

    public Duration getDuration() {
        return myDuration;
    }

    @Override
    public String toString() {
        return "Event{title='%s', start=%s, duration=%s}"
                .formatted(myTitle, myStart, myDuration);
    }
public Repetition getRepetition() {
    return repetition;
}


}
