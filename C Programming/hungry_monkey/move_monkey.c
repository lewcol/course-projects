#include <stdlib.h>
#include <string.h>
#include <stdio.h>
#include "hungry_monkey.h"
#define MAX_STEPS 6 // Maximum steps the monkey can take before the path must be regenerated

/*
    Struct containing state to be maintained between movements.
*/
struct MonkeyState {
    int monkey_x;   // The monkey's x position between 0 and FIELD_WIDTH - 1
    int step;       // The number of steps since the path was last recreated
    int *path;      // An array of movements to be made in order by the monkey
    int on_treat;   // If the monkey has landed on a treat
};

/*
    Creates a matrix where each cell corresponds to a position on the field.
    The value of each cell represents the maximum number of treats that can be gained 
    following an optimal path from the cell to the top of the field.
*/
void calc_max(int field[][FIELD_WIDTH], int m[][FIELD_WIDTH]) {
    // First row of m is identical to the first row of the field
    for (int i = 0; i < FIELD_WIDTH; i++) {
        m[0][i] = field[0][i];
    }

    // Fill the rest of m with values by row starting from row 1
    for (int y = 1; y < FIELD_HEIGHT; y++) {
        // Fill the row by column starting from col 0
        for (int x = 0; x < FIELD_WIDTH; x++) {
            // The maximum for a cell will be based on the largest value 
            // of the cells that it can move to. Start with the max being
            // above the current cell.
            int max_val = m[y-1][x];
            // If not against the left wall check if the left diagonal is bigger
            max_val = (x > 0 && m[y-1][x-1] > max_val) ? m[y-1][x-1] : max_val;
            // If not against the right wall check if the right diagonal is bigger
            max_val = (x < FIELD_WIDTH - 1 && m[y-1][x+1] > max_val) ? m[y-1][x+1] : max_val;
            // Set the maximum for the current cell
            // If the current cell has a treat add this to the maximum
            m[y][x] = field[y][x] + max_val;
        }
    }
}

/*
    This function constructs a path based off the previously calculated maximum matrix 
    that maximises the amount of treats that can be obtained while trying to remain close 
    to the centre where possible to maximise the range the monkey can cover.
*/
int calc_path(int m[][FIELD_WIDTH], int monkey_x, int path[]) {
    int y;
    int x = monkey_x;   // Initial x is monkey's position before moving

    // Create the path by row starting from the bottom of the field
    for (y = FIELD_HEIGHT - 1; y > 0; y--) {
        // If not against the left wall check if left is the highest value movement
        if (x > 0 && m[y-1][x-1] > m[y-1][x] && m[y-1][x-1] > m[y-1][x+1]) {
            // If so move left and update the monkey's position
            path[y] = MOVE_LEFT;
            x--;
        }
        // If not against the right wall check if right is the highest value movement
        else if (x < FIELD_WIDTH - 1 && m[y-1][x+1] > m[y-1][x-1] && m[y-1][x+1] > m[y-1][x]) {
            // If so move right and update the monkey's position
            path[y] = MOVE_RIGHT;
            x++;
        }
        // If neither of the above, assume forward is the highest value movement
        // If the monkey is on the left side of the field check if forward and right are equal
        else if (x < 10 && m[y-1][x+1] == m[y-1][x]) {
            // If they are equal move right towards the centre and update position
            path[y] = MOVE_RIGHT;
            x++;
        }
        // If the monkey is on the right side of the field check if forward and left are equal
        else if (x > 10 && m[y-1][x-1] == m[y-1][x]) {
            // If they are equal move left towards the centre and update position
            path[y] = MOVE_LEFT;
            x--;
        }
        // Either forward is the highest value or there is no benefit to not moving forward
        // Default to forward in these cases
        else {
            path[y] = MOVE_FWD;
        }
    }
}

struct monkey_action move_monkey(int field[][FIELD_WIDTH], void *monkey_state){
    struct MonkeyState *state;  // Pointer to the state struct

    // If no state exists yet
    if (monkey_state == NULL) {
        // Allocate memory to store the state
        state = (struct MonkeyState*) malloc(sizeof(struct MonkeyState));
        state->monkey_x = 10;   // Default starting position
        // Function always generates a new path on first run, so step will be 0
        state->step = 0;
        // Allocate memory for the path
        state->path = (int*) malloc(30 * sizeof(int));
        state->on_treat = 0;    // Monkey does not start on a treat
    }
    // If state exists assign it to the state pointer
    else state = (struct MonkeyState*) monkey_state;

    // Generate a new path if the monkey steps onto a treat, 
    // or if 6 steps have been made without collecting a treat
    if (state->on_treat || state->step == MAX_STEPS){
        // Max treats matrix is the same size as the field
        int m[FIELD_HEIGHT][FIELD_WIDTH];
        // Calculate the values for each cell in the matrix
        calc_max(field, m);
        // Calculate the path based off the max treats matrix 
        // and the current position
        calc_path(m, state->monkey_x, state->path);
        // Restart the step count at 0
        state->step = 0;
    }

    // Prepare to return the action
    struct monkey_action action;
    // Move based on the current step along the path
    action.move = state->path[FIELD_HEIGHT - 1 - state->step++];
    // Change the monkey's tracked position based on the move
    state->monkey_x += action.move;
    // Determine if the monkey is stepping onto a treat
    state->on_treat = (field[FIELD_HEIGHT - 1 - state->step][state->monkey_x] == TREAT_VAL) ? 1 : 0;
    // State will persist when the function runs again
    action.state = state;
    // Return the action made
    return action;
}