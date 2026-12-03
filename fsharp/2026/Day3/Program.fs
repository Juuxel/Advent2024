let grid =
    System.IO.File.ReadLines "day3.txt"
    |> Seq.map _.ToCharArray()
    |> array2D

let w = Array2D.length1 grid
let h = Array2D.length2 grid

let contains x y =
    0 <= x && x < w && 0 <= y && y < h

let isTree(x, y) =
    contains x y && grid[x, y] = '#'

// Find all trees that aren't on the bottom/right edges to serve as "anchors"
let xs = seq { 0..w - 2 }
let ys = seq { 0..h - 2 }
let trees = Seq.allPairs xs ys |> Seq.filter isTree

let rotate (a, b) = -b, a
let (.+) (x, y) (z, w) = x + z, y + w

let solve offsetsFromPoint =
    trees
    |> Seq.collect (fun (x, y) ->
        offsetsFromPoint x y
        |> Seq.allPairs (Seq.singleton(x, y)))
    |> Seq.filter (fun (p, o) ->
        let r = rotate o
        isTree (p .+ o) && isTree (p .+ r) && isTree (p .+ o .+ r))
    |> Seq.length

let part1 =
    let offsets x y =
        seq { for x = 1 to min (w - x) (h - y) - 1 do x, 0 }
    solve offsets

printfn "Part 1: %d" part1

let part2 =
    let offsets x y =
        let offsetsX = seq { 1..min (w - x) (h - y) - 1 }
        let offsetsY = seq { 0..h - y - 1 }
        Seq.allPairs offsetsX offsetsY
    solve offsets

printfn "Part 2: %d" part2
