/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.MyGameStatus to edit this template
 */
package MyGameStatus;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.Move;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
/**
 *
 * @author sirpl
 */
public class MyGameStatus extends GameStatus {
    
 private static final long[][][] ZOBRIST = new long[17][256][2];
    private static final long[] TURN_ZOBRIST = new long[17];

    static {
        Random random = new Random(0x5EEDB0B5L);

        for (int n = 4; n <= 16; n++) {
            for (int i = 0; i < n * n; i++) {
                ZOBRIST[n][i][0] = random.nextLong();
                ZOBRIST[n][i][1] = random.nextLong();
            }
            TURN_ZOBRIST[n] = random.nextLong();
        }
    }

    private long zobristHash;

    public MyGameStatus(GameStatus other) {
        super(other);
        if (other instanceof MyGameStatus) {
            zobristHash = ((MyGameStatus) other).zobristHash;
        } else {
            zobristHash = calculateHash();
        }
    }

    public long getZobristHash() {
        return zobristHash;
    }

    @Override
    protected void setCell(int x, int y, int value) {
        int index = y * n + x;
        int previous = cells[index];

        if (previous != value) {
            if (previous != 0) {
                zobristHash ^= ZOBRIST[n][index][previous == 1 ? 0 : 1];
            }
            if (value != 0) {
                zobristHash ^= ZOBRIST[n][index][value == 1 ? 0 : 1];
            }
        }

        super.setCell(x, y, value);
    }

    @Override
    public void movePiece(Move move) {
        super.movePiece(move);
        zobristHash ^= TURN_ZOBRIST[n];
    }

    private long calculateHash() {
        long hash = 0;

        for (int i = 0; i < cells.length; i++) {
            if (cells[i] != 0) {
                hash ^= ZOBRIST[n][i][cells[i] == 1 ? 0 : 1];
            }
        }

        if (currentPlayer.getColor() == -1) {
            hash ^= TURN_ZOBRIST[n];
        }

        return hash;
    }

}
