/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;

import org.junit.Test;

/**
 * Tests for ConcreteVerticesGraph.
 * 
 * This class runs the GraphInstanceTest tests against ConcreteVerticesGraph, as
 * well as tests for that particular implementation.
 * 
 * Tests against the Graph spec should be in GraphInstanceTest.
 */
/* >>>>> SCREENSHOT 9 <<<<<
 * Run this class as JUnit Test and attach the green bar screenshot (all instance tests + Vertex tests pass).
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {
    
    /*
     * Provide a ConcreteVerticesGraph for tests in GraphInstanceTest.
     */
    @Override public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }
    
    /*
     * Testing ConcreteVerticesGraph...
     */
    
    // Testing strategy for ConcreteVerticesGraph.toString()
    //   partition: empty graph / vertices without edges / vertices with edges
    //   check that every vertex and every weighted edge appears
    
    @Test
    public void testToStringEmpty() {
        assertEquals("Graph []", new ConcreteVerticesGraph().toString());
    }
    
    @Test
    public void testToStringVerticesOnly() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.add("A");
        g.add("B");
        assertEquals("Graph [A -> {}, B -> {}]", g.toString());
    }
    
    @Test
    public void testToStringWithEdges() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.set("A", "B", 3);
        g.set("A", "C", 4);
        assertEquals("Graph [A -> {B=3, C=4}, B -> {}, C -> {}]", g.toString());
    }
    
    /*
     * Testing Vertex...
     */
    
    // Testing strategy for Vertex
    //   constructor: valid label / null label
    //   setEdge: new edge / update existing / weight 0 removes / weight 0 on
    //            missing edge
    //   getWeightTo: existing edge / missing edge
    //   getTargets: check the returned map is a copy
    //   toString: no edges / edges
    
    @Test
    public void testVertexLabel() {
        assertEquals("A", new Vertex("A").getLabel());
    }
    
    @Test(expected=IllegalArgumentException.class)
    public void testVertexNullLabel() {
        new Vertex(null);
    }
    
    @Test
    public void testVertexSetEdgeNewAndUpdate() {
        Vertex v = new Vertex("A");
        assertEquals(0, v.setEdge("B", 3));
        assertEquals(3, v.getWeightTo("B"));
        assertEquals(3, v.setEdge("B", 8));
        assertEquals(8, v.getWeightTo("B"));
    }
    
    @Test
    public void testVertexSetEdgeZeroRemoves() {
        Vertex v = new Vertex("A");
        v.setEdge("B", 3);
        assertEquals(3, v.setEdge("B", 0));
        assertEquals(0, v.getWeightTo("B"));
        assertTrue(v.getTargets().isEmpty());
    }
    
    @Test
    public void testVertexRemoveMissingEdge() {
        assertEquals(0, new Vertex("A").setEdge("B", 0));
    }
    
    @Test
    public void testVertexGetTargetsIsCopy() {
        Vertex v = new Vertex("A");
        v.setEdge("B", 3);
        v.getTargets().clear();
        assertEquals(Collections.singletonMap("B", 3), v.getTargets());
    }
    
    @Test
    public void testVertexToString() {
        Vertex v = new Vertex("A");
        assertEquals("A -> {}", v.toString());
        v.setEdge("C", 2);
        v.setEdge("B", 1);
        assertEquals("A -> {B=1, C=2}", v.toString());
    }
    
}
