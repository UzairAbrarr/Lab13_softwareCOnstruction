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
/* >>>>> SCREENSHOT 6 <<<<<
 * Attach a screenshot of this class in Eclipse (AF, RI, rep-exposure comments, checkRep and the methods).
 */
public class ConcreteVerticesGraph implements Graph<String> {
    
    private final List<Vertex> vertices = new ArrayList<>();
    
    // Abstraction function:
    //   AF(vertices) = the weighted directed graph whose vertex labels are
    //   the labels of the Vertex objects in 'vertices', and which has an edge
    //   from v.getLabel() to t with weight w for every Vertex v and every
    //   entry (t -> w) in v's outgoing edges.
    // Representation invariant:
    //   - vertices is non-null and has no null elements
    //   - no two Vertex objects in 'vertices' have the same label
    //   - every outgoing edge of every vertex has a target that is the label
    //     of some vertex in 'vertices' and a strictly positive weight
    // Safety from rep exposure:
    //   - vertices is private and final
    //   - Vertex objects are never returned to clients
    //   - vertices() returns an unmodifiable fresh set of (immutable) Strings
    //   - sources() and targets() return freshly created maps
    
    /** Create an empty graph. */
    public ConcreteVerticesGraph() {
        checkRep();
    }
    
    /** Assert the rep invariant. */
    private void checkRep() {
        assert vertices != null;
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            assert labels.add(v.getLabel());
        }
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> e : v.getTargets().entrySet()) {
                assert labels.contains(e.getKey());
                assert e.getValue() > 0;
            }
        }
    }
    
    /** @return the Vertex with this label, or null if there is none */
    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }
    
    @Override public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex must not be null");
        }
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }
    
    @Override public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be nonnegative");
        }
        int previous = 0;
        Vertex from = find(source);
        if (weight == 0) {
            if (from != null) {
                previous = from.setEdge(target, 0);
            }
        } else {
            add(source);
            add(target);
            previous = find(source).setEdge(target, weight);
        }
        checkRep();
        return previous;
    }
    
    @Override public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        vertices.remove(v);
        for (Vertex other : vertices) {
            other.setEdge(vertex, 0);
        }
        checkRep();
        return true;
    }
    
    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }
    
    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Vertex v : vertices) {
            int w = v.getWeightTo(target);
            if (w > 0) {
                result.put(v.getLabel(), w);
            }
        }
        return result;
    }
    
    @Override public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return v == null ? new HashMap<String, Integer>() : v.getTargets();
    }
    
    /**
     * @return a human-readable description of this graph, of the form
     *         "Graph [a -> {b=3}, b -> {}]" listing every vertex in
     *         insertion order together with its outgoing edges
     */
    @Override public String toString() {
        return "Graph " + vertices;
    }
    
}

/**
 * A vertex of a weighted directed graph: a label together with the weighted
 * edges that leave it.
 * Mutable (its outgoing edges can be changed).
 * This class is internal to the rep of ConcreteVerticesGraph.
 */
/* >>>>> SCREENSHOT 7 <<<<<
 * Attach a screenshot of the Vertex class (fields, AF/RI, setEdge, getTargets, toString).
 */
class Vertex {
    
    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();
    
    // Abstraction function:
    //   AF(label, targets) = the vertex named 'label' whose outgoing edges go
    //   to each key t of 'targets' with weight targets.get(t)
    // Representation invariant:
    //   label is non-null; every key of targets is non-null and every value
    //   is strictly positive
    // Safety from rep exposure:
    //   label is an immutable String; the 'targets' map is private and final
    //   and is never returned directly - getTargets() returns a copy
    
    /**
     * Create a vertex with no outgoing edges.
     * 
     * @param label non-null label
     */
    public Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must not be null");
        }
        this.label = label;
        checkRep();
    }
    
    private void checkRep() {
        assert label != null;
        for (Map.Entry<String, Integer> e : targets.entrySet()) {
            assert e.getKey() != null;
            assert e.getValue() > 0;
        }
    }
    
    /** @return the label of this vertex */
    public String getLabel() {
        return label;
    }
    
    /**
     * Add, change or remove an outgoing edge.
     * 
     * @param target label of the target vertex
     * @param weight new weight; if 0 the edge is removed
     * @return the previous weight of the edge, or 0 if there was none
     */
    public int setEdge(String target, int weight) {
        Integer previous;
        if (weight == 0) {
            previous = targets.remove(target);
        } else {
            previous = targets.put(target, weight);
        }
        checkRep();
        return previous == null ? 0 : previous;
    }
    
    /** @return the weight of the edge from this vertex to target, or 0 if none */
    public int getWeightTo(String target) {
        Integer w = targets.get(target);
        return w == null ? 0 : w;
    }
    
    /** @return a new map from target label to weight of each outgoing edge */
    public Map<String, Integer> getTargets() {
        return new HashMap<>(targets);
    }
    
    /** @return "label -> {t1=w1, t2=w2}" with targets in sorted order */
    @Override public String toString() {
        return label + " -> " + new java.util.TreeMap<>(targets);
    }
    
}
