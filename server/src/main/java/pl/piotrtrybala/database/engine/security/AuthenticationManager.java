package pl.piotrtrybala.database.engine.security;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.engine.security.permissions.GroupedPermissions;
import pl.piotrtrybala.database.engine.security.session.Session;
import pl.piotrtrybala.database.engine.security.session.impl.SessionManagerImpl;
import pl.piotrtrybala.database.engine.storage.StorageUtils;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLGroupStore;
import pl.piotrtrybala.database.engine.storage.metadata.sql.SQLUserStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.GroupStore;
import pl.piotrtrybala.database.engine.storage.metadata.stores.UserStore;
import pl.piotrtrybala.database.engine.storage.types.Group;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.Optional;

public class AuthenticationManager {

    private static final Logger LOGGER = LogManager.getLogger(AuthenticationManager.class.getName());

    private final SessionManager<Session> sessionManager;
    private final UserStore userStore;
    private final GroupStore groupStore;

    private static AuthenticationManager instance;

    private AuthenticationManager() {
        this.sessionManager = new SessionManagerImpl();
        this.userStore = new SQLUserStore();
        this.groupStore = new SQLGroupStore();
    }

    public static synchronized void initialize(EntrypointConfig.AuthConfig config) {
        if (instance != null) {
            throw new IllegalStateException("AuthenticationManager is already initialized");
        }
        instance = new AuthenticationManager();
        LOGGER.info("initializing authentication manager...");
        try {
            Optional<User> user = instance.userStore.findByUsername("root");
            if (user.isEmpty()) {
                LOGGER.info("initializing new root user with config password...");
                User rootUser = new User(
                        "root",
                        config.getRootPassword(),
                        true,
                        new GroupedPermissions("*")
                );
                instance.userStore.insert(rootUser);
            }
        } catch (RepositoryException e) {
            throw new RuntimeException(e);
        }
    }

    public static synchronized AuthenticationManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("AuthenticationManager should be initialized");
        }
        return instance;
    }

    public Session auth(String username, String password) throws Exception {
        Optional<User> user = this.userStore.findByUsername(username);
        String passwordHash = StorageUtils.hashPassword(password);

        if (user.isEmpty() || !user.get().getPassword().equals(passwordHash)) {
            throw new Exception("failed to authenticate user");
        }

        Optional<Session> session = this.sessionManager.create(user.get());
        if (session.isEmpty()) {
            throw new Exception("failed to authenticate user session");
        }

        return session.get();
    }

    public Optional<Session> retrieve(String sessionToken) throws Exception {
        return this.sessionManager.retrieve(sessionToken);
    }

    public void updatePassword(User user, String password) throws RepositoryException {
        user.setPassword(password);
        this.userStore.update(user);
    }

    public Group createGroup(String groupName) throws RepositoryException {
        int id = groupStore.insert(new Group(groupName));
        Optional<Group> group = groupStore.findById(id);
        return group.orElse(null);
    }

    public Group getGroup(String groupName) throws RepositoryException {
        return groupStore.findByName(groupName).orElse(null);
    }

    public User createUser(String username, String password) throws RepositoryException {
        int id = userStore.insert(new User(username, password, false, new GroupedPermissions()));
        return userStore.findById(id).orElse(null);
    }

    public User getUser(String username) throws RepositoryException {
        return userStore.findByUsername(username).orElse(null);
    }
}
