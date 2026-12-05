type Button =
    | Append of int
    | Multiply of int
    | Divide of int
    | Replace of char * char
    | Octal
    member this.Press state =
        match this with
        | Append x ->
            if state = 0 then
                x
            else
                state * 10 + x
        | Multiply x -> state * x
        | Divide x -> state / x
        | Replace(f, t) ->
            state
            |> string
            |> _.Replace(f, t)
            |> int
        | Octal -> int(sprintf "%o" state)

let buttons =
    let parse text =
        match text with
        | "[oct]" -> Octal
        | "[bksp]" -> Divide 10
        | _ when text.Contains '*' -> Multiply(int(text[2] - '0'))
        | _ when text.Contains '/' -> Divide(int(text[2] - '0'))
        | _ when text.Contains "->" -> Replace(text[1], text[4])
        | _ -> Append(int(text[1] - '0'))

    System.IO.File.ReadLines "day5.txt"
    |> Seq.head
    |> _.Split(' ')
    |> Seq.map parse
    |> Seq.map _.Press
    |> Seq.toList

let part1 =
    let pressAllButtons = Seq.collect (fun state -> buttons |> Seq.map ((|>) state))
    Seq.singleton 0
    |> pressAllButtons
    |> pressAllButtons
    |> pressAllButtons
    |> Seq.distinct
    |> Seq.sum

printfn "Part 1: %d" part1

let part2 =
    let rec inner visited toVisit =
        match toVisit with
        | [] -> visited
        | state :: remaining ->
            if Set.contains state visited then
                inner visited remaining
            else
                let visited = Set.add state visited                
                let next =
                    buttons
                    |> Seq.map ((|>) state)
                    |> Seq.filter ((>) 10_000)
                    |> Seq.toList
                inner visited (List.append remaining next)
    inner Set.empty [0]
    |> Seq.sum

printfn "Part 2: %d" part2
