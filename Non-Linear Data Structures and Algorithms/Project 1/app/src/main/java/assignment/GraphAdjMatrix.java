package assignment;

/**
 * Class implementing a representation of a weighted graph using an adjacency matrix. The adjacency matrix is a matrix
 * where values in the matrix represent the existence of an edge between two vertices and the weight of the edge.
 * Each row represents the source vertex of an edge and each column represents a destination vertex. Edges which don't
 * exist are represented with a value of Double.NaN.
 * 
 * @author Leon Collins Lewsley
 */
public class GraphAdjMatrix extends AbstractGraph {
    private final double[][] adjMatrix;
    private final double NaN = Double.NaN;


    /**
     * Constructor which creates a GraphAdjMatrix object. This creates an adjacency matrix where each cell is initialised to NaN.
     * @param noOfVertices The number of vertices of the graph.
     * @param directed Whether the graph is directed or undirected.
     */
    public GraphAdjMatrix(int noOfVertices, boolean directed) {
        super(noOfVertices, directed);
        // Create a new adjacency matrix with row and column counts equal to the number of vertices.
        // Fill these cells with NaN to represent the lack of an edge between the vertices.
        adjMatrix = new double[noOfVertices][noOfVertices];
        for (int i = 0; i < noOfVertices; i++) {
            for (int j = 0; j < noOfVertices; j++) {
                adjMatrix[i][j] = NaN;
            }
        }
    }

    /**
     * Adds an edge to the adjacency matrix. The edge is defined by its source vertex and its destination vertex and an associated weight.<br>
     * For an undirected graph, the edge will also be added from the destination to the source.
     * @param source The source/first vertex of the edge.
     * @param destination The destination/second vertex of the edge.
     * @param weight The weight of the edge.
     */
    public void addEdge(int source, int destination, double weight) {
        adjMatrix[source][destination] = weight;    // Add the edge
        // With undirected graphs the edge cannot only exist in one direction from source to destination, we must represent it in both directions.
        if (!directed) adjMatrix[destination][source] = weight;
    }

    /**
     * Removes an edge by resetting its weight to NaN. Removes edges in directed and undirected graphs.
     * @param source The source/first vertex of the edge.
     * @param destination The destination/second vertex of the edge.
     */
    public void removeEdge(int source, int destination) {
        adjMatrix[source][destination] = NaN;
        // Remove the edge in the other direction for undirected graphs
        if (!directed) adjMatrix[destination][source] = NaN;
    }

    /**
     * Returns the weight of the edge associated with the given vertices.
     * @param source The source/first vertex of the edge.
     * @param destination The destination/second vertex of the edge.
     * @return The weight of the edge.
     */
    public double getWeight(int source, int destination) {
        return adjMatrix[source][destination];
    }

    /**
     * Gets an array of the neighbours of the given vertex, that is the vertices reachable from the vertex by an edge.
     * @param vertex The vertex to get the neighbours of.
     * @return An array of neighbours of the given vertex.
     */
    public int[] getNeighbours(int vertex) {
        // If a number vertex is a neighbour, that number index in the isNeighbour array will be true
        boolean[] isNeighbour = new boolean[noOfVertices];  // Initialised to false
        int noOfNeighbours = 0;    // Count of neighbours
        int[] neighbours;       // The array of neighbours

        for (int i = 0; i < noOfVertices; i++) {
            // This will count a neighbour once for both directed and undirected graphs.
            if (!Double.isNaN(adjMatrix[vertex][i])) {
                isNeighbour[i] = true;
                noOfNeighbours++;
            }
        }

        // Initialise neighbours array to the correct size for the amount of neighbours
        neighbours = new int[noOfNeighbours];
        // Add vertices which are true according to the isNeighbour array until neighbours is full
        int i = 0;
        for (int j = 0; j < noOfVertices; j++) if (isNeighbour[j]) {
            if (i == noOfNeighbours) break; // Break once we know we will not encounter more neighbours
            neighbours[i] = j;
            i++;
        }

        return neighbours;
    }

    /**
     * Gets the degree of the vertex, that is the number of incident edges.
     * @param vertex The vertex to get the degree of.
     * @return The degree of the vertex.
     */
    public int getDegree(int vertex) {
        int degree = 0;

        for (int i = 0; i < noOfVertices; i++) {
            // If the edge from the vertex to i exists, increment the degree
            if (!Double.isNaN(adjMatrix[vertex][i])) degree++;
            // If the graph is directed we must check if an edge from i to the vertex exists too
            // We count loops twice
            if (directed && !Double.isNaN(adjMatrix[i][vertex])) degree++;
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
        for (int i = 0; i < nodes.length - 1; i++) if (Double.isNaN(adjMatrix[nodes[i]][nodes[i+1]])) return false;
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
            for (int j = 0; j < noOfVertices; j++) {
                /* If the edge exists, increment the number of edges.
                 * Undirected graphs are symmetrical,
                 * i.e. an edge connecting vertex i and vertex j will be represented at both [i, j] and [j, i] in the matrix.
                 * We only want to count this edge once, so we will only check one side of the "axis of symmetry", i.e. where i == j.
                 * We will check the side where j >= i.
                */
                if ((directed || j >= i) && !Double.isNaN(adjMatrix[i][j])) noOfEdges++;
            }
        }
        
        return noOfEdges;
    }
}
