package service;

import model.Competitor;
import model.Level;

import java.util.*;

/**
 * Holds and analyses a set of Competitor objects.
 * Provides summary statistics such as top performer and score frequency.
 */
public class CompetitorList {
    private final List<Competitor> competitors = new ArrayList<>();

    public void setAll(List<Competitor> list) {
        competitors.clear();
        competitors.addAll(list);
    }

    public List<Competitor> getAll() {
        return Collections.unmodifiableList(competitors);
    }

    public Competitor topPerformer() {
        return competitors.stream()
                .max(Comparator.comparingDouble(Competitor::getOverallScore))
                .orElse(null);
    }

    public Map<Integer, Integer> scoreFrequency() {
        Map<Integer, Integer> freq = new TreeMap<>();
        for (Competitor c : competitors) {
            for (int s : c.getScoreArray()) {
                freq.put(s, freq.getOrDefault(s, 0) + 1);
            }
        }
        return freq;
    }

    public Map<Level, Double> highestScorePerLevel() {
        Map<Level, Double> best = new EnumMap<>(Level.class);
        for (Level lvl : Level.values()) best.put(lvl, 0.0);

        for (Competitor c : competitors) {
            best.put(c.getLevel(), Math.max(best.get(c.getLevel()), c.getOverallScore()));
        }
        return best;
    }

    public int totalCompetitors() {
        return competitors.size();
    }
}
