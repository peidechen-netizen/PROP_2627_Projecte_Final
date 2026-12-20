package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.IAuto;
import edu.upc.epsevg.prop.bombardment.IPlayer;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerMove;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.SearchType;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * EL VOSTRE JUGADOR. Esquelet de partida: canvieu-li el nom i implementeu la cerca.
 *
 * <p>Requisits:
 * <ul>
 * <li>Minimax amb poda alfa-beta i aprofundiment iteratiu, limitat pel temps (vegeu {@link #timeout()}).</li>
 * <li>Una heurística pròpia, documentada i justificada amb experiments.</li>
 * </ul>
 *
 * @author (el vostre equip)
 */
public class MyPlayer implements IPlayer, IAuto {

    private static final java.util.Random RANDOM = new java.util.Random();
    private final String name;
    /** Es posa a cert des d'un altre fil quan s'acaba el temps: per això és volatile. */
    private volatile boolean timeoutReached;
    public static final int INFINIT = 1_000_000_000;
    private long nodesExplorats;
    private PlayerType playerME; 
    
    
    public MyPlayer() {
        this("MyPlayer");
    }

    public MyPlayer(String name) {
        this.name = name;
    }

    @Override
    public PlayerMove move(GameStatus s) {
        timeoutReached = false;
        // TODO: aprofundiment iteratiu: per a depth = 1, 2, 3... cerca alfa-beta completa;
        //       guardeu la millor jugada de la darrera iteració COMPLETADA i atureu-vos quan timeoutReached.
        // Mentrestant, una jugada a l'atzar (la primera de la llista seria un "corredor" que no representa res).
        /*
        List<Move> moves = s.getMoves();
        Move best = moves.get(RANDOM.nextInt(moves.size()));
        return new PlayerMove(best, 0, 0, SearchType.MINIMAX_IDS);*/
        List<Move> moves = s.getMoves();
        int fullDepth = 0;
        Move best = null;
        nodesExplorats=0;
        playerME=s.getCurrentPlayer();
        if(!moves.isEmpty()){
            best = moves.get(RANDOM.nextInt(moves.size()));
            int depth = 1;
            while (!timeoutReached) {

              Move currentBest = arrelMinimax(s, depth);
              if (!timeoutReached && currentBest != null) {
                  best = currentBest;
                  fullDepth=depth;
                  depth++;
              } else {
                 timeoutReached = true;
              }
          }
        }
        
        return new PlayerMove(best, nodesExplorats, fullDepth, SearchType.MINIMAX_IDS);
    }
    private Move arrelMinimax(GameStatus s, int depth) {
        int maxValor = -INFINIT;
        int alfa = -INFINIT;

        Move millor = null;

        List<Move> moves = sortMove(s, s.getMoves(), true);

        for (Move move : moves) {
            if (!timeoutReached) {
                
                GameStatus fill = new GameStatus(s);
                fill.movePiece(move);
                
                int valor = min(fill, depth - 1, alfa, INFINIT);
                
                if (!timeoutReached) {
                    if (valor > maxValor || millor == null) {
                        maxValor = valor;
                        millor = move;
                    }
                    alfa = Math.max(alfa, valor);
                }
            }
        }

        return millor;
    }

     private int valorTerminal(GameStatus s){
        int res;
        if (s.getWinner() == playerME.opposite()) {
            res = -INFINIT;
        }
        else if (s.getWinner() == playerME) {
            res = INFINIT;
        }
        else {
            res = 0;
        }
        return res;
    }
    private int max(GameStatus s, int depth, int alfa, int beta) {
        nodesExplorats++;
        int res;
        if (timeoutReached) {
            res = 0;
        }
        else if (s.isGameOver()) {
            res=valorTerminal(s);
        }
        else if (depth == 0) {
            res = (int) evaluate(s, playerME);
        }
        else {
           List<Move> moves = sortMove(s, s.getMoves(), true);
            res = -INFINIT;
            for (Move move : moves) {
                if (!timeoutReached && alfa < beta) {
                    GameStatus fill = new GameStatus(s);
                    fill.movePiece(move);
                    int valor = min(fill, depth - 1, alfa, beta);
                    if (!timeoutReached) {
                        res = Math.max(res, valor);
                        alfa = Math.max(alfa, valor);
                    }
                }
            }
        }

        return res;
    }
    
    private int min(GameStatus s, int depth, int alfa, int beta) {
        nodesExplorats++;
        int res;
        if (timeoutReached) {
            res = 0;
        }
        else if (s.isGameOver()) {
            res=valorTerminal(s);
        }
        else if (depth == 0) {
            res = (int) evaluate(s, playerME);
        }
        else {
            List<Move> moves = sortMove(s, s.getMoves(), false);
            res = INFINIT;
            for (Move move : moves) {
                if (!timeoutReached && alfa < beta) {
                    GameStatus fill = new GameStatus(s);
                    fill.movePiece(move);
                    int valor = max(fill, depth - 1, alfa, beta);
                    if (!timeoutReached) {
                        res = Math.min(res, valor);
                        beta = Math.min(beta, valor);
                    }
                }
            }
        }

        return res;
    }

    @Override
    public void timeout() {
        timeoutReached = true;
    }

    @Override
    public String getName() {
        return name;
    }

    private double evaluate(GameStatus s, PlayerType p) {

        PlayerType r = p.opposite();
        double score = 0;
        int size = s.getSize();
        int bestBoomPlayer = 0;
        int bestBoomRival = 0;
        int steapPlayer = 0;
        int steapRival = 0;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int stone = s.getPos(x, y);

                if (stone == 0) {
                    continue;
                }

                 PlayerType owner;

                if (stone == p.getColor()) {
                    owner = p;
                } else {
                    owner = r;
                }

                int sign;

                if (owner == p) {
                    sign = 1;
                } else {
                    sign = -1;
                }

                int distance = Math.abs(s.getGoalRow(owner) - y);
                int progress = size - 1 - distance;

                double posValue = 260 + progress * 35 + 220 / (distance + 1);
                score += sign * posValue;

                double boom = BoomArea(s, x, y, owner);
                double boomTurn;

                if (s.getCurrentPlayer() == owner.opposite()) {
                    boomTurn = 95;
                } else {
                    boomTurn = 45;
                }
                score -= sign * boom * boomTurn;

                int blast = s.explosionBalance(x, y);
                if (owner == p) {
                    bestBoomPlayer = Math.max(bestBoomPlayer, blast);
                    steapPlayer += countSteps(s, x, y, owner);
                } else {
                    bestBoomRival = Math.max(bestBoomRival, blast);
                    steapRival += countSteps(s, x, y, owner);
                }
            }
        }

        score += bestBoomPlayer * 30;
        score -= bestBoomRival * 30;
        score += (steapPlayer - steapRival) * 8;

        return score;
    }

    private int BoomArea(GameStatus s, int x, int y, PlayerType p) {
        int boom = 0;

        for (int yy = Math.max(0, y - 1); yy <= Math.min(s.getSize() - 1, y + 1); yy++) {
            for (int xx = Math.max(0, x - 1); xx <= Math.min(s.getSize() - 1, x + 1); xx++) {
                if (s.getPos(xx, yy) == p.opposite().getColor()) {
                    boom++;
                }
            }
        }

        return boom;
    }

    private int countSteps(GameStatus s, int x, int y, PlayerType p) {
        int count = 0;
        int ty= y + p.forward();

        if (ty >= 0 && ty < s.getSize()) {
            for (int dx = -1; dx <= 1; dx++) {
                int tx = x + dx;

                if (tx >= 0 && tx < s.getSize() && s.getPos(tx, ty) == 0) {
                    count++;
                }
            }
        }

        return count;
    }

    private List<Move> sortMove(GameStatus s, List<Move> moves, boolean esMax) {
        List<Move> orden = new ArrayList<>(moves);

        final java.util.Map<Move, Double> valores = new java.util.HashMap<>();

        for (Move m : orden) {
            GameStatus hijo = new GameStatus(s);
            hijo.movePiece(m);

            valores.put(m, evaluate(hijo, playerME));
        }

        orden.sort((m1, m2) -> {
            double v1 = valores.get(m1);
            double v2 = valores.get(m2);

            if (esMax) {
                return Double.compare(v2, v1); 
            } else {
                return Double.compare(v1, v2);
            }
        });

        return orden;
    }
}
