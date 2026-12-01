package smartdelivery.model;

/**
 * Represents a parcel order in the Smart Last-Mile Delivery & Dispatch System.
 */
public class Parcel {

    public enum Priority {
        EXPRESS(1, "Express"),
        PERISHABLE(2, "Perishable"),
        STANDARD(3, "Standard");

        private final int rank;
        private final String label;

        Priority(int rank, String label) {
            this.rank = rank;
            this.label = label;
        }

        public int getRank() {
            return rank;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public enum Status {
        QUEUED("Queued"),
        DISPATCHED("Dispatched"),
        DELIVERED("Delivered"),
        CANCELLED("Cancelled");

        private final String label;

        Status(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private final String trackingId;
    private final String recipientName;
    private final String destinationNodeId;
    private final double weightKg;
    private final Priority priority;
    private final int deadlineMinutes;
    private final long createdOrder;
    private double distanceFromHubKm;
    private Status status;

    public Parcel(String trackingId, String recipientName, String destinationNodeId,
                  double weightKg, Priority priority, int deadlineMinutes,
                  long createdOrder, double distanceFromHubKm) {
        this.trackingId = trackingId;
        this.recipientName = recipientName;
        this.destinationNodeId = destinationNodeId;
        this.weightKg = weightKg;
        this.priority = priority;
        this.deadlineMinutes = deadlineMinutes;
        this.createdOrder = createdOrder;
        this.distanceFromHubKm = distanceFromHubKm;
        this.status = Status.QUEUED;
    }

    public String getTrackingId() { return trackingId; }
    public String getRecipientName() { return recipientName; }
    public String getDestinationNodeId() { return destinationNodeId; }
    public double getWeightKg() { return weightKg; }
    public Priority getPriority() { return priority; }
    public int getDeadlineMinutes() { return deadlineMinutes; }
    public long getCreatedOrder() { return createdOrder; }
    public double getDistanceFromHubKm() { return distanceFromHubKm; }
    public Status getStatus() { return status; }

    public void setDistanceFromHubKm(double distanceFromHubKm) {
        this.distanceFromHubKm = distanceFromHubKm;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /**
     * Computes dynamic dispatch urgency score (lower = dispatched sooner).
     * Combines priority tier, deadline, and aging fairness so standard parcels
     * do not starve indefinitely.
     */
    public double getEffectivePriorityScore(long currentSequence) {
        long waitAge = Math.max(0, currentSequence - createdOrder);
        return (priority.getRank() * 100.0) + (deadlineMinutes * 0.5) - (waitAge * 2.5);
    }

    @Override
    public String toString() {
        return trackingId + " (" + priority + " -> " + destinationNodeId + ")";
    }
}
