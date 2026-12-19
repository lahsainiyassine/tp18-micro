# TP 18 : Service gRPC avec Spring Boot

Dépôt : `https://github.com/lahsainiyassine/tp18-micro`


## Captures d'écran d'exécution

### 1. Contrat Protobuf (`CompteService.proto`)
![Contrat Protobuf (`CompteService.proto`)](screenshots/01-contrat-proto.png)

### 2. Appels gRPC live : `SaveCompte` et `AllComptes` (`:9090`)
![Appels gRPC live : `SaveCompte` et `AllComptes` (`:9090`)](screenshots/02-grpc-save-et-allcomptes.png)

### 3. Appels gRPC live : `CompteById`, `TotalSolde` et gestion `NOT_FOUND`
![Appels gRPC live : `CompteById`, `TotalSolde` et gestion `NOT_FOUND`](screenshots/03-grpc-byid-total-erreur.png)

### 4. Tests d'intégration gRPC Spring Boot (`mvnw test`)
![Tests d'intégration gRPC Spring Boot (`mvnw test`)](screenshots/04-tests-integration.png)
