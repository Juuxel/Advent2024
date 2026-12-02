let modulus x y =
    let rem = x % y
    if rem >= 0 then
        rem
    else
        rem + y

let parse(line: string) =
    line.ToCharArray()
    |> Seq.ofArray
    |> Seq.map "roygbv".IndexOf
    |> Seq.toList

let distanceToNext state nextState =
    if nextState <= state then
        nextState + 6 - state
    else
        nextState - state

let rec solve sorter instructions totalDistance state =
    match instructions with
    | [] -> totalDistance
    | _ ->
        let nextState :: tail = sorter state instructions
        let totalDistance = totalDistance + distanceToNext state nextState
        solve sorter tail totalDistance nextState

let part1 instructions =
    solve (fun _ x -> x) instructions 0 0

let part2 instructions =
    let sorter state = List.sortByDescending (distanceToNext state)
    solve sorter instructions 0 0

let instructions =
    System.IO.File.ReadAllText "day2.txt"
    |> _.Trim()
    |> parse

printfn "Part 1: %d" (part1 instructions)
printfn "Part 2: %d" (part2 instructions)
