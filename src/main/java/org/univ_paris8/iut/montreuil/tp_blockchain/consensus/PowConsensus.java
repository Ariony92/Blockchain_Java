package org.univ_paris8.iut.montreuil.tp_blockchain.consensus;

import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Block;
import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;

public class PowConsensus implements ConsensusStrategy {
    private final int difficulty;

    public PowConsensus(int difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public void seal(Block block, Blockchain chain) {
        block.minePow(difficulty);
    }

    @Override
    public boolean isBlockValid(Block block, Blockchain chain) {
        String targetPrefix = repeatChar('0', difficulty);
        return block.hash != null && block.hash.startsWith(targetPrefix);
    }

    @Override
    public String name() {
        return "PoW";
    }

    private static String repeatChar(char c, int n) {
        if (n <= 0) return "";
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}