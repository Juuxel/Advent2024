open System.Collections.Generic

let lines = System.IO.File.ReadAllLines "day4.txt"

let solve barcode =
    let len = String.length barcode
    let isValid segmentLength =
        let segmentCount = double len / double segmentLength |> ceil |> int
        let isIndexValid j =
            let usedInsns: ISet<char> = HashSet()
            let checkDuplicates k =
                let c = barcode[k * segmentLength + j]
                match c with
                | '?' -> true
                | _ ->
                    usedInsns.Add c |> ignore
                    usedInsns.Count <= 1
            seq { 0..segmentCount - 1 }
            |> Seq.filter (fun k -> k * segmentLength + j < len)
            |> Seq.forall checkDuplicates
        seq { 0..segmentLength - 1 }
        |> Seq.forall isIndexValid
    seq { 1..len }
    |> Seq.filter isValid
    |> Seq.head

let part1 =
    lines
    |> Seq.map solve
    |> Seq.sum

printfn "Part 1: %d" part1

let part2 =
    lines
    |> String.concat ""
    |> solve

printfn "Part 2: %d" part2
