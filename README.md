## TP Blockchain Java – Billetterie de spectacle

### 1. Contexte du projet

L’objectif est de construire une **blockchain minimaliste** pour tracer le cycle de vie d’un **ticket de spectacle** (billetterie) :

- **Création du ticket**
- **Achat par un client**
- **Reventes successives**
- **Utilisation à l’entrée**
- **Passage à l’état inutilisable**


### 2. Structure principale du code

- **`Block`** (`blockchain/Block.java`)  
  Représente un bloc de la blockchain avec :
  - `index`, `timestamp`, `previousHash`, `hash`, `nonce`
  - `eventId`, `artist`, `TicketStatus status`, `owner`
  - informations liées au consensus : `consensusUsed`, `validator`, `authority`  
  Le hash est calculé en SHA‑256 à partir de tous ces champs, ce qui garantit que **toute modification d’un bloc change son hash** et casse le chaînage.

- **`Blockchain`** (`blockchain/Blockchain.java`)  
  Gère la liste de blocs et la logique de la chaîne :
  - création du **bloc de genèse**
  - ajout de nouveaux blocs liés par `previousHash`
  - méthode `isChainValid()` qui :
    - recalcule le hash de chaque bloc
    - vérifie la cohérence du `previousHash`
    - vérifie aussi les règles du consensus choisi
  - export de la chaîne en JSON (`exportAsJson()` + `saveJsonToFile("blockchain.json")`)
  - méthode `printChain()` pour afficher l’état de la chaîne dans la console.

- **`TicketStatus`** (`enums/TicketStatus.java`)  
  Enumération des statuts métier du ticket : `CREATED`, `SOLD`, `RESOLD`, `USED`, `INVALID`.

- **Consensus** (`consensus/*.java`)  
  Implémentations des différents mécanismes demandés dans le cours, via l’interface `ConsensusStrategy` :
  - `PowConsensus` (Proof of Work)
  - `PosConsensus` (Proof of Stake)
  - `PoaConsensus` (Proof of Authority)
  - `PbftConsensus` (Practical Byzantine Fault Tolerance)

- **`App`** (`App.java`)  
  Point d’entrée principal :
  - choisit un consensus (par exemple `PowConsensus`)
  - crée une `Blockchain`
  - simule le workflow du ticket :
    - `CREATED` → `SOLD` → `RESOLD` → `RESOLD` → `USED` → `INVALID`
  - affiche la chaîne et génère le fichier `blockchain.json`
  - démarre une **petite API HTTP** (bonus du TP).

- **`BlockchainHttpApi`** (`BlockchainHttpApi.java`)  
  Petite API HTTP minimale pour manipuler la blockchain :
  - **GET `/chain`** : renvoie toute la chaîne au format JSON
  - **POST `/add?eventId=...&artist=...&status=...&owner=...`** : ajoute un nouveau bloc

### 3. Comment exécuter le projet

#### 3.1. Prérequis

- Java installé (JDK 8+ recommandé, ici Java 19 fonctionne)
- Maven installé (`mvn` doit être reconnu dans le terminal)

#### 3.2. Construction et exécution

Dans un terminal, à la racine du projet :

```bash
cd C:\Users\Kf51A\OneDrive\Documents\Blockchain_Java

# Construire le projet (télécharge les dépendances, dont Gson)
mvn -q -DskipTests package

# Lancer l'application
java -cp target/TP_Blockchain-1.0-SNAPSHOT.jar org.univ_paris8.iut.montreuil.tp_blockchain.App
```

À l’exécution, le programme :

- affiche la blockchain dans la console (`printChain()`)
- vérifie sa validité (`isChainValid()`)
- génère un fichier `blockchain.json` à la racine du projet
- démarre une petite API HTTP sur `http://localhost:8080`.

### 4. Utiliser l’API HTTP

Une fois l’application démarrée :

- **Afficher la chaîne en JSON** :

```bash
curl http://localhost:8080/chain
```

- **Ajouter un bloc** (exemple d’achat par un nouveau client) :

```bash
curl -X POST "http://localhost:8080/add?eventId=SHOW2026&artist=Ariony&status=SOLD&owner=ClientD"
```

Les valeurs possibles pour `status` sont : `CREATED`, `SOLD`, `RESOLD`, `USED`, `INVALID`.

### 5. Problèmes fréquents rencontrer et solutions

#### Problème 1 – `mvn` n’est pas reconnu

**Symptôme :**


mvn : Le terme 'mvn' n'est pas reconnu comme nom d'applet de commande...


**Cause probable :**

- Maven n’est pas installé, ou
- le dossier `bin` de Maven n’est pas dans la variable d’environnement `PATH`.

**Solution :**

- Installer Maven et vérifier que le chemin `C:\Program Files\apache-maven-...\bin` (ou équivalent) est bien ajouté au `PATH`.
- Redémarrer le terminal puis tester :

```bash
mvn -version
```

#### Problème 2 – Erreurs de compilation `com.google.gson` introuvable

**Symptôme :**

error: package com.google.gson does not exist
import com.google.gson.Gson;


**Cause probable :**

- Le projet est compilé “à la main” avec `javac` sans passer par Maven, donc la dépendance `gson` définie dans `pom.xml` n’est pas ajoutée au classpath.

**Solution :**

- Toujours utiliser **Maven** pour compiler et lancer le projet :

```bash
mvn -q -DskipTests package
java -cp target/TP_Blockchain-1.0-SNAPSHOT.jar org.univ_paris8.iut.montreuil.tp_blockchain.App
```

#### Problème 3 – API HTTP inaccessible ou port déjà utilisé

**Symptômes possibles :**

- Le navigateur n’arrive pas à ouvrir `http://localhost:8080/chain`.
- Une erreur du type “Address already in use” apparaît dans la console.

**Causes :**

- Un autre programme utilise déjà le port `8080`.
- L’application s’est arrêtée suite à une exception et le serveur HTTP n’est plus démarré.

**Solutions :**

- Fermer les autres applications qui peuvent utiliser le port 8080 (serveurs locaux, autres projets).
- Relancer l’application Java et vérifier dans la console que le message de démarrage de l’API apparaît.
- Si besoin, modifier le port dans `BlockchainHttpApi.start(8080)` pour utiliser un autre port libre (par exemple `8081`).






En réalisant ce projet, on comprend des notions :

- Comment une **blockchain** relie des blocs grâce au **hachage** et au **chaînage** du `previousHash`.
- Comment vérifier l’**intégrité** de la chaîne avec `isChainValid()`.
- Comment intégrer des **données métier réelles** (billetterie) dans les blocs.
- Comment différents **mécanismes de consensus** peuvent influencer la validation des blocs.
- Comment **exposer** la blockchain via une **API simple**, utile comme point de départ pour des usages plus avancés (interface graphique, API REST complète, etc.).

Ce TP est volontairement minimaliste, mais il pose les bases pour aborder ensuite des sujets plus avancés comme le smart contracts, NFT, stockage distribué, intégration avec un framework comme Spring Boot et d'autres.

