package org.univ_paris8.iut.montreuil.tp_blockchain.enums;

public enum TicketStatus {
    CREATED,    // billet créé (mint)
    SOLD,       // acheté
    RESOLD,     // revendu
    USED,       // utilisé à l’entrée
    INVALID     // inutilisable (après utilisation / fraude etc.)
}