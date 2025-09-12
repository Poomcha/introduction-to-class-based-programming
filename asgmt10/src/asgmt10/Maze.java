package asgmt10;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Random;

import structures.Edge;
import structures.Heap;
import structures.List;
import structures.UnionFind;
import structures.Vertex;

public class Maze {
	int width; // Horizontal vertex quantity
	int height; // Vertical vertex quantity

	List<Edge<Integer>> maze;

	static Random RAND = new Random();
	static int MAX_WEIGHT = 100;

	Maze(int width, int height) {
		this.width = width;
		this.height = height;

		this.maze = new List<Edge<Integer>>();

		// Initialize vertices
		ArrayList<ArrayList<Vertex<Integer>>> vertices = new ArrayList<ArrayList<Vertex<Integer>>>();

		for (int i = 0; i < this.height; i++) {
			ArrayList<Vertex<Integer>> row = new ArrayList<Vertex<Integer>>();

			vertices.add(row);
			for (int j = 0; j < this.width; j++) {
				Vertex<Integer> current = new Vertex<Integer>(new List<Edge<Integer>>(), String.format("%d_%d", i, j));

				// Create list of possible edges by connecting current vertex to existing
				// vertices
				// with Random weight 0 <= w < 100
				if (i > 0) {
					this.maze.add(new Edge<Integer>(current, vertices.get(i - 1).get(j), RAND.nextInt(100)));
				}
				if (j > 0) {
					this.maze.add(new Edge<Integer>(current, vertices.get(i).get(j - 1), RAND.nextInt(100)));
				}

				row.add(current);
			}
		}

		this.maze = this.generate();
	}

	// Returns list of edges from random min spanning tree
	public List<Edge<Integer>> generate() {
		// Collect all edges from initialized grid
		ArrayList<Edge<Integer>> arrayFromEdges = new ArrayList<Edge<Integer>>();
		for (Edge<Integer> e : this.maze) {
			arrayFromEdges.add(e);
		}
		int edgeCount = arrayFromEdges.size();

		// Initialize new priority queue from edges
		PriorityQueue<Edge<Integer>> pQ = new PriorityQueue<Edge<Integer>>(new EdgeComparator());
		for (Edge<Integer> e : arrayFromEdges) {
			pQ.add(e);
		}

		// Sort edges by edges weight
		List<Edge<Integer>> sorted = new List<Edge<Integer>>();
		for (int i = 0; i < edgeCount; i++) {
			sorted.add(pQ.poll());
		}

		// Resolve min spanning tree from edges
		UnionFind<Integer> unionFind = new UnionFind<Integer>(sorted);
		List<Edge<Integer>> minSpanningTree = unionFind.resolve();

		return minSpanningTree;
	}

	public List<Edge<Integer>> getMaze() {
		return this.maze;
	}

}

class EdgeComparator implements Comparator<Edge<Integer>> {
	public int compare(Edge<Integer> e1, Edge<Integer> e2) {
		return e2.weight.compareTo(e1.weight);
	}
}

class MazeExamples {

}
