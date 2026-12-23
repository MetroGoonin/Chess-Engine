package model;

import java.awt.event.MouseAdapter;
import java.util.Objects;

public class Move {
    private final Square from;
    private final Square to;
    private final int movedPiece;
    private final int capturePiece;
    private final int moveType;  // lusta vagyok szepre megcsinalni: 1 = normal, 2 = double forward(pawn), 3 = castle, 4 = en passant, 5 = promotion
    private final int promotionPiece;
    public Move(Square from,Square to, int movedPiece,int capturePiece){
        this.to = to;
        this.from = from;
        this.movedPiece = movedPiece;
        this.capturePiece = capturePiece;
        this.moveType = 1;
        this.promotionPiece = -1;
    }
    public Move(Square from,Square to, int movedPiece,int capturePiece,int moveType,int promotionPiece){
        this.to = to;
        this.from = from;
        this.movedPiece = movedPiece;
        this.capturePiece = capturePiece;
        this.moveType = moveType;
        this.promotionPiece = promotionPiece;
    }

    public Square getFrom() {
        return from;
    }

    public int getPromotionPiece() {
        return promotionPiece;
    }

    public int getMoveType() {
        return moveType;
    }

    public int getCapturePiece() {
        return capturePiece;
    }

    public int getMovedPiece() {
        return movedPiece;
    }

    public Square getTo() {
        return to;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return getMovedPiece() == move.getMovedPiece() && getCapturePiece() == move.getCapturePiece() && getMoveType() == move.getMoveType() && getPromotionPiece() == move.getPromotionPiece() && Objects.equals(getFrom(), move.getFrom()) && Objects.equals(getTo(), move.getTo());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getFrom(), getTo(), getMovedPiece(), getCapturePiece(), getMoveType(), getPromotionPiece());
    }

    @Override
    public String toString() {
        return "Move{" +
                "from=" + from +
                ", to=" + to +
                ", movedPiece=" + movedPiece +
                ", capturePiece=" + capturePiece +
                '}';
    }
}
