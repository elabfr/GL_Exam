package agenda;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AgendaTest {
    Agenda agenda;

    // November 1st, 2020
    LocalDate nov_1_2020 = LocalDate.of(2020, 11, 1);

    // January 5, 2021
    LocalDate jan_5_2021 = LocalDate.of(2021, 1, 5);

    // November 1st, 2020, 22:30
    LocalDateTime nov_1_2020_22_30 = LocalDateTime.of(2020, 11, 1, 22, 30);

    // 120 minutes
    Duration min_120 = Duration.ofMinutes(120);

    // Un événement simple
    Event simple;

    // Un événement qui se répète toutes les semaines et se termine à une date
    Event fixedTermination;

    // Un événement qui se répète toutes les semaines et se termine après un nombre
    Event fixedRepetitions;

    // Un événement répétitif quotidien, sans fin
    Event neverEnding;

    @BeforeEach
    public void setUp() {
        simple = new Event("Simple event", nov_1_2020_22_30, min_120);

        fixedTermination = new Event("Fixed termination weekly", nov_1_2020_22_30, min_120);
        fixedTermination.setRepetition(ChronoUnit.WEEKS);
        fixedTermination.setTermination(jan_5_2021);

        fixedRepetitions = new Event("Fixed termination weekly", nov_1_2020_22_30, min_120);
        fixedRepetitions.setRepetition(ChronoUnit.WEEKS);
        fixedRepetitions.setTermination(10);

        neverEnding = new Event("Never Ending", nov_1_2020_22_30, min_120);
        neverEnding.setRepetition(ChronoUnit.DAYS);

        agenda = new Agenda();
        agenda.addEvent(simple);
        agenda.addEvent(fixedTermination);
        agenda.addEvent(fixedRepetitions);
        agenda.addEvent(neverEnding);
    }

    @Test
    public void testMultipleEventsInDay() {
        assertEquals(4, agenda.eventsInDay(nov_1_2020).size(),
                "Il y a 4 événements ce jour là");
        assertTrue(agenda.eventsInDay(nov_1_2020).contains(neverEnding));
    }

    // --------------------- Tests pour findByTitle ---------------------
    @Test
    public void testFindByTitle() {
        List<Event> simpleEvents = agenda.findByTitle("Simple event");
        assertEquals(1, simpleEvents.size(), "Il doit y avoir 1 événement 'Simple event'");
        assertTrue(simpleEvents.contains(simple));

        List<Event> weeklyEvents = agenda.findByTitle("Fixed termination weekly");
        assertEquals(2, weeklyEvents.size(), "Il doit y avoir 2 événements 'Fixed termination weekly'");
        assertTrue(weeklyEvents.contains(fixedTermination));
        assertTrue(weeklyEvents.contains(fixedRepetitions));
    }

    // --------------------- Tests pour isFreeFor ---------------------
    @Test
    public void testIsFreeForNonOverlappingEvent() {
        // Événement simple qui ne chevauche aucun autre simple
        Event newEvent = new Event("New Event", LocalDateTime.of(2020, 11, 1, 20, 0), Duration.ofMinutes(30));
        assertTrue(agenda.isFreeFor(newEvent), "L'agenda doit être libre pour un événement non chevauchant");
    }

    @Test
    public void testIsFreeForOverlappingEvent() {
        // Événement simple qui chevauche l'événement simple existant
        Event overlappingEvent = new Event("Overlap", LocalDateTime.of(2020, 11, 1, 23, 0), Duration.ofMinutes(60));
        assertFalse(agenda.isFreeFor(overlappingEvent), "L'agenda ne doit pas être libre pour un événement chevauchant");
    }

   @Test
    public void testIsFreeForIgnoresRepetitiveEvents() {
        // Même horaire que l'événement répétitif mais aucun simple existant ne chevauche
        Event newEvent = new Event("New Event", LocalDateTime.of(2020, 11, 2, 10, 0), Duration.ofMinutes(60));
        assertTrue(agenda.isFreeFor(newEvent), "L'agenda doit ignorer les événements répétitifs");
    }

}
