# Pacman

A Pacman game built with Java Swing.

## Features

- Three map sizes: small (20×15), medium (30×20), large (40×25)
- Multithreaded ghosts, each running on its own thread
- Random power-ups
- Persistent high score list
- Music and sound effects

## Requirements

- JDK 14 or later

## Running the game

Run these commands from the project root. The game looks for the `assets/` folder relative to the current directory.

```
javac -encoding UTF-8 -d out src/*.java
```

```
java -cp out GameLauncher
```

**With IntelliJ IDEA:** open the project, mark the `src` folder via *Mark Directory as → Sources Root*, and run the `GameLauncher` class.

## Controls

| Key | Action |
| --- | --- |
| Arrow keys | Move Pacman |
| E | Open the save score window |

## Rules

You start with 3 lives. Eat all the dots on the map to win; lose all your lives and the game is over.

- Dot: 10 points
- Vulnerable ghost: 200 points, increasing with each one eaten in a row (200, 400, 600…)

## Power-ups

Ghosts occasionally drop power-ups during the game.

| Power-up | Effect |
| --- | --- |
| Ghost eater | Ghosts become vulnerable for 10 seconds |
| Speed boost | Pacman moves faster for 5 seconds |
| Extra life | Adds one life |
| Slowdown | Ghosts slow down for 5 seconds |
| Freeze | Ghosts stop for 5 seconds |
| Score multiplier | Points are doubled for 10 seconds |

## Project structure

```
assets/   maps, images and sounds
src/      Java source code
```
