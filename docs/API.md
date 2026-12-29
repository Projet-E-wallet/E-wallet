# E-Wallet : les échanges entre le site et le serveur

Ce document nous sert à travailler ensemble sans nous bloquer.
Le frontend appelle ces adresses, le backend répond.

GET : lire une information.
POST : envoyer une information.

Les montants sont envoyés en texte, par exemple "16.67".

---

## Comptes et soldes (Yannick)

- Créer un compte
  `POST /api/auth/register`
  Pour : tout le monde

- Se connecter
  `POST /api/auth/login`
  Pour : tout le monde

- Voir ses soldes
  `GET /api/wallets`
  Pour : utilisateur connecté

- Recharger son solde (démonstration)
  `POST /api/wallets/deposit`
  Pour : client

---

## Taux et devis (Razaq)

- Voir les devises
  `GET /api/currencies`
  Pour : utilisateur connecté

- Voir les taux
  `GET /api/rates`
  Pour : utilisateur connecté

- Enregistrer un taux
  `POST /api/rates`
  Pour : administrateur

- Calculer un devis
  `POST /api/devis`
  Pour : client

---

## Transferts et paiements (Laurent)

- Envoyer de l'argent
  `POST /api/transferts`
  Pour : client

- Payer un commerçant
  `POST /api/paiements`
  Pour : client

- Annuler une transaction
  `POST /api/admin/transactions/{id}/annulation`
  Pour : administrateur

---

## Historique et rapports (Sidje)

- Voir l'historique
  `GET /api/transactions`
  Pour : utilisateur connecté

- Voir un reçu
  `GET /api/transactions/{id}/recu`
  Pour : utilisateur connecté

- Voir les rapports
  `GET /api/admin/rapports`
  Pour : administrateur

---

`{id}` est le numéro de la transaction.

Avant de changer une adresse, prévenez le groupe.
