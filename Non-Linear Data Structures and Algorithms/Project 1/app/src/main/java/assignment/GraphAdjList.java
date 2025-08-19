package assignment;

import java.util.stream.Collectors;
import java.util.LinkedList;

/**
 * Class implementing a representation of a graph using an adjacency list. The adjacency list is an array of linked lists,
 * where each linked list represents a source vertex in an edge and each node of the linked list represents the destination
 * node of the edge with the destination attribute. The node's weight attribute represents the weight of the edge.
 * If an edge exists, it will be present in the linked list of the source vertex. For undirected graphs, it will also
 * exist in the linked list of the destination vertex.
 * 
 * @author Leon Collins Lewsley
 */
public class GraphAdjList extends AbstractGraph {
    private record Edge(int destination, double weight) {}
    private final LinkedList<Edge>[] neighbours;

    /**
     * Constructor which creates a GraphAdjList. This will be an adjacency list for a graph.
     * @param noOfVertices The number of vertices of the graph.
     * @param directed Whether the graph is directed or undirected.
     */
    public GraphAdjList(int noOfVertices, boolean directed) {
        super(noOfVertices, directed);
        // Create an array of linked lists of Edge
        neighbours = (LinkedList<Edge>[]) new LinkedList<?>[noOfVertices];  // Can't create generic array, this is a workaround
        for (int i = 0; i < noOfVertices; i++) neighbours[i] = new LinkedList<Edge>();
    }

    /**
     * Adds an edge to the adjacency list. The edge is defined by its source vertex and its destination vertex and an associated weight.<br>
     * For an undirected graph, the edge will also be added from the destination to the source.
     * @param source The source/first vertex of the edge.
     * @param destination The destination/second vertex of the edge.
     * @param weight The weight of the edge.
     */
    public void addEdge(int source, int destination, double weight) {
        // If this edge has already been added do nothing
        for (Edge e : neighbours[source]) if (e.destination == destination) return;
        neighbours[source].add(new Edge(destination, weight));
        // With undirected graphs the edge cannot only exist in one direction from source to destination, we must represent it in both directions.
        // Careful not to add a self-loop twice
        if (!directed && source != destination) neighbours[destination].add(new Edge(source, weight));
    }

    /**
     * Removes an edge by converting the linked list of the source vertex to an array, filtering out the destination node of the edge we want
     * to remove, then collecting this stream back into a linked list.
     * For an undirected graph, the edge will also be removed from the destination to the source.
     * @param source The source/first vertex of the edge.
     * @param destination The destination/second vertex of the edge.
     */
    public void removeEdge(int source, int destination) {
        neighbours[source] = neighbours[source].stream()    // LinkedList -> Stream
        .filter((x) -> x.destination != destination)        // Filter out nodes which match the destination of the edge to remove
        .collect(Collectors.toCollection(LinkedList::new)); // Stream -> LinkedList

        // If undirected, do same as above in the other direction
        if (!directed) neighbours[destination] = neighbours[destination].stream()
        .filter((x) -> x.destination != source)
        .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Returns the weight of the edge associated with the given vertices.
     * @param source The source/first vertex of the edge.
     * @param destination The destination/second vertex of the edge.
     * @return The weight of the edge.
     */
    public double getWeight(int source, int destination) {
        // Get the Edge we are looking for and return its weight, if the edge doesn't exist return NaN
        for (Edge edge : neighbours[source]) if (edge.destination == destination) return edge.weight;
        return Double.NaN;
    }

    /**
     * Gets an array of the neighbours of the given vertex, that is the vertices reachable from the vertex by an edge.
     * @param vertex The vertex to get the neighbours of.
     * @return An array of neighbours of the given vertex.
     */
    public int[] getNeighbours(int vertex) {
        int[] neighbourVertices;
        int count = neighbours[vertex].size();

        // We know the number of neighbours will be the size of the LinkedList
        neighbourVertices = new int[count];
        int i = 0;
        // Add each destination in the LinkedList to the neighbour array
        for (Edge edge : neighbours[vertex]) {
            neighbourVertices[i] = edge.destination;
            i++;
        }

        return neighbourVertices;
    }

    /**
     * Gets the degree of the vertex, that is the number of incident edges.
     * @param vertex The vertex to get the degree of.
     * @return The degree of the vertex.
     */
    public int getDegree(int vertex) {
        int degree = 0;

        // If an edge exists in the vertex's LinkedList, increment the degree
        for (Edge e : neighbours[vertex]) degree++;
        // If the graph is directed we must check if an edge from all vertices to the source vertex exists too
        // We count loops twice
        if (directed) {
            for (int i = 0; i < noOfVertices; i++) {
                for (Edge e : neighbours[i]) if (e.destination == vertex) degree++;
            }
        }

        return degree;
    }

    /**
     * Checks if a given array of nodes is a valid path in the graph.
     * @param nodes An array of nodes to be checked if each node has an edge connecting from it to the subsequent node.
     * @return Is the array of nodes a valid path?
     */
    public boolean isPath(int[] nodes) {
        // Check the first node to the second last node, if there is no edge connecting it to the next node then this is not a path
        for (int i = 0; i < nodes.length - 1; i++) {
            boolean nextFound = false;
            for (Edge edge : neighbours[nodes[i]]) if (edge.destination == nodes[i+1]) nextFound = true;
            if (!nextFound) return false;
        }
        return true;
    }

    /**
     * Gets the total number of edges in the graph.
     * @return The number of edges in the graph.
     */
    public int getNoOfEdges() {
        int noOfEdges = 0;

        // Check each possible combination of edge from a vertex to a vertex
        for (int i = 0; i < noOfVertices; i++) {
            for (Edge edge : neighbours[i]) {
                /* If the edge exists, increment the number of edges.
                 * Undirected graphs are symmetrical,
                 * i.e. an edge connecting vertex i and vertex j will be represented in both i's and j's LinkedLists.
                 * We only want to count this edge once, so we will only check one side of the "axis of symmetry", i.e. where i == j.
                 * We will check the side where j >= i.
                */
                if ((directed || edge.destination >= i)) noOfEdges++;
            }
        }
        
        return noOfEdges;
    }
}
