package model;

public class EvalResult {
    private Move bestMove;
    private int evaluation;
    public EvalResult(Move bestMove,int evaluation){
        this.bestMove = bestMove;
        this.evaluation = evaluation;
    }

    public Move getBestMove() {
        return bestMove;
    }

    public int getEvaluation() {
        return evaluation;
    }
}
