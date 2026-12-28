package controller;
import audio.SoundManager;
import engine.Engine2;
import model.EvalResult;
import model.Game;
import player.BotPlayer;
import player.HumanPlayer;
import player.Player;
import view.BoardPanel;

import javax.swing.*;

public class GameController {
    private final Game game;
    private final HumanPlayer white;
    private final Player black;
    private final BoardPanel boardPanel;
    private final SoundManager soundManager;

    public GameController(BoardPanel boardPanel,Game game){
        this.game = game;
        this.boardPanel = boardPanel;
        white = new HumanPlayer(boardPanel);
        boardPanel.addMouseListener(white);
        black = new BotPlayer(new Engine2());
        soundManager = SoundManager.getInstance();
        startTurn();
    }

    private void onMove(EvalResult result){
        game.playMove(result.getBestMove());
        boolean checkmate = game.getStatus() == 2;
        soundManager.playMoveSound(result.getBestMove(), checkmate, game.isInCheck());
        if(game.getBoard().getUpNext() == 1)
            boardPanel.setEval((double) result.getEvaluation()/100);
        boardPanel.repaint();
        showResultIfGameOver();
        if(game.getStatus()==1)
            startTurn();
    }

    private void startTurn(){
        int color = game.getBoard().getUpNext();
        if(color == 1) {
            white.requestMove(game,color,this::onMove);
        }
        else{
            black.requestMove(game,color,this::onMove);
        }
    }

    private void showResultIfGameOver() {
        int status = game.getStatus();
        if (status == 2) {
            // matt: aki most kovetkezne, az vesztett
            String winner = game.getBoard().getUpNext() == 1 ? "Black" : "White";
            JOptionPane.showMessageDialog(boardPanel, "Checkmate! " + winner + " wins.");
        } else if (status == 3) {
            JOptionPane.showMessageDialog(boardPanel, "Stalemate, draw.");

        }
    }
}
