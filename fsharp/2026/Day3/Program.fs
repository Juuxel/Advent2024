let grid =
    System.IO.File.ReadLines "day3.txt"
    |> Seq.map _.ToCharArray()
    |> array2D

let w = Array2D.length1 grid
let h = Array2D.length2 grid

let contains x y =
    0 <= x && x < w && 0 <= y && y < h

let isTree x y =
    contains x y && grid[x, y] = '#'

let xs = seq { 0..w - 2 }
let ys = seq { 0..h - 2 }

let rotate (a, b) = -b, a
let (.+) (x, y) (z, w) = x + z, y + w

let part1 =
    Seq.allPairs xs ys
    |> Seq.filter ((<||) isTree)
    |> Seq.collect (fun (x, y) ->
        let maxRadius = min (w - x) (h - y)
        let radii = seq { 1..maxRadius - 1 }
        radii |> Seq.allPairs (Seq.singleton(x, y)))
    |> Seq.filter (fun ((x, y), r) ->
        let xo = x + r
        let yo = y + r
        isTree xo y && isTree x yo && isTree xo yo)
    |> Seq.length

printfn "Part 1: %d" part1

let part2 =
    Seq.allPairs xs ys
    |> Seq.filter ((<||) isTree)
    |> Seq.collect (fun (x, y) ->
        let maxOffsetX = min (w - x) (h - y)
        let maxOffsetY = h - y
        let offsetsX = seq { 1..maxOffsetX - 1 }
        let offsetsY = seq { 0..maxOffsetY - 1 }
        Seq.allPairs offsetsX offsetsY
        |> Seq.allPairs (Seq.singleton(x, y)))
    |> Seq.filter (fun (topLeft, offset) ->
        let rotOffset = rotate offset
        let topRight = topLeft .+ offset
        let bottomLeft = topLeft .+ rotOffset
        let bottomRight = topLeft .+ offset .+ rotOffset
        topRight ||> isTree && bottomLeft ||> isTree && bottomRight ||> isTree)
    |> Seq.length

printfn "Part 2: %d" part2
