package engine;

import model.Board;
import model.EvalResult;
import model.Move;
import player.BotPlayer;

public interface Engine {
    public EvalResult getEval(Board board);
}
