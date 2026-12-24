package model;
import java.util.ArrayList;
import java.util.List;

//holy aura
public class MoveGenerator {
    private static final int[] knightMovX = new int[] {-1,-2,-2,-1,1,2,2,1};
    private static final int[] knightMovY = new int[] {2,1,-1,-2,-2,-1,1,2};
    private static final int[] horizontalVerticalX = new int[] {1,-1,0,0};
    private static final int[] horizontalVerticalY = new int[] {0,0,-1,1};
    private static final int[] diagonalX = new int[] {1,1,-1,-1};
    private static final int[] diagonalY = new int[] {1,-1,1,-1};
    private static final int[] neighX = new int[] {-1,-1,-1,0,1,1,1,0};
    private static final int[] neighY = new int[] {1,0,-1,-1,-1,0,1,1};
    public static List<Move> getLegalMoves(Board board){
       return getPseudoLegalMoves(board).stream()
               .filter((move -> isLegal(move, board)))
               .toList();
    }
    public static boolean isKingInCheck(Board board){
        int color = board.getUpNext();
        Square kingPos;
        if(color == 1){
            kingPos = board.getWhiteKingPos();
        }
        else{
            kingPos = board.getBlackKingPos();
        }
        return isSquareAttacked(kingPos,color,board);
    }
    private static List<Move> getPseudoLegalMoves(Board board){
        List<Move> pseudoLegalMoves = new ArrayList<>();
        int color = board.getUpNext();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int piece = board.getPieceByCode(row, col);
                if (piece * color <= 0) {
                    continue; // ures mezo vagy az ellenfel babuja
                }
                Square pos = new Square(row, col);
                switch (Math.abs(piece)) {
                    case Board.PAWN -> addPawnMoves( pos, color, board, pseudoLegalMoves);
                    case Board.KING -> addKingMoves(pos, color, board, pseudoLegalMoves);
                    case Board.QUEEN -> {
                        addSlidingMoves(pos, color, board, pseudoLegalMoves, diagonalX, diagonalY);
                        addSlidingMoves(pos, color, board, pseudoLegalMoves, horizontalVerticalX,horizontalVerticalY);
                    }
                    case Board.ROOK -> addSlidingMoves(pos, color, board, pseudoLegalMoves, horizontalVerticalX,horizontalVerticalY);
                    case Board.BISHOP -> addSlidingMoves(pos, color, board, pseudoLegalMoves, diagonalX, diagonalY);
                    case Board.KNIGHT -> addKnightMoves(pos, color, board, pseudoLegalMoves);
                }
            }
        }
        return pseudoLegalMoves;
    }
    private static boolean isLegal(Move move, Board board){
        int color = board.getUpNext();
        board.makeMove(move);
        Square kingPos;
        if(color == 1){ //feher
            kingPos = board.getWhiteKingPos();
        }
        else{ //fekete
            kingPos = board.getBlackKingPos();
        }
        if(isSquareAttacked(kingPos,color,board)){
            board.unmakeMove(move);
            return false;
        }
        else{
            board.unmakeMove(move);
            return true;
        }
    }
    private static void addPawnMoves(Square pos,int color,Board board, List<Move> moves){
        if(color == 1){ //white
            //forward moves
            if(board.getPieceByCode(pos.row()-1,pos.col()) == Board.EMPTY){
                if(pos.row() == 1){ //promotions
                    moves.add(new Move(pos,new Square(pos.row()-1, pos.col()),Board.PAWN,Board.EMPTY,5,Board.QUEEN));
                    moves.add(new Move(pos,new Square(pos.row()-1, pos.col()),Board.PAWN,Board.EMPTY,5,Board.KNIGHT));
                    moves.add(new Move(pos,new Square(pos.row()-1, pos.col()),Board.PAWN,Board.EMPTY,5,Board.ROOK));
                    moves.add(new Move(pos,new Square(pos.row()-1, pos.col()),Board.PAWN,Board.EMPTY,5,Board.BISHOP));
                }
                else{
                    moves.add(new Move(pos,new Square(pos.row()-1, pos.col()),Board.PAWN,Board.EMPTY));
                }
                if(pos.row() == 6  && board.getPieceByCode(pos.row()-2,pos.col()) == Board.EMPTY)
                    moves.add(new Move(pos,new Square(pos.row()-2, pos.col()),Board.PAWN,Board.EMPTY,2,Board.EMPTY));
            }
            //simple diagonal captures
            Square captureLeft = new Square(pos.row()-1, pos.col()-1);
            Square captureRight = new Square(pos.row()-1, pos.col()+1);
            if(!outOfBounds(captureLeft) && board.getPieceByCode(captureLeft.row(),captureLeft.col())<0){
                if(pos.row() == 1){
                    moves.add(new Move(pos,captureLeft,Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,Board.QUEEN));
                    moves.add(new Move(pos,captureLeft,Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,Board.ROOK));
                    moves.add(new Move(pos,captureLeft,Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,Board.BISHOP));
                    moves.add(new Move(pos,captureLeft,Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,Board.KNIGHT));
                }
                else{
                    moves.add(new Move(pos,captureLeft,Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col())));
                }
            }
            if(!outOfBounds(captureRight) && board.getPieceByCode(captureRight.row(),captureRight.col())<0) {
                if(pos.row() == 1){
                    moves.add(new Move(pos,captureRight,Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,Board.QUEEN));
                    moves.add(new Move(pos,captureRight,Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,Board.ROOK));
                    moves.add(new Move(pos,captureRight,Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,Board.BISHOP));
                    moves.add(new Move(pos,captureRight,Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,Board.KNIGHT));
                }
                else{
                    moves.add(new Move(pos,captureRight,Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col())));
                }
            }
            //en passant
            Square ep = board.getEnPassantSquare();
            if(ep != null && ep.row() == pos.row()-1 && Math.abs(ep.col()-pos.col()) == 1){ //csak elore, atlosan
                moves.add(new Move(pos,ep, Board.PAWN,Board.EMPTY,4,Board.EMPTY));
            }
        }
        else{ //black
            //forward moves
            if(board.getPieceByCode(pos.row()+1,pos.col()) == Board.EMPTY){
                if(pos.row() == 6){ //promotions
                    moves.add(new Move(pos,new Square(pos.row()+1, pos.col()),-Board.PAWN,Board.EMPTY,5,-Board.QUEEN));
                    moves.add(new Move(pos,new Square(pos.row()+1, pos.col()),-Board.PAWN,Board.EMPTY,5,-Board.ROOK));
                    moves.add(new Move(pos,new Square(pos.row()+1, pos.col()),-Board.PAWN,Board.EMPTY,5,-Board.BISHOP));
                    moves.add(new Move(pos,new Square(pos.row()+1, pos.col()),-Board.PAWN,Board.EMPTY,5,-Board.KNIGHT));
                }
                else{
                    moves.add(new Move(pos,new Square(pos.row()+1, pos.col()),-Board.PAWN,Board.EMPTY));
                }
                if(pos.row() == 1  &&board.getPieceByCode(pos.row()+2,pos.col()) == Board.EMPTY)
                    moves.add(new Move(pos,new Square(pos.row()+2, pos.col()),-Board.PAWN,Board.EMPTY,2,Board.EMPTY));
            }
            //simple diagonal captures
            Square captureLeft = new Square(pos.row()+1, pos.col()-1);
            Square captureRight = new Square(pos.row()+1, pos.col()+1);
            if(!outOfBounds(captureLeft) && board.getPieceByCode(captureLeft.row(),captureLeft.col())>0){
                if(pos.row() == 6){
                    moves.add(new Move(pos,captureLeft,-Board.PAWN ,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,-Board.QUEEN));
                    moves.add(new Move(pos,captureLeft,-Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,-Board.ROOK));
                    moves.add(new Move(pos,captureLeft,-Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,-Board.BISHOP));
                    moves.add(new Move(pos,captureLeft,-Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col()),5,-Board.KNIGHT));
                }
                else{
                    moves.add(new Move(pos,captureLeft,-Board.PAWN,board.getPieceByCode(captureLeft.row(),captureLeft.col())));
                }
            }
            if(!outOfBounds(captureRight) && board.getPieceByCode(captureRight.row(),captureRight.col())>0) {
                if(pos.row() == 6){
                    moves.add(new Move(pos,captureRight,-Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,-Board.QUEEN));
                    moves.add(new Move(pos,captureRight,-Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,-Board.ROOK));
                    moves.add(new Move(pos,captureRight,-Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,-Board.BISHOP));
                    moves.add(new Move(pos,captureRight,-Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col()),5,-Board.KNIGHT));
                }
                else{
                    moves.add(new Move(pos,captureRight,-Board.PAWN,board.getPieceByCode(captureRight.row(),captureRight.col())));
                }
            }
            //en passant
            Square ep = board.getEnPassantSquare();
            if(ep != null && ep.row() == pos.row()+1 && Math.abs(ep.col()-pos.col()) == 1){ //csak elore, atlosan
                moves.add(new Move(pos,ep, -Board.PAWN,Board.EMPTY,4,Board.EMPTY));
            }
        }
    }
    private static void addKingMoves(Square pos, int color, Board board,List<Move> moves){
            for(int i=0;i<8;i++){
                Square to = new Square(pos.row()+neighX[i],pos.col()+neighY[i]);
                if(!outOfBounds(to) && board.getPieceByCode(to.row(),to.col()) * color <= 0){
                    moves.add(new Move(pos,to,Board.KING*color,board.getPieceByCode(to.row(),to.col())));

                }
            }
            if(color == 1 && board.canCastleWhiteKingSide() && board.getPieceByCode(7,5) == Board.EMPTY && board.getPieceByCode(7,6) == Board.EMPTY && !isSquareAttacked(new Square(7,4),1,board) && !isSquareAttacked(new Square(7,5),1,board)){
            moves.add(new Move(pos,new Square(7,6),Board.KING,Board.EMPTY,3,Board.EMPTY));
            }
            if(color == 1 && board.canCastleWhiteQueenSide() && board.getPieceByCode(7,3) == Board.EMPTY && board.getPieceByCode(7,2) == Board.EMPTY && board.getPieceByCode(7,1) == Board.EMPTY && !isSquareAttacked(new Square(7,4),1,board)&& !isSquareAttacked(new Square(7,3),1,board)){
            moves.add(new Move(pos,new Square(7,2),Board.KING,Board.EMPTY,3,Board.EMPTY));
            }
            if(color == -1 && board.canCastleBlackKingSide() && board.getPieceByCode(0,5) == Board.EMPTY && board.getPieceByCode(0,6) == Board.EMPTY&& !isSquareAttacked(new Square(0,4),-1,board) && !isSquareAttacked(new Square(0,5),-1,board)){
            moves.add(new Move(pos,new Square(0,6),-Board.KING,Board.EMPTY,3,Board.EMPTY));
            }
            if(color == -1 && board.canCastleBlackQueenSide() && board.getPieceByCode(0,3) == Board.EMPTY && board.getPieceByCode(0,2) == Board.EMPTY && board.getPieceByCode(0,1) == Board.EMPTY && !isSquareAttacked(new Square(0,4),-1,board)&& !isSquareAttacked(new Square(0,3),-1,board)){
              moves.add(new Move(pos,new Square(0,2),-Board.KING,Board.EMPTY,3,Board.EMPTY));
            }
        }

    private static void addKnightMoves(Square pos,int color,Board board,List<Move> moves){
        for(int i=0;i<8;i++){
            Square to = new Square(pos.row() + knightMovX[i], pos.col() + knightMovY[i]);
            if(!outOfBounds(to) && board.getPieceByCode(to.row(),to.col()) * color <= 0){
                moves.add(new Move(pos,to,Board.KNIGHT*color,board.getPieceByCode(to.row(),to.col())));
            }
        }
    }
    private static void addSlidingMoves(Square pos,int color,Board board,List<Move> moves,int[] dirX,int[] dirY){
        int piece = board.getPieceByCode(pos.row(),pos.col());
        for(int i=0;i<4;i++){
            int offset = 1;
            boolean foundNewMove = true;
            while(foundNewMove){
                foundNewMove = false;
                Square to = new Square(pos.row()+(dirX[i]*offset), pos.col()+(dirY[i]*offset));
                if(validateAndAdd(pos,to,piece,color,board,moves)){
                    foundNewMove = true;
                }
                offset++;
            }
        }
    }
    private static boolean isSquareAttacked(Square pos,int color, Board board){
        //is the enemy king on an adjacent square?
        for(int i=0;i<8;i++){
            Square neighbour = new Square(pos.row()+neighX[i], pos.col()+neighY[i]);
            if(!outOfBounds(neighbour)){
                int piece = board.getPieceByCode(neighbour.row(),neighbour.col());
                if(piece == -Board.KING * color)
                    return true;
            }
        }
        //is there a knight on the 8 possible positions?
        for(int i=0;i<8;i++) {
            Square knightSquare = new Square(pos.row()+knightMovX[i],pos.col()+knightMovY[i]);
            if(!outOfBounds(knightSquare)){
                int piece = board.getPieceByCode(knightSquare.row(),knightSquare.col());
                if(piece == -Board.KNIGHT * color)
                    return true;
            }
        }
        //is the square under attack horizontally or vertically by an enemy queen or rook?
        for(int i=0;i<4;i++){
            int piece = firstPieceInDirection(pos,horizontalVerticalX[i], horizontalVerticalY[i], board);
            if(piece == -Board.QUEEN * color || piece == -Board.ROOK * color)
                return true;
        }
        //is the square under attack diagonally by an enemy queen or bishop?
        for(int i=0;i<4;i++){
            int piece = firstPieceInDirection(pos,diagonalX[i],diagonalY[i], board);
            if(piece == -Board.QUEEN * color || piece == -Board.BISHOP * color)
                    return true;
        }
        //is the square under attack by a pawn
        Square left, right;
        if(color == 1){//white
             left = new Square(pos.row()-1,pos.col()-1);
             right = new Square(pos.row()-1,pos.col()+1);
        }
        else{ //black
            left = new Square(pos.row()+1,pos.col()-1);
            right = new Square(pos.row()+1,pos.col()+1);
        }
        if(!outOfBounds(left)){
            int leftPiece = board.getPieceByCode(left.row(),left.col());
            if(leftPiece == -Board.PAWN * color)
                return true;
        }
        if(!outOfBounds(right)){
            int rightPiece = board.getPieceByCode(right.row(),right.col());
            if(rightPiece == -Board.PAWN * color)
                return true;
        }
       return false;
    }
    private static int firstPieceInDirection(Square pos,int dirX,int dirY, Board board){
        int offset = 1;
        int piece = Board.EMPTY;
        boolean foundPiece = false;
        while(!foundPiece){
            Square current = new Square(pos.row() + (dirX * offset), pos.col()+ (dirY * offset));
            if(outOfBounds(current))
                return Board.EMPTY;
            piece = board.getPieceByCode(current.row(),current.col());
            if(piece != Board.EMPTY)
                foundPiece = true;
            offset++;
        }
        return piece;
    }
    private static boolean validateAndAdd(Square pos,Square to,int piece,int color,Board board,List<Move> moves){
        if(outOfBounds(to)){
            return false;
        }
        int toPiece = board.getPieceByCode(to.row(),to.col());
        if (toPiece * color <= 0) {
            moves.add(new Move(pos, to, piece, toPiece));
            return toPiece == Board.EMPTY; // ha van babu akkor false, mert maskepp tovabblep
        }
        return false;
    }
    private static boolean outOfBounds(Square pos){
        return pos.row() < 0 || pos.col() < 0 || pos.row() >= Board.SIZE || pos.col() >= Board.SIZE;
    }

}
