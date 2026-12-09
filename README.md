# Task Manager API

Projet portfolio de développement réalisé par **Anass El Mekkaoui**.

API REST CRUD de gestion de tâches écrite en **Java 17**, sans framework ni dépendance externe. Elle utilise uniquement `com.sun.net.httpserver` et conserve les données en mémoire.

## Fonctionnalités

- Créer, lister, consulter, modifier et supprimer des tâches.
- Champs : titre, description, statut, priorité et date d'échéance.
- Réponses JSON et codes HTTP adaptés.
- Endpoint de santé `GET /health`.
- Aucune base de données : les données disparaissent à l'arrêt du serveur.

## Lancement

Prérequis : JDK 17 ou supérieur.

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src/main/java -name '*.java')
java -cp out com.anass.taskmanager.Main 8080
```

Le port est optionnel ; par défaut, l'API écoute sur `8080`.

## Exemples curl

```bash
curl http://localhost:8080/health

curl -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Préparer le rapport","description":"Analyser les ventes","status":"TODO","priority":"HIGH","dueDate":"2027-03-15"}'

curl http://localhost:8080/tasks
curl http://localhost:8080/tasks/1

curl -X PUT http://localhost:8080/tasks/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Préparer le rapport","description":"Analyser les ventes","status":"DONE","priority":"HIGH","dueDate":"2027-03-15"}'

curl -X DELETE http://localhost:8080/tasks/1
```

## Test simple

```bash
mkdir -p out-test
javac -encoding UTF-8 -d out-test $(find src/main/java src/test/java -name '*.java')
java -cp out-test com.anass.taskmanager.TaskStoreTest
```

## Structure

```text
src/main/java/com/anass/taskmanager/
├── Main.java
├── Task.java
├── TaskHandler.java
├── TaskStore.java
└── JsonUtil.java
```
