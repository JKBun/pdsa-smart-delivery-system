package smartdelivery.algo;

/**
 * Captures execution metrics and Big-O complexity details for every algorithm run,
 * supporting the Complexity Analysis learning outcome and Viva explanation.
 */
public class AlgorithmMetrics {

    private final String algorithmName;
    private final String timeComplexity;
    private final String spaceComplexity;
    private final int stepsOrComparisons;
    private final long durationNanos;
    private final String summary;

    public AlgorithmMetrics(String algorithmName, String timeComplexity, String spaceComplexity,
                            int stepsOrComparisons, long durationNanos, String summary) {
        this.algorithmName = algorithmName;
        this.timeComplexity = timeComplexity;
        this.spaceComplexity = spaceComplexity;
        this.stepsOrComparisons = stepsOrComparisons;
        this.durationNanos = durationNanos;
        this.summary = summary;
    }

    public String getAlgorithmName() { return algorithmName; }
    public String getTimeComplexity() { return timeComplexity; }
    public String getSpaceComplexity() { return spaceComplexity; }
    public int getStepsOrComparisons() { return stepsOrComparisons; }
    public long getDurationNanos() { return durationNanos; }
    public String getSummary() { return summary; }

    public String getDurationFormatted() {
        if (durationNanos < 1_000) return durationNanos + " ns";
        return String.format("%.2f µs", durationNanos / 1000.0);
    }
}
