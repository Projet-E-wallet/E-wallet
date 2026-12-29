<br>
<br>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0EA5E9,50:8B5CF6,100:EC4899&height=250&section=header&text=E-WALLET&fontSize=72&fontColor=ffffff&animation=fadeIn&desc=Portefeuille%20multidevise&descAlignY=68" width="100%" alt="E-Wallet"/>

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=22&pause=900&color=8B5CF6&center=true&vCenter=true&width=420&lines=Envoyer+de+l'argent;Convertir+les+devises;Suivre+chaque+transaction;Bienvenue+chez+nous" alt="Bienvenue sur E-Wallet"/>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![HTML](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![JS](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black)

$\color{#0EA5E9}{\textsf{Envoyer}}$ &nbsp; 💸 &nbsp; $\color{#8B5CF6}{\textsf{Convertir}}$ &nbsp; 💱 &nbsp; $\color{#10B981}{\textsf{Recevoir}}$

<br>

[💳 Projet](#projet) &nbsp;|&nbsp; [⚙️ Fonctionnement](#fonctionnement) &nbsp;|&nbsp; [🌟 Fonctions](#fonctions) &nbsp;|&nbsp; [📅 Calendrier](#calendrier) &nbsp;|&nbsp; [👥 Équipe](#equipe)

</div>

<br>

<img src="https://capsule-render.vercel.app/api?type=rect&color=0:0EA5E9,50:8B5CF6,100:EC4899&height=4" width="100%" alt=""/>

<a id="projet"></a>

# 💳 Le projet

E-Wallet est un projet créé par les étudiants du <b>Groupe 13</b> 🎓

Il est coordonné par <b>Sidje Samuel</b> avec ses camarades <b>Laurent</b>, <b>Smith</b> et les autres membres du groupe, sous la direction du <b>Professeur Kimbi Xaviera</b> 👩‍🏫

Il est réalisé dans le cadre du cours <b>INF151</b> (Introduction au génie logiciel) à l'<b>Université de Yaoundé I</b> 🏛️

<br>

# 💡 Notre idée

Envoyer de l'argent à quelqu'un qui utilise <b>une autre monnaie</b>, et savoir exactement <b>combien on paie</b> et <b>combien l'autre reçoit</b> 🤝

<div align="center">

| 🇨🇲 | 🇺🇸 | 🇪🇺 | 🇳🇬 |
|:-:|:-:|:-:|:-:|
| <b>Franc CFA</b> | <b>Dollar</b> | <b>Euro</b> | <b>Naira</b> |
| XAF | USD | EUR | NGN |

</div>

> [!NOTE]
> Il s'agit d'une <b>simulation pédagogique</b> : aucun argent réel n'est utilisé.

<br>

<img src="https://capsule-render.vercel.app/api?type=rect&color=0:EC4899,50:8B5CF6,100:0EA5E9&height=4" width="100%" alt=""/>

<a id="fonctionnement"></a>

# ⚙️ Comment ça fonctionne

🔐 L'utilisateur <b>crée son compte</b> et se connecte.

👛 Il consulte ses <b>soldes</b>.

✍️ Il choisit le <b>destinataire</b>, la <b>devise</b> et le <b>montant</b>.

🧮 L'application affiche un <b>devis</b> : taux, frais et taxe.

✅ Si le solde suffit, le transfert est effectué et le <b>reçu</b> est conservé.

⛔ Sinon, l'opération est refusée et <b>rien n'est débité</b>.

<br>

```mermaid
flowchart TD
    A([Connexion]) --> B[Destinataire et montant]
    B --> C[Devis]
    C --> D{Solde suffisant ?}
    D -->|Oui| E([Transfert et reçu])
    D -->|Non| F([Refus])
    style A fill:#0EA5E9,color:#fff
    style B fill:#6366F1,color:#fff
    style C fill:#8B5CF6,color:#fff
    style D fill:#F59E0B,color:#fff
    style E fill:#10B981,color:#fff
    style F fill:#EF4444,color:#fff
```

<br>

# 🧾 Un exemple

Pour envoyer <b>10 000 XAF</b>, avec <b>1 USD = 600 XAF</b> :

<div align="center">

| 💼 Frais | 🏛️ Taxe | 💳 Total payé | 🎁 Montant reçu |
|:-:|:-:|:-:|:-:|
| 350 XAF | 67,38 XAF | <b>10 417,38 XAF</b> | <b>16,67 USD</b> |

</div>

<br>

<img src="https://capsule-render.vercel.app/api?type=rect&color=0:0EA5E9,50:8B5CF6,100:EC4899&height=4" width="100%" alt=""/>

<a id="fonctions"></a>

# 🌟 Les fonctions prévues

<table>
<tr>
<td width="33%" valign="top" align="center"><h3>👤 Le client</h3>Inscription<br>Soldes par devise<br>Devis et transfert<br>Historique et reçu</td>
<td width="33%" valign="to
