package pl.piotrtrybala.database.security;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.EntrypointConfig;
import pl.piotrtrybala.database.security.permissions.GroupedPermissions;
import pl.piotrtrybala.database.security.session.Session;
import pl.piotrtrybala.database.security.session.impl.SessionManagerImpl;
import pl.piotrtrybala.database.storage.MetadataUtils;
import pl.piotrtrybala.database.storage.RepositoryException;
import pl.piotrtrybala.database.storage.impl.UserRepositoryImpl;
import pl.piotrtrybala.database.storage.repositories.UserRepository;
import pl.piotrtrybala.database.storage.types.User;

import java.util.Optional;

public class AuthenticationManager {

    private static final Logger LOGGER = LogManager.getLogger(AuthenticationManager.class.getName());

    private final SessionManager<Session> sessionManager;
    private final UserRepository userRepository;

    private static AuthenticationManager instance;

    private AuthenticationManager() {
        this.sessionManager = new SessionManagerImpl();
        this.userRepository = new UserRepositoryImpl();
    }

    public static synchronized void initialize(EntrypointConfig.AuthConfig config) {
        if (instance != null) {
            throw new IllegalStateException("AuthenticationManager is already initialized");
        }
        instance = new AuthenticationManager();

        // add root user if it does not exist
        try {
            Optional<User> user = instance.userRepository.findByUsername("root");
            if (user.isEmpty()) {
                User rootUser = new User(
                        "root",
                        config.rootPassword(),
                        true,
                        new GroupedPermissions("*")
                );
                instance.userRepository.insert(rootUser);
            }
        } catch(RepositoryException e) {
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
        String passwordHash = MetadataUtils.hashPassword(password);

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
}
