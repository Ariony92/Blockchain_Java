package org.univ_paris8.iut.montreuil.tp_blockchain.consensus;

import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Block;
import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;

public interface ConsensusStrategy {
    void seal(Block block, Blockchain chain);
    boolean isBlockValid(Block block, Blockchain chain);
    String name();
}