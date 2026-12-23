//package tests;
//
//import model.Board;
//import model.Move;
//import model.Square;
//
//// make + unmake utan a tablanak pontosan ugyanolyannak kell lennie, mint elotte
//public final class MakeUnmakeTest {
//
//    private static int passed = 0;
//    private static int failed = 0;
//
//    private MakeUnmakeTest() {
//    }
//
//    public static void main(String[] args) {
//        testNormalMove();
//        testDoublePawnPush();
//        testCapture();
//        testEnPassant();
//        testWhiteKingSideCastle();
//        testBlackQueenSideCastle();
//        testPromotionWithCapture();
//        testSeveralMovesInReverseOrder();
//
//        System.out.println();
//        System.out.println(passed + " sikeres, " + failed + " sikertelen");
//    }
//
//    // a tabla teljes allapota egy szovegben: 64 mezo + jogok + en passant + ki lep
//    private static String snapshot(Board board) {
//        StringBuilder sb = new StringBuilder();
//        for (int row = 0; row < Board.SIZE; row++) {
//            for (int col = 0; col < Board.SIZE; col++) {
//                sb.append(String.format("%3d", board.getPieceByCode(row, col)));
//            }
//            sb.append('\n');
//        }
//        sb.append("castle WK=").append(board.canCastleWhiteKingSide)
//                .append(" WQ=").append(board.canCastleWhiteQueenSide)
//                .append(" BK=").append(board.canCastleBlackKingSide)
//                .append(" BQ=").append(board.canCastleBlackQueenSide)
//                .append(" ep=").append(board.enPassantSquare)
//                .append(" next=").append(board.upNext);
//        return sb.toString();
//    }
//
//    // megcsinalja a lepest, visszavonja, es osszehasonlitja az allapotot
//    private static void checkMakeUnmake(String name, Board board, Move move) {
//        String before = snapshot(board);
//        board.makeMove(move);
//        String during = snapshot(board);
//        board.unmakeMove(move);
//        String after = snapshot(board);
//
//        if (before.equals(after)) {
//            passed++;
//            System.out.println("OK    " + name);
//        } else {
//            failed++;
//            System.out.println("HIBA  " + name);
//            System.out.println("--- elotte:\n" + before);
//            System.out.println("--- lepes utan:\n" + during);
//            System.out.println("--- visszavonas utan:\n" + after);
//        }
//    }
//
//    private static void check(String name, boolean condition) {
//        if (condition) {
//            passed++;
//            System.out.println("OK    " + name);
//        } else {
//            failed++;
//            System.out.println("HIBA  " + name);
//        }
//    }
//
//    private static Square sq(int row, int col) {
//        return new Square(row, col);
//    }
//
//    private static void testNormalMove() {
//        Board board = new Board();
//        // Ng1-f3
//        checkMakeUnmake("normal lepes (Nf3)", board,
//                new Move(sq(7, 6), sq(5, 5), Board.KNIGHT, Board.EMPTY));
//    }
//
//    private static void testDoublePawnPush() {
//        Board board = new Board();
//        Move e4 = new Move(sq(6, 4), sq(4, 4), Board.PAWN, Board.EMPTY, 2, -1);
//        board.makeMove(e4);
//        check("e4 utan az en passant mezo e3", sq(5, 4).equals(board.enPassantSquare));
//        board.unmakeMove(e4);
//
//        checkMakeUnmake("kettes gyaloglepes (e4)", new Board(), e4);
//    }
//
//    private static void testCapture() {
//        Board board = new Board();
//        board.makeMove(new Move(sq(6, 4), sq(4, 4), Board.PAWN, Board.EMPTY, 2, -1));   // e4
//        board.makeMove(new Move(sq(1, 3), sq(3, 3), -Board.PAWN, Board.EMPTY, 2, -1));  // d5
//        // exd5
//        checkMakeUnmake("utes (exd5)", board,
//                new Move(sq(4, 4), sq(3, 3), Board.PAWN, -Board.PAWN));
//    }
//
//    private static void testEnPassant() {
//        Board board = new Board();
//        board.makeMove(new Move(sq(6, 4), sq(4, 4), Board.PAWN, Board.EMPTY, 2, -1));   // e4
//        board.makeMove(new Move(sq(1, 0), sq(2, 0), -Board.PAWN, Board.EMPTY));         // a6
//        board.makeMove(new Move(sq(4, 4), sq(3, 4), Board.PAWN, Board.EMPTY));          // e5
//        board.makeMove(new Move(sq(1, 3), sq(3, 3), -Board.PAWN, Board.EMPTY, 2, -1));  // d5
//
//        Move exd6 = new Move(sq(3, 4), sq(2, 3), Board.PAWN, Board.EMPTY, 4, -1);
//        board.makeMove(exd6);
//        check("en passant utan a d5 gyalog eltunt", board.getPieceByCode(3, 3) == Board.EMPTY);
//        check("en passant utan a gyalog d6-on all", board.getPieceByCode(2, 3) == Board.PAWN);
//        board.unmakeMove(exd6);
//
//        checkMakeUnmake("en passant (exd6)", board, exd6);
//    }
//
//    private static void testWhiteKingSideCastle() {
//        Board board = new Board();
//        board.movePiece(sq(7, 5), sq(5, 0)); // a futot es a huszart elpakoljuk az utbol
//        board.movePiece(sq(7, 6), sq(5, 7));
//
//        Move castle = new Move(sq(7, 4), sq(7, 6), Board.KING, Board.EMPTY, 3, -1);
//        board.makeMove(castle);
//        check("O-O utan a kiraly g1-en", board.getPieceByCode(7, 6) == Board.KING);
//        check("O-O utan a bastya f1-en", board.getPieceByCode(7, 5) == Board.ROOK);
//        check("O-O utan h1 ures", board.getPieceByCode(7, 7) == Board.EMPTY);
//        check("O-O utan a vilagos elvesztette a sancolast",
//                !board.canCastleWhiteKingSide && !board.canCastleWhiteQueenSide);
//        board.unmakeMove(castle);
//
//        checkMakeUnmake("vilagos rovid sancolas", board, castle);
//    }
//
//    private static void testBlackQueenSideCastle() {
//        Board board = new Board();
//        board.movePiece(sq(0, 1), sq(2, 0)); // b8, c8, d8 elpakolasa
//        board.movePiece(sq(0, 2), sq(2, 7));
//        board.movePiece(sq(0, 3), sq(3, 3));
//        board.makeMove(new Move(sq(7, 6), sq(5, 5), Board.KNIGHT, Board.EMPTY)); // vilagos lep, hogy sotet jojjon
//
//        Move castle = new Move(sq(0, 4), sq(0, 2), -Board.KING, Board.EMPTY, 3, -1);
//        board.makeMove(castle);
//        check("O-O-O utan a kiraly c8-on", board.getPieceByCode(0, 2) == -Board.KING);
//        check("O-O-O utan a bastya d8-on (fekete)", board.getPieceByCode(0, 3) == -Board.ROOK);
//        check("O-O-O utan a8 ures", board.getPieceByCode(0, 0) == Board.EMPTY);
//        board.unmakeMove(castle);
//
//        checkMakeUnmake("fekete hosszu sancolas", board, castle);
//    }
//
//    private static void testPromotionWithCapture() {
//        Board board = new Board();
//        board.movePiece(sq(1, 1), sq(3, 7)); // a b7 gyalog el az utbol
//        board.movePiece(sq(6, 0), sq(1, 1)); // vilagos gyalog b7-re
//
//        // bxa8=Q, leuti a fekete bastyat
//        Move promo = new Move(sq(1, 1), sq(0, 0), Board.PAWN, -Board.ROOK, 5, Board.QUEEN);
//        board.makeMove(promo);
//        check("atvaltozas utan vezer a8-on", board.getPieceByCode(0, 0) == Board.QUEEN);
//        check("a8 bastya leutese elveszi a fekete hosszu sancolast", !board.canCastleBlackQueenSide);
//        board.unmakeMove(promo);
//
//        checkMakeUnmake("atvaltozas utessel (bxa8=Q)", board, promo);
//    }
//
//    private static void testSeveralMovesInReverseOrder() {
//        Board board = new Board();
//        String start = snapshot(board);
//        Move[] moves = {
//                new Move(sq(6, 4), sq(4, 4), Board.PAWN, Board.EMPTY, 2, -1),   // e4
//                new Move(sq(1, 3), sq(3, 3), -Board.PAWN, Board.EMPTY, 2, -1),  // d5
//                new Move(sq(4, 4), sq(3, 3), Board.PAWN, -Board.PAWN),          // exd5
//                new Move(sq(0, 3), sq(3, 3), -Board.QUEEN, Board.PAWN),         // Qxd5
//                new Move(sq(7, 4), sq(6, 4), Board.KING, Board.EMPTY)           // Ke2
//        };
//        for (Move move : moves) {
//            board.makeMove(move);
//        }
//        for (int i = moves.length - 1; i >= 0; i--) {
//            board.unmakeMove(moves[i]);
//        }
//        check("5 lepes, majd visszavonas forditott sorrendben", start.equals(snapshot(board)));
//    }
//}
