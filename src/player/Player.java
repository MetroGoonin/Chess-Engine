package player;

import model.EvalResult;
import model.Game;
import model.Move;

import java.util.function.Consumer;

public interface Player {
    void requestMove(Game game, int color, Consumer<EvalResult> playMove);
}
