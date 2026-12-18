/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import org.junit.Test;

/**
 * Tests for ConcreteEdgesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteEdgesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
/* >>>>> SCREENSHOT 8 <<<<<
 * Run this class as JUnit Test and attach the green bar screenshot (all instance tests + Edge tests pass).
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteEdgesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }
    
    /*
     * Testing ConcreteEdgesGraph...
     */
    
    // Testing strategy for ConcreteEdgesGraph.toString()
    //   partition: empty graph / vertices only / vertices and edges
    //   check that all vertices and all edges (with weights) appear
    
    @Test
    public void testToStringEmpty() {
        assertEquals("Graph vertices=[] edges=[]", new ConcreteEdgesGraph().toString());
    }
    
    @Test
    public void testToStringVerticesOnly() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.add("B");
        g.add("A");
        assertEquals("Graph vertices=[A, B] edges=[]", g.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 3);
        g.set("B", "C", 5);
        assertEquals("Graph vertices=[A, B, C] edges=[A -> B (3), B -> C (5)]", g.toString());
    }
    
    @Test
    public void testToStringAfterRemove() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 3);
        g.remove("A");
        assertEquals("Graph vertices=[B] edges=[]", g.toString());
    }
    
    /*
     * Testing Edge...
     */
    
    // Testing strategy for Edge
    //   constructor: valid arguments / null source / null target /
    //                negative weight / weight 0
    //   getSource(), getTarget(), getWeight(): observe the constructor args
    //   toString(): "source -> target (weight)"
    //   equals(): same fields / different source, target or weight
    
    @Test
    public void testEdgeGetters() {
        Edge e = new Edge("A", "B", 4);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(4, e.getWeight());
    }
    
    @Test
    public void testEdgeToString() {
        assertEquals("A -> B (4)", new Edge("A", "B", 4).toString());
    }
    
    @Test
    public void testEdgeZeroWeightAllowed() {
        assertEquals(0, new Edge("A", "B", 0).getWeight());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullSource() {
        new Edge(null, "B", 1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNullTarget() {
        new Edge("A", null, 1);
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testEdgeNegativeWeight() {
        new Edge("A", "B", -1);
    }
    
    @Test
    public void testEdgeEquality() {
        assertEquals(new Edge("A", "B", 1), new Edge("A", "B", 1));
        assertEquals(new Edge("A", "B", 1).hashCode(), new Edge("A", "B", 1).hashCode());
        assertNotEquals(new Edge("A", "B", 1), new Edge("A", "B", 2));
        assertNotEquals(new Edge("A", "B", 1), new Edge("B", "A", 1));
    }
    
}
