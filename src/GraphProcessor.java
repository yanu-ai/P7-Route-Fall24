import java.io.*;

import java.util.*;

 

/**

* Models a weighted graph of latitude-longitude points

* and supports various distance and routing operations.

* To do: Add your name(s) as additional authors

* @author Brandon Fain

* @author Owen Astrachan modified in Fall 2023

*

*/

public class GraphProcessor {

 

    // include instance variables here

    int myVertexCount;

    int myEdgeCount;

    Map<Point,List<Point>> myGraph;

 

    public GraphProcessor(){

        myGraph = new HashMap<>();

    }

 

    /**

     * Creates and initializes a graph from a source data

     * file in the .graph format. Should be called

     * before any other methods work.

     * @param file a FileInputStream of the .graph file

     * @throws IOException if file not found or error reading

     */

 

    public void initialize(FileInputStream file) throws IOException {

        if(file == null)

        {

            throw new IOException("Could not read .graph file");

        }

        Scanner s = new Scanner(file);

        String line = s.nextLine();

        String[] data = line.split(" ");

        myVertexCount = Integer.parseInt(data[0]);

        myEdgeCount = Integer.parseInt(data[1]);

 

        List<Point> plist = new ArrayList<>();

 

        for(int k=0; k < myVertexCount; k++){

            line = s.nextLine();

            data = line.split(" ");

 

            // TODO: process data, particularly lat and long

            // ignore name, create Point using Double.parseDouble

            // add point to plist for use with indexes for edges

            // add point to myGraph

            Point p = new Point(Double.parseDouble(data[1]),Double.parseDouble(data[2]));

            plist.add(p);

            myGraph.put(p, new ArrayList<>());

 

        }

        for(int k=0; k < myEdgeCount; k++){

            line = s.nextLine();

            data = line.split(" ");

            // TODO: process data

            // use Integer.parseInt for indexes for point

            // add each point to the others adjacency list

            int indexU = Integer.parseInt(data[0]);

            int indexV = Integer.parseInt(data[1]);

 

            Point u = plist.get(indexU);

            Point v = plist.get(indexV);

 

        myGraph.get(u).add(v);

        myGraph.get(v).add(u);

        }

        s.close();

        if (myVertexCount != myGraph.size()) {

            System.err.printf("declared %d verts, but only read %d\n",

                              myVertexCount,myGraph.size());

        }

    }

 

    /**

     * Searches for the point in the graph that is closest in

     * straight-line distance to the parameter point p

     * @param p is a point, not necessarily in the graph

     * @return The closest point in the graph to p

     */

    public Point nearestPoint(Point p) {

        if(myGraph == null || myGraph.isEmpty())

        {

            throw new IllegalStateException("Graph is not Initialized");

        }

        Point near = null;

        double min = Double.MAX_VALUE;

        // TODO: find point/vertex in graph closest to p

        // use p.distance(..)

        for (Point point : myGraph.keySet())

        {

            double dist = p.distance(point);

            if (dist < min)

            {

                min = dist;

                near = point;

            }

        }

 

        return near;

    }

 

    /**

     * Calculates the total distance along the route, summing

     * the distance between the first and the second Points,

     * the second and the third, ..., the second to last and

     * the last. Distance returned in miles.

     * @param start Beginning point. May or may not be in the graph.

     * @param end Destination point May or may not be in the graph.

     * @return The distance to get from start to end

     */

    public double routeDistance(List<Point> route) {

      

        

        double d = 0.0;

        // TODO: loop over points in route adding distances

        for (int i = 0; i < route.size()-1; i++)

        {

            Point currentPoint = route.get(i);

            Point nextPoint = route.get(i + 1);

            d += currentPoint.distance(nextPoint);

        }

        return d;

    }

   

 

    /**

     * Checks if input points are part of a connected component

     * in the graph, that is, can one get from one to the other

     * only traversing edges in the graph

     * @param p1 one point

     * @param p2 another point

     * @return true if and only if p2 is reachable from p1 (and vice versa)

     */

    public boolean connected(Point p1, Point p2) {

        if (p1.equals(p2)) {

            return true;

        }

        if (!myGraph.containsKey(p1) || !myGraph.containsKey(p2)) {

            return false;

        }

 

        Set<Point> visited = new HashSet<>();

        Queue<Point> q1 = new LinkedList<>();

        q1.add(p1);

 

        while (!q1.isEmpty()) {

            Point current = q1.poll();

            if (current.equals(p2)) {

                return true;

            }

            if (!visited.contains(current)) {

                visited.add(current);

                for (Point neighbor : myGraph.get(current)) {

                    if (!visited.contains(neighbor)) {

                        q1.add(neighbor);

                    }

                }

            }

        }

 

        return visited.contains(p2);

    }

    /**

     * Return a list of all points that lead to end

     * @param predMap contains predecessor info such that

     * predMap.get(end) is vertex before end in route

     * assumption: if predMap.get(v) == null, then v is start of route

     * @param end last value in route

     * @return list of points that lead to end

     */

    private List<Point> findPath(Map<Point,Point> predMap, Point end){

        LinkedList<Point> list = new LinkedList<>();

       

        Point current = end;

        // TODO: add all predecessors to list and return

        while(current != null)

        {

           

            list.addFirst(current);

            current = predMap.get(current);

 

        }

        return list;

    }

  

    private Point minPoint(Map<Point,Double> map, Set<Point> visited){

        Point minP = null;

        double minD = Double.MAX_VALUE;

        for(Point p : map.keySet()){

            if (! visited.contains(p) && map.get(p) < minD){

                minD = map.get(p);

                minP = p;

            }

        }

        return minP;

    }

 

    /**

     * Slow implementation of shortest path

     * @param start

     * @param end

     * @return list of points from start to end

     */

    public List<Point> slowRoute(Point start, Point end){

 

        if (! myGraph.keySet().contains(start) || ! connected(start, end)){

            throw new IllegalArgumentException("not connected");

        }

 

        HashMap<Point,Point> predMap = new HashMap<>();

        predMap.put(start,null);

        HashSet<Point> visited = new HashSet<>();

        HashMap<Point,Double> distanceMap = new HashMap<>();

       

        distanceMap.put(start,0.0);

 

        while (distanceMap.size() < myGraph.size()){

            Point current = minPoint(distanceMap,visited);

            visited.add(current);

           

            if (current.equals(end)){

                break;

            }

            double d = distanceMap.get(current);

            for(Point p : myGraph.get(current)){

                double weight = p.distance(current);

                double newDistance = d + weight;

 

                if (!visited.contains(p) &&  newDistance < distanceMap.getOrDefault(p,Double.MAX_VALUE)){

                    distanceMap.put(p,newDistance);

                    predMap.put(p,current);

                }

            }

        }

        List<Point> list =  findPath(predMap,end);

        return list;

    }

 

    /**

     * Returns the shortest path, traversing the graph, that begins at start

     * and terminates at end, including start and end as the first and last

     * points in the returned list. If there is no such route, either because

     * start is not connected to end or because start equals end, throws an

     * exception.

     * @param  Beginning point.

     * @param end Destination point.

     * @return The shortest path [start, ..., end].

     * @throws IllegalArgumentException if there is no such route,

     * either because start is not connected to end or because start equals end.

     */

    public List<Point> route(Point start, Point end) throws IllegalArgumentException {

        //TODO: Implement Route

        if (!myGraph.containsKey(start) || !myGraph.containsKey(end) || !connected(start, end)) {

            throw new IllegalArgumentException("not connected");

        }

   

        if (start.equals(end)) {

            throw new IllegalArgumentException("start and end are equal");

        }

   

        Map<Point, Point> predMap = new HashMap<>();

        Map<Point, Double> distanceMap = new HashMap<>();

        PriorityQueue<Point> pq = new PriorityQueue<> (Comparator.comparing(distanceMap::get));

        Set<Point> visited = new HashSet<>();

        for (Point point : myGraph.keySet()) {

            distanceMap.put(point, Double.MAX_VALUE);

        }

       

        predMap.put(start, null);

        distanceMap.put(start, 0.0);

        pq.add(start);

   

        while (!pq.isEmpty()) {

            Point current = pq.remove();

   

            if (current.equals(end)) {

                break;

            }

            if(!visited.contains(current))

            {

                visited.add(current);

            for (Point neighbor : myGraph.get(current)) {

                if(!visited.contains(neighbor))

                {

                    double currentDistance = distanceMap.get(current);

                    double newDistance = currentDistance + current.distance(neighbor);

               

    

                // Update distance and predecessor if a shorter path is found

                if (newDistance < distanceMap.getOrDefault(neighbor, Double.MAX_VALUE)) {

                    distanceMap.put(neighbor, newDistance);

                    predMap.put(neighbor, current);

                    pq.add(neighbor);

                }

            }

        }

    }

}

           

    

        // If we exit the loop without finding a path, throw an exception

        if(!predMap.containsKey(end))

        {

            throw new IllegalArgumentException("No path from start to end");

        }

       

        return findPath(predMap, end);

    }

   

    public static void main(String[] args) throws FileNotFoundException, IOException {

        String name = "data/usa.graph";

        name = "data/simple.graph";

        GraphProcessor gp = new GraphProcessor();

        gp.initialize(new FileInputStream(name));

        System.out.println("running GraphProcessor");

    }

 

   

}

 