package org.julio;

import edu.princeton.cs.algs4.WeightedQuickUnionUF;

public class Percolation {
    //will add two WQUF instances to avoid backwash
    private int numberOfOpenSites;
    private int size;
    private boolean[][] siteState;
    private WeightedQuickUnionUF weightedQuickUnionUF;
    private WeightedQuickUnionUF backwashUF; //this will only checks if the site is full, this wont percolate
    private int virtualTop;
    private int virtualBottom;
    private static final int[][] DIRECTIONS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    public Percolation(int n) {
        assertSizeParameter(n);
        this.size = n;
        this.siteState = new boolean[n][n];
        this.weightedQuickUnionUF = new WeightedQuickUnionUF((n * n) + 2);
        this.backwashUF = new WeightedQuickUnionUF((n * n) + 1); // only virtualTop
        this.numberOfOpenSites = 0;
        this.virtualTop = n * n;
        this.virtualBottom = n * n + 1;
    }

    public void open(int row, int col){
        assertRangeParameterBounds(row, col);
        if (isOpen(row, col)) return;
        siteState[row - 1][col - 1] = true;
        int indexA = getIndex(row - 1, col - 1);
        numberOfOpenSites++;
        connectToVirtual(row, indexA);
        connectToNeighbors(row, col, indexA);
    }
    // is the site (row, col) open?
    public boolean isOpen(int row, int col){
        assertRangeParameterBounds(row, col);
        return siteState[row - 1][col - 1];
    }

    // is the site (row, col) full?
    public boolean isFull(int row, int col){
        assertRangeParameterBounds(row, col);
        return backwashUF.find(getIndex(row - 1, col - 1)) == backwashUF.find(virtualTop);
    }

    // returns the number of open sites
    public int numberOfOpenSites(){
        return numberOfOpenSites;
    }

    // does the system percolate?
    public boolean percolates(){
        return weightedQuickUnionUF.find(virtualTop) == weightedQuickUnionUF.find(virtualBottom);
    }

    private void connectToNeighbors(int row, int col, int indexA){
        for (int[] direction : DIRECTIONS){
            int newRow = (row - 1) + direction[0];
            int newCol = (col - 1) + direction[1];
            if ((assertNeighborBounds(newRow, newCol)) && isOpen(newRow + 1, newCol + 1)){
                weightedQuickUnionUF.union(indexA, getIndex(newRow, newCol));
                backwashUF.union(indexA, getIndex(newRow, newCol));
            }
        }
    }
    private void connectToVirtual(int row, int index){
        if (row == 1) {
            weightedQuickUnionUF.union(index, virtualTop);
            backwashUF.union(index, virtualTop);
        }
        if (row == size) weightedQuickUnionUF.union(index, virtualBottom);
    }

    private boolean assertNeighborBounds(int row, int col){
        return row >= 0 && row < size && col >= 0 && col < size;
    }
    private void assertSizeParameter(int n){
        if (n <= 0) throw new IllegalArgumentException("Size must be greater than 0");
    }

    private void assertRangeParameterBounds(int row, int col){
        if (row <= 0 || row > size || col <= 0 || col > size) throw new IllegalArgumentException("row or col index out of bounds");
    }

    private int getIndex(int row, int col){
        return (row * size) + col;
    }
}
