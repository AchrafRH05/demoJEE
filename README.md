# TP5 – Couche métier avec EJB (suite du TP4)

Projet Maven WAR adapté au sujet TP5 fourni. Il reprend l'application MVC du TP4 et ajoute les EJB, les transactions JTA et un panier Stateful par session HTTP.

## Environnement requis
- JDK 21
- Maven 3.9+
- MySQL 8.x
- Apache TomEE 10.3.0 Web Profile (pas Tomcat seul)
- MySQL Connector/J 9.1.0

## 1. Préparer TomEE
1. Télécharger `apache-tomee-10.3.0-webprofile.zip` depuis le site Apache TomEE.
2. Décompresser, par exemple dans `C:\apache-tomee-10`.
3. Copier `mysql-connector-j-9.1.0.jar` dans `C:\apache-tomee-10\lib`.
4. Dans Eclipse, ajouter un serveur Apache Tomcat v10.1 en pointant sur le dossier TomEE, comme indiqué dans le sujet.
5. Démarrer TomEE une première fois pour vérifier le serveur, puis l'arrêter.

## 2. Préparer MySQL
Exécuter `database/boutique.sql` dans MySQL Workbench. Ce script crée la base `boutique`, l'utilisateur `boutique` (mot de passe `boutique`) et les tables produit et vente.
Le script contient des DROP TABLE : il réinitialise les données des tables produit et vente.

La DataSource JTA est déclarée dans :
`src/main/webapp/WEB-INF/resources.xml`

Paramètres par défaut :
- URL : `jdbc:mysql://localhost:3306/boutique`
- utilisateur : `boutique`
- mot de passe : `boutique`

Adaptez ces valeurs si nécessaire. Le pilote JDBC doit être dans le dossier `lib` de TomEE et reste en scope `provided` dans Maven.

## 3. Compiler et déployer
À la racine :
```bash
mvn clean package
```
Déployer `target/tp5-ejb.war` sur TomEE (pas sur Tomcat standard), puis ouvrir :
`http://localhost:8080/tp5-ejb/`

Identifiants repris du TP4 : `admin` / `password`.

## 4. Ce qui a été adapté au TP5
- Dépendances remplacées par Jakarta EE 10 Web Profile API.
- `resources.xml` déclare `jdbc/boutique` avec `JtaManaged=true`.
- `ProduitDaoJdbc` et `VenteDaoJdbc` sont des beans CDI `@ApplicationScoped` et utilisent `@Resource`.
- Suppression de `FabriqueConnexion`, `db.properties`, `ProduitDaoMemoire` et `AppInitListener`.
- `CatalogueService` et `VenteService` sont des EJB `@Stateless`.
- `ProduitServlet` utilise `@EJB CatalogueService`.
- Transactions gérées par le conteneur : aucun `commit`, `rollback` ou `setAutoCommit` dans les DAO/services.
- `RegleMetierException` porte `@ApplicationException(rollback=true)`.
- `PanierService` est `@Stateful`, sérialisable, expirant après 20 minutes d'inactivité.
- `PanierServlet` fait une recherche JNDI `java:module/PanierService` une seule fois par session HTTP et stocke la référence dans la session.
- Le panier peut ajouter/retirer des produits et commander toutes les lignes dans une transaction unique.

## 5. Tests du sujet
1. Démarrer TomEE et vérifier que les produits du TP4 s'affichent.
2. Créer, modifier puis supprimer un produit jamais vendu.
3. Tenter de supprimer un produit déjà vendu : refus clair, rien n'est supprimé.
4. Vendre directement 2 Laptop : stock diminué et une ligne ajoutée à `vente`.
5. Vendre plus que le stock : message « stock insuffisant », aucune modification en base.
6. Ajouter 2 Souris et 1 Clavier au panier : lignes et total corrects.
7. Commander : stocks diminués, deux lignes dans `vente`, panier vidé.
8. Ajouter 1 Souris et 50 Clavier puis commander : commande refusée, aucun stock modifié, panier conservé.
9. Se connecter dans deux navigateurs : chaque navigateur doit avoir son propre panier.

## 6. Questions de compréhension du sujet
- Q1 : `new CatalogueService()` ne passe pas par le conteneur EJB : pas d'injection, pas de proxy ni de transactions déclaratives.
- Q2 : `commit` et `rollback` sont gérés par le conteneur JTA. Les connexions des deux DAO proviennent de la même DataSource JTA et sont enrôlées dans la transaction courante.
- Q3 : sans `@ApplicationException(rollback=true)`, une exception métier RuntimeException entraîne normalement un rollback EJB par défaut; l'annotation rend explicitement le comportement demandé. Une exception vérifiée non annotée ne provoque pas automatiquement un rollback : une commande multi-produit pourrait donc être partiellement validée si elle est interceptée et que la transaction se termine normalement.
- Q4 : un EJB Stateful ne doit pas être partagé entre tous les utilisateurs. L'injection dans un servlet singleton donnerait une référence partagée; JNDI permet d'obtenir une instance Stateful par session HTTP.

## Remarques
- Le bonus AuditService/REQUIRES_NEW n'est pas inclus dans cette version principale.
- `@StatefulTimeout` (20 minutes) est inclus.
- Vérifiez la configuration de la DataSource sur votre installation TomEE avant le premier déploiement.
