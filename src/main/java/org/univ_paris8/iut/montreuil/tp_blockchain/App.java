package org.univ_paris8.iut.montreuil.tp_blockchain;

import org.univ_paris8.iut.montreuil.tp_blockchain.blockchain.Blockchain;
import org.univ_paris8.iut.montreuil.tp_blockchain.consensus.ConsensusStrategy;
import org.univ_paris8.iut.montreuil.tp_blockchain.consensus.PowConsensus;
import org.univ_paris8.iut.montreuil.tp_blockchain.enums.TicketStatus;
import java.nio.file.Paths;


public class App {
    public static void main(String[] args) {

        ConsensusStrategy consensus = new PowConsensus(5);

        System.out.println("============================================");
        System.out.println("Démarrage TP Blockchain - Billetterie");
        System.out.println("Consensus (unique) : " + consensus.name());
        System.out.println("============================================");

        Blockchain bc = new Blockchain(consensus);

        String eventId = "2026-Ariony";
        String artist = "Ariony's";

        bc.printChain();

        bc.addBlock(eventId, artist, TicketStatus.CREATED, "BILLETTERIE");
        bc.addBlock(eventId, artist, TicketStatus.SOLD, "ClientA");
        bc.addBlock(eventId, artist, TicketStatus.RESOLD, "ClientB");
        bc.addBlock(eventId, artist, TicketStatus.RESOLD, "ClientC");
        bc.addBlock(eventId, artist, TicketStatus.USED, "ClientC");
        bc.addBlock(eventId, artist, TicketStatus.INVALID, "ClientC");

        bc.printChain();

        bc.saveJsonToFile(Paths.get("blockchain.json"));
        System.out.println("Fichier généré : blockchain.json");

        
        try {
            BlockchainHttpApi api = new BlockchainHttpApi(bc);
            api.start(8080);
        } catch (Exception e) {
            System.err.println("Impossible de démarrer l'API HTTP : " + e.getMessage());
            e.printStackTrace();
        }
    }
}