package model;

import java.util.*;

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
    private Square whiteKingPos;
    private Square blackKingPos;
    private int upNext;
    private static final class BoardState{
        private Square enPassantSquare;
        private boolean canCastleWhiteKingSide;
        private boolean canCastleWhiteQueenSide;
        private boolean canCastleBlackKingSide;
        private boolean canCastleBlackQueenSide;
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
        upNext = 1;
        canCastleWhiteKingSide = true;
        canCastleWhiteQueenSide = true;
        canCastleBlackKingSide = true;
        canCastleBlackQueenSide = true;
        blackKingPos = new Square(0,4);
        whiteKingPos = new Square(7,4);
    }
    public Board(){
        initBoard();
        initPiece();
        stateQ = new ArrayDeque<>();
    }

    public Board(Board other) {
        board = new int[SIZE][];
        for (int row = 0; row < SIZE; row++) {
            board[row] = other.board[row].clone();
        }
        canCastleWhiteKingSide = other.canCastleWhiteKingSide;
        canCastleWhiteQueenSide = other.canCastleWhiteQueenSide;
        canCastleBlackKingSide = other.canCastleBlackKingSide;
        canCastleBlackQueenSide = other.canCastleBlackQueenSide;
        enPassantSquare = other.enPassantSquare;
        whiteKingPos = other.whiteKingPos;
        blackKingPos = other.blackKingPos;
        upNext = other.upNext;
        stateQ = new ArrayDeque<>();
    }
    private void endTurn(){
       upNext*=-1;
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
    private void updateKingPos(Square newPos){
        if(upNext == 1){
            whiteKingPos = newPos;
        }
        else{
            blackKingPos = newPos;
        }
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
                if(upNext == 1){ //ha feher akkor egyel lennebb van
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
                if(upNext == 1){ //ha feher akkor egyel lennebb van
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
        if(piece == KING || piece == -KING){
            updateKingPos(to);
        }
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
                if(upNext == -1)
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
                if(upNext == 1)
                    whosePawn = -PAWN;
                board[from.row()][to.col()] = whosePawn;
                break;
            case 5://promotion
                break; //egyelore ures, az eredeti babut kaptuk vissza a move.getMovedPiecebol
        }
        if(piece == KING || piece == -KING){
            updateKingPos(from);
        }
        updateBoardByBoardState(targetState);
    }
    public boolean canCastleBlackKingSide() {
        return canCastleBlackKingSide;
    }

    public boolean canCastleWhiteKingSide() {
        return canCastleWhiteKingSide;
    }

    public boolean canCastleWhiteQueenSide() {
        return canCastleWhiteQueenSide;
    }

    public boolean canCastleBlackQueenSide() {
        return canCastleBlackQueenSide;
    }

    public Square getEnPassantSquare() {
        return enPassantSquare;
    }

    public int getUpNext() {
        return upNext;
    }
    public Square getWhiteKingPos() {
        return whiteKingPos;
    }

    public Square getBlackKingPos() {
        return blackKingPos;
    }
}
