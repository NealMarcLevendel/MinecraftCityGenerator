package io.levendel.Core;

public class LatticeProvider {
    public final Lattice lattice;
    public final Elevation elevation;
    public final double minBlockSize; // Meters

    public final int width;
    public final int height;

    /*
     * Street Map
     */

    public LatticeProvider(Lattice lattice, ElevationProvider elevationProvider, double minBlockSize) {
        this.lattice = lattice;
        this.elevation = elevationProvider.provide();
        this.minBlockSize = 25;

        this.width = elevation.getWidth();
        this.height = elevation.getHeight();
    }

    public void build() {
        // Elevation is array-relative, so valid coordinates are 0..width-1 and
        // 0..height-1.
        int cols = (int) Math.floor((width - 1) / minBlockSize) + 1;
        int rows = (int) Math.floor((height - 1) / minBlockSize) + 1;

        Node[][] grid = new Node[cols][rows];
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                grid[i][j] = new Node(i * minBlockSize, j * minBlockSize);
            }
        }

        // Connect each node to its west and north neighbour so every edge is made once.
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                if (i > 0)
                    lattice.setConnection(grid[i][j], grid[i - 1][j]);
                if (j > 0)
                    lattice.setConnection(grid[i][j], grid[i][j - 1]);
            }
        }
    }
}
