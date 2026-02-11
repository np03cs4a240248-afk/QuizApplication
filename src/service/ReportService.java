package service;

import model.Competitor;

import java.util.Map;

public class ReportService {

    public String buildFinalReport(CompetitorList list) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== Competitor Table ===\n");
        sb.append(String.format("%-8s %-20s %-13s %-18s %-8s\n",
                "ID", "Name", "Level", "Scores", "Overall"));

        for (Competitor c : list.getAll()) {
            int[] s = c.getScoreArray();
            sb.append(String.format("%-8d %-20s %-13s %d %d %d %d %d     %-8.2f\n",
                    c.getCompetitorId(),
                    c.getName().toString(),
                    c.getLevel().name(),
                    s[0], s[1], s[2], s[3], s[4],
                    c.getOverallScore()));
        }

        Competitor top = list.topPerformer();
        sb.append("\n=== Top Performer ===\n");
        sb.append(top == null ? "None\n" : top.getFullDetails()).append("\n");

        sb.append("\n=== Statistical Summary ===\n");
        sb.append("Total number of competitors: ").append(list.totalCompetitors()).append("\n");

        sb.append("Frequency of individual scores:\n");
        for (Map.Entry<Integer, Integer> e : list.scoreFrequency().entrySet()) {
            sb.append("Score ").append(e.getKey()).append(": ").append(e.getValue()).append("\n");
        }

        return sb.toString();
    }
}
