/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 * 
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
/* >>>>> SCREENSHOT 2 <<<<<
 * Attach a screenshot of the testing strategy + a few of the tests in this file (Task 1).
 */
public abstract class GraphInstanceTest {
    
    // Testing strategy
    //
    // add(vertex)
    //   partition: vertex is new / vertex already in the graph
    //   partition: graph is empty / graph already has other vertices
    //   observe with the return value and vertices()
    //
    // set(source, target, weight)
    //   partition: weight = 0 / weight > 0
    //   partition: edge already exists / edge does not exist
    //   partition: source and target already in graph / one or both are new
    //   partition: source == target (self loop) / source != target
    //   observe with the return value, vertices(), sources(), targets()
    //
    // remove(vertex)
    //   partition: vertex in graph / vertex not in graph
    //   partition: vertex has no edges / has outgoing edges / has incoming edges
    //   observe with the return value, vertices(), sources(), targets()
    //
    // vertices()
    //   partition: empty graph / graph with 1 vertex / graph with many vertices
    //   check the returned set cannot change the graph (no rep exposure)
    //
    // sources(target), targets(source)
    //   partition: vertex not in graph / vertex with no edges / one edge /
    //              several edges
    //   check the returned map cannot change the graph (no rep exposure)
    
    /**
     * Overridden by implementation-specific test classes.
     * 
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();
    
    @Test(expected=AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }
    
    /* ---------------- 1. Creating a new graph ---------------- */
    
    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }
    
    @Test
    public void testNewGraphsAreIndependent() {
        Graph<String> a = emptyInstance();
        Graph<String> b = emptyInstance();
        a.add("A");
        assertTrue("expected second graph to stay empty", b.vertices().isEmpty());
    }
    
    /* ---------------- 2/3. Adding vertices, preventing duplicates -------- */
    
    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue("expected add of new vertex to return true", g.add("A"));
        assertEquals(Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        assertEquals(new HashSet<>(Arrays.asList("A", "B", "C")), g.vertices());
    }
    
    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("expected add of existing vertex to return false", g.add("A"));
        assertEquals("expected graph to be unchanged",
                Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testAddDuplicateKeepsEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertFalse(g.add("A"));
        assertEquals(Collections.singletonMap("B", 4), g.targets("A"));
    }
    
    /* ---------------- 5. Adding / updating / deleting edges -------------- */
    
    @Test
    public void testSetNewEdgeReturnsZero() {
        Graph<String> g = emptyInstance();
        assertEquals("expected previous weight 0 for a new edge", 0, g.set("A", "B", 3));
    }
    
    @Test
    public void testSetNewEdgeAddsVertices() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), g.vertices());
    }
    
    @Test
    public void testSetEdgeBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 7));
        assertEquals(Collections.singletonMap("B", 7), g.targets("A"));
        assertEquals(Collections.singletonMap("A", 7), g.sources("B"));
    }
    
    @Test
    public void testSetEdgeIsDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertTrue("expected no edge from B to A", g.targets("B").isEmpty());
        assertTrue("expected no edge into A", g.sources("A").isEmpty());
    }
    
    @Test
    public void testSetUpdatesWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals("expected old weight to be returned", 3, g.set("A", "B", 9));
        assertEquals(Collections.singletonMap("B", 9), g.targets("A"));
        assertEquals(Collections.singletonMap("A", 9), g.sources("B"));
    }
    
    @Test
    public void testSetZeroRemovesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        assertEquals("expected removed weight to be returned", 3, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }
    
    @Test
    public void testSetZeroKeepsVertices() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("A", "B", 0);
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), g.vertices());
    }
    
    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertEquals(0, g.set("A", "B", 0));
        assertEquals("expected graph not to be modified",
                Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testSetSelfLoop() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "A", 2));
        assertEquals(Collections.singletonMap("A", 2), g.targets("A"));
        assertEquals(Collections.singletonMap("A", 2), g.sources("A"));
        assertEquals(Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testSetDoesNotAffectOtherEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("A", "C", 2);
        g.set("A", "B", 5);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 5);
        expected.put("C", 2);
        assertEquals(expected, g.targets("A"));
    }
    
    /* ---------------- 4. Removing vertices ---------------- */
    
    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue("expected remove of existing vertex to return true", g.remove("A"));
        assertTrue(g.vertices().isEmpty());
    }
    
    @Test
    public void testRemoveMissingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("expected remove of missing vertex to return false", g.remove("Z"));
        assertEquals(Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testRemoveFromEmptyGraph() {
        assertFalse(emptyInstance().remove("A"));
    }
    
    @Test
    public void testRemoveVertexRemovesOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.remove("A");
        assertEquals(Collections.singleton("B"), g.vertices());
        assertTrue("expected edge A->B to be gone", g.sources("B").isEmpty());
    }
    
    @Test
    public void testRemoveVertexRemovesIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.remove("B");
        assertEquals(Collections.singleton("A"), g.vertices());
        assertTrue("expected edge A->B to be gone", g.targets("A").isEmpty());
    }
    
    @Test
    public void testRemoveVertexKeepsUnrelatedEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("B", "C", 2);
        g.set("C", "A", 3);
        g.remove("B");
        assertEquals(new HashSet<>(Arrays.asList("A", "C")), g.vertices());
        assertEquals(Collections.singletonMap("A", 3), g.targets("C"));
        assertTrue(g.targets("A").isEmpty());
    }
    
    @Test
    public void testReAddAfterRemoveHasNoOldEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.remove("B");
        assertTrue(g.add("B"));
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
    }
    
    /* ---------------- 6. Checking the vertices list ---------------- */
    
    @Test
    public void testVerticesIsNotModifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        try {
            g.vertices().add("B");
            fail("expected vertices() to be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
        assertEquals(Collections.singleton("A"), g.vertices());
    }
    
    @Test
    public void testVerticesIsSnapshot() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> snapshot = g.vertices();
        g.add("B");
        assertEquals("expected earlier snapshot not to change",
                Collections.singleton("A"), snapshot);
    }
    
    /* ---------------- 7. Checking edge sources and targets --------------- */
    
    @Test
    public void testSourcesAndTargetsOfMissingVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }
    
    @Test
    public void testSourcesAndTargetsOfIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }
    
    @Test
    public void testSourcesWithSeveralEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 1);
        g.set("B", "C", 2);
        g.set("C", "A", 9);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        assertEquals(expected, g.sources("C"));
    }
    
    @Test
    public void testTargetsWithSeveralEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        g.set("A", "C", 5);
        g.set("D", "A", 9);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 4);
        expected.put("C", 5);
        assertEquals(expected, g.targets("A"));
    }
    
    @Test
    public void testSourcesMapDoesNotExposeRep() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        try {
            g.sources("B").put("Z", 1);
        } catch (UnsupportedOperationException ok) {
            // an unmodifiable map is also acceptable
        }
        assertEquals(Collections.singletonMap("A", 4), g.sources("B"));
        assertEquals(new HashSet<>(Arrays.asList("A", "B")), g.vertices());
    }
    
    @Test
    public void testTargetsMapDoesNotExposeRep() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        try {
            g.targets("A").clear();
        } catch (UnsupportedOperationException ok) {
            // an unmodifiable map is also acceptable
        }
        assertEquals(Collections.singletonMap("B", 4), g.targets("A"));
    }
    
}
