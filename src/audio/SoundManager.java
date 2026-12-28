package audio;

import model.Board;
import model.Move;
import model.Square;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class SoundManager {
    private static final SoundManager INSTANCE = new SoundManager();
    private static final String DIR = "Assets/Audio/";
    private static Map<String, Clip[]> sound;
    private Clip lobbyMusic;
    private final Random rand = new Random();
    private SoundManager(){//singleton
       sound = new HashMap<>();
       lobbyMusic = loadClip("Last_Pawn_Lullaby.wav");
       storeSound("bishop_capture","Bishop/bishop_capture.wav");
       storeSound("bishop_move","Bishop/bishop_move.wav");
       storeSound("king1","King/king1.wav");
       storeSound("king2","King/king2.wav");
       storeSound("king3","King/king3.wav");
       storeSound("king4","King/king4.wav");
       storeSound("king5","King/king5.wav");
       storeSound("king6","King/king6.wav");
       storeSound("king7","King/king7.wav");
       storeSound("king8","King/king8.wav");
       storeSound("king_capture","King/king_capture.wav");
       storeSound("knight_capture","Knight/knight_capture.wav");
       storeSound("knight_move","Knight/knight_move.wav");
       storeSound("pawn1","Pawn/pawn1.wav");
       storeSound("pawn2","Pawn/pawn2.wav");
       storeSound("pawn3","Pawn/pawn3.wav");
       storeSound("pawn4","Pawn/pawn4.wav");
       storeSound("pawn5","Pawn/pawn5.wav");
       storeSound("pawn6","Pawn/pawn6.wav");
       storeSound("promotion","Pawn/promotion.wav");
       storeSound("queen_capture","Queen/queen_capture.wav");
       storeSound("queen_move1","Queen/queen_move1.wav");
       storeSound("queen_move2","Queen/queen_move2.wav");
       storeSound("rook_capture","Rook/rook_capture.wav");
       storeSound("rook_move","Rook/rook_move.wav");
       storeSound("check","check.wav");
       storeSound("checkmate","checkmate.wav");
    }
    public static SoundManager getInstance(){
        return INSTANCE;
    }
    public void playMoveSound(Move move, boolean isCheckmate, boolean isCheck){
        //priority: checkmate>check>promotion>capture>move
        if(isCheckmate){
            playSound("checkmate");
            return;
        }
        if(isCheck){
            playSound("check");
            return;
        }
        if(move.getMoveType() == 5){
            playSound("promotion");
            return;
        }
        int movedPiece = move.getMovedPiece();
        int capturedPiece = move.getCapturePiece();
        switch (movedPiece){
            case Board.BISHOP, -Board.BISHOP -> {
                if(capturedPiece != Board.EMPTY) {
                    playSound("bishop_capture");
                }
                else{
                    playSound("bishop_move");
                }
            }
            case Board.KNIGHT, -Board.KNIGHT -> {
                if(capturedPiece != Board.EMPTY) {
                    playSound("knight_capture");
                }
                else{
                    playSound("knight_move");
                }
            }
            case Board.ROOK, -Board.ROOK -> {
                if(capturedPiece != Board.EMPTY) {
                    playSound("rook_capture");
                }
                else{
                    playSound("rook_move");
                }
            }
            case Board.QUEEN, -Board.QUEEN -> {
                if(capturedPiece != Board.EMPTY){
                    playSound("queen_capture");
                }
                else{
                    playSound("queen_move" + (rand.nextInt(2)+1));
                }
            }
            case Board.KING -> {
                if(capturedPiece != Board.EMPTY){
                    playSound("king_capture");
                }
                else{
                    Square to = move.getTo();
                    playSound("king" + (8 - to.row()));
                }
            }
            case -Board.KING -> {
                if(capturedPiece != Board.EMPTY){
                    playSound("king_capture");
                }
                else{
                    Square to = move.getTo();
                    playSound("king" + (to.row() + 1));
                }
            }
            case Board.PAWN -> {
                Square to = move.getTo();
                playSound("pawn" + (6 - to.row()));
            }
            case -Board.PAWN -> {
                Square to = move.getTo();
                playSound("pawn" + (to.row()-1));
            }
        }
    }
    private void playSound(String key) {
        Clip[] clips = sound.get(key);
        if (clips == null) {
            return;
        }
        Clip clip = clips[0].isRunning() ? clips[1] : clips[0]; // a szabad peldany
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }
    public void startMusic() {
        if (lobbyMusic != null) {
            lobbyMusic.setFramePosition(0);
            lobbyMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }
    public void stopMusic() {
        if (lobbyMusic != null) {
            lobbyMusic.stop();
        }
    }
    private void storeSound(String key, String file) {
        Clip first = loadClip(file);
        Clip second = loadClip(file); // masodik peldany, hogy ket lejatszas atfedhesse egymast
        if (first != null && second != null) {
            sound.put(key, new Clip[] {first, second});
        }
    }
    private Clip loadClip(String file){
        try(AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(new File(DIR + file))) {
            Clip clip = AudioSystem.getClip();
            clip.open(audioInputStream);
            return clip;
        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException | IllegalArgumentException e) {
            System.out.println("IO error");
            return null;
        }
    }
}
