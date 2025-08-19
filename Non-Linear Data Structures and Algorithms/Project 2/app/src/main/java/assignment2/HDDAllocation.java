package assignment2;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class HDDAllocation {
    private final int[] hdds;
    private final int[] files;

    public HDDAllocation(int[] hdds, int[] files)
    {
        this.hdds = hdds;
        this.files = files;
    }

    /**
     * This method uses a backtracking algorithm to allocate files of varying size across 
     * multiple HDDs. The files are allocated in a way to ensure they do not exceed the capacity 
     * of each disk.
     * <br>
     * This algorithm performs a depth-first search of the decision tree, i.e. the tree where each 
     * branch represents the decision to allocate a file to a HDD. This search is performed recursively.
     * <br>
     * If a decision is not consistent with all previous decisions, (i.e. the current file to allocate 
     * cannot be allocated to any HDD without exceeding its capacity) then the algorithm will backtrack 
     * to a previously allocated file and try to make a different decision. It will backtrack until a new 
     * legal allocation for a previous file can be made, and the search restart from this new decision. 
     * This backtracking prevents exploring subtrees where no valid solution exists, reducing the time 
     * to produce a valid solution.
     * <br>
     * A valid allocation is found when the last decision is found to be consistent with all previous 
     * decisions. The method uses a boolean return value to keep track of this. Once a legal allocation 
     * is generated the algorithm is finished and each recursion immediately returns.
     * 
     * @param alloc An integer array where each index represents a file in the files array, 
     * and each value represents a HDD the file was assigned to.
     * @param fileIdx The index of the current file being attempted to allocate to a HDD.
     * @return If a valid allocation has been found.
     * @author Leon Collins Lewsley
     */
    public boolean generate_allocation(int[] alloc, int fileIdx) {
        // If true we have allocated all files and there is no more work to be done
        if (fileIdx >= files.length) return true;
        else {
            // We try to allocate files to each hard drive starting from 0
            for (int i = 0; i < hdds.length; i++) {
                // If the current file at fileIdx can be placed in HDD i
                boolean legal = true;
                // The amount of space currently used on HDD i
                int used = 0;
                // For each file we have looked at so far including the current one
                for (int j = 0; j <= fileIdx; j++) {
                    // We only care about the current file and the files on the current HDD
                    if (alloc[j] == i || j == fileIdx) {
                        // Sum up the disk space used by all current files on the HDD
                        // plus the size of the current file
                        used += files[j];
                        // If adding the current file would exceed the HDD's capacity,
                        // we cannot allocate the file to this HDD
                        if (used > hdds[i]) legal = false;
                    }
                }
                if (legal) {
                    // If allocation to the current HDD is possible we do it
                    alloc[fileIdx] = i;
                    // If we have found a valid solution already we can return immediately
                    // Otherwise we begin allocating the next file
                    // If this returns false we must try to reallocate this file to the next HDD
                    if (generate_allocation(alloc, fileIdx + 1)) return true;
                }
            }
            // If there is no valid allocation for this file, we must backtrack and reallocate
            // a previous file.
            return false;
        }
    }

    /**
     * Wrapper method which creates an empty allocation array and calls the allocation algorithm.
     * @return An integer array where each index represents a file in the files array, 
     * and each value represents a HDD the file was assigned to.
     * @author Leon Collins Lewsley
     */
    public int[] generate_allocation() {
        int[] alloc = new int[files.length];
        generate_allocation(alloc, 0);
        return alloc;
    }
    
    public static void main(String[] args) {
        int[] hdds = {1000, 1000, 2000};
        int[] files = {300, 200, 300, 1200, 400, 700, 700 };
        int[] allocation = new HDDAllocation(hdds, files).generate_allocation();
        for (int i=0; i<allocation.length; i++) {
            System.out.println("File "+i+" has size " + files[i] + "MB and goes on HDD"+allocation[i] + ".");
        }
        for (int j=0; j<hdds.length; j++)
        {
            int space_used = 0;
            for (int i=0; i<allocation.length; i++) {
                if (allocation[i]==j) {
                    space_used += files[i];
                }
            }
            System.out.println("HDD"+ j + " space used " + space_used + "MB / " + hdds[j] + "MB.");
        }
    }
}
