regex_at <- "^([A-Z]+) is at ([0-9]+),([0-9]+)$"
regex_from <- "^([A-Z]+) is ([+-][0-9]+),([+-][0-9]+) from ([A-Z]+)$"
regex_between <- "^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$"

input_lines <- readLines("day7.txt")

at_matching <- grepl(regex_at, input_lines)
from_matching <- grepl(regex_from, input_lines)
between_matching <- grepl(regex_between, input_lines)

at_instructions <- data.frame(
  matrix(
    unlist(
      sapply(input_lines[at_matching], \(line) regmatches(line, regexec(regex_at, line)))
    ),
    ncol=4,
    byrow=T
  )
)
colnames(at_instructions) <- c("input_string", "location", "x", "y")

from_instructions <- data.frame(
  matrix(
    unlist(
      sapply(input_lines[from_matching], \(line) regmatches(line, regexec(regex_from, line)))
    ),
    ncol=5,
    byrow=T
  )
)
colnames(from_instructions) <- c("input_string", "to", "offset_x", "offset_y", "from")

between_instructions <- data.frame(
  matrix(
    unlist(
      sapply(input_lines[between_matching], \(line) regmatches(line, regexec(regex_between, line)))
    ),
    ncol=4,
    byrow=T
  )
)
colnames(between_instructions) <- c("input_string", "midpoint", "a", "b")

all_locations <- unique(c(
  at_instructions$location,
  from_instructions$to,
  from_instructions$from,
  between_instructions$midpoint,
  between_instructions$a,
  between_instructions$b
))
location_count <- length(all_locations)

blank_row <- rep(0, times=location_count + 1)
at_rows_x <- rep(list(blank_row), times=nrow(at_instructions))
at_rows_y <- rep(list(blank_row), times=nrow(at_instructions))
from_rows_x <- rep(list(blank_row), times=nrow(from_instructions))
from_rows_y <- rep(list(blank_row), times=nrow(from_instructions))
between_rows_x <- rep(list(blank_row), times=nrow(between_instructions))
between_rows_y <- rep(list(blank_row), times=nrow(between_instructions))

for (i in 1:nrow(at_instructions)) {
  loc_index <- match(at_instructions$location[i], all_locations)
  at_rows_x[[i]][loc_index] <- 1
  at_rows_x[[i]][location_count + 1] <- as.numeric(at_instructions$x[i])
  at_rows_y[[i]][loc_index] <- 1
  at_rows_y[[i]][location_count + 1] <- as.numeric(at_instructions$y[i])
}

for (i in 1:nrow(from_instructions)) {
  from_index <- match(from_instructions$from[i], all_locations)
  to_index <- match(from_instructions$to[i], all_locations)
  from_rows_x[[i]][from_index] <- -1
  from_rows_x[[i]][to_index] <- 1
  from_rows_x[[i]][location_count + 1] <- as.numeric(from_instructions$offset_x[i])
  from_rows_y[[i]][from_index] <- -1
  from_rows_y[[i]][to_index] <- 1
  from_rows_y[[i]][location_count + 1] <- as.numeric(from_instructions$offset_y[i])
}

for (i in 1:nrow(between_instructions)) {
  m_index <- match(between_instructions$midpoint[i], all_locations)
  a_index <- match(between_instructions$a[i], all_locations)
  b_index <- match(between_instructions$b[i], all_locations)
  between_rows_x[[i]][a_index] <- 1
  between_rows_x[[i]][b_index] <- 1
  between_rows_x[[i]][m_index] <- -2
  between_rows_y[[i]][a_index] <- 1
  between_rows_y[[i]][b_index] <- 1
  between_rows_y[[i]][m_index] <- -2
}

system_x <- matrix(
  c(unlist(at_rows_x), unlist(from_rows_x), unlist(between_rows_x)),
  ncol = location_count + 1,
  byrow = T
)

system_y <- matrix(
  c(unlist(at_rows_y), unlist(from_rows_y), unlist(between_rows_y)),
  ncol = location_count + 1,
  byrow = T
)

solved_x <- qr.solve(system_x[,1:location_count], system_x[,location_count + 1])
solved_y <- qr.solve(system_y[,1:location_count], system_y[,location_count + 1])

shovel_index <- match("SHOVEL", all_locations)
x_index <- match("X", all_locations)

cat(solved_x[shovel_index], solved_y[shovel_index], sep=",")
cat(solved_x[x_index], solved_y[x_index], sep=",")
