package common;

import java.io.Serializable;

/** Row-major board. A space denotes an empty cell or no active turn. */
public record State(String board, char mark, char turn, String status) implements Serializable {}
