# Guide de Démarrage - Gestion Scolaire

## 📋 Prérequis

1. **Java 17** installé
2. **MySQL** installé et en cours d'exécution
3. **Maven** installé (ou utilisez le wrapper Maven inclus)

## 🚀 Étapes pour lancer le projet

### 1. Créer la base de données MySQL

Ouvrez MySQL et exécutez cette commande pour créer la base de données :

```sql
CREATE DATABASE gestionscolaire;
```

### 2. Vérifier la configuration

Vérifiez que les paramètres dans `src/main/resources/application.properties` correspondent à votre configuration MySQL :

- **URL** : `jdbc:mysql://localhost:3306/gestionscolaire`
- **Username** : `root` (modifiez si nécessaire)
- **Password** : (laissez vide si vous n'avez pas de mot de passe, sinon ajoutez-le)

### 3. Lancer l'application

#### Option A : Avec Maven (recommandé)

```bash
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

#### Option B : Avec votre IDE

1. Ouvrez le fichier `GestionScolaireeApplication.java`
2. Cliquez droit → Run As → Spring Boot App
3. Ou utilisez le raccourci (F5 dans certains IDE)

#### Option C : Compiler et exécuter le JAR

```bash
# Compiler
mvn clean package

# Exécuter
java -jar target/GestionScolairee-0.0.1-SNAPSHOT.jar
```

### 4. Accéder à l'application

Une fois l'application lancée, ouvrez votre navigateur et allez à :

**http://localhost:8080**

## 🎯 Pages disponibles

- **Page d'accueil** : http://localhost:8080/
- **Liste des élèves** : http://localhost:8080/eleves
- **Liste des filières** : http://localhost:8080/filieres
- **Liste des cours** : http://localhost:8080/cours

## 📝 Première utilisation

1. **Créer une filière** :
   - Allez dans "Filières" → "Ajouter une filière"
   - Exemple : Code = "INFO", Nom = "Informatique"

2. **Créer un cours** :
   - Allez dans "Cours" → "Ajouter un cours"
   - Exemple : Code = "JAVA101", Intitulé = "Programmation Java"
   - Sélectionnez la filière créée

3. **Créer un élève** :
   - Allez dans "Élèves" → "Ajouter un élève"
   - Remplissez les informations
   - Sélectionnez une filière
   - Cochez les cours souhaités
   - Le dossier administratif sera créé automatiquement avec le numéro d'inscription

## ⚠️ Dépannage

### Erreur de connexion à MySQL

- Vérifiez que MySQL est démarré
- Vérifiez les identifiants dans `application.properties`
- Vérifiez que la base de données `gestionscolaire` existe

### Port 8080 déjà utilisé

Modifiez le port dans `application.properties` :
```properties
server.port=8081
```

### Erreur de compilation

Assurez-vous d'avoir Java 17 installé :
```bash
java -version
```

## 🎨 Fonctionnalités

✅ Gestion complète des élèves (CRUD)
✅ Gestion des filières (CRUD + détails)
✅ Gestion des cours (CRUD)
✅ Création automatique du dossier administratif
✅ Numéro d'inscription au format : FILIERE-ANNEE-ID
✅ Interface moderne avec Bootstrap 5
✅ Design responsive


