package edu.upc.epsevg.prop.bombardment.player;

import edu.upc.epsevg.prop.bombardment.GameStatus;
import edu.upc.epsevg.prop.bombardment.IAuto;
import edu.upc.epsevg.prop.bombardment.IPlayer;
import edu.upc.epsevg.prop.bombardment.Move;
import edu.upc.epsevg.prop.bombardment.PlayerMove;
import edu.upc.epsevg.prop.bombardment.PlayerType;
import edu.upc.epsevg.prop.bombardment.SearchType;
import java.awt.Point;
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

        List<Move> moves = s.getMoves();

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
            List<Move> moves = s.getMoves();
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
            List<Move> moves = s.getMoves();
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

    /** Heurística des del punt de vista de {@code p}. */
    private double evaluate(GameStatus s, PlayerType p) {
        // TODO: la vostra heurística. Exemple trivial: diferència de pedres.
       // return s.getStoneCount(p) - s.getStoneCount(p.opposite());
        PlayerType r = p.opposite();
        double valor = 0;

        valor += 100 * (s.getStoneCount(p) - s.getStoneCount(r));

        List<Point> player = s.getStones(p);
        int goal = s.getGoalRow(p);

        for (int i = 0; i < player.size(); ++i) {
            Point pos = player.get(i);

            int avance = Math.abs(goal - pos.y);
            valor += 25 * (s.getSize() - 1 - avance);
        }

        List<Point> rival = s.getStones(r);
        int metaRival = s.getGoalRow(r);

        for (int i = 0; i < rival.size(); ++i) {
            Point pos = rival.get(i);

            int avance = Math.abs(metaRival - pos.y);
            valor -= 25 * (s.getSize() - 1 - avance);
        }

        return valor;
    }
}