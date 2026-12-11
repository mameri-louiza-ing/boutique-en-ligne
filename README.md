# NOVA Commerce Studio

Application de gestion d'une boutique en ligne basée sur une architecture microservices.

**Université Mouloud Mammeri de Tizi-Ouzou — FGEI, Département d'informatique**  
5e année Ingénieur Réseaux Informatiques — Module Architecture Microservices  
Année universitaire 2026–2027

**Réalisé par :** LOUNIS Tassadit, KADI Massilva et MAMERI Louiza.  
**Encadrant :** TAZIBT Ahmed Amir.

## 1. Présentation

NOVA centralise la gestion des clients, des produits, des commandes, des livraisons, des avis, des paiements simulés, des notifications, des factures PDF et des promotions dans une interface web unique.

Le projet met en œuvre neuf microservices métier, trois composants d'infrastructure et neuf bases MySQL distinctes sur un même serveur. Chaque service métier gère ses propres données. Les interactions entre services passent par les API REST et OpenFeign.

## 2. Architecture et ports

| Composant | Port(s) | Base MySQL | Responsabilité |
|---|---|---|---|
| Customer-service | 8081 | `customer_db` | Clients |
| Product-service | 8082, 8084 | `product_db` | Catalogue et stock |
| Order-service | 8083 | `order_db` | Commandes |
| Delivery-service | 8085 | `delivery_db` | Livraisons |
| Review-service | 8086 | `review_db` | Avis et notes |
| Payment-service | 8087 | `payment_db` | Paiements simulés |
| Notification-service | 8088 | `notification_db` | Notifications internes |
| Invoice-service | 8091 | `invoice_db` | Facturation PDF |
| Promotion-service | 8092 | `promotion_db` | Codes promotionnels |
| Eureka Server | 8761 | — | Découverte des services |
| Config Server | 8888 | — | Configuration centralisée |
| API Gateway | 8090 | — | Routage et interface NOVA |

Les deux instances de Product-service utilisent la même base, car elles représentent le même service métier. Spring Cloud LoadBalancer distribue les requêtes entre ces instances.

## 3. Technologies

- Java 21, Spring Boot 4.2.0 et Spring Cloud 2026.0.0
- Spring Data JPA, Hibernate et MySQL
- Eureka, Spring Cloud Gateway, Spring Cloud Config, OpenFeign et LoadBalancer
- HTML, CSS et JavaScript
- Maven, IntelliJ IDEA, MySQL Workbench et ARC
- JUnit, Mockito, PowerShell et Git/GitHub

## 4. Installation et démarrage

### Prérequis

JDK 21, MySQL Server (port 3306), Maven ou IntelliJ IDEA avec Maven, Git. Windows PowerShell est utilisé pour le script de tests fourni.

### Récupérer le projet

```bash
git clone https://github.com/tassaditlounis5-cyber/boutique-en-ligne.git
cd boutique-en-ligne
```

Ouvrir le dossier dans IntelliJ IDEA et importer les fichiers `pom.xml` des modules comme projets Maven. Certains modules sont organisés dans un sous-dossier portant le même nom.

### Créer les bases MySQL

Exécuter les requêtes suivantes dans MySQL Workbench :

```sql
CREATE DATABASE IF NOT EXISTS customer_db;
CREATE DATABASE IF NOT EXISTS product_db;
CREATE DATABASE IF NOT EXISTS order_db;
CREATE DATABASE IF NOT EXISTS delivery_db;
CREATE DATABASE IF NOT EXISTS review_db;
CREATE DATABASE IF NOT EXISTS payment_db;
CREATE DATABASE IF NOT EXISTS notification_db;
CREATE DATABASE IF NOT EXISTS invoice_db;
CREATE DATABASE IF NOT EXISTS promotion_db;
```

Les tables sont créées ou mises à jour par Hibernate au démarrage. La configuration utilise le compte MySQL local `root` pour la démonstration.

### Configurer le mot de passe

Dans IntelliJ, ouvrir **Run → Edit Configurations → Environment variables** pour chaque instance de service métier et renseigner :

```text
DB_PASSWORD=VOTRE_MOT_DE_PASSE_MYSQL
```

Remplacer la valeur par le mot de passe local. Ne pas enregistrer la configuration contenant ce secret comme fichier du projet. Ne jamais publier un mot de passe réel sur GitHub.

Les configurations centralisées se trouvent dans `config-server/src/main/resources/config-repo/`.

### Ordre de lancement

1. MySQL Server.
2. Config Server (8888).
3. Eureka Server (8761).
4. Customer-service, Product-service et Order-service.
5. Delivery-service, Review-service et Payment-service.
6. Notification-service, Invoice-service et Promotion-service.
7. API Gateway (8090).

Pour la seconde instance de Product-service, dupliquer sa configuration IntelliJ, renseigner également `DB_PASSWORD` et ajouter `--server.port=8084` dans les arguments du programme.

### Accéder à l'application

- Interface NOVA : <http://localhost:8090/index.html>
- Registre Eureka : <http://localhost:8761>
- Exemple de configuration : <http://localhost:8888/payment-service/default>
- Test de répartition de charge : <http://localhost:8090/api/products/instance>

## 5. Principales routes de l'API Gateway

Toutes les routes ci-dessous utilisent `http://localhost:8090`.

| Route | Fonction |
|---|---|
| `/api/customers` | Clients |
| `/api/products` | Produits |
| `/orders` | Commandes |
| `/api/deliveries` | Livraisons |
| `/api/reviews` | Avis clients |
| `/api/payments` | Paiements |
| `/api/notifications` | Notifications |
| `/api/invoices` | Factures |
| `/api/promotions` | Promotions |

Exemples d'opérations : `PUT /api/deliveries/{id}/status`, `PUT /api/payments/{id}/simulate`, `POST /api/notifications/sync/{orderId}`, `GET /api/invoices/{id}/pdf`, `POST /api/promotions/quote`.

## 6. Parcours de démonstration

Créer un client et un produit, passer une commande avec un stock suffisant, puis vérifier la diminution du stock. Créer et simuler un paiement réussi, générer la facture PDF, créer la livraison et faire évoluer son statut. Synchroniser les notifications et publier un avis client. Tester séparément le calcul d'une réduction promotionnelle.

## 7. Tests et validation

### Tests unitaires

La classe `OrderServiceTest` contient huit tests JUnit/Mockito consacrés aux règles métier des commandes et à la compensation du stock. Les huit tests ont réussi lors de leur exécution dans IntelliJ. Ils peuvent être relancés depuis le fichier de test du module Order-service.

### Tests automatisés des erreurs

Le script [`tests/test-erreurs-nova.ps1`](tests/test-erreurs-nova.ps1) exécute des requêtes HTTP via la Gateway et compare les réponses obtenues aux résultats attendus.

Depuis la racine du dépôt, avec tous les microservices actifs :

```powershell
powershell.exe -NoProfile -ExecutionPolicy RemoteSigned -File .\tests\test-erreurs-nova.ps1
```

Pour reproduire tous les scénarios, la boutique doit contenir des clients, des produits, une commande, ainsi qu'un avis, un paiement et une livraison existants permettant de tester les doublons. Ne pas modifier les données en parallèle pendant l'exécution.

Résultat observé le 10 décembre 2026 :

| Scénario | Résultat obtenu |
|---|---|
| Stock insuffisant | HTTP 409 |
| Stock et nombre de commandes inchangés après le refus | Stock 3 → 3 ; commandes 5 → 5 |
| Produit inexistant | HTTP 404 |
| Client inexistant | HTTP 404 |
| Quantité nulle | HTTP 400 |
| Avis en double | HTTP 409 |
| Paiement en double | HTTP 409 |
| Livraison en double | HTTP 409 |
| Code promotionnel inconnu | HTTP 404 |

**Bilan : 9 validations réussies, 0 échec, 0 non testé (8 refus HTTP et 1 contrôle des données).**

Le scénario HTTP 503 est distinct : arrêter Customer-service, tenter une commande, vérifier son refus puis relancer Customer-service. Les captures de démonstration sont regroupées dans le dossier [`images/`](images/).

## 8. Limites et perspectives

- Les paiements sont simulés, sans transaction bancaire réelle.
- Les notifications sont internes et générées par synchronisation, sans envoi de SMS ni d'e-mails.
- Le calcul des promotions n'est pas encore appliqué au montant enregistré par Order-service.
- La facture PDF est destinée à la démonstration universitaire ; les références client et produit doivent rester disponibles lors de sa création.
- La compensation du stock n'est pas une transaction distribuée atomique ; sa validation unitaire ne garantit pas la restauration réelle dans tous les cas.
- La validation sous requêtes concurrentes reste à approfondir. L'isolation des droits MySQL par compte dédié constitue également une amélioration possible.

## 9. Dépôt source

<https://github.com/tassaditlounis5-cyber/boutique-en-ligne>
