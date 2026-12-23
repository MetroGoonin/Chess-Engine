package view;

import model.Board;
import model.Square;

import javax.swing.*;
import java.awt.*;

public class BoardPanel extends JPanel {
    public static final int SCALE = 8;
    public static final int SOURCE_SIZE = 80;      // a sakktabla merete
    public static final int SOURCE_BORDER = 8;     // 8 pixel vastag a keret
    public static final int SOURCE_SQUARE = 8;     // 8x8asok a tile-ok

    public static final int BOARD_SIZE = SOURCE_SIZE * SCALE;    // 640
    public static final int BORDER = SOURCE_BORDER * SCALE;      // 64
    public static final int SQUARE_SIZE = SOURCE_SQUARE * SCALE; // 64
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
    private final Board board;
    private final Image boardImage;
    private final PieceImages pieceImages;
    private final Image selectedImage;
    private Square selectedSquare;       // null = nincs kijeloles

    public BoardPanel(Board board) {
        this.board = board;
        boardImage = ImageLoader.loadImage("Assets/board.png");
        this.pieceImages = new PieceImages();
        selectedImage = ImageLoader.loadImage("Assets/Moves/selected.png");
        setPreferredSize(new Dimension(BOARD_SIZE, BOARD_SIZE));
    }
    public void setSelectedSquare(Square square) {
        this.selectedSquare = square;
        repaint(); // a kijeloles valtozott, ujra kell rajzolni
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
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                int code = board.getPieceByCode(row, col);
                if (code != Board.EMPTY) {
                    g2.drawImage(pieceImages.get(code), squareX(col), squareY(row),
                            SQUARE_SIZE, SQUARE_SIZE, this);
                }
            }
        }
    }
}