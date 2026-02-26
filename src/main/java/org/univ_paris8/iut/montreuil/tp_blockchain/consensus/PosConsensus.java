package org.univ_paris8.iut.montreuil.tp_blockchain.consensus;

import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Block;
import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;

import java.util.Map;

public class PosConsensus implements ConsensusStrategy {
    private final Map<String, Integer> stakes;

    public PosConsensus(Map<String, Integer> stakes) {
        this.stakes = stakes;
    }

    @Override
    public void seal(Block block, Blockchain chain) {
        String winner = null;
        int best = -1;

        for (Map.Entry<String, Integer> e : stakes.entrySet()) {
            Integer v = e.getValue();
            if (v != null && v > best) {
                best = v;
                winner = e.getKey();
            }
        }

        block.validator = winner;
        block.hash = block.calculateHash();
    }

    @Override
    public boolean isBlockValid(Block block, Blockchain chain) {
        return block.validator != null && stakes.containsKey(block.validator);
    }

    @Override
    public String name() {
        return "PoS";
    }
}