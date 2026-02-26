package org.univ_paris8.iut.montreuil.tp_blockchain.blockchain;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.univ_paris8.iut.montreuil.tp_blockchain.consensus.ConsensusStrategy;
import org.univ_paris8.iut.montreuil.tp_blockchain.enums.TicketStatus;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Blockchain {

    private final List<Block> chain = new ArrayList<Block>();
    private final ConsensusStrategy consensus;
    private final String chainConsensusName;

    public Blockchain(ConsensusStrategy consensus) {
        this.consensus = consensus;
        this.chainConsensusName = consensus.name();
        chain.add(createGenesisBlock());
    }

    private Block createGenesisBlock() {
        Block genesis = new Block(
                0,
                "0",
                "1ERBLOCK",
                "Arionyx",
                TicketStatus.CREATED,
                "Arionyx"
        );

        genesis.consensusUsed = chainConsensusName;

        consensus.seal(genesis, this);
        return genesis;
    }

    public void setConsensus(ConsensusStrategy consensus) {
        throw new IllegalStateException(
                "Impossible de changer de consensus : cette blockchain utilise " + chainConsensusName + " pour tous les blocs."
        );
    }

    public String getChainConsensusName() {
        return chainConsensusName;
    }

    public Block getLatestBlock() {
        return chain.get(chain.size() - 1);
    }

    public List<Block> getChain() {
        return chain;
    }

    public void addBlock(String eventId, String artist, TicketStatus status, String owner) {
        Block latest = getLatestBlock();
        Block block = new Block(chain.size(), latest.hash, eventId, artist, status, owner);
        block.consensusUsed = chainConsensusName;
        consensus.seal(block, this);
        chain.add(block);
    }

    public boolean isChainValid() {
        if (chain.isEmpty()) return false;
        Block g = chain.get(0);
        if (g.consensusUsed == null || !g.consensusUsed.equals(chainConsensusName)) return false;
        if (!g.calculateHash().equals(g.hash)) return false;

        for (int i = 1; i < chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i - 1);
            if (current.consensusUsed == null || !current.consensusUsed.equals(chainConsensusName)) return false;
            String recalculated = current.calculateHash();
            if (!recalculated.equals(current.hash)) return false;
            if (!current.previousHash.equals(previous.hash)) return false;
            if (!consensus.isBlockValid(current, this)) return false;
        }
        return true;
    }

    public String exportAsJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(chain);
    }

    public void saveJsonToFile(Path path) {
        try {
            byte[] bytes = exportAsJson().getBytes(StandardCharsets.UTF_8);
            Files.write(path, bytes);
        } catch (IOException e) {
            throw new RuntimeException("Cannot write json file: " + path, e);
        }
    }

    public void printChain() {
        System.out.println("\n================ BLOCKCHAIN ================");
        System.out.println("Consensus de la chaîne : " + chainConsensusName);
        System.out.println("Nombre de blocs        : " + chain.size());
        System.out.println("--------------------------------------------");

        for (int i = 0; i < chain.size(); i++) {
            Block b = chain.get(i);

            System.out.println("Bloc #" + b.index);
            System.out.println("  timestamp    : " + b.timestamp);
            System.out.println("  eventId      : " + b.eventId);
            System.out.println("  artist       : " + b.artist);
            System.out.println("  status       : " + b.status);
            System.out.println("  owner        : " + b.owner);
            System.out.println("  consensusUsed: " + b.consensusUsed);

            if (b.authority != null && !b.authority.isEmpty()) {
                System.out.println("  authority(PoA): " + b.authority);
            }
            if (b.validator != null && !b.validator.isEmpty()) {
                System.out.println("  validator     : " + b.validator);
            }

            System.out.println("  nonce        : " + b.nonce);
            System.out.println("  previousHash : " + b.previousHash);
            System.out.println("  hash         : " + b.hash);
            System.out.println("--------------------------------------------");
        }

        System.out.println("Validité chaîne : " + isChainValid());
        System.out.println("============================================\n");
    }
}