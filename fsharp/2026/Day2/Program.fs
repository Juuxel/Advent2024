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

let rec part1 instructions totalDistance state =
    match instructions with
    | [] -> totalDistance
    | nextState :: tail ->
        let totalDistance = totalDistance + distanceToNext state nextState
        part1 tail totalDistance nextState

let part2 instructions =
    let rec inner (instructions: int array) totalDistance state =
        let nextState =
            seq { 0..-1..-5 }
            |> Seq.map (fun x -> modulus (state + x) 6)
            |> Seq.filter (fun x -> instructions[x] > 0)
            |> Seq.tryHead
        match nextState with
        | Some nextState ->
            let totalDistance = totalDistance + distanceToNext state nextState
            instructions[nextState] <- instructions[nextState] - 1
            inner instructions totalDistance nextState
        | None -> totalDistance

    let instructionArray = Array.replicate 6 0
    for insn in instructions do
        instructionArray[insn] <- instructionArray[insn] + 1

    inner instructionArray 0 0

let instructions =
    System.IO.File.ReadAllText "day2.txt"
    |> _.Trim()
    |> parse

printfn "Part 1: %d" (part1 instructions 0 0)
printfn "Part 2: %d" (part2 instructions)
