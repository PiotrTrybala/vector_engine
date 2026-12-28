package pl.piotrtrybala.database.engine.security;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.engine.security.permissions.GroupedPermissions;
import pl.piotrtrybala.database.engine.security.session.Session;
import pl.piotrtrybala.database.engine.security.session.impl.SessionManagerImpl;
import pl.piotrtrybala.database.engine.storage.StorageUtils;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.impl.GroupRepositoryImpl;
import pl.piotrtrybala.database.engine.storage.impl.UserRepositoryImpl;
import pl.piotrtrybala.database.engine.storage.metadata.repositories.GroupRepository;
import pl.piotrtrybala.database.engine.storage.metadata.repositories.UserRepository;
import pl.piotrtrybala.database.engine.storage.types.Group;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.Optional;

public class AuthenticationManager {

    private static final Logger LOGGER = LogManager.getLogger(AuthenticationManager.class.getName());

    private final SessionManager<Session> sessionManager;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;

    private static AuthenticationManager instance;

    private AuthenticationManager() {
        this.sessionManager = new SessionManagerImpl();
        this.userRepository = new UserRepositoryImpl();
        this.groupRepository = new GroupRepositoryImpl();
    }

    public static synchronized void initialize(EntrypointConfig.AuthConfig config) {
        if (instance != null) {
            throw new IllegalStateException("AuthenticationManager is already initialized");
        }
        instance = new AuthenticationManager();
        LOGGER.info("initializing authentication manager...");
        try {
            Optional<User> user = instance.userRepository.findByUsername("root");
            if (user.isEmpty()) {
                LOGGER.info("initializing new root user with config password...");
                User rootUser = new User(
                        "root",
                        config.getRootPassword(),
                        true,
                        new GroupedPermissions("*")
                );
                instance.userRepository.insert(rootUser);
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
        Optional<User> user = this.userRepository.findByUsername(username);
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
        this.userRepository.update(user);
    }

    public Group createGroup(String groupName) throws RepositoryException {
        int id = groupRepository.insert(new Group(groupName));
        Optional<Group> group = groupRepository.findById(id);
        return group.orElse(null);
    }

    public Group getGroup(String groupName) throws RepositoryException {
        return groupRepository.findByName(groupName).orElse(null);
    }

    public User createUser(String username, String password) throws RepositoryException {
        int id = userRepository.insert(new User(username, password, false, new GroupedPermissions()));
        return userRepository.findById(id).orElse(null);
    }

    public User getUser(String username) throws RepositoryException {
        return userRepository.findByUsername(username).orElse(null);
    }
}
