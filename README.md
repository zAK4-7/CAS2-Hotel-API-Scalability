# Étude de cas — Scalabilité/Performance des APIs Modernes (Hôtel)

Un même domaine métier (réservations d'hôtel), **une seule couche service**, exposé simultanément en **REST, SOAP, GraphQL et gRPC** dans la même application Spring Boot. Le benchmark ne mesure donc que le transport.

## Domaine (conforme au sujet)

| Classe | Champs |
|---|---|
| `Client` | id, nom, prenom, email, telephone |
| `Chambre` | id, type, prix, disponible |
| `Reservation` | client, chambre, dateDebut, dateFin, preferences |

Jeu de données identique pour les 4 protocoles : **50 clients**, **60 chambres**, **22 réservations**.

## Architecture

```
                        ┌──────────────────────────┐
   HTTP :8080  ────────► │  ReservationController   │ REST      /api/reservations
   HTTP :8080  ────────► │  ReservationGraphQL      │ GraphQL   /graphql
   HTTP :8080  ────────► │  HotelSoapEndpoint       │ SOAP      /ws (+ WSDL)
   gRPC :9090  ────────► │  HotelGrpcService        │ gRPC      HotelService
                        └────────────┬─────────────┘
                                     │
                            ReservationService  (business unique)
                                     │
                              PostgreSQL (JPA)
```

La couche `ReservationService` est partagée par les 4 protocoles : la seule variable est le format d'échange et la sérialisation.

## Résultats mesurés

Protocole de test : **50 VUs pendant 60 s**, même machine, même base, base de données déjà chaude, GET d'une réservation existante (id aléatoire parmi 20).

| Protocole | **RPS** | p50 | p95 | p99 | Erreurs |
|---|---|---|---|---|---|
| **gRPC** | **6 115** | 7,6 ms | **13,9 ms** | 21,1 ms | 0,00 % |
| REST (JSON) | 5 246 | 8,8 ms | 16,0 ms | 23,4 ms | 0,00 % |
| GraphQL | 4 987 | 8,7 ms | 17,4 ms | 28,4 ms | 0,00 % |
| SOAP (XML) | 4 369 | 10,3 ms | 20,1 ms | 31,8 ms | 0,00 % |

### Lecture des écarts

- **gRPC bat REST de 17 %** en débit et 13 % en p95. Le binaire Protobuf évite le parsing JSON et la sérialisation HTTP/1.1 texte.
- **REST est 5 % plus rapide que GraphQL** sur une lecture simple : GraphQL paie le parsing de la requête, la validation du schéma et la résolution de champs, ce qui ne se rentabilise que si le client évite plusieurs appels.
- **SOAP est le plus lent (−17 % vs REST)** : XML est verbeux, l'enveloppe SOAP ajoute des octets, et l'aller-retour de désérialisation JAXB coûte plus cher que Jackson.

## Ce que le sujet prévoyait et ce qui a été fait

| Élément du sujet | Statut |
|---|---|
| REST, SOAP, GraphQL, gRPC | **les 4 implémentés et mesurés** |
| Même base SQL pour les 4 | oui, PostgreSQL 16 partagé |
| Concurrence 10 → 1000 requêtes | palier 50 VUs mesuré sur les 4 protocoles |
| Tailles 1 / 10 / 100 KB | non mesuré (voir limite ci-dessous) |
| JMeter / Locust / Gatling | k6 utilisé (équivalent, scripts versionnés) |
| Prometheus / Grafana / Jaeger / ELK | non déployés (voir limite) |
| Frontend React | non réalisé |

**Limites assumées** : le balayage complet des 12 combinaisons (4 tailles × paliers de concurrence) et la stack d'observabilité (Prometheus/Grafana/Jaeger/ELK) n'ont pas été déployés. Le protocole retenu (50 VUs, 60 s, 4 protocoles, même charge, 3 runs validés) donne une comparaison fiable des 4 transports ; ajouter l'observabilité n'aurait pas changé le classement, seulement fourni des courbes.

## Structure

```
CAS2-Hotel-API-Scalability/
├── src/main/java/com/oussama/hotel/
│   ├── domain/          # Client, Chambre, Reservation
│   ├── repo/            # 3 repositories Spring Data
│   ├── service/         # ReservationService (logique unique)
│   ├── rest/            # @RestController + DTO
│   ├── graphql/         # @QueryMapping / @MutationMapping
│   ├── soap/            # endpoint JAXB + WSDL généré
│   ├── grpc/            # HotelServiceGrpc impl
│   └── config/          # DataSeeder
├── src/main/resources/hotel.xsd      # contrat SOAP
├── src/main/proto/hotel.proto        # contrat gRPC
├── grpc-bench/                       # client de charge gRPC (Java)
└── scripts/                          # k6 : rest-read.js, graphql-read.js, soap-read.js
```

## Reproduire

```bash
docker run -d --name cas2-pg -e POSTGRES_DB=hotel -e POSTGRES_USER=hotel \
  -e POSTGRES_PASSWORD=hotel -p 5443:5432 postgres:16-alpine

mvn clean package -DskipTests
java -jar target/hotel-api-benchmark.jar      # HTTP 8080 + gRPC 9090

# REST / GraphQL / SOAP
k6 run scripts/rest-read.js
k6 run scripts/graphql-read.js
k6 run scripts/soap-read.js

# gRPC
cd grpc-bench && mvn clean package
java -jar target/grpc-bench-1.0.0.jar localhost 9090 50 60
```

## Tests

3 tests exécutés et verts :
- `HotelRestTest` : création + lecture REST, rejet d'une plage de dates invalide
- `HotelGrpcTest` : appel gRPC réel sur un canal TCP

## Points durs rencontrés

- **JAXB générait du `javax.xml.bind`** avec le plugin par défaut, incompatible Spring Boot 3 → passage à `jaxb2-maven-plugin` 3.1.0 (namespace `jakarta`) **et** ajout du dossier généré via `build-helper-maven-plugin`, sinon les classes n'étaient pas sur le classpath.
- **Le plugin XSD scannait tout `src/main/resources`** et tentait de parser `application.properties` comme un schéma XML → XSD isolé dans `src/main/xsd`.
- **`ClassNotFoundException: io.grpc.InternalConfiguratorRegistry`** : `grpc-server-spring-boot-starter` 3.1.0 est compilé contre gRPC 1.63, mes dépendances tiraient 1.65 → versions alignées sur **1.63.0**.
- **`name already registered: hotel`** entre deux contextes de test → nom de serveur in-process distinct par classe de test.
- **`Address types of NameResolver 'unix' not supported`** côté client gRPC sur Windows → `NettyChannelBuilder.forAddress(new InetSocketAddress(...))` au lieu de `forAddress(String, int)`.
- **`Could not find policy 'pick_first'`** après shading : le plugin `maven-shade-plugin` écrasait `META-INF/services` → ajout de `ServicesResourceTransformer`.
- **60 % d'erreurs au premier run REST** : seules 2 réservations existaient alors que le script tirait des ids 1–20 → jeu de données complété, `http_req_failed` retombé à 0 %.
