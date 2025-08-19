package assignment2;

import java.util.LinkedList;

public class RodCutting {
    private final int[] prices;

    public RodCutting(int[] prices)
    {
        this.prices = prices;
    }

    /**
     * This method given the array of prices for lengths of rod from the class computes the
     * best cuts to make to a rod of length equal in length to the size of the lengths array.
     * <br>
     * The algorithm used takes an iterative dynamic programming approach. Starting
     * from a rod of length 1, it computes the maximum price increasing lengths of rod
     * can be worth given optimal cuts. It also stores which cut is optimal for the length.
     * <br>
     * The solution for longer rods can be calculated from the solution for smaller rods
     * thanks to the particular properties the problem exhibits. If we cut a length of rod
     * into 2 pieces, the revenue we can gain is the combined revenue we can gain from the 
     * smaller pieces. We may also choose not to cut a rod and sell the full piece at the prices
     * listed in the array. We can find the best place to cut a rod by comparing every possibility.
     * <br>
     * We can determine the maximum price of each segment of rod by deciding its optimal cut with the 
     * maxmimum prices of its segments. Thus, the recursive formulation of the optimal solution for
     * rod length r is based on the optimal solutions of the possible smaller segments that it can be
     * cut into. This rod cutting problem demonstrates an optimal substructure.
     * <br>
     * During our computations we find ourselves needing to compute the optimal solution for the same
     * length segments multiple times. The solution is built from many overlapping subproblems. From these
     * properties it becomes clear that dynamic programming can be used to efficiently compute the solution.
     * We compute the optimal solution for the shortest length rod and store it in an array. Solutions for 
     * longer length rods can be calculated using previous solutions until we build up to the solution for
     * the length rod we are looking for.
     * <br>
     * Using dynamic programming this algorithm can arrive at a solution in worst-case n^2 quadratic time. 
     * This is a stark improvement compared to the worst-case 2^n polynomial time of a naive
     * recursion-based approach.

     * @return A LinkedList of Integers, each Integer representing a cut to make to maximise the price of a 
     * rod of length n, where n is the length of the prices array.
     * @author Leon Collins Lewsley
     */
    public LinkedList<Integer> best_cuts()
    {
        // List to store the best cuts for the rod length
        LinkedList<Integer> best = new LinkedList<>();
        // With a dynamic programming approach, we want to first compute
        // the solution for smaller length rods and then use these to compute
        // the larger lengths
        int n = prices.length;
        // r stores the maximum price for each length rod from 0 to n metres
        int[] r = new int[n+1];
        // s stores the optimal cut for each segment size of a rod
        int[] s = new int[n+1];
        // Set the maximum price for a rod of length 0 to 0
        r[0] = 0;

        // For each length rod between 1 and n metres
        for (int j = 1; j <= n; j++) {
            // q is the current maximum price which is updated when a better cut
            // is found
            double q = Double.NEGATIVE_INFINITY;
            // For each cutting point between 1 and j metres
            for (int i = 1; i <= j; i++) {
                // The value we expect from cutting the rod at this point i will
                // be the value of a rod of length i + the previously computed
                // maximum price of a rod of length j - i
                int cutVal = prices[i-1] + r[j-i];
                // If this is our new maximum price
                if (q < cutVal) {
                    // cutVal is our new maximum price
                    q = cutVal;
                    // i is the new optimal cutting point for a rod of length j
                    s[j] = i;
                }
            }
            // Store the maximum price for the rod legth in r
            r[j] = (int) q;
        }

        // Add the best cuts for the rod length to the list
        // While there is still some rod length left to cut
        while (n > 0) {
            // Make the optimal cut for the current rod length n
            best.add(s[n]);
            // Now consider the length of rod which was cut off
            n -= s[n];
        }

        // Return the best cuts for the length n
        return best;
    }

    public static void main(String[] args) {
        int[] prices = {  1, 5, 8, 9, 12, 14, 17, 19, 20, 21 };
        LinkedList<Integer> cuts = new RodCutting(prices).best_cuts();
        System.out.println("The best cuts for a rod of length " + prices.length + "m are");
        int total_price=0;
        for (Integer cut : cuts)
        {
            System.out.println(" - " + cut + "m selling at €"+prices[cut-1]);
            total_price += prices[cut-1];
        }
        System.out.println("The overall price is €"+total_price+".");
    }
}