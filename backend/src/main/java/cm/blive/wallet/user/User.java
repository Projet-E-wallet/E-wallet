Parfait. ✅ Chemin exact, `User.java` dans le champ, branche `Java_calcul`. C'est exactement ce qu'on voulait.

Maintenant le code, même méthode : *copier-coller*, jamais taper à la main.

### Étape 1 : Copie le code

*Appuie longuement* sur le code ci-dessous, puis *Copier* :
package cm.blive.wallet.user;

public class User {

    private Long id;
    private String nom;
    private String telephone;
    private String motDePasse;

    public User() {
    }

    public User(Long id, String nom, String telephone, String motDePasse) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
### Étape 2 : Colle-le dans GitHub

*1.* Retourne sur GitHub, *appuie sur `Enter file contents here`*, la grande zone vide numérotée `1`
*2.* *Appuie longuement* dans cette zone, puis *Coller*

⚠️ Ne touche pas encore au bouton vert `Commit changes...`.

*Envoie-moi la capture* une fois le code collé. Je vérifie qu'il est complet, de `package` jusqu'à la dernière `}`, et on enregistre ensemble.
