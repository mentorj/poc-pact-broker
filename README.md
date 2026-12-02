# Maquette Contract Testing — Pact Broker / JUnit 5 / Spring Boot 3

## Introduction

Ce document et le projet associe ont pour but d'illustrer le concept de **tests de contrats** sur une APi.
Un autre cas de figure de cette technique consisterait a examiner des contrats passes entre 1 producteur et 1 consommateur
de messages  communiquant via 1 **broker de messages** du type *RabbitMQ* ou *Kafka*. Nous n'examinerons pas ce cas dans cette maquette.
Un contrat capture une requête (**URI** + paramètres) et sa réponse (**content-type** + code retour HTTP + **body**).
Le terme de **contrat** provient d'une métaphore avec  le monde commercial ou clients et fournisseurs sont lies par 1 contrat
avec des engagements respectifs de part et d'autre.

## Composantes de la maquette

```
┌──────────────┐   contrat (pact JSON)   ┌─────────────┐   vérification   ┌──────────────────┐
│ consumer-cli │ ──── publish ─────────▶ │ Pact Broker │ ◀── verify ───── │ provider-service │
│ (Java CLI)   │                         │ (+Postgres) │                  │ (Spring Boot)    │
└──────────────┘                         └─────────────┘                  └──────────────────┘
```

- **consumer-cli** : CLI Java 17 (`java.net.http`) qui appelle `GET /products` et `GET /products/{id}`.
  Les tests Pact (JUnit 5) génèrent le contrat `product-cli → product-service`.
- **provider-service** : API REST Spring Boot 3. Le test JUnit 5 récupère les contrats depuis le broker,
  les rejoue sur le vrai service et publie le résultat de vérification.
- **docker-compose.yml** : Pact Broker + PostgreSQL (+ conteneur `pact-cli` optionnel pour `can-i-deploy`).

### Prérequis :
Pour utiliser cette maquette il vous faut:
- JDK 17+,
- Maven 3.9+,
- Docker et son plugin compose

## Utiliser la maquette
Pour cela il faudra respecter le séquencement suivant:
1. Demarrer le broker PACT et sa base de donnees Postgres, stockant les contrats actifs
2. Lancer les tests PACT cote client engeandrant la creation de plusieurs contrats (3 dans la demo) en  base,
3. Verifier le contrat cote fournisseur de service
4. Etape optionnelle, s'assurer que le deploiement est sur (fournisseur et consommateur sont en phase).

```bash
# 1. Démarrer le broker  →  http://localhost:9292
docker compose up -d

# 2. Côté consumer : tests + génération du contrat + publication au broker
mvn -pl consumer-cli test pact:publish -Dpact.consumer.version=1.0.0

# 3. Côté provider : vérification du contrat + publication du résultat
mvn -pl provider-service test -Dpact.provider.version=1.0.0

# 4. Le déploiement est-il sûr ?
docker compose --profile tools run --rm pact-cli \
  broker can-i-deploy --pacticipant product-cli --version 1.0.0
```

### Utiliser le CLI avec le vrai service

```bash
mvn -DskipTests package
java -jar provider-service/target/provider-service-1.0.0-SNAPSHOT.jar &   # port 8080
java -jar consumer-cli/target/product-cli.jar list
java -jar consumer-cli/target/product-cli.jar get 1
```

### Casser le contrat (démo)

La démo est fonctionnelle et permet de tester aisément comment un contrat pourrait casser.
Plusieurs options sont possibles la plus simple consiste en le changement de l'attribut *price* en *cost* dans la classe
*Product.java* comme un **re-factoring** pourrait le faire. Une autre option serait de ne pas sauver les 2 produits dans le *ProductRepository*.
Ces changements vont casser les contrats passes entre client et fournisseur, les réponses HTTP changeant, ceux-ci ne sont plus valides.

Dans `provider-service/.../Product.java`, renommer `price` en `cost`, puis :

```bash
mvn -pl provider-service test -Dpact.provider.version=1.0.1
docker compose --profile tools run --rm pact-cli \
  broker can-i-deploy --pacticipant product-service --version 1.0.1
```

La vérification échoue et `can-i-deploy` refuse la version : le changement incompatible est détecté
avant la mise en production.

### Paramètres

La maquette utilise plusieurs cles de configuration rassemblees dans le tableau ci-dessous:

| Propriété                       | Défaut                  |
|---------------------------------|-------------------------|
| `pactbroker.url`                | `http://localhost:9292` |
| `pact.consumer.version`         | `1.0.0`                 |
| `pact.provider.version`         | `1.0.0`                 |
| `pact.verifier.publishResults`  | `true`                  |

#### Note
En CI, utiliser le SHA du commit comme version, et passer à `can-i-deploy --to-environment` +
`record-deployment` pour modéliser les environnements.

## Tout comprendre de la maquette
Ne pas hesiter a aller fouiner a l'interieur des conteneurs tournant dans le *docker compose*.
Ainsi pour regarder ce que le **Pact Broker** stocke en base il faudra:
1. entrer dans le conteneur postgres
2. se connecter sur la base avec *psql*
3. afficher les tables disponibles dans le schema via \dt
4. faire un select



```bash
docker exec -it pact-demo-postgres-1 /bin/sh
psql -U pact
\dt
select * from pact_publications;
```

Ceci affichera la liste des tables:
![liste des tables PACT](./pics/display-tables-pg.png)

Et le contenu de la table contrat:
![les contrats sauvegardes](./pics/select-pg.png)

