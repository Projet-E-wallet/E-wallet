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
