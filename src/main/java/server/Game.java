package server;

import common.State;
import java.util.concurrent.ThreadLocalRandom;

final class Game {
    private static final int[][] LINES = {
        {0,1,2}, {3,4,5}, {6,7,8}, {0,3,6}, {1,4,7}, {2,5,8}, {0,4,8}, {2,4,6}
    };
    private final char[] board = "         ".toCharArray();
    private final char first = randomMark();
    private char turn = ' ';
    private String status = "Waiting for another player";

    private static char randomMark() {
        return ThreadLocalRandom.current().nextBoolean() ? 'X' : 'O';
    }

    private static char other(char mark) {
        return mark == 'X' ? 'O' : 'X';
    }

    void start() {
        turn = randomMark();
        status = turn + " to play";
    }

    State state(int player) {
        return new State(new String(board), player == 0 ? first : other(first), turn, status);
    }

    void move(int player, int cell) {
        if (turn == ' ' || turn != state(player).mark() || cell < 0 || cell >= 9 || board[cell] != ' ') return;
        board[cell] = turn;
        for (int[] line : LINES) {
            if (board[line[0]] == turn && board[line[1]] == turn && board[line[2]] == turn) {
                status = turn + " wins!";
                turn = ' ';
                return;
            }
        }
        if (new String(board).indexOf(' ') < 0) {
            status = "Draw";
            turn = ' ';
        } else {
            turn = other(turn);
            status = turn + " to play";
        }
    }
}
