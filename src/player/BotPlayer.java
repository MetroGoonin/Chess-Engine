package player;

import engine.Engine;
import engine.Engine1;
import engine.Engine2;
import model.Board;
import model.EvalResult;
import model.Game;
import model.Move;

import javax.swing.*;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class BotPlayer implements Player{
    private final Engine engine;
    public BotPlayer(Engine engine){
        this.engine = engine;
    }
    @Override
    public void requestMove(Game game, int color, Consumer<EvalResult> playMove) {
        Board copy = new Board(game.getBoard());
        new SwingWorker<EvalResult, Void>() {          // <eredmeny tipusa, kozbenso ertesitesek tipusa>
            @Override
            protected EvalResult doInBackground() {    // hatterszalon fut
                return engine.getEval(copy);          // a lassu munka; Swinghez itt nem nyulunk
            }
            @Override
            protected void done() {      // az EDT-n fut, amikor a hatterszal vegzett
                try {
                    EvalResult result = get();         // a doInBackground visszateresi erteke
                    if(result != null){
                        playMove.accept(result);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {    // ha a doInBackground kivetelt dobott
                    System.err.println("Engine hiba: " + e.getCause());
                }
            }
        }.execute();
    }
}
