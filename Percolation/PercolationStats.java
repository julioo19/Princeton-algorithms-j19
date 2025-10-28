package org.julio;

import edu.princeton.cs.algs4.StdRandom;
import edu.princeton.cs.algs4.StdStats;

public class PercolationStats {
    private int trials;
    private double []thresholds;
    private static final double CONFIDENCE = 1.96;

    public PercolationStats(int n, int trials){
        // do not forget to initialize instance variables
        this.trials = trials;
        this.thresholds = new double[this.trials];
        for (int i = 0; i < trials; i++){
            Percolation perco = new Percolation(n);
            while(perco.percolates()){
                perco.open(StdRandom.uniformInt(1,n+1), StdRandom.uniformInt(1, n+1));
            }
            double threshold = perco.numberOfOpenSites() / Math.pow(n,2);
            this.thresholds[i] = threshold;
        }
    }

    public double mean(){
        return StdStats.mean(thresholds);
    }

    public double stddev(){
        return StdStats.stddev(thresholds);
    }

    public double confidenceLo(){
        return (mean() - (CONFIDENCE * stddev() / Math.sqrt(trials)));
    }

    public double confidenceHi(){
        return (mean() + (CONFIDENCE * stddev() / Math.sqrt(trials)));
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: java PercolationStats n trials");
        }

        int n = Integer.parseInt(args[0]);
        int trials = Integer.parseInt(args[1]);
        PercolationStats stats = new PercolationStats(n, trials);

        System.out.printf("mean                    = %.16f\n", stats.mean());
        System.out.printf("stddev                  = %.16f\n", stats.stddev());
        System.out.printf("95%% confidence interval = [%.16f, %.16f]\n",
                stats.confidenceLo(), stats.confidenceHi());
    }
}
