package model;

import java.util.HashMap;
import java.util.Map;

public class Board {
    public static final int EMPTY = 0;
    public static final int PAWN = 1;
    public static final int KNIGHT = 2;
    public static final int BISHOP = 3;
    public static final int ROOK = 4;
    public static final int QUEEN = 5;
    public static final int KING = 6;
    public static final int SIZE = 8;
    private int[][] board;
    private Map<Integer,String> piece;
    private void initPiece() {
        piece = new HashMap<>();

        piece.put(0,"Empty");
        piece.put(1,"white_pawn");
        piece.put(2,"white_knight");
        piece.put(3,"white_bishop");
        piece.put(4,"white_rook");
        piece.put(5,"white_queen");
        piece.put(6,"white_king");

        piece.put(-1,"black_pawn");
        piece.put(-2,"black_knight");
        piece.put(-3,"black_bishop");
        piece.put(-4,"black_rook");
        piece.put(-5,"black_queen");
        piece.put(-6,"black_king");

    }
    private void initBoard(){
        board = new int[][] {{-4,-2,-3,-5,-6,-3,-2,-4},
                {-1,-1,-1,-1,-1,-1,-1,-1},
                {0,0,0,0,0,0,0,0},
                {0,0,0,0,0,0,0,0},
                {0,0,0,0,0,0,0,0},
                {0,0,0,0,0,0,0,0},
                {1,1,1,1,1,1,1,1},
                {4,2,3,5,6,3,2,4}};
    }
    public Board(){
        initBoard();
        initPiece();
    }

    public String getPieceByName(int row,int col){
        return piece.get(board[row][col]);
    }
    public int getPieceByCode(int row, int col){
        return board[row][col];
    }
    public void movePiece(Square from, Square to) {
        board[to.row()][to.col()] = board[from.row()][from.col()]; // ami a celmezon volt, az "leutodik"
        board[from.row()][from.col()] = EMPTY;
    }
}
