// Question 3: Find the size of each orchard (group of connected 'T' trees) in a grid
// Trees can be connected horizontally, vertically, OR diagonally
// Method: DFS (Depth First Search) - like spreading paint to all connected trees

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class OrchardSizes {

    // 8 directions to check from any cell:
    // up, up-right, right, down-right, down, down-left, left, up-left
    // Each pair (DR[i], DC[i]) represents one direction
    private static final int[] DR = {-1, -1,  0,  1,  1,  1,  0, -1};
    private static final int[] DC = { 0,  1,  1,  1,  0, -1, -1, -1};

    // DFS method: starts at one tree cell and finds all trees connected to it
    // Returns the total number of trees in this connected group (the orchard size)
    private static int dfs(char[][] grid, boolean[][] visited, int row, int col) {
        int rows = grid.length;
        int cols = grid[0].length;

        // Mark this cell as visited so we don't count it again
        visited[row][col] = true;

        // Count starts at 1 because this cell itself is a tree
        int treeCount = 1;

        // Check all 8 neighbouring cells
        for (int dir = 0; dir < 8; dir++) {
            int newRow = row + DR[dir];
            int newCol = col + DC[dir];

            // Make sure the neighbour is inside the grid boundaries
            boolean inBounds = newRow >= 0 && newRow < rows
                    && newCol >= 0 && newCol < cols;

            // If it's inside, not visited yet, and has a tree -> explore it
            if (inBounds && !visited[newRow][newCol] && grid[newRow][newCol] == 'T') {
                treeCount += dfs(grid, visited, newRow, newCol);  // add its count
            }
        }

        return treeCount;
    }

    // Scans the whole grid and returns a list of orchard sizes
    public static List<Integer> findOrchardSizes(char[][] grid) {
        int rows = grid.length;
        int cols = grid[0].length;

        // Keep track of which cells we have already counted
        // All false at start (nothing visited)
        boolean[][] visited = new boolean[rows][cols];

        List<Integer> orchardSizes = new ArrayList<>();

        // Go through every cell in the grid row by row
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {

                // Found a tree that hasn't been counted yet -> new orchard!
                if (!visited[r][c] && grid[r][c] == 'T') {
                    int size = dfs(grid, visited, r, c);  // count this whole orchard
                    orchardSizes.add(size);
                }
            }
        }

        return orchardSizes;
    }

    public static void main(String[] args) {

        // Input grid from assignment:
        //
        //   O  T  O  O
        //   O  T  O  T
        //   T  T  O  T
        //   O  T  O  T
        //
        // Orchard 1 (left side, 5 trees): positions (0,1)(1,1)(2,0)(2,1)(3,1)
        //   - (0,1) and (2,0) are connected diagonally through (1,1)
        // Orchard 2 (right side, 3 trees): positions (1,3)(2,3)(3,3)

        char[][] grid = {
                {'O', 'T', 'O', 'O'},
                {'O', 'T', 'O', 'T'},
                {'T', 'T', 'O', 'T'},
                {'O', 'T', 'O', 'T'}
        };

        List<Integer> sizes = findOrchardSizes(grid);

        // Sort largest orchard first
        sizes.sort(Collections.reverseOrder());

        // Print result
        System.out.print("Orchard sizes: ");
        for (int i = 0; i < sizes.size(); i++) {
            System.out.print(sizes.get(i));
            if (i < sizes.size() - 1) System.out.print(", ");
        }
        System.out.println();
        // Expected output: 5, 3
    }
}

/* output

Orchard sizes: 5, 3

 */