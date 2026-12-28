package WizardTD;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

// Procedurally builds a map in the same ' '/'S'/'X'/'W' grid format as the static level*.txt
// files, so every playthrough (and every level) gets a fresh, freshly-validated layout instead
// of reusing one fixed map.
public class MapGenerator {

    private static final int SIZE = 20;

    public static String[] generate(long seed) {
        Random rng = new Random(seed);
        for (int attempt = 0; attempt < 100; attempt++) {
            char[][] grid = tryGenerate(rng);
            if (grid != null) {
                return toLines(grid);
            }
        }
        return toLines(fallbackGrid());
    }

    private static char[][] tryGenerate(Random rng) {
        char[][] grid = new char[SIZE][SIZE];
        for (char[] row : grid) {
            Arrays.fill(row, ' ');
        }

        int goalRow = 3 + rng.nextInt(SIZE - 6);
        int goalCol = 3 + rng.nextInt(SIZE - 6);
        int[] entry = randomEdgeCell(rng);

        // Reject spawns too close to the goal so towers get a meaningful stretch of path to
        // defend, rather than a monster reaching the house almost immediately.
        int manhattan = Math.abs(entry[0] - goalRow) + Math.abs(entry[1] - goalCol);
        if (manhattan < 14) {
            return null;
        }

        List<int[]> path = carvePath(entry, new int[] { goalRow, goalCol }, rng);
        if (path == null) {
            return null;
        }
        for (int[] cell : path) {
            grid[cell[0]][cell[1]] = 'X';
        }
        grid[goalRow][goalCol] = 'W';

        int extraEntries = 1 + rng.nextInt(2);
        for (int i = 0; i < extraEntries; i++) {
            carveBranch(grid, randomEdgeCell(rng), rng);
        }

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] == ' ' && rng.nextDouble() < 0.12) {
                    grid[r][c] = 'S';
                }
            }
        }

        return isConnected(grid, entry, goalRow, goalCol) ? grid : null;
    }

    // Randomized orthogonal walk from start to goal: mostly greedy toward the goal, with enough
    // randomness to produce turns rather than a single straight line, never revisiting a cell.
    private static List<int[]> carvePath(int[] start, int[] goal, Random rng) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        List<int[]> path = new ArrayList<>();
        int[] current = start;
        path.add(current);
        visited[current[0]][current[1]] = true;

        int maxSteps = SIZE * SIZE;
        while ((current[0] != goal[0] || current[1] != goal[1]) && path.size() < maxSteps) {
            int[][] moves = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
            List<int[]> candidates = new ArrayList<>();
            for (int[] move : moves) {
                int nr = current[0] + move[0];
                int nc = current[1] + move[1];
                // Never step back onto the outer border: the single entry tile is the only
                // border cell the path may touch, otherwise every bordering row/column the walk
                // hugs becomes its own extra "spawn point" (findstartingposition treats any X on
                // the edge as an entry), clustering many monsters into one spot.
                if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && !visited[nr][nc] && !isBorder(nr, nc)) {
                    candidates.add(new int[] { nr, nc });
                }
            }
            if (candidates.isEmpty()) {
                return null;
            }

            int[] next;
            if (rng.nextDouble() < 0.7) {
                // Greedy: prefer the candidate that most reduces distance to the goal.
                candidates.sort((a, b) -> {
                    int da = Math.abs(a[0] - goal[0]) + Math.abs(a[1] - goal[1]);
                    int db = Math.abs(b[0] - goal[0]) + Math.abs(b[1] - goal[1]);
                    return Integer.compare(da, db);
                });
                next = candidates.get(0);
            } else {
                next = candidates.get(rng.nextInt(candidates.size()));
            }

            current = next;
            visited[current[0]][current[1]] = true;
            path.add(current);
        }

        return (current[0] == goal[0] && current[1] == goal[1]) ? path : null;
    }

    // A looser random walk from an extra edge entry that stops once it touches the existing
    // path network, giving the map a second (or third) monster spawn point. Abandoned quietly
    // (not fatal) if it wanders too long without connecting.
    private static void carveBranch(char[][] grid, int[] start, Random rng) {
        boolean[][] visited = new boolean[SIZE][SIZE];
        int[] current = start;
        List<int[]> branchCells = new ArrayList<>();
        visited[current[0]][current[1]] = true;

        int maxSteps = SIZE * 3;
        for (int step = 0; step < maxSteps; step++) {
            if (grid[current[0]][current[1]] == 'X' || grid[current[0]][current[1]] == 'W') {
                for (int[] cell : branchCells) {
                    grid[cell[0]][cell[1]] = 'X';
                }
                return;
            }
            if (step > 0) {
                branchCells.add(current);
            }

            int[][] moves = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
            List<int[]> candidates = new ArrayList<>();
            for (int[] move : moves) {
                int nr = current[0] + move[0];
                int nc = current[1] + move[1];
                // Same border restriction as the main path: only the branch's own entry tile
                // may sit on the edge.
                if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && !visited[nr][nc] && !isBorder(nr, nc)) {
                    candidates.add(new int[] { nr, nc });
                }
            }
            if (candidates.isEmpty()) {
                return; // Dead end; abandon this branch, the main path already connects.
            }
            current = candidates.get(rng.nextInt(candidates.size()));
            visited[current[0]][current[1]] = true;
        }
        // Never reached the network within the step budget; leave the grid untouched.
    }

    private static boolean isConnected(char[][] grid, int[] entry, int goalRow, int goalCol) {
        boolean[][] seen = new boolean[SIZE][SIZE];
        ArrayDeque<int[]> queue = new ArrayDeque<>();
        queue.add(entry);
        seen[entry[0]][entry[1]] = true;
        int[][] moves = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            if (cell[0] == goalRow && cell[1] == goalCol) {
                return true;
            }
            for (int[] move : moves) {
                int nr = cell[0] + move[0];
                int nc = cell[1] + move[1];
                if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE && !seen[nr][nc]
                        && (grid[nr][nc] == 'X' || grid[nr][nc] == 'W')) {
                    seen[nr][nc] = true;
                    queue.add(new int[] { nr, nc });
                }
            }
        }
        return false;
    }

    private static int[] randomEdgeCell(Random rng) {
        int side = rng.nextInt(4);
        int pos = 1 + rng.nextInt(SIZE - 2);
        switch (side) {
            case 0:
                return new int[] { 0, pos }; // top
            case 1:
                return new int[] { SIZE - 1, pos }; // bottom
            case 2:
                return new int[] { pos, 0 }; // left
            default:
                return new int[] { pos, SIZE - 1 }; // right
        }
    }

    private static boolean isBorder(int row, int col) {
        return row == 0 || row == SIZE - 1 || col == 0 || col == SIZE - 1;
    }

    // A simple guaranteed-valid layout used only if generation somehow fails every attempt.
    private static char[][] fallbackGrid() {
        char[][] grid = new char[SIZE][SIZE];
        for (char[] row : grid) {
            Arrays.fill(row, ' ');
        }
        int midRow = SIZE / 2;
        for (int c = 0; c < SIZE; c++) {
            grid[midRow][c] = 'X';
        }
        grid[midRow][SIZE / 2] = 'W';
        return grid;
    }

    private static String[] toLines(char[][] grid) {
        String[] lines = new String[SIZE];
        for (int r = 0; r < SIZE; r++) {
            lines[r] = new String(grid[r]);
        }
        return lines;
    }
}
