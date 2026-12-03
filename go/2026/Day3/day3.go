package main

import (
	"fmt"
	"os"
	"slices"
	"strings"
)

func main() {
	input, err := os.ReadFile("day3.txt")
	if err != nil {
		panic(err)
	}

	lines := slices.Collect(strings.Lines(string(input)))
	height := len(lines)

	if height == 0 {
		panic("no lines")
	}

	width := len(strings.TrimSpace(lines[0]))
	grid := make([][]bool, height)

	for y, line := range lines {
		line = strings.TrimSpace(line)

		if width != len(line) {
			panic("uneven length")
		}

		grid[y] = make([]bool, width)

		for x, c := range line {
			grid[y][x] = c == '#'
		}
	}

	fmt.Println("Part 1:", part1(grid, width, height))
	fmt.Println("Part 2:", part2(grid, width, height))
}

func part1(grid [][]bool, width int, height int) int {
	count := 0

	for x := 0; x < width-1; x++ {
		for y := 0; y < height-1; y++ {
			if !grid[y][x] {
				continue
			}

			maxR := min(width-x, height-y)
			for r := 1; r < maxR; r++ {
				if grid[y][x+r] && grid[y+r][x] && grid[y+r][x+r] {
					count++
				}
			}
		}
	}

	return count
}

func part2(grid [][]bool, width int, height int) int {
	count := 0

	for x := 0; x < width-1; x++ {
		for y := 0; y < height-1; y++ {
			if !grid[y][x] {
				continue
			}

			maxXr := min(width-x, height-y)
			maxYr := height - y
			for xr := 1; xr < maxXr; xr++ {
				for yr := range maxYr {
					if !contains(x+xr, y+yr, width, height) || !grid[y+yr][x+xr] {
						continue
					}

					if !contains(x-yr, y+xr, width, height) || !grid[y+xr][x-yr] {
						continue
					}

					if !contains(x+xr-yr, y+xr+yr, width, height) || !grid[y+xr+yr][x+xr-yr] {
						continue
					}

					count++
				}
			}
		}
	}

	return count
}

func contains(x int, y int, width int, height int) bool {
	return 0 <= x && x < width && 0 <= y && y < height
}
