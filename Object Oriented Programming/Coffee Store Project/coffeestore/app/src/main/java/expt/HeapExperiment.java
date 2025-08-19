package expt;

import java.util.ArrayList;
import java.util.List;

/**
 * Class which performs an experiment on the functionality and limits of Java heap memory by 
 * creating as many Objects as possible until OutOfMemory errors are thrown.
 */
public class HeapExperiment {
    /**
     * Start time for the current iteration
     */
    private static long startTime;
    /**
     * Time taken to create previous object
     */
    private static long prevTime;
    /**
     * Time taken to create current object
     */
    private static long currTime;
    /**
     * The difference between currTime and prevTime
     */
    private static long diff;
    /**
     * The total time taken to create all objects in the current iteration
     */
    private static long totalTime;
    /**
     * The total time taken by the first 10 objects
     */
    private static long totalFirstTen;
    /**
     *  Total number of objects created
     */
    private static int numOfObjects;
    /**
     * An array storing the times taken by the last 10 objects
     */
    private static long[] lastTen;
    /**
     * Iterator for the lastTen array
     */
    private static int i;


    public static void main(String[] args) {
        // Totals of stats for all trials
        int numOfObjectsAllTrials = 0;
        long totalTimeAllTrials = 0;
        long avgObjTimeAllTrials = 0;
        long totalFirstTenAvgAllTrials = 0;
        long totalLastTenAvgAllTrials = 0;

        // Perform 10 trials
        for (int iter = 0; iter < 10; iter++){
            try {
                // Initialise variables
                numOfObjects = 0;
                totalFirstTen = 0;
                lastTen = new long[10];
                // Get the time before starting
                startTime = System.nanoTime();
                prevTime = startTime;
                
                List<Byte> list = new ArrayList();
                while (true) {
                    list.add(Byte.valueOf((byte)0));
                    // Get current time
                    currTime = System.nanoTime();
                    // numOfObjects is incremented
                    numOfObjects++;
                    diff = currTime - prevTime;
                    prevTime = currTime;
                    // Reset to 0 if out of bounds
                    if (i > 9) i = 0;
                    lastTen[i++] = diff;
                    // Only update for first 10 Objects
                    if (numOfObjects <= 10) totalFirstTen += diff;
                }

                // Once heap is full
            } catch (OutOfMemoryError e) {
                // Get total time of execution
                totalTime = currTime - startTime;
                // Get avg time of creation
                long avgObjTime = totalTime / numOfObjects;
                // Get the total of the last ten Objects from lastTen array
                long totalLastTen = 0;
                for (int j = 0; j < 10; j++) totalLastTen += lastTen[j];
                // Get averages
                long totalFirstTenAvg = totalFirstTen / 10;
                long totalLastTenAvg = totalLastTen / 10;

                // Add to averages for all trials
                numOfObjectsAllTrials += numOfObjects;
                totalTimeAllTrials += totalTime;
                avgObjTimeAllTrials += avgObjTime;
                totalFirstTenAvgAllTrials += totalFirstTenAvg;
                totalLastTenAvgAllTrials += totalLastTenAvg;

    
                // Print results
                System.out.println("\nTrial " + (iter+1) +":");
                System.out.println("Objects created: " + numOfObjects);
                System.out.println("Total Execution Time (sec): " + (totalTime/1_000_000_000.0));
                System.out.println("Average Execution Time Per Object (ns): " +  avgObjTime);
                System.out.println("Average Execution Time for First 10 Objects (ns): " + totalFirstTenAvg);
                System.out.println("Average Execution Time for Last 10 Objects (ns): " + totalLastTenAvg);
                System.out.println("Difference in Average Execution Time for First and Last 10 Objects (ns): " + (totalFirstTenAvg - totalLastTenAvg));
            }
        }
        // Print overall results
        System.out.println("\nOverall:");
        System.out.println("Average Objects Created (All trials): " + (numOfObjectsAllTrials/10));
        System.out.println("Average Total Execution Time (All trials) (sec): " + (totalTimeAllTrials/10_000_000_000.0));
        System.out.println("Total Average Execution Time Per Object (All trials) (ns): " +  (avgObjTimeAllTrials/10));
        System.out.println("Average Execution Time for First 10 Objects (All trials) (ns): " + (totalFirstTenAvgAllTrials/10));
        System.out.println("Average Execution Time for Last 10 Objects (All trials) (ns): " + (totalLastTenAvgAllTrials/10));
        System.out.println("Difference in Average Execution Time for First and Last 10 Objects (All trials) (ns): " + ((totalFirstTenAvgAllTrials - totalLastTenAvgAllTrials)/10));
    }
}
