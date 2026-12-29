package cm.blive.wallet.user
public class User {

    private Long id;
    private String nom;
    private String telephone;
    private String motDePasse;

    public User() {
    }

    public User(Long id, String fullName, String email, String passwordhasrole) {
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

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String nom) {
        this.fullName = fullName;
    }

    public String getEmail () {
        return email;
    }

    public void Email(String telephone) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPassword(String motDePasse) {
        this.PasswordHashrole = passwordHash;
    }
}
