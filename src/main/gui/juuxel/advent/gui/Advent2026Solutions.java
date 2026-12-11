package juuxel.advent.gui;

import juuxel.advent2026.*;

import static juuxel.advent.gui.AdventGui.lines;
import static juuxel.advent.gui.AdventGui.linesToList;

public final class Advent2026Solutions {
    public static final AdventGui.Solution[] SOLUTIONS = {
        new AdventGui.Solution("Day 1, part 1", 1, lines(Day1::part1)),
        new AdventGui.Solution("Day 1, part 2", 1, lines(Day1::part2)),
        new AdventGui.Solution("Day 2, part 1", 2, lines(Day2::part1)),
        new AdventGui.Solution("Day 2, part 2", 2, lines(Day2::part2)),
        new AdventGui.Solution("Day 3, part 1", 3, lines(Day3::part1)),
        new AdventGui.Solution("Day 3, part 2", 3, lines(Day3::part2)),
        new AdventGui.Solution("Day 4, part 1", 4, lines(Day4::part1)),
        new AdventGui.Solution("Day 4, part 2", 4, lines(Day4::part2)),
        new AdventGui.Solution("Day 5, part 1", 5, linesToList(Day5::part1)),
        new AdventGui.Solution("Day 5, part 2", 5, linesToList(Day5::part2)),
        new AdventGui.Solution("Day 6", 6, lines(Day6::part12)),
        new AdventGui.Solution("Day 7", 7, lines(Day7::part12)),
        new AdventGui.Solution("Day 8, part 1", 8, linesToList(Day8::part1)),
        new AdventGui.Solution("Day 8, part 2", 8, linesToList(Day8::part2)),
        new AdventGui.Solution("Day 9, part 1", 1, lines(Day9::part1)),
        new AdventGui.Solution("Day 11, part 1", 1, lines(Day11::part1)),
        new AdventGui.Solution("Day 11, part 2", 1, lines(Day11::part2)),
    };

    public static final AdventGui.Year YEAR = new AdventGui.Year(2026, "2026", SOLUTIONS);
}
