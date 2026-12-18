/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 * 
 * <p>PS2 instructions: you MUST use the provided rep.
 */
/* >>>>> SCREENSHOT 4 <<<<<
 * Attach a screenshot of this class in Eclipse (AF, RI, rep-exposure comments, checkRep and the methods).
 */
public class ConcreteEdgesGraph implements Graph<String> {
    
    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices, edges) = the weighted directed graph whose vertex labels
    //   are the strings in 'vertices' and which has, for every Edge e in
    //   'edges', a directed edge from e.getSource() to e.getTarget() with
    //   weight e.getWeight().
    // Representation invariant:
    //   - vertices and edges are non-null, and contain no null elements
    //   - every edge has a strictly positive weight (weight 0 means "no edge")
    //   - the source and target of every edge are in 'vertices'
    //   - no two edges in 'edges' have the same (source, target) pair
    // Safety from rep exposure:
    //   - vertices and edges are private and final
    //   - Strings and Edge are immutable, so sharing them is safe
    //   - vertices() returns an unmodifiable defensive copy
    //   - sources() and targets() return freshly created maps
    //   - no method returns or stores the rep objects themselves
    
    /** Create an empty graph. */
    public ConcreteEdgesGraph() {
        checkRep();
    }
    
    /** Assert the rep invariant. */
    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> pairs = new HashSet<>();
        for (String v : vertices) {
            assert v != null;
        }
        for (Edge e : edges) {
            assert e != null;
            assert e.getWeight() > 0;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            // use a separator that cannot be confused with vertex contents
            boolean fresh = pairs.add(e.getSource().length() + ":" + e.getSource() + "->" + e.getTarget());
            assert fresh;
        }
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex must not be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        int previous = 0;
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                previous = e.getWeight();
                edges.remove(i);
                break;
            }
        }
        if (weight > 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        boolean removed = vertices.remove(vertex);
        if (removed) {
            edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        }
        checkRep();
        return removed;
    }
    
    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }
    
    /**
     * @return a human-readable description of this graph, of the form
     *         "Graph vertices=[a, b, c] edges=[a -> b (3), b -> c (5)]"
     *         with vertices in sorted order and edges in insertion order
     */
    @Override public String toString() {
        List<String> sorted = new ArrayList<>(vertices);
        Collections.sort(sorted);
        return "Graph vertices=" + sorted + " edges=" + edges;
    }
    
}

/**
 * A directed edge with a source vertex, a target vertex and a nonnegative
 * integer weight.
 * Immutable.
 * This class is internal to the rep of ConcreteEdgesGraph.
 */
/* >>>>> SCREENSHOT 5 <<<<<
 * Attach a screenshot of the Edge class (fields, AF/RI, constructor, getters, toString).
 */
class Edge {
    
    private final String source;
    private final String target;
    private final int weight;
    
    // Abstraction function:
    //   AF(source, target, weight) = the directed edge from the vertex
    //   labelled 'source' to the vertex labelled 'target' with the given weight
    // Representation invariant:
    //   source and target are non-null; weight >= 0
    // Safety from rep exposure:
    //   all fields are private, final and immutable (String, int);
    //   getters return only immutable values
    
    /**
     * Create an edge.
     * 
     * @param source label of the source vertex, must not be null
     * @param target label of the target vertex, must not be null
     * @param weight nonnegative weight
     * @throws IllegalArgumentException if source or target is null,
     *         or weight is negative
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }
    
    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }
    
    /** @return the source vertex of this edge */
    public String getSource() {
        return source;
    }
    
    /** @return the target vertex of this edge */
    public String getTarget() {
        return target;
    }
    
    /** @return the weight of this edge */
    public int getWeight() {
        return weight;
    }
    
    @Override public boolean equals(Object obj) {
        if (!(obj instanceof Edge)) {
            return false;
        }
        Edge that = (Edge) obj;
        return source.equals(that.source) && target.equals(that.target) && weight == that.weight;
    }
    
    @Override public int hashCode() {
        return 31 * (31 * source.hashCode() + target.hashCode()) + weight;
    }
    
    /** @return "source -> target (weight)" */
    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
    
}
