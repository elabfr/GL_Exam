package agenda;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Agenda {

    private List<Event> events = new ArrayList<>();

    public void addEvent(Event e) {
        events.add(e);
    }

    public List<Event> eventsInDay(LocalDate day) {
        List<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (e.isInDay(day)) {
                result.add(e);
            }
        }
        return result;
    }

    public List<Event> findByTitle(String title) {
        List<Event> result = new ArrayList<>();
        for (Event e : events) {
            if (e.getTitle().equals(title)) {
                result.add(e);
            }
        }
        return result;
    }

    public boolean isFreeFor(Event e) {
    LocalDateTime start = e.getStart();
    LocalDateTime end = start.plus(e.getDuration());

    for (Event existing : events) {
        // On ignore tous les événements répétitifs
        Repetition r = existing.getRepetition();
        if (r != null) {
            continue;
        }

        LocalDateTime existingStart = existing.getStart();
        LocalDateTime existingEnd = existingStart.plus(existing.getDuration());

        // Si chevauchement → false
        if (!(end.isBefore(existingStart) || start.isAfter(existingEnd))) {
            return false;
        }
    }

    return true;
}


}
