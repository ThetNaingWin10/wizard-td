package WizardTD;
import java.util.*;

class Node {
    int x, y;
    Node parent;
    double g, h; // Change g to double
    

    public Node(int x, int y, Node parent, double g, double h) { // Change g to double
        this.x = x;
        this.y = y;
        this.parent = parent;
        this.g = g; // Change g to double
        this.h = h;
    }
}

public class AStarSearch {
    static char[][] map = {
    };

    private static Node startnode;
    
    static int[] dx = {-1, 0, 1, 0};
    static int[] dy = {0, 1, 0, -1};

    private static int[][] coordinate_values;

    public static void setStartNode(Node node) {
        startnode=node;
    }
    public static int[][] getCoordinates() {
        return coordinate_values;
    }

 
    public static void main(char[][] map) {
        // Node start = new Node(4, 1, null, 0, 0);
        Node goal = findGoal();

        List<int[]> coordinateList=new ArrayList<> ();

        List<Node> path = aStar(startnode, goal);
        if (path != null) {
            for (Node node : path) {
                int[] Coordinate = {node.x,node.y};
                coordinateList.add(Coordinate);
               
            }
        } else {
            System.out.println("No path found from the start to the goal.");
        }

        coordinate_values=new int[coordinateList.size()][2];
        for(int i=0;i<coordinateList.size();i++) {
            coordinate_values[i]=coordinateList.get(i);
        }       
    }

    public static double euclideanDistance(int x1, int y1, int x2, int y2) {
        return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
    }

    public static List<Node> aStar(Node start, Node goal) {
        PriorityQueue<Node> openList = new PriorityQueue<>(Comparator.comparingDouble(node -> node.g + node.h));
        openList.add(start);
        boolean[][] closedList = new boolean[map.length][map[0].length];
    
        while (!openList.isEmpty()) {
            Node current = openList.poll();
            closedList[current.x][current.y] = true;
    
            if (current.x == goal.x && current.y == goal.y) {
                return buildPath(current);
            }
    
            for (int i = 0; i < 4; i++) {
                int nx = current.x + dx[i];
                int ny = current.y + dy[i];
    
                if (nx >= 0 && ny >= 0 && nx < map.length && ny < map[0].length && map[nx][ny] != 'P' && map[nx][ny] != '0' && !closedList[nx][ny]) {
                    Node nextNode = new Node(nx, ny, current, current.g + 1, euclideanDistance(nx, ny, goal.x, goal.y));
                    openList.add(nextNode);
                }
            }
        }
    
        return null; // No path found
    }
    

    public static List<Node> buildPath(Node node) {
        List<Node> path = new ArrayList<>();
        while (node != null) {
            path.add(node);
            node = node.parent;
        }
        Collections.reverse(path);
        return path;
    }

    public static void setMap(char[][] Newmap) {
        map=Newmap;
    }

    public static Node findGoal() {
        for (int i = 0; i < map.length; i++) {
            for (int j = 0; j < map[0].length; j++) {
                if (map[i][j] == 'W') {
                    return new Node(i, j, null, 0, 0);
                }
            }
        }
        return null; // Goal not found
    }
}
//referenced from https://www.happycoders.eu/algorithms/a-star-algorithm-java/


