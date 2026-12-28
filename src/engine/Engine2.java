package engine;

import model.Board;
import model.EvalResult;
import model.Move;
import model.MoveGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.lang.Math.max;
import static java.lang.Math.min;

//search: minmax search + alpha beta pruning, sorted traversal: captures first, ordered
//eval: material + piece square tables
public class Engine2 implements Engine{
    private static final int[][] PAWN_TABLE = {
            {  0,   0,   0,   0,   0,   0,   0,   0},
            { 50,  50,  50,  50,  50,  50,  50,  50},
            { 10,  10,  20,  30,  30,  20,  10,  10},
            {  5,   5,  10,  25,  25,  10,   5,   5},
            {  0,   0,   0,  20,  20,   0,   0,   0},
            {  5,  -5, -10,   0,   0, -10,  -5,   5},
            {  5,  10,  10, -20, -20,  10,  10,   5},
            {  0,   0,   0,   0,   0,   0,   0,   0}
    };
    private static final int[][] KNIGHT_TABLE = {
            {-50, -40, -30, -30, -30, -30, -40, -50},
            {-40, -20,   0,   0,   0,   0, -20, -40},
            {-30,   0,  10,  15,  15,  10,   0, -30},
            {-30,   5,  15,  20,  20,  15,   5, -30},
            {-30,   0,  15,  20,  20,  15,   0, -30},
            {-30,   5,  10,  15,  15,  10,   5, -30},
            {-40, -20,   0,   5,   5,   0, -20, -40},
            {-50, -40, -30, -30, -30, -30, -40, -50}
    };
    private static final int[][] BISHOP_TABLE = {
            {-20, -10, -10, -10, -10, -10, -10, -20},
            {-10,   0,   0,   0,   0,   0,   0, -10},
            {-10,   0,   5,  10,  10,   5,   0, -10},
            {-10,   5,   5,  10,  10,   5,   5, -10},
            {-10,   0,  10,  10,  10,  10,   0, -10},
            {-10,  10,  10,  10,  10,  10,  10, -10},
            {-10,   5,   0,   0,   0,   0,   5, -10},
            {-20, -10, -10, -10, -10, -10, -10, -20}
    };
    private static final int[][] ROOK_TABLE = {
            {  0,   0,   0,   0,   0,   0,   0,   0},
            {  5,  10,  10,  10,  10,  10,  10,   5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            { -5,   0,   0,   0,   0,   0,   0,  -5},
            {  0,   0,   0,   5,   5,   0,   0,   0}
    };
    private static final int[][] QUEEN_TABLE = {
            {-20, -10, -10,  -5,  -5, -10, -10, -20},
            {-10,   0,   0,   0,   0,   0,   0, -10},
            {-10,   0,   5,   5,   5,   5,   0, -10},
            { -5,   0,   5,   5,   5,   5,   0,  -5},
            {  0,   0,   5,   5,   5,   5,   0,  -5},
            {-10,   5,   5,   5,   5,   5,   0, -10},
            {-10,   0,   5,   0,   0,   0,   0, -10},
            {-20, -10, -10,  -5,  -5, -10, -10, -20}
    };
    private static final int[][] KING_TABLE = {
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-30, -40, -40, -50, -50, -40, -40, -30},
            {-20, -30, -30, -40, -40, -30, -30, -20},
            {-10, -20, -20, -20, -20, -20, -20, -10},
            { 20,  20,   0,   0,   0,   0,  20,  20},
            { 20,  30,  10,   0,   0,  10,  30,  20}
    };
    private static final Map<Integer,Integer> VALUES = Map.of(Board.PAWN, 100, Board.QUEEN, 900, Board.ROOK,500, Board.BISHOP, 300,Board.KNIGHT, 300, Board.KING, 0);
    private static final Map<Integer,int[][]> HEATMAP =Map.of(Board.PAWN, PAWN_TABLE, Board.QUEEN, QUEEN_TABLE, Board.ROOK,ROOK_TABLE, Board.BISHOP, BISHOP_TABLE,Board.KNIGHT, KNIGHT_TABLE, Board.KING, KING_TABLE);
    private static final int MAX_DEPTH = 6;
    private static final int MATE = 100000;
    private static final int INFINITY = 1000000;
    public static int evaluate(Board board){
        int eval = 0;
        for(int i=0;i<Board.SIZE;i++){
            for(int j=0;j<Board.SIZE;j++){
                if(board.getPieceByCode(i,j) != Board.EMPTY){
                    if(board.getPieceByCode(i,j) > 0){
                        eval += VALUES.get(Math.abs(board.getPieceByCode(i,j))) + HEATMAP.get(Math.abs(board.getPieceByCode(i,j)))[i][j];
                    }
                    else {
                        eval -= VALUES.get(Math.abs(board.getPieceByCode(i,j))) + HEATMAP.get(Math.abs(board.getPieceByCode(i,j)))[7-i][j];
                    }

                }
            }
        }
        return eval;
    }
    private static boolean isCapture(Move move){
        return move.getMoveType() == 4 || move.getCapturePiece() != Board.EMPTY;
    }
    private static int calculateValue(Move captureMove){
        int pieceVal = VALUES.get(Math.abs(captureMove.getMovedPiece()));
        int capturedPieceVal;
        if(captureMove.getMoveType() == 4) {
            capturedPieceVal = VALUES.get(Board.PAWN);
        }
        else {
            capturedPieceVal = VALUES.get(Math.abs(captureMove.getCapturePiece()));
        }
        return capturedPieceVal - (pieceVal/2);
    }
    private static int compareMoves(Move move1,Move move2){
        boolean isCapture1 = isCapture(move1);
        boolean isCapture2 = isCapture(move2);
        if(isCapture1 && !isCapture2)
            return -1;
        else if(!isCapture1 && isCapture2)
            return 1;
        else if(!isCapture1 && !isCapture2)
            return 0;
        else{
            int value1 = calculateValue(move1);
            int value2 = calculateValue(move2);
            if(value1 > value2)
                return -1;
            else if(value1 < value2)
                return 1;
            return 0;
        }
    }
    private static List<Move> sortLegalMoves(List<Move> moves){
        List<Move> sorted = new ArrayList<>(moves);
        sorted.sort(Engine2::compareMoves);
        return sorted;
    }
    private static int minmax(Board board,int depth, int alpha, int beta) {
        List<Move> moves =sortLegalMoves(MoveGenerator.getLegalMoves(board));
        if(moves.isEmpty()){
            return MoveGenerator.isKingInCheck(board) ? -MATE * board.getUpNext() : 0;
        }
        if (depth == 0)
            return evaluate(board);
        int best;
        if(board.getUpNext() == 1){
            best = -INFINITY;
            for(Move move : moves){
                board.makeMove(move);
                int score = minmax(board, depth - 1,alpha, beta);
                board.unmakeMove(move);
                best = max(best, score);
                alpha = max(alpha, best);
                if(beta <= alpha)
                    break;
            }
        }
        else{
            best = INFINITY;
            for(Move move : moves){
                board.makeMove(move);
                int score = minmax(board, depth - 1, alpha, beta);
                board.unmakeMove(move);
                best = min(best, score);
                beta = min(beta, best);
                if(beta <= alpha)
                    break;
            }
        }
        return best;
    }
    @Override
    public EvalResult getEval(Board board){
        List<Move> moves =sortLegalMoves(MoveGenerator.getLegalMoves(board));
        if(moves.isEmpty()){
            return null;
        }
        int best;
        Move bestMove;
        if(board.getUpNext() == 1){
            best = -INFINITY;
            bestMove = moves.getFirst();
            for(Move move : moves){
                board.makeMove(move);
                int score = minmax(board, MAX_DEPTH-1,best,INFINITY);
                board.unmakeMove(move);
                if(score > best){
                    best = score;
                    bestMove = move;
                }
            }
        }
        else{
            best = INFINITY;
            bestMove = moves.getFirst();
            for(Move move : moves){
                board.makeMove(move);
                int score = minmax(board, MAX_DEPTH-1,-INFINITY,best);
                board.unmakeMove(move);
                if(score < best){
                    best = score;
                    bestMove = move;
                }
            }
        }
        return new EvalResult(bestMove,best);
    }
}
