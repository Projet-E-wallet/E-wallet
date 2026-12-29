package cm.blive.wallet.user;

import java.util.ArrayList;
import java.util.List;

public class AuthController {

    private List<User> users = new ArrayList<>();
    private Long nextId = 1L;

    public User inscrire(String fullName, String email, String motDePasse) {
        for (User u : users) {
            if (u.getEmail().equals(email)) {
                return null;
            }
        }
        User nouveau = new User(nextId, fullName, email, motDePasse, "USER");
        nextId = nextId + 1;
        users.add(nouveau);
        return nouveau;
    }

    public User connecter(String email, String motDePasse) {
        for (User u : users) {
            if (u.getEmail().equals(email) && u.getPasswordHash().equals(motDePasse)) {
                return u;
            }
        }
        return null;
    }
}
