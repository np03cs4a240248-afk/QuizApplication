package test;

import model.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CompetitorTest {

    @Test
    void initialsWork() {
        Name n = new Name("Alice", null, "Green");
        assertEquals("AG", n.getInitials());
    }

    @Test
    void overallScoreTopN() {
        Competitor c = new Competitor(
                200,
                new Name("Alice", null, "Green"),
                Level.INTERMEDIATE,
                "UK",
                new int[]{4,3,5,2,4}
        );
        // Intermediate top-3 = 5,4,4 => avg 4.333...
        assertEquals(4.33, c.getOverallScore(), 0.01);
    }
}
