package agenda;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Termination {

    private LocalDate terminationDateInclusive;
    private Long numberOfOccurrences;

    public LocalDate terminationDateInclusive() {
        return terminationDateInclusive;
    }

    public long numberOfOccurrences() {
        return numberOfOccurrences == null ? 0 : numberOfOccurrences;
    }

    // Terminaison basée sur une date
    public Termination(LocalDate start, ChronoUnit frequency, LocalDate terminationInclusive) {
        this.terminationDateInclusive = terminationInclusive;
        long diff = frequency.between(start, terminationInclusive);
        this.numberOfOccurrences = diff + 1;
    }

    // Terminaison basée sur le nombre d'occurrences
    public Termination(LocalDate start, ChronoUnit frequency, long numberOfOccurrences) {
        this.numberOfOccurrences = numberOfOccurrences;
        this.terminationDateInclusive =
                start.plus((numberOfOccurrences - 1), frequency);
    }
}
