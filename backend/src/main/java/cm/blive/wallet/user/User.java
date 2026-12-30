package cm.blive.wallet.user;
public class User {

    private Long id;
    private String fullName;
    private String email;
    private String passwordHasshrole;

    public User() {
    }

    public User(Long id, String fullName, String email, String passwordHash, String role) {
        this.id = id;
        this.fullName = fullName;
        this.email = email ;
        this.passwordHashrole = passwordHashrole;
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

    public String getemail () {
        return email;
    }

    public void Email(String telephone) {
        this.email = email;
    }

    public String getpasswordHash() {
        return passwordHashrole;
    }

    public void setPasswordHash(String passwordHash) {
        this.PasswordHash = passwordHash;
    }
    public String getrot() {
        return rote;
    }
    public void setRot(String rote) {
        this.rote = rote;
}
