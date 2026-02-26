package org.univ_paris8.iut.montreuil.tp_blockchain.consensus;

import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Block;
import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;

import java.util.Set;

public class PoaConsensus implements ConsensusStrategy {
    private final Set<String> authorities;
    private final String currentAuthority;

    public PoaConsensus(Set<String> authorities, String currentAuthority) {
        this.authorities = authorities;
        this.currentAuthority = currentAuthority;
    }

    @Override
    public void seal(Block block, Blockchain chain) {
        block.authority = currentAuthority;
        block.hash = block.calculateHash();
    }

    @Override
    public boolean isBlockValid(Block block, Blockchain chain) {
        return block.authority != null && authorities.contains(block.authority);
    }

    @Override
    public String name() {
        return "PoA";
    }
}