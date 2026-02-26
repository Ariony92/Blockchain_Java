package org.univ_paris8.iut.montreuil.tp_blockchain.blockchain;

import org.univ_paris8.iut.montreuil.tp_blockchain.enums.TicketStatus;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class Block {

    public int index;
    public long timestamp;
    public String previousHash;
    public String hash;
    public long nonce;
    public String consensusUsed; // ex: "PoA", "PoW", "PoS", "PBFT"

    public String eventId;
    public String artist;
    public TicketStatus status;
    public String owner;

    public String validator;
    public String authority;

    public Block(int index,
                 String previousHash,
                 String eventId,
                 String artist,
                 TicketStatus status,
                 String owner) {

        this.index = index;
        this.timestamp = System.currentTimeMillis();
        this.previousHash = previousHash;

        this.eventId = eventId;
        this.artist = artist;
        this.status = status;
        this.owner = owner;

        this.nonce = 0;
        this.hash = calculateHash();
    }

    public String calculateHash() {
        String data =
                index + "|" +
                        timestamp + "|" +
                        previousHash + "|" +
                        nonce + "|" +
                        eventId + "|" +
                        artist + "|" +
                        status + "|" +
                        owner + "|" +
                        safe(consensusUsed) + "|" +
                        safe(validator) + "|" +
                        safe(authority);

        return sha256(data);
    }

    public void minePow(int difficulty) {
        String targetPrefix = repeatChar('0', difficulty);
        while (hash == null || !hash.startsWith(targetPrefix)) {
            nonce++;
            hash = calculateHash();
        }
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256 error", e);
        }
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static String repeatChar(char c, int n) {
        if (n <= 0) return "";
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}