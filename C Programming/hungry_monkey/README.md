# move_monkey.c

This file describes a movement algorithm for a game about a monkey which has to collect falling fruits. The algorithm constructs a path for the monkey to follow using dynamic programming techniques.

## The Game
The monkey and fruits exist on a 30x20 grid, where the monkey exists on the ground at the bottom row and fruits spawn in random locations on the top row. The monkey can choose to stand still, or move left or right one space. Each action the monkey takes causes fruits to fall one space. Fruits that fall onto the monkey are collected by the monkey and earn the player a point. Fruits that fall on the ground despawn. 

## The algorithm
The game calls a move_monkey function on each game update. A struct detailing the monkey's current state is initialised when the game begins and is stored between calls to move_monkey by the game.

A matrix is constructed with cells corresponding to spaces on the game field. Starting from the top second row and working its way downwards, the algorithm calculates the maximum value of the spaces above that can be reached from the current position. The value of a space is determined by the maximum valued space above, plus 1 if the current position has a fruit. Using this matrix, a path can be constructed from the monkey's current position following the squares with the highest determined value at each step.

This path is regenerated once the monkey collects a fruit, or 6 steps have passed without collecting a fruit. The path is regularly regenerated to allow the algorithm to consider new fruits that have spawned while considering them in well in advance to minimise the monkey moving attention from its currently targeted fruit.
