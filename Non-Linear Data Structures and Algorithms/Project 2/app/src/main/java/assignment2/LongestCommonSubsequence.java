package assignment2;

public class LongestCommonSubsequence {
    private final String X;
    private final String Y;

    public LongestCommonSubsequence(String X, String Y)
    {
        this.X = X;
        this.Y = Y;
    }

    /**
     * This method constructs the Longest Common Subsequence of two strings recursively,
     * The method traverses a matrix of arrows starting from the point d[i][j].
     * The algorithm navigates the matrix following the arrows until it moves past the 
     * beginning of one of the two strings, i.e. where i or j = 0. At this point, 
     * the algorithm returns an empty string and moving back up the call stack constructs the LCS 
     * from the characters in the strings corresponding to where diagonal movements are made. 
     * 
     * @param d The matrix of arrows representing the path of traversal to construct the LCS
     * @param i The current index on the string Y in the matrix
     * @param j The current index on the string X in the matrix
     * @return The longest common subsequence for the strings X and Y
     * @author Leon Collins Lewsley
     */
    public String constructLCS(char[][] d, int i, int j) {
        // We move around the matrix based on the arrows in each cell
        switch (d[i][j]) {
            // For a diagonal arrow we move diagonally, the character we move
            // to is part of the LCS so we add it when the recursion returns
            // (otherwise the LCS would be returned backwards)
            case 'd':
                return constructLCS(d, i-1, j-1) + Y.charAt(i-1);
            // For an upwards arrow we move up the matrix, returning the current
            // LCS at the next cell
            case 'u':
                return constructLCS(d, i-1, j);
            // For a leftwards arrow we move left in the matrix, returning the
            // current LCS at the next cell
            case 'l':
                return constructLCS(d, i, j-1);
            // Base case, we have reached past the beginning of one of the strings
            // The LCS is empty where i or j = 0 so we return an empty string
            default:
                return "";
        }
    }

    /**
     * This method given two strings X and Y computes the Longest Common Subsequence 
     * for the strings, i.e. the longest subsequence of characters common to both strings. 
     * The LCS does not have to consist of characters that occur consecutively in each string. 
     * <br>
     * The algorithm used takes an iterative dynamic programming approach. It constructs matrices 
     * with each axis representing indices in one of the strings. It computes the LCS first for 
     * smaller sub-strings of each string and stores the length of these in the matrices. 
     * E.g. the cell c[3][4] stores the length of the LCS for the first 3 characters of one string 
     * and the first 4 characters of the other string. 
     * <br>
     * This approach works thanks to the properties the problem exhibits. The problem features an 
     * optimal substructure - if the last character of 2 sequences match, then the length of the LCS 
     * is the length of the LCS of the prefixes of the sequences (i.e. the sequence excluding the 
     * last character) plus 1. If the last character doesn't match, then the LCS is the maximum of 
     * the lengths of the LCSs for the prefix for one sequence and the whole other sequence. (i.e. 
     * c[i][j] = max(c[i-1][j], c[i][j-1])). In both cases the LCS is built off the LCS of smaller 
     * subsequences - it has an optimal substructure.
     * <br>
     * The solution is built from solutions for smaller versions of the same problem, with a base case 
     * where i = 0 or j = 0 - it has a recursive formulation. For each iteration of the problem we only need 
     * the solutions of the elements above, to the left, or diagonally up and left. Thus the problem can be 
     * iterated through row by row. These solutions may be needed to compute solutions for multiple other elements -
     * each element of the matrix  except the bottom-right most element can be to the left, above, or diagonal from 
     * another element. There are therefore overlapping sub-problems which we would want to store the solutions to 
     * for reuse in computing multiple other solutions. This kind of problem is where dynamic programming can 
     * greatly boost the efficiency of our computations.
     * <br>
     * Along with calculating the length of the LCS for each element of the matrix we also assign it an arrow depending 
     * on which subproblem was used to calculate it. We assign a diagonal arrow if the character associated with the 
     * element is in the LCS, an upwards arrow if the character in Y is excluded, or a leftwards arrow if the character 
     * in X is excluded. This is used by a submethod constructLCS to return the actual LCS.
     * @return The longest common subsequence for the strings X and Y
     * @author Leon Collins Lewsley
     */
    public String compare() {
        // Matrix which stores the length of the LCS for the substrings 
        // Y1..Yi and X1..Xj in the cell c[i][j]
        int[][] c = new int[Y.length() + 1][X.length() + 1];
        // Matrix which stores arrows corresponding to each cell
        // of the matrix above. The arrows are either facing up ('u'),
        // left ('l') or diagonally up and left ('d') depending on 
        // how the corresponding cell in c was calculated
        char[][] d = new char[Y.length() + 1][X.length() + 1];

        // If i or j == 0, c[i][j] is 0
        for (int i = 1; i <= Y.length(); i++) {
            c[i][0] = 0;
        }
        for (int j = 1; j <= X.length(); j++) {
            c[0][j] = 0;
        }

        // Traversing the matrix row-by-row
        for (int i = 1; i <= Y.length(); i++) {
            for (int j = 1; j <= X.length(); j++) {
                // If Yi == Xj the character is included in the LCS
                if (Y.charAt(i-1) == X.charAt(j-1)) {
                    // Update the cell c[i][j] as appropriate for this case
                    c[i][j] = c[i-1][j-1] + 1;
                    // In this case corresponding arrow d[i][j] is diagonal
                    d[i][j] = 'd';
                }
                // If this case is true the character Yi is skipped
                else if (c[i-1][j] > c[i][j-1]) {
                    // Update the cell c[i][j] as appropriate for this case
                    c[i][j] = c[i-1][j];
                    // In this case corresponding arrow d[i][j] faces upwards
                    d[i][j] = 'u';
                }
                // If this case is true the character Xj is skipped
                else {
                    // Update the cell c[i][j] as appropriate for this case
                    c[i][j] =  c[i][j-1];
                    // In this case corresponding arrow d[i][j] faces leftwards
                    d[i][j] = 'l';
                }
            }
        }

        // With the matrix d filled out we can construct the LCS recursively
        return constructLCS(d, Y.length(), X.length());
    }

    public static void main(String[] args) {
        String X = "ABCBDAB";
        String Y = "BDCABA";
        String Z = new LongestCommonSubsequence(X,Y).compare();
        System.out.println("The longest common subsequence of '" +X + "' and '" + Y + "' is '" + Z + "'.");
    }
}
