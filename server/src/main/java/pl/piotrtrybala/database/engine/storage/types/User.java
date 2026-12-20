package pl.piotrtrybala.database.engine.storage.types;

import pl.piotrtrybala.database.engine.security.IPermissions;
import pl.piotrtrybala.database.engine.storage.MetadataUtils;

import java.sql.Timestamp;
import java.util.Random;

public class User {

    private int id = -1;
    private String username;
    private String password;
    private final boolean root;
    private IPermissions<String, String> permissions;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    private Group group;

    private static final Random random = new Random();
    private static final String CHARSET = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM1234567890";
    private static final int PASSWORD_LENGTH = 16;

    public User(int id, String username, String passwordHash, boolean root, IPermissions<String, String> permissions, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.username = username;
        this.password = passwordHash;
        this.root = root;
        this.permissions = permissions;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.group = null;
    }

    public User(String username, String password, boolean root, IPermissions<String, String> permissions) {
        this.username = username;
        this.password = MetadataUtils.hashPassword(password); // sha256
        this.root = root;
        this.permissions = permissions;
    }

    public void assignGroup(Group group) {
        this.group = group;
    }

    public static String generatePassword() {
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < PASSWORD_LENGTH; i++) {
            password.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
        }
        return password.toString();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public IPermissions<String, String> getPermissions() {
        return permissions;
    }

    public int getId() {
        return id;
    }

    public boolean isRoot() {
        return root;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", root=" + root +
                ", permissions=" + permissions +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", group=" + group +
                '}';
    }
}
