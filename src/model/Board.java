package model;

import java.util.ArrayDeque;
import java.util.Deque;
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
    private Deque<BoardState> stateQ;
    private boolean canCastleWhiteKingSide;
    private boolean canCastleWhiteQueenSide;
    private boolean canCastleBlackKingSide;
    private boolean canCastleBlackQueenSide;
    private Square enPassantSquare;
    private String upNext;
    private class BoardState{
        private Square enPassantSquare;
        public boolean canCastleWhiteKingSide;
        public boolean canCastleWhiteQueenSide;
        public boolean canCastleBlackKingSide;
        public boolean canCastleBlackQueenSide;
        public BoardState(Square enPassantSquare, boolean canCastleWhiteKingSide, boolean canCastleWhiteQueenSide, boolean canCastleBlackKingSide, boolean canCastleBlackQueenSide) {
            this.enPassantSquare = enPassantSquare;
            this.canCastleWhiteKingSide = canCastleWhiteKingSide;
            this.canCastleWhiteQueenSide = canCastleWhiteQueenSide;
            this.canCastleBlackKingSide = canCastleBlackKingSide;
            this.canCastleBlackQueenSide = canCastleBlackQueenSide;
        }
    }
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
        upNext = "White";
        canCastleWhiteKingSide = true;
        canCastleWhiteQueenSide = true;
        canCastleBlackKingSide = true;
        canCastleBlackQueenSide = true;
    }
    public Board(){
        initBoard();
        initPiece();
        stateQ = new ArrayDeque<>();
    }
    private void endTurn(){
        if(upNext.equals("White")){
            upNext = "Black";
        }
        else{
            upNext = "White";
        }
    }
    public String getPieceByName(int row,int col){
        return piece.get(board[row][col]);
    }
    public int getPieceByCode(int row, int col){
        return board[row][col];
    }
    private void updateBoardByBoardState(BoardState state){
        enPassantSquare = state.enPassantSquare;
        canCastleWhiteKingSide = state.canCastleWhiteKingSide;
        canCastleWhiteQueenSide = state.canCastleWhiteQueenSide;
        canCastleBlackQueenSide = state.canCastleBlackQueenSide;
        canCastleBlackKingSide = state.canCastleBlackKingSide;
    }
    private void castleRightHelper(Square sqr){
        if(sqr.row() == 7){
            if(sqr.col() == 0){
                canCastleWhiteQueenSide = false;
            }
            else if(sqr.col() == 7){
                canCastleWhiteKingSide = false;
            }
        }
        else if(sqr.row() == 0){
            if(sqr.col() == 0){
                canCastleBlackQueenSide = false;
            }
            else if(sqr.col() == 7){
                canCastleBlackKingSide = false;
            }
        }
    }
    private void updateCastleRights(Move move){
        Square to = move.getTo();
        Square from = move.getFrom();
        int piece = move.getMovedPiece();
        switch (piece){
            case KING:
                canCastleWhiteKingSide = false;
                canCastleWhiteQueenSide = false;
                break;
            case -KING:
                canCastleBlackKingSide = false;
                canCastleBlackQueenSide = false;
                break;
        }
        castleRightHelper(to);
        castleRightHelper(from);
    }
    public void makeMove(Move move){
        BoardState oldState = new BoardState(enPassantSquare,canCastleWhiteKingSide,canCastleWhiteQueenSide,canCastleBlackKingSide,canCastleBlackQueenSide);
        stateQ.push(oldState); //elmentjuk a tabla allapotat a lepes elott
        Square to = move.getTo();
        Square from = move.getFrom();
        int piece = board[from.row()][from.col()];
        board[from.row()][from.col()] = EMPTY;
        enPassantSquare = null;
        switch (move.getMoveType()){
            case 2: //double forward with pawn
                int passantRow = to.row();
                int passantCol = to.col();
                if(upNext.equals("White")){ //ha feher akkor egyel lennebb van
                    passantRow++;
                }
                else { //ha fekete egyel fennebb
                    passantRow--;
                }
                enPassantSquare = new Square(passantRow,passantCol);
                break;
            case 3://castle
                int rookToRow = to.row();
                int rookToCol = to.col();
                if(rookToCol == 2) { //queenside jobbra egyel
                    rookToCol++;
                    board[rookToRow][rookToCol-3] = EMPTY; //toroljuk a bastyat a sarokbol
                    board[rookToRow][rookToCol] = piece > 0 ? ROOK:-ROOK; //lerakjuk a kiraly melle
                }
                else{ //kingside balra egyel
                    rookToCol--;
                    board[rookToRow][rookToCol+2] = EMPTY; //toroljuk a bastyat a sarokbol
                    board[rookToRow][rookToCol] =  piece > 0 ? ROOK:-ROOK; //lerakjuk a kiraly melle
                }
                break;
            case 4://enpassant
                int captureRow = to.row();
                int captureCol = to.col();
                if(upNext.equals("White")){ //ha feher akkor egyel lennebb van
                    captureRow++;
                }
                else { //ha fekete egyel fennebb
                    captureRow--;
                }
                //toroljuk a pawn-t amit enpassantal elvettunk
                board[captureRow][captureCol] = EMPTY;
                break;
            case 5://promotion
                piece = move.getPromotionPiece(); // atalitjuk a pawn-t a kivalasztott promotion babura
                break;
        }
        updateCastleRights(move);
        board[to.row()][to.col()] = piece; //mozgatjuk a babut az uj poziciojara

        endTurn();
    }
    public void unmakeMove(Move move){
        endTurn();
        Square to = move.getTo();
        Square from = move.getFrom();
        BoardState targetState = stateQ.pop();
        int piece = move.getMovedPiece();
        int capturePiece = move.getCapturePiece();
        board[to.row()][to.col()] = capturePiece;
        board[from.row()][from.col()] = piece;
        switch (move.getMoveType()){
            case 2: //double forward with pawn
                break; //egyelore ures, az enpassantot boardState alapjan allitjuk
            case 3://castle
                //bastya visszahelyezese
                int whoseRook = ROOK;
                if(upNext.equals("Black"))
                    whoseRook = -ROOK;
                if(to.col() == 2){
                    board[to.row()][0] = whoseRook;
                    board[to.row()][3] = EMPTY; //toroljuk a bastyat a kiraly mellol
                }
                else {
                    board[to.row()][7] = whoseRook;
                    board[to.row()][5] = EMPTY; //toroljuk a bastyat a kiraly mellol
                }
                break;
            case 4://enpassant
                int whosePawn = PAWN;
                if(upNext.equals("White"))
                    whosePawn = -PAWN;
                board[from.row()][to.col()] = whosePawn;
                break;
            case 5://promotion
                break; //egyelore ures, az eredeti babut kaptuk vissza a move.getMovedPiecebol
        }
        updateBoardByBoardState(targetState);
    }
    public boolean isCanCastleBlackKingSide() {
        return canCastleBlackKingSide;
    }

    public boolean isCanCastleWhiteKingSide() {
        return canCastleWhiteKingSide;
    }

    public boolean isCanCastleWhiteQueenSide() {
        return canCastleWhiteQueenSide;
    }

    public boolean isCanCastleBlackQueenSide() {
        return canCastleBlackQueenSide;
    }

    public Square getEnPassantSquare() {
        return enPassantSquare;
    }

    public String getUpNext() {
        return upNext;
    }
}
