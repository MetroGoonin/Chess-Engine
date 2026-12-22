package view;

import java.awt.*;

// kod -> kep; a tomb indexe kod + 6, mert a kodok -6..6 kozottiek
public class PieceImages {
    private static final String[] NAMES = {
            "black_king", "black_queen", "black_rook", "black_bishop", "black_knight", "black_pawn",
            null,
            "white_pawn", "white_knight", "white_bishop", "white_rook", "white_queen", "white_king"
    };

    private final Image[] images = new Image[NAMES.length];

    public PieceImages() {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i] != null) {
                images[i] = ImageLoader.loadImage("Assets/Pieces/" + NAMES[i] + ".png");
            }
        }
    }

    public Image get(int pieceCode) {
        return images[pieceCode + 6];
    }

    // loadImage ugyanaz, mint a GamePanel-ben
}