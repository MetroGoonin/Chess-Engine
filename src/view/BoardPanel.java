package view;

import model.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BoardPanel extends JPanel {
    public static final int SCALE = 8;
    public static final int SOURCE_SIZE = 80;      // a sakktabla merete
    public static final int SOURCE_BORDER = 8;     // 8 pixel vastag a keret
    public static final int SOURCE_SQUARE = 8;     // 8x8asok a tile-ok

    public static final int BOARD_SIZE = SOURCE_SIZE * SCALE;    // 640
    public static final int BORDER = SOURCE_BORDER * SCALE;      // 64
    public static final int SQUARE_SIZE = SOURCE_SQUARE * SCALE; // 64
    private final Image moveImage;
    private final Image captureImage;
    private final Image checkImage;
    private List<Square> targetSquares = List.of(); // a kijelolt babu celmezoi
    private final JLabel eval;
    // eger pozicio -> oszlop; -1 ha a kereten kattintott
    public int toColumn(int mouseX) {
        int col = (mouseX - BORDER) / SQUARE_SIZE;
        return (mouseX >= BORDER && col < 8) ? col : -1;
    }

    public int toRow(int mouseY) {
        int row = (mouseY - BORDER) / SQUARE_SIZE;
        return (mouseY >= BORDER && row < 8) ? row : -1;
    }

    // mezo bal felso sarka a kepernyon (babuk rajzolasahoz)
    private int squareX(int col) {
        return BORDER + col * SQUARE_SIZE;
    }

    private int squareY(int row) {
        return BORDER + row * SQUARE_SIZE;
    }
    private Game game;
    private final Image boardImage;
    private final PieceImages pieceImages;
    private final Image selectedImage;
    private final Image highlightImage;
    private Square selectedSquare;       // null = nincs kijeloles

    public BoardPanel(Game game) {
        this.game = game;
        boardImage = ImageLoader.loadImage("Assets/board.png");
        this.pieceImages = new PieceImages();
        selectedImage = ImageLoader.loadImage("Assets/Moves/selected.png");
        highlightImage = ImageLoader.loadImage("Assets/Moves/highlight.png");
        moveImage = ImageLoader.loadImage("Assets/Moves/legal_empty.png");
        captureImage = ImageLoader.loadImage("Assets/Moves/legal_capture.png");
        checkImage = ImageLoader.loadImage("Assets/Moves/check.png");
        setPreferredSize(new Dimension(BOARD_SIZE, BOARD_SIZE));
        eval = new JLabel("Evaluation: 0");
        eval.setBackground(new Color(153, 88, 107));
        add(eval);
    }
    public void setEval(double evaluation){
        this.eval.setText("Evaluation: " + evaluation);
    }
    public void setSelectedSquare(Square square) {
        this.selectedSquare = square;
        repaint(); // a kijeloles valtozott, ujra kell rajzolni
    }
    public void setTargetSquares(List<Square> squares) {
        this.targetSquares = squares;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // pixel art eles marad nagyitaskor
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2.drawImage(boardImage, 0, 0, BOARD_SIZE, BOARD_SIZE, this);
        if (selectedSquare != null) {
            g2.drawImage(selectedImage, squareX(selectedSquare.col()), squareY(selectedSquare.row()),
                    SQUARE_SIZE, SQUARE_SIZE, this);
        }
        Move lastMove = game.getLastMove();
        if (lastMove != null) {
            Square from = lastMove.getFrom();
            Square to = lastMove.getTo();
            g2.drawImage(highlightImage, squareX(from.col()), squareY(from.row()), SQUARE_SIZE, SQUARE_SIZE, this);
            g2.drawImage(highlightImage, squareX(to.col()), squareY(to.row()), SQUARE_SIZE, SQUARE_SIZE, this);
        }
        Board board = game.getBoard();
        // celmezok: ures mezon pont, babun keret
        for (Square target : targetSquares) {
            boolean capture = board.getPieceByCode(target.row(), target.col()) != Board.EMPTY;
            g2.drawImage(capture ? captureImage : moveImage, squareX(target.col()), squareY(target.row()),
                    SQUARE_SIZE, SQUARE_SIZE, this);
        }
        // sakk: a soron levo king ala
        if (MoveGenerator.isKingInCheck(board)) {
            Square king = board.getUpNext() == 1 ? board.getWhiteKingPos() : board.getBlackKingPos();
            g2.drawImage(checkImage, squareX(king.col()), squareY(king.row()), SQUARE_SIZE, SQUARE_SIZE, this);
        }
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int code = game.getBoard().getPieceByCode(row, col);
                if (code != Board.EMPTY) {
                    g2.drawImage(pieceImages.get(code), squareX(col), squareY(row),
                            SQUARE_SIZE, SQUARE_SIZE, this);
                }
            }
        }
    }
}