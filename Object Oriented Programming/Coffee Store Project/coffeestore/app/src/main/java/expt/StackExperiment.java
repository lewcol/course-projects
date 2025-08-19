package expt;

/**
 * Class which performs an experiment on the functionality and limits of Java stack memory, 
 * using a method which recurses infinitely until stack memory overflows.
 */
public class StackExperiment {
    /**
     * Start time for the current iteration
     */
    private static long startTime;
    /**
     * Time taken for the previous call in the recursion
     */
    private static long prevTime;
    /**
     * Time taken for the current call
     */
    private static long currTime;
    /**
     * The difference between currTime and prevTime
     */
    private static long diff;
    /**
     * The total time taken by all calls in the current iteration
     */
    private static long totalTime;
    /**
     * The total time taken by the first 10 calls
     */
    private static long totalFirstTenCalls;
    /**
     *  The depth of the call stack
     */
    private static int depth;
    /**
     * An array storing the times taken by the last 10 calls
     */
    private static long[] lastTenCalls;
    /**
     * Iterator for the lastTenCalls array
     */
    private static int i;

    /**
     * Infinite recursion method which stress tests stack memory. It logs various statistics including recursion 
     * depth and the time taken for the call to occur. It records the total time for the first and last 10 calls 
     * for later comparison.
     */
    static void recursive() {
        // Get current time
        currTime = System.nanoTime();
        // Depth is incremented
        depth++;
        diff = currTime - prevTime;
        prevTime = currTime;
        // Reset to 0 if out of bounds
        if (i > 9) i = 0;
        lastTenCalls[i++] = diff;
        // Only update for first 10 calls
        if (depth <= 10) totalFirstTenCalls += diff;
        // Print diff and depth
        // System.out.println("Time for call: " + diff + " Depth: " + depth);
        recursive();
    }

    public static void main(String[] args) {
        // Totals of stats for all trials
        int depthAllTrials = 0;
        long totalTimeAllTrials = 0;
        long avgExecTimeAllTrials = 0;
        long totalFirstTenCallsAvgAllTrials = 0;
        long totalLastTenCallsAvgAllTrials = 0;

        // Perform 10 trials
        for (int iter = 0; iter < 10; iter++){
            try {
                // Initialise variables
                depth = 0;
                totalFirstTenCalls = 0;
                lastTenCalls = new long[10];
                // Get the time before starting
                startTime = System.nanoTime();
                prevTime = startTime;
                // Begin recursion, perform experiment 10 times
                recursive();
                // Once stack has overflowed
            } catch (StackOverflowError e) {
                // Get total time of execution
                totalTime = currTime - startTime;
                // Get avg time of execution
                long avgExecTime = totalTime / depth;
                // Get the total of the last ten calls from lastTenCalls array
                long totalLastTenCalls = 0;
                for (int j = 0; j < 10; j++) totalLastTenCalls += lastTenCalls[j];
                // Get averages
                long totalFirstTenCallsAvg = totalFirstTenCalls / 10;
                long totalLastTenCallsAvg = totalLastTenCalls / 10;

                // Add to averages for all trials
                depthAllTrials += depth;
                totalTimeAllTrials += totalTime;
                avgExecTimeAllTrials += avgExecTime;
                totalFirstTenCallsAvgAllTrials += totalFirstTenCallsAvg;
                totalLastTenCallsAvgAllTrials += totalLastTenCallsAvg;

    
                // Print results
                System.out.println("\nTrial " + (iter+1) +":");
                System.out.println("Depth: " + depth);
                System.out.println("Total Execution Time (sec): " + (totalTime/1_000_000_000.0));
                System.out.println("Average Execution Time Per Call (ns): " +  avgExecTime);
                System.out.println("Average Execution Time for First 10 Calls (ns): " + totalFirstTenCallsAvg);
                System.out.println("Average Execution Time for Last 10 Calls (ns): " + totalLastTenCallsAvg);
                System.out.println("Difference in Average Execution Time for First and Last 10 calls (ns): " + (totalFirstTenCallsAvg - totalLastTenCallsAvg));
            }
        }
        // Print overall results
        System.out.println("\nOverall:");
        System.out.println("Average Depth (All trials): " + (depthAllTrials/10));
        System.out.println("Average Total Execution Time (All trials) (sec): " + (totalTimeAllTrials/10_000_000_000.0));
        System.out.println("Total Average Execution Time Per Call (All trials) (ns): " +  (avgExecTimeAllTrials/10));
        System.out.println("Average Execution Time for First 10 Calls (All trials) (ns): " + (totalFirstTenCallsAvgAllTrials/10));
        System.out.println("Average Execution Time for Last 10 Calls (All trials) (ns): " + (totalLastTenCallsAvgAllTrials/10));
        System.out.println("Difference in Average Execution Time for First and Last 10 calls (All trials) (ns): " + ((totalFirstTenCallsAvgAllTrials - totalLastTenCallsAvgAllTrials)/10));
    }
}
