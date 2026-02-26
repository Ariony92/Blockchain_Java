package org.univ_paris8.iut.montreuil.tp_blockchain.consensus;

import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Block;
import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;

import java.util.List;

public class PbftConsensus implements ConsensusStrategy {
    private final List<String> nodes;
    private final int faulty;

    public PbftConsensus(List<String> nodes, int faulty) {
        this.nodes = nodes;
        this.faulty = faulty;
    }

    @Override
    public void seal(Block block, Blockchain chain) {
        int needed = 2 * faulty + 1;
        int votes = Math.min(nodes.size(), needed);

        if (votes >= needed) {
            block.validator = "PBFT(" + votes + "/" + nodes.size() + ")";
            block.hash = block.calculateHash();
        } else {
            throw new IllegalStateException("PBFT: not enough votes");
        }
    }

    @Override
    public boolean isBlockValid(Block block, Blockchain chain) {
        return block.validator != null && block.validator.startsWith("PBFT(");
    }

    @Override
    public String name() {
        return "PBFT";
    }
}