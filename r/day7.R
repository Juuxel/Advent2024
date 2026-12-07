regex_at <- "^([A-Z]+) is at ([0-9]+),([0-9]+)$"
regex_from <- "^([A-Z]+) is ([+-][0-9]+),([+-][0-9]+) from ([A-Z]+)$"
regex_between <- "^([A-Z]+) is between ([A-Z]+) and ([A-Z]+)$"

input_lines <- readLines("day7.txt")

create_instruction_frame <- function(regex, columns) {
  matching <- grepl(regex, input_lines)
  return(
    data.frame(
      matrix(
        unlist(
          sapply(input_lines[matching], \(line) regmatches(line, regexec(regex, line)))
        ),
        ncol=columns,
        byrow=T
      )
    )
  )
}

at_instructions <- create_instruction_frame(regex_at, 4)
colnames(at_instructions) <- c("input_string", "location", "x", "y")

from_instructions <- create_instruction_frame(regex_from, 5)
colnames(from_instructions) <- c("input_string", "to", "offset_x", "offset_y", "from")

between_instructions <- create_instruction_frame(regex_between, 4)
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

at_matrix_x <- matrix(0, nrow=nrow(at_instructions), ncol=location_count + 1)
at_matrix_y <- matrix(0, nrow=nrow(at_instructions), ncol=location_count + 1)
from_matrix_x <- matrix(0, nrow=nrow(from_instructions), ncol=location_count + 1)
from_matrix_y <- matrix(0, nrow=nrow(from_instructions), ncol=location_count + 1)
between_matrix_x <- matrix(0, nrow=nrow(between_instructions), ncol=location_count + 1)
between_matrix_y <- matrix(0, nrow=nrow(between_instructions), ncol=location_count + 1)

for (i in 1:nrow(at_instructions)) {
  loc_index <- match(at_instructions$location[i], all_locations)
  at_matrix_x[i, loc_index] <- 1
  at_matrix_x[i, location_count + 1] <- as.numeric(at_instructions$x[i])
  at_matrix_y[i, loc_index] <- 1
  at_matrix_y[i, location_count + 1] <- as.numeric(at_instructions$y[i])
}

for (i in 1:nrow(from_instructions)) {
  from_index <- match(from_instructions$from[i], all_locations)
  to_index <- match(from_instructions$to[i], all_locations)
  from_matrix_x[i, from_index] <- -1
  from_matrix_x[i, to_index] <- 1
  from_matrix_x[i, location_count + 1] <- as.numeric(from_instructions$offset_x[i])
  from_matrix_y[i, from_index] <- -1
  from_matrix_y[i, to_index] <- 1
  from_matrix_y[i, location_count + 1] <- as.numeric(from_instructions$offset_y[i])
}

for (i in 1:nrow(between_instructions)) {
  m_index <- match(between_instructions$midpoint[i], all_locations)
  a_index <- match(between_instructions$a[i], all_locations)
  b_index <- match(between_instructions$b[i], all_locations)
  between_matrix_x[i, a_index] <- 1
  between_matrix_x[i, b_index] <- 1
  between_matrix_x[i, m_index] <- -2
  between_matrix_y[i, a_index] <- 1
  between_matrix_y[i, b_index] <- 1
  between_matrix_y[i, m_index] <- -2
}

system_x <- rbind(at_matrix_x, from_matrix_x, between_matrix_x)
system_y <- rbind(at_matrix_y, from_matrix_y, between_matrix_y)

solved_x <- qr.solve(system_x[,1:location_count], system_x[,location_count + 1])
solved_y <- qr.solve(system_y[,1:location_count], system_y[,location_count + 1])

shovel_index <- match("SHOVEL", all_locations)
x_index <- match("X", all_locations)

cat(solved_x[shovel_index], solved_y[shovel_index], sep=",")
cat("\n")
cat(solved_x[x_index], solved_y[x_index], sep=",")
cat("\n")
