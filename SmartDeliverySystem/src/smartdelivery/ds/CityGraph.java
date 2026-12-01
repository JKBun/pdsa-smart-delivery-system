package smartdelivery.ds;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Weighted Graph representing the city road network for last-mile delivery.
 * Supports toggling roadblocks on any road segment for dynamic detour rerouting.
 */
public class CityGraph {

    public static class CityNode {
        private final String id;
        private final String name;
        private final int x; // Normalized 0..1000 map coordinate
        private final int y; // Normalized 0..600 map coordinate

        public CityNode(String id, String name, int x, int y) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.y = y;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public int getX() { return x; }
        public int getY() { return y; }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    public static class RoadEdge {
        private final String fromId;
        private final String toId;
        private final double distanceKm;
        private boolean blocked;

        public RoadEdge(String fromId, String toId, double distanceKm) {
            this.fromId = fromId;
            this.toId = toId;
            this.distanceKm = distanceKm;
            this.blocked = false;
        }

        public String getFromId() { return fromId; }
        public String getToId() { return toId; }
        public double getDistanceKm() { return distanceKm; }
        public boolean isBlocked() { return blocked; }
        public void setBlocked(boolean blocked) { this.blocked = blocked; }

        public String getOtherNode(String nodeId) {
            return fromId.equals(nodeId) ? toId : fromId;
        }
    }

    private final Map<String, CityNode> nodes = new LinkedHashMap<>();
    private final Map<String, List<RoadEdge>> adjacency = new LinkedHashMap<>();
    private final List<RoadEdge> uniqueEdges = new ArrayList<>();

    public CityGraph() {
        buildDefaultCityNetwork();
    }

    public void addNode(String id, String name, int x, int y) {
        nodes.put(id, new CityNode(id, name, x, y));
        adjacency.put(id, new ArrayList<>());
    }

    public void addRoad(String fromId, String toId, double distanceKm) {
        RoadEdge edge = new RoadEdge(fromId, toId, distanceKm);
        uniqueEdges.add(edge);
        adjacency.get(fromId).add(edge);
        adjacency.get(toId).add(edge);
    }

    public CityNode getNode(String id) {
        return nodes.get(id);
    }

    public List<CityNode> getAllNodes() {
        return new ArrayList<>(nodes.values());
    }

    public List<RoadEdge> getAllEdges() {
        return uniqueEdges;
    }

    public List<RoadEdge> getNeighbors(String nodeId) {
        return adjacency.getOrDefault(nodeId, List.of());
    }

    public RoadEdge findEdge(String a, String b) {
        for (RoadEdge e : uniqueEdges) {
            if ((e.fromId.equals(a) && e.toId.equals(b)) ||
                (e.fromId.equals(b) && e.toId.equals(a))) {
                return e;
            }
        }
        return null;
    }

    public void clearAllRoadblocks() {
        for (RoadEdge e : uniqueEdges) {
            e.setBlocked(false);
        }
    }

    private void buildDefaultCityNetwork() {
        addNode("HUB", "Central Hub (Colombo 07)", 480, 300);
        addNode("Z1", "Fort / Pettah", 140, 150);
        addNode("Z2", "Kollupitiya", 160, 340);
        addNode("Z3", "Bambalapitiya", 220, 490);
        addNode("Z4", "Maradana", 380, 130);
        addNode("Z5", "Borella", 610, 170);
        addNode("Z6", "Narahenpita", 560, 460);
        addNode("Z7", "Wellawatte", 360, 540);
        addNode("Z8", "Rajagiriya", 820, 210);
        addNode("Z9", "Nugegoda", 810, 450);

        addRoad("HUB", "Z1", 4.2);
        addRoad("HUB", "Z2", 2.8);
        addRoad("HUB", "Z4", 2.5);
        addRoad("HUB", "Z5", 2.2);
        addRoad("HUB", "Z6", 2.4);

        addRoad("Z1", "Z2", 2.6);
        addRoad("Z1", "Z4", 2.9);
        addRoad("Z2", "Z3", 2.1);
        addRoad("Z3", "Z7", 1.9);
        addRoad("Z3", "Z6", 3.5);
        addRoad("Z4", "Z5", 2.7);
        addRoad("Z5", "Z8", 3.1);
        addRoad("Z5", "Z6", 3.4);
        addRoad("Z6", "Z7", 2.8);
        addRoad("Z6", "Z9", 3.6);
        addRoad("Z8", "Z9", 3.8);
        addRoad("Z7", "Z9", 4.9);
    }
}
