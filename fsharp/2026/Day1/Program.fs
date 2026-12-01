let solve sorter =
    System.IO.File.ReadLines "day1.txt"
    |> Seq.countBy int
    |> sorter snd
    |> Seq.map fst
    |> Seq.take 3
    |> Seq.reduce (*)

let part1 = solve Seq.sortByDescending
printfn "Part 1: %d" part1

let part2 = solve Seq.sortBy
printfn "Part 2: %d" part2
