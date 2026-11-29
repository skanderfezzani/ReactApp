# ISET SOA — application mobile

Front React Native (Expo SDK 58, JavaScript) pour le backend Spring Boot du dossier parent. Cible : **Expo Go 58** sur un téléphone Android réel (Xiaomi), même Wi-Fi que le PC. Le backend n’est pas modifié.

URL d’API au moment de la création du projet (Wi-Fi de cette machine) : `http://192.168.1.29:8085`. Si l’adresse change, modifiez seulement `mobile/.env`.

## Ce que le backend expose vraiment

| Méthode | Chemin | Qui | Corps | Réponse |
|---|---|---|---|---|
| POST | `/auth/login` | public | `{ email, password }` | 200 `{ token, id, fullName, email, role }` — rôle `STUDENT`, `PROF` ou `ADMIN`. 401 texte : identifiants incorrects |
| GET | `/auth/me` | connecté | — | même forme, `token` vaut `null` |
| POST | `/auth/logout` | public | — | texte « Déconnexion réussie. » Le JWT n’est pas révoqué |
| GET | `/posts` | connecté | — | liste de publications |
| POST | `/posts` | connecté | `{ title, content, category }` | 201 publication |
| POST | `/posts/{id}/comments` | connecté | `{ content }` | 201 commentaire |
| DELETE | `/posts/{id}` | auteur ou ADMIN | — | 200 texte, sinon 403 |
| DELETE | `/posts/comments/{commentId}` | auteur ou ADMIN | — | 200 texte, sinon 403 |
| GET | `/documents?module=` | connecté | — | liste. `module` est optionnel |
| POST | `/documents` | PROF ou ADMIN | `{ title, description?, moduleName, fileUrl }` | 201, sinon 403 |
| GET | `/admin/users` | ADMIN | — | liste `{ id, fullName, email, role, userType, enabled }` |
| POST | `/admin/users` | ADMIN | `{ fullName, email, password, role }` | 201. `role` = `STUDENT` ou `PROF` seulement |
| PUT | `/admin/users/{id}` | ADMIN | `{ fullName, email, role, password? }` | 200. `password` vide = inchangé |
| PATCH | `/admin/users/{id}/status` | ADMIN | — | active / désactive |
| DELETE | `/admin/users/{id}` | ADMIN | — | interdit sur son propre compte |

Auth : **un seul JWT** dans `Authorization: Bearer <token>`, claim `role` = `ROLE_STUDENT` / `ROLE_PROF` / `ROLE_ADMIN`, durée 24 h (`jwt.expiration=86400000`). Pas de refresh token.

**Absent, donc non inventé :**

- pas de `POST /auth/refresh` : un 401 sur une route métier termine la session (un seul essai, flag `_retry`, promesse partagée, pas de boucle) ;
- pas de `POST /auth/change-password`. L’écran vérifie le mot de passe actuel avec `POST /auth/login`. Seul un ADMIN peut ensuite l’enregistrer avec `PUT /admin/users/{id}`. Étudiant et professeur voient un message explicite et restent connectés.

Port : **8085**. Spring Boot écoute déjà sur toutes les interfaces tant que `server.address` n’est pas fixé à `localhost`.

Comptes créés par `DataInitializer` (pas stockés dans l’app) : `admin@iset.tn` / `admin123`, `sonia@iset.tn` / `pass123`, `skander@iset.tn` / `pass123`, `sami@iset.tn` / `pass123`, `jesser@iset.tn` / `pass123`.

## Démarrage (PowerShell)

1. Trouver l’IPv4 du Wi-Fi (pas celle de WSL, pas 127.0.0.1) :

```powershell
ipconfig
```

Carte « Wi-Fi », ligne « Adresse IPv4 ». Ici : `192.168.1.29`.

2. La coller dans `mobile/.env` :

```text
EXPO_PUBLIC_API_URL=http://192.168.1.29:8085
```

Émulateur Android seulement (commentaire, ne pas l’utiliser sur le Redmi) : `http://10.0.2.2:8085`.

3. Backend, depuis `C:\Users\21695\Desktop\backend` (MySQL Laragon doit tourner) :

```powershell
.\mvnw.cmd spring-boot:run
```

Vérifier l’écoute. `0.0.0.0:8085` est correct. `127.0.0.1:8085` ne l’est pas :

```powershell
netstat -ano | findstr :8085
```

Si un jour seul localhost apparaît, ajouter dans `application.properties` (uniquement si vous l’autorisez) : `server.address=0.0.0.0`.

4. Pare-feu Windows, PowerShell **administrateur** :

```powershell
New-NetFirewallRule -DisplayName "ISET backend 8085" -Direction Inbound -Protocol TCP -LocalPort 8085 -Action Allow
```

5. Téléphone et PC sur le **même Wi-Fi**. Expo Go **58.0.5**. Dans `mobile` :

```powershell
cd C:\Users\21695\Desktop\backend\mobile
npx expo start
```

Scanner le QR code. Après chaque changement de `.env`, arrêter Expo (Ctrl+C) et relancer : la variable est lue au démarrage.

Si le Wi-Fi bloque le LAN (réseau invité, isolation des clients) :

```powershell
npx expo start --tunnel
```

En production l’API doit être en HTTPS. HTTP est limité au développement local.

## Erreurs fréquentes

1. **Network Error** — mauvaise IP, backend arrêté, pare-feu, ou téléphone pas sur le même Wi-Fi. L’écran de connexion affiche l’URL et le bouton « Tester la connexion ». Un HTTP 401 veut dire que le serveur est joignable.
2. **Timeout** — le port 8085 est filtré. Ouvrir le pare-feu, ou lancer `npx expo start --tunnel`.
3. **Boucle 401** — le login passe par un client Axios sans intercepteur. Un 401 métier ne relance la requête qu’une fois (`_retry`) et il n’y a pas de refresh : la session est effacée, retour au login. Une coupure réseau ne supprime pas le jeton.
4. **SecureStore sur le web** — `expo-secure-store` ne marche pas dans le navigateur. Un avertissement s’affiche et le jeton reste en mémoire. Utiliser Expo Go.
5. **Project is incompatible with this version of Expo Go** — le projet doit rester en SDK 58 (`expo` ~58.x dans `package.json`). Réparer avec :

```powershell
npx expo install expo@^58.0.0 --fix
npx expo install --check
```

## Checklist manuelle

- Login vide, email invalide, mauvais mot de passe : message, on reste sur l’écran.
- Bon mot de passe : onglets selon le rôle. Étudiant et professeur n’ont pas « Comptes ». « Essayer l’accès administration » affiche « Accès refusé » sans déconnexion.
- Professeur ou admin : dépôt d’un document. Étudiant : pas de bouton, lecture seule.
- Fil : créer, ouvrir (seul l’id est passé), commenter, supprimer sa publication. Supprimer celle d’un autre est refusé par le serveur (403) pour qui n’est pas auteur ni admin.
- Admin : créer un étudiant, modifier, activer/désactiver, supprimer. Impossible de se supprimer soi-même.
- Fermer complètement Expo Go, rouvrir : toujours connecté.
- Mode avion sur le fil : message réseau, le profil reste connecté. Rétablir le Wi-Fi, « Réessayer » recharge.
- Déconnexion, y compris si le backend est arrêté : retour au login.
- Changement de mot de passe : confirmation différente refusée. Mauvais mot de passe actuel : identifiants incorrects. Étudiant : message « route absente », session conservée. Admin : mot de passe mis à jour, session conservée (le serveur ne révoque pas le JWT).
- Jeton expiré (24 h, ou `jwt.expiration` raccourci côté backend) : la prochaine requête API ramène au login. Il n’y a pas de second jeton.
