# CaseBridge – Démonstration des parties 1 et 2

Projet de fin d'année (PFA) – Filière Développement Digital et Systèmes d'Information (DSI), EMSI

**Réalisé par :** Bellaoui Taha et Mohamed Mahmoud Sid Mhamed  
**Encadré par :** M. El Beggar Omar

---

## 1. Contenu livré

| Partie | Fonctionnalité | Acteur | Où la montrer |
|---|---|---|---|
| 1 | Authentification JWT et 6 rôles (RBAC) | Tous | Page de connexion, menu différent selon le rôle |
| 1 | **US-01** – Créer et gérer les comptes utilisateurs | Administrateur | Menu « Utilisateurs » |
| 1 | **US-02** – Consulter le journal d'audit | Administrateur | Menu « Journal d'audit » |
| 1 | **US-03** – Créer une fiche client (physique / morale) | Agent de recouvrement | Menu « Clients » |
| 1 | **US-04** – Créer un dossier et le lier à un client | Agent de recouvrement | « Mes dossiers » → « Nouveau dossier » |
| 1 | **US-05** – Enregistrer les garanties | Agent de recouvrement | Fiche du dossier → « Garanties » |
| 1 | **US-15** – Affecter un dossier à un agent | Responsable Recouvrement | Fiche du dossier → « Affectation à un agent » |
| 1 | **US-16** – Gérer les cabinets d'avocats (et rattacher chaque avocat à son cabinet) | Administrateur | Menu « Cabinets d'avocats » et « Utilisateurs » |
| 2 | **US-06** – Timers J+7 / J+15 et relances avec frais fixes | Agent de recouvrement | Colonne « Timer » de « Mes dossiers », fiche → « Suivi de la procédure » |
| 2 | **US-07** – Saisir un paiement reçu (paiement partiel accepté) | Agent de recouvrement | Fiche du dossier → « Paiements du client » |
| 2 | **US-12** – Valider les paiements (principe des 4 yeux) | Contrôleur financier | Menu « Paiements à valider » |
| 2 | **US-08** – Transférer un dossier à un cabinet d'avocats (honoraires de 10 %) | Responsable Service Recouvrement | Fiche du dossier → « Suivi de la procédure » |

US-15 et US-16 sont les deux user stories ajoutées au backlog lors de la revue du cahier des charges.
US-02 et US-15 étaient prévues plus tard dans le planning : elles sont livrées en avance.
La partie 2 correspond au sprint 2 (semaine 2 du planning).

---

## 2. Démarrer l'application (avant la séance)

Ouvrir d'abord **Docker Desktop**, puis lancer les trois parties dans cet ordre.

**1. Base de données PostgreSQL (Docker)**

```powershell
cd C:\dev\casebridge
docker compose up -d
```

**2. Backend Spring Boot (port 8080)**

Dans IntelliJ : ouvrir `BackendApplication` puis cliquer sur ▶ Run (le SDK du projet doit être le JDK 25).
Ou bien dans un terminal :

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25"
cd C:\dev\casebridge\backend
.\mvnw.cmd spring-boot:run
```

Attendre la ligne `Started BackendApplication`. Au premier démarrage sur une base vide, l'application crée
les tables, le compte Administrateur et les données de démonstration.

**3. Frontend React (port 5173)**

La première fois seulement (par exemple après un `git clone`), installer les dépendances du frontend.
Le dossier `node_modules` n'est pas enregistré dans Git. Il faut aussi relancer cette commande si un
`git pull` modifie `package.json`.

```powershell
cd C:\dev\casebridge\frontend
npm install
```

Puis, à chaque fois :

```powershell
cd C:\dev\casebridge\frontend
npm run dev
```

Puis ouvrir **http://localhost:5173** dans le navigateur.

> Conseil : ouvrez l'application une fois avant la séance. Si la page reste blanche au tout premier
> chargement, appuyez sur F5 (Vite prépare ses fichiers au premier lancement).

---

## 3. Comptes de démonstration

Une seule règle pour tous les comptes : **email `préfixe@gmail.com`, mot de passe `préfixe123`**
(exemple : `service@gmail.com` / `service123`). Ces comptes sont fictifs et réservés à la démonstration en local.

| Rôle | Nom | Email | Mot de passe |
|---|---|---|---|
| Administrateur | Administrateur CaseBridge | admin@gmail.com | admin123 |
| Responsable Service Recouvrement | Hicham Tazi | service@gmail.com | service123 |
| Responsable Recouvrement | Nadia Berrada | recouvrement@gmail.com | recouvrement123 |
| Agent de recouvrement | Yassine El Idrissi | agent@gmail.com | agent123 |
| Agent de recouvrement | Salma Bennani | agent2@gmail.com | agent2123 |
| Contrôleur financier | Leila Chraibi | controleur@gmail.com | controleur123 |
| Avocat (Cabinet Alaoui & Associés) | Me Karim Alaoui | avocat@gmail.com | avocat123 |

Ces comptes sont créés par `config/DataInitializer.java` au premier démarrage sur une base vide ; l'email et le
mot de passe de l'Administrateur viennent de `application.properties`. Après une modification de ces fichiers,
remettre la base à zéro (section 7) pour que les nouveaux comptes soient créés.

Données déjà présentes : 2 cabinets d'avocats, 3 clients (dont une SARL), 3 dossiers en phase amiable
(`DOS-2026-0001` à `DOS-2026-0003`) et 2 garanties. Toutes ces données sont fictives.
Les échéances impayées de ces dossiers sont fixées 20, 10 et 3 jours avant la création de la base : plus la base
est ancienne, plus les relances sont en retard (timers rouges).
Les 6 paramètres de calcul sont aussi créés (table `parametre`) : lettre simple 50 MAD, lettre recommandée AR
100 MAD, huissier 500 MAD, honoraires 10 %, relance 1 à J+7 et relance 2 à J+15.
Le journal d'audit est vide au départ : chaque connexion et chaque action y ajoute ensuite une ligne.

---

## 4. Scénario de démonstration

### Partie 1 (10 à 15 minutes)

**Étape 1 – Sécurité (JWT et rôles)**
1. Se connecter avec un mauvais mot de passe : message « Email ou mot de passe incorrect ».
2. Se connecter en **Administrateur** : le menu ne propose que Utilisateurs, Cabinets et Journal d'audit.
   L'Administrateur n'a pas accès aux données métier (séparation des tâches, chapitre 3 du cahier des charges).
3. À expliquer : à la connexion, le serveur renvoie un jeton JWT signé, valable 8 heures. Chaque appel à
   l'API l'envoie, et Spring Security vérifie le rôle pour chaque adresse de l'API. Les mots de passe sont
   enregistrés chiffrés avec BCrypt, jamais en clair.

**Étape 2 – US-16 : cabinets d'avocats (Administrateur)**
1. « Cabinets d'avocats » → « Nouveau cabinet » (exemple : Cabinet Idrissi, Tanger).
2. Essayer de supprimer « Cabinet Alaoui & Associés » : refusé, car un avocat y est rattaché.

**Étape 3 – US-01 : comptes utilisateurs (Administrateur)**
1. « Nouvel utilisateur » avec le rôle **Avocat** : le champ « Cabinet d'avocats » apparaît et devient obligatoire.
   Choisir le cabinet créé à l'étape 2.
2. Montrer les contrôles : email déjà utilisé, mot de passe de moins de 8 caractères.
3. « Désactiver » un compte : la personne ne peut plus se connecter (« Ce compte est désactivé »).
   Les comptes ne sont jamais supprimés, pour garder l'historique.
4. L'Administrateur ne peut ni désactiver son propre compte ni retirer son propre rôle.

**Étape 4 – US-02 : journal d'audit (Administrateur)**
Ouvrir « Journal d'audit » : les actions des étapes précédentes apparaissent avec la date, l'heure et l'auteur.
Le journal était vide au début de la séance : il ne montre que ce qui vient d'être fait. Filtrer par type d'action.

**Étape 5 – US-03 : fiche client (Agent – agent@gmail.com)**
1. « Clients » → « Nouveau client » → Personne morale, ICE `12345` : refusé (l'ICE compte 15 chiffres).
2. Corriger avec 15 chiffres : le client est enregistré. Un CIN ou un ICE déjà utilisé est refusé.

**Étape 6 – US-04 : nouveau dossier (Agent)**
1. « Mes dossiers » → « Nouveau dossier » : choisir le client, le montant impayé et la date de l'échéance impayée
   (une date future est refusée).
2. Le dossier reçoit automatiquement le numéro suivant (`DOS-2026-0004`), le statut **Amiable**, et l'agent
   connecté en devient responsable.
3. « Modifier » : le montant et l'échéance ne sont modifiables qu'avant la première relance.
4. Le bloc « Suivi de la procédure » s'affiche déjà : avec une échéance à la date du jour, le timer est vert
   (« Relance 1 dans 7 j ») et le bouton « Envoyer la relance 1 » reste grisé jusqu'à J+7 (US-06, partie 2).

**Étape 7 – US-05 : garanties (Agent)**
Dans la fiche du dossier → « Ajouter une garantie » (exemple : Hypothèque, 150 000 MAD, titre foncier).
Le total des garanties et le taux de couverture du reste à recouvrer s'affichent.

**Étape 8 – US-15 : affectation (Responsable Recouvrement – recouvrement@gmail.com)**
1. Le Responsable voit tous les dossiers, avec la colonne « Agent ».
2. Ouvrir le dossier créé à l'étape 6 → « Affectation à un agent » → choisir Salma Bennani → « Affecter ».
3. Se reconnecter avec agent@gmail.com : le dossier n'apparaît plus dans « Mes dossiers ».
   Chaque agent ne voit que ses propres dossiers.

**Étape 9 – Les autres rôles**
- **Avocat** (avocat@gmail.com) : « Dossiers du cabinet » est vide tant qu'aucun dossier n'a été
  transféré au cabinet (le transfert est montré à l'étape 13).
- **Contrôleur financier** et **Responsable Service** : consultation des dossiers et des clients. Leurs actions
  propres (validation des paiements, transfert au cabinet) sont montrées dans la partie 2.
- Taper une adresse interdite pour son rôle (exemple : `/utilisateurs` avec un compte Agent) renvoie à la page
  d'accueil. Même en appelant l'API directement, le serveur répond 403 (accès refusé).

### Partie 2 – sprint 2 (10 minutes)

**Étape 10 – US-06 : timers et relances (Agent – agent@gmail.com)**
1. « Mes dossiers » : la colonne « Timer » annonce la prochaine relance, en vert tant que sa date limite n'est pas
   dépassée, en rouge ensuite. L'indicateur « Relances en retard » compte les timers rouges.
2. Ouvrir `DOS-2026-0001` (Atlas Distribution) → bloc « Suivi de la procédure » → « Envoyer la relance 1 ».
   La fenêtre de confirmation annonce les frais (lettre simple, 50 MAD, à la charge du client) et le nouveau reste
   à recouvrer. Confirmer : le statut passe à « Amiable – relance 1 », les frais apparaissent dans « Frais et
   honoraires » et l'étape est horodatée avec son auteur dans « Historique des étapes ».
3. La date limite de la relance 2 (échéance + 15 jours) est déjà passée pour ce dossier : « Envoyer la relance 2 »
   (lettre recommandée avec accusé de réception, 100 MAD). Le statut passe à « Amiable – relance 2 » et le timer
   affiche « À transférer au contentieux ». Reste à recouvrer : 250 000 + 50 + 100 = 250 150 MAD.
4. À expliquer : le timer n'est jamais enregistré. Le serveur le calcule à chaque affichage à partir de la date
   d'échéance et des délais de la table `parametre`. Une relance envoyée trop tôt est refusée par le serveur.

**Étape 11 – US-07 : saisie des paiements (Agent)**
1. Ouvrir `DOS-2026-0002` (Mohamed Amrani, 45 000 MAD) → « Paiements du client » → « Saisir un paiement » :
   10 000 MAD à la date du jour. Montrer les contrôles : un montant supérieur au reste ou une date future est refusé.
2. Le paiement est « En attente de validation » : le reste à recouvrer ne change pas encore (principe des 4 yeux).
   La carte « Montants » affiche les paiements en attente.
3. Saisir un second paiement de 1 000 MAD : il servira d'exemple d'erreur de saisie à l'étape 12.

**Étape 12 – US-12 : validation (Contrôleur financier – controleur@gmail.com)**
1. Le Contrôleur arrive directement sur « Paiements à valider » : chaque paiement indique le dossier, le client,
   l'agent qui l'a saisi et l'heure de la saisie.
2. « Valider » le paiement de 10 000 MAD : la fenêtre annonce le nouveau reste, puis le reste à recouvrer du
   dossier passe de 45 000 à 35 000 MAD. La fiche du dossier indique qui a validé et quand.
3. « Refuser » le paiement de 1 000 MAD avec un motif obligatoire (exemple : « Doublon de saisie ») : le paiement
   est retiré sans toucher au solde, et le refus reste dans le journal d'audit avec son motif.
4. À expliquer : un agent ne peut pas valider. Seul le Contrôleur a accès à cette page et à l'API correspondante,
   et le serveur vérifie en plus que la personne qui valide n'est pas celle qui a saisi.

**Étape 13 – US-08 : transfert au cabinet (Responsable Service – service@gmail.com)**
1. Ouvrir `DOS-2026-0001` (timer « À transférer au contentieux ») → « Transférer à un cabinet d'avocats ».
   Ce bouton n'apparaît que pour le Responsable Service, et seulement après la relance 2.
2. Choisir « Cabinet Alaoui & Associés » : la fenêtre annonce les honoraires, 10 % du montant initial
   (25 000 MAD), payés par la banque. Confirmer.
3. Le statut passe à « Contentieux – cabinet ». Les honoraires apparaissent dans « Frais et honoraires »
   (payé par : Banque), mais le reste à recouvrer ne change pas (250 150 MAD) : ils ne s'ajoutent pas à la dette
   du client. Un second transfert est refusé : les honoraires ne sont créés qu'une fois.

**Étape 14 – Vérifications croisées**
1. **Avocat** (avocat@gmail.com) : « Dossiers du cabinet » affiche maintenant `DOS-2026-0001`, en consultation
   (historique des étapes, paiements, frais).
2. **Administrateur** → « Journal d'audit » : relances, saisie, validation et refus de paiement (avec le motif),
   transfert au cabinet, chacun avec sa date, son heure et son auteur.

---

## 5. Architecture (pour présenter le code)

```
Navigateur (React, port 5173) ──/api──▶ Spring Boot (port 8080) ──JPA──▶ PostgreSQL (Docker, port 5432)
```

**Backend** – `backend/src/main/java/ma/emsi/casebridge/backend/`

| Dossier | Rôle |
|---|---|
| `entity/` | Les 10 classes du diagramme de classes, qui deviennent les tables (JPA / Hibernate) |
| `enums/` | Rôles, statuts du dossier, types de client, de garantie, de frais et d'action |
| `repository/` | Accès à la base de données (Spring Data JPA) |
| `dto/` | Données échangées avec le frontend, avec leurs règles de validation |
| `service/` | Règles métier : numérotation, reste à recouvrer, droits selon le rôle, audit, timers et relances, paiements, transfert |
| `web/` | Contrôleurs REST (adresses `/api/...`) |
| `security/` | Configuration Spring Security (droits par rôle) et génération du jeton JWT |
| `exception/` | Transforme chaque erreur en message clair en français (400, 401, 403, 404, 409) |
| `config/` | Paramètres par défaut, premier Administrateur et données de démonstration |

**Frontend** – `frontend/src/`

| Fichier ou dossier | Rôle |
|---|---|
| `api/client.js` | Appels à l'API avec axios : ajoute le jeton JWT, renvoie à la connexion si le jeton a expiré |
| `auth/` | Utilisateur connecté (AuthProvider) et protection des pages selon le rôle (RequireAuth) |
| `components/` | Cadre commun (barre du haut, menu selon le rôle), titres, pastilles de statut et de timer |
| `components/dossier/` | Blocs de la fiche dossier : suivi de la procédure (relances, transfert), paiements, frais et honoraires |
| `pages/` | Un fichier par écran : connexion, utilisateurs, cabinets, clients, dossiers, fiche dossier, paiements à valider, audit |
| `constants.js` | Libellés en français, formats des montants (MAD) et des dates, menu de chaque rôle |

**Règles métier en place**
- Reste à recouvrer = impayé initial + frais à la charge du client − paiements validés (calculé par le serveur).
- Numéro de dossier `DOS-année-numéro`, attribué automatiquement ; statut initial **Amiable**.
- CIN : 1 ou 2 lettres suivies de chiffres ; ICE : 15 chiffres ; chaque identifiant est unique.
- La date d'échéance impayée ne peut pas être dans le futur.
- Un avocat est toujours rattaché à un cabinet ; un cabinet utilisé ne peut pas être supprimé.
- Chaque action importante est enregistrée dans le journal d'audit (date, auteur, détails).
- Relance 1 possible à partir de l'échéance + 7 jours (lettre simple, 50 MAD), relance 2 à partir de l'échéance
  + 15 jours (lettre recommandée AR, 100 MAD). Ces frais sont à la charge du client.
- Timer vert tant que la date limite de la prochaine relance n'est pas dépassée, rouge ensuite. Il est calculé à
  chaque affichage à partir des paramètres, jamais enregistré.
- Chaque étape (relance, transfert) est horodatée avec son auteur (table `action_procedure`).
- Paiement : saisi par l'agent en charge du dossier (montant au plus égal à ce qui reste à encaisser, paiements en
  attente compris ; date non future), puis validé par le Contrôleur financier. Seul un paiement validé diminue le
  reste à recouvrer.
- Transfert : par le Responsable Service, seulement après la relance 2 et si le reste est positif. Honoraires =
  10 % du montant initial, créés une seule fois et payés par la banque : ils ne s'ajoutent pas à la dette du client.
- Le montant et l'échéance d'un dossier ne sont modifiables qu'avant la première relance, et le montant ne peut pas
  descendre sous les paiements déjà validés.

**Ajouts de notre part au sprint 2** (non demandés par le cahier des charges)
- Le Contrôleur peut **refuser** un paiement erroné, avec un motif obligatoire : le paiement est retiré sans
  modifier le solde, et le refus reste tracé dans le journal d'audit.
- Chaque paiement garde la date et l'heure de sa saisie (colonne `date_saisie`), en plus de celles de sa validation.
- Le timer de chaque dossier est visible dans la liste des dossiers, avec un compteur « Relances en retard ».

---

## 6. Suite du développement

| Sprint | Contenu |
|---|---|
| Semaine 2 – livré (partie 2) | US-06 timers et relances (J+7, J+15) avec frais fixes, US-07 saisie des paiements, US-12 validation par le Contrôleur financier, US-08 transfert au cabinet avec honoraires de 10 % |
| Semaine 3 – à faire | US-10 et US-11 espace avocat (huissier, tribunal), US-09 clôture, US-13 frais et honoraires, US-14 tableau de bord, paramètres modifiables par l'Administrateur, tests, déploiement Docker complet |

Les tables nécessaires existent déjà dans la base : le sprint 3 ajoute surtout les écrans et les règles.

---

## 7. Remettre la base à zéro

Cette commande **efface toutes les données** ; au prochain démarrage du backend, l'application recrée les comptes
de la section 3 et les données fictives, avec un journal d'audit vide.

```powershell
cd C:\dev\casebridge
docker compose down -v
docker compose up -d
```

Puis redémarrer le backend.

**Vider seulement le journal d'audit** (par exemple juste avant la séance, après avoir testé l'application) :

```powershell
docker exec casebridge-db psql -U casebridge -d casebridge -c "TRUNCATE TABLE journal_audit RESTART IDENTITY"
```

À réserver au développement : dans une vraie banque, le journal d'audit ne doit jamais être effacé.

---

## 8. En cas de problème

| Symptôme | Solution |
|---|---|
| « Une erreur est survenue. » dès la connexion | Le backend n'est pas démarré, ou Docker Desktop est fermé |
| « Email ou mot de passe incorrect » avec un compte de la section 3 | La base a été créée avec d'anciens comptes : la remettre à zéro (section 7) |
| `Port 8080 was already in use` au démarrage du backend | Un autre backend tourne déjà : l'arrêter (bouton ■ dans IntelliJ) |
| Page blanche au premier chargement | Appuyer sur F5 |
| Tous les timers sont rouges | Normal si la base date de plusieurs jours : les échéances fictives dépendent du jour de création de la base. Pour avoir aussi des timers verts, remettre la base à zéro la veille (section 7) ou créer un dossier avec l'échéance du jour |
| « Envoyer la relance » est grisé | La date limite n'est pas encore atteinte (échéance + 7 ou + 15 jours) : le bouton s'active ce jour-là |
| Pas de bouton « Transférer à un cabinet d'avocats » | Il faut être connecté en Responsable Service, et les deux relances doivent avoir été envoyées |
| Erreur Maven à l'ouverture du projet dans IntelliJ | Paramètres → Maven → Maven home path : « Bundled (Maven 3) » |
| Erreur de version Java | Le SDK du projet doit être le JDK 25 |
