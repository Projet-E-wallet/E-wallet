<div align="center">

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:0EA5E9,100:8B5CF6&height=220&section=header&text=E-WALLET&fontSize=64&fontColor=ffffff&animation=fadeIn&desc=Portefeuille%20multidevise&descAlignY=68" width="100%" alt="E-Wallet"/>

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=22&pause=900&color=8B5CF6&center=true&vCenter=true&width=420&lines=Envoyer+de+l'argent;Convertir+les+devises;Suivre+chaque+transaction" alt="Envoyer, convertir, suivre"/>

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)

</div>

<h2>Le projet</h2>

<p>E-Wallet est un projet créé par les étudiants du <b>Groupe 13</b>, coordonné par <b>Sidje Samuel</b> avec ses camarades <b>Laurent</b>, <b>Smith</b> et les autres membres du groupe, sous la direction du <b>Professeur Kimbi Xaviera</b>. Il est réalisé dans le cadre du cours INF151 (Introduction au génie logiciel) à l'Université de Yaoundé I.</p>

<p>Notre idée part d'un besoin simple : envoyer de l'argent à quelqu'un qui utilise une autre monnaie, et savoir exactement combien on paie et combien l'autre reçoit. L'application que nous développons permettra de le faire entre le franc CFA, le dollar, l'euro et le naira. Il s'agit d'une simulation pédagogique, aucun argent réel n'est utilisé.</p>

<h2>Comment ça fonctionne</h2>

<p>L'utilisateur crée son compte, se connecte et consulte ses soldes. Pour envoyer de l'argent, il choisit le destinataire, la devise et le montant. Avant de confirmer, l'application lui montre un devis avec le taux appliqué, les frais et la taxe. Si le solde est suffisant, le transfert est effectué et un reçu est conservé dans l'historique. Sinon, l'opération est refusée et rien n'est débité.</p>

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

<p>Par exemple, pour envoyer 10 000 XAF au taux de 600 XAF pour 1 USD, les frais sont de 350 XAF et la taxe de 67,38 XAF. L'expéditeur paie 10 417,38 XAF et le destinataire reçoit 16,67 USD.</p>

<h2>Qui utilise l'application</h2>

<table>
<tr>
<td width="33%" valign="top"><h3>Le client</h3>Il gère ses soldes, envoie de l'argent, paie les commerçants et retrouve ses reçus.</td>
<td width="33%" valign="top"><h3>Le commerçant</h3>Il reçoit des paiements et voit la commission prélevée sur chacun.</td>
<td width="33%" valign="top"><h3>L'administrateur</h3>Il fixe les taux et les frais, consulte les rapports et peut annuler une transaction.</td>
</tr>
</table>

<h2>Sous le capot</h2>

<p>Les pages sont écrites en HTML, CSS et JavaScript. Elles communiquent avec un serveur Java (Spring Boot) qui fait tous les calculs et les vérifications, puis enregistre les données dans PostgreSQL.</p>

<details>
<summary><b>Organisation du dépôt et méthode de travail</b></summary>
<br>
<ul>
<li><code>backend</code> : le code Java</li>
<li><code>frontend</code> : les pages web</li>
<li><code>database</code> : les scripts SQL</li>
<li><code>docs</code> : la documentation</li>
</ul>
<p>Chaque membre travaille sur sa propre branche. Son travail est relu avant de rejoindre <code>develop</code>, et la version finale est placée dans <code>main</code>.</p>
</details>

<br>

<div align="center">

<img src="https://capsule-render.vercel.app/api?type=rect&color=0:0EA5E9,100:8B5CF6&height=3" width="100%" alt=""/>

<h3>Groupe 13 — Projet 2027</h3>

<img src="https://img.shields.io/badge/Université-Yaoundé_I-0EA5E9?style=flat-square" alt="Université de Yaoundé I"/>
<img src="https://img.shields.io/badge/Cours-INF151-8B5CF6?style=flat-square" alt="INF151"/>
<img src="https://img.shields.io/badge/Remise-8_janvier_2027-EC4899?style=flat-square" alt="Remise le 8 janvier 2027"/>

<p><sub>© 2027 Groupe 13. Tous droits réservés.</sub></p>

<img src="https://capsule-render.vercel.app/api?type=waving&color=0:8B5CF6,100:0EA5E9&height=130&section=footer&text=Merci%20de%20votre%20visite&fontSize=24&fontColor=ffffff" width="100%" alt="Merci de votre visite"/>

</div>
