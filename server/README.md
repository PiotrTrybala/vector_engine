# vector_engine - CHONKER

## Query language

These are queries that Chonker supports:
- HANDSHAKE [x]
- AUTH [x]
- PASSWORD [x]
- CREATE COLLECTION [x]
- USE COLLECTION [x]
- SHOW [x]
- INSERT [x]
- UPDATE [x]
- DELETE [_]

### Queries documentation

#### HANDSHAKE <i>(implemented)</i>
Used for testing connection to database

        HANDSHAKE;

#### AUTH <i>(implemented)</i>
Used for authenticating with database using credentials

        AUTH <username> <password>;

Parameters:
- username: username associated with user account
- password: password associated with user account

Result:
- <b>OK</b>: User is successfully authenticated
- <b>InvalidPassword</b>: user password is invalid
- <b>NoUserFound</b>: user with given credentials is not found

#### Password <i><b>(not implemented)</i></b>
Used for changing user's password

        PASSWORD <new_password>;

Parameters:
- new_password: New password for <u>currently signed in</u> user

Result:
- <b>OK</b>: password successfully changed
- <b>InvalidPassword</b>: invalid password was provided

Queries

#### Create Collection <i>(implemented)</i>
Used for creating new namespace

Required permission: <u>namespace.create</u>

        CREATE COLLECTION <name>;

Parameters:
- name: namespace name to be created

Result:
- <b>OK</b>: namespace is created
- <b>CollectionExists</b>: namespace with this name already exists

#### Use Collection <i>(implemented)</i>
Selects namespace to work with

Required permissions: <u>namespace.use</u>

        USE COLLECTION <name>;

Parameters:
- <b>OK</b>: namespace is now used for operations
- <b>NoCollectionFound</b>: namespace with this name was not found
- <b>Unauthorized</b>: user does not have required permissions to perform this operation 

#### Show <i>(implemented)</i>
Shows different entities in database

Required permissions: <u>database.show</u>

        SHOW <COLLECTIONS | COLLECTION | USER | EMBEDDINGS>;

Parameters:
- target: target of show command, which are as follows:
  - <i>COLLECTIONS</i>: show all namespaces created by current user
  - <i>COLLECTION</i>: show currently chosen namespace (selected by <b>USE</b> command)
  - <i>USER</i>: show currently signed in user
  - <i>EMBEDDINGS</i>: show all embeddings from current namespace (selected by <b>USE</b> command)

Result:
- <b>OK</b>: shows data related to target
- <b>NoCollectionSelected</b>: in target <i>COLLECTION</i> when there is no namespace selected
- <b>UserNotAuthenticated</b>: in target <i>USER</i> when user is not authenticated

#### Insert <i>(implemented)</i>
Inserts new data into namespace

Required permissions: <u>namespace.insert</u>

        INSERT INTO <collection_name> TYPE <content_type> BEGIN `<content>` END;

Parameters:
- collection_name: name of namespace for data to be inserted in
- content_type: what type content is inserted. Supported:
  - <b>TEXT</b>: text content
- content: actual content passed to query

Result:
- <b>OK</b>: data was inserted
- <b>InsertError</b>: there was a problem with inserting new data

#### Update <i>(implemented)</i>
Updates embedding's data

Required permissions: <u>namespace.update</u>

        UPDATE <collection_name> TYPE <METADATA | EMBEDDING> VALUE <BEGIN `<content>` END | [key:value as int,key:value as string, key:value as double, key:value as boolean] WHERE <expression | vector=<embedding> OR id = <value> >;

Parameters:
- collection_name: name of namespace for data to be updated in
- content_type: what type of content is updated. Supported
  - <b>METADATA</b>: metadata
  - <b>EMBEDDING</b>: content
- content: when EMBEDDING type is selected, then new content
- metadata: when METADATA type is selected, then new metadata
- expression: expression to apply

#### Select <i>(not implemented)</i>
Selects embedding's data

Required permissions: <u>namespaces.select</u>

      SELECT <METADATA [key, ...] | TEXT> 
          FROM <collection_name> 
          WHERE vector=<embedding> OR id = [values] 
          LIMIT <value>;

Parameters:
- metadata: when selecting METADATA, select all metadata from similar vectors
- text: when selecting TEXT, select text content of embedding
- collection_name: name of namespace where data is coming from
- where:
  - vector: vector to be searched
  - id: select by id
- value: limiting 

#### Delete
Deletes entity. Supports only embeddings by id

Required permissions: <u>namespaces.delete</u>

    DELETE EMBEDDING FROM <namespace_name> WHERE id = <id>;

Parameters:
- entityType: what have to be deleted (only supports EMBEDDING)
- namespace_name: name of namespace
- id: embedding's id

## Authentication API



//        Connection connection = ConnectionManager.getConnection();
//
//        AuthManager manager = new AuthManager(connection);

//        Group rootGroup = manager.createGroup("root");
//        rootGroup.addPermission("*.*");
//        rootGroup.flush();

//        Group adminGroup = manager.createGroup("group1");
//        adminGroup.addPermission("namespace.create");
//        adminGroup.addPermission("embedding.insert");
//        adminGroup.flush();

//        Group retrievedGroup = manager.retrieveGroup("root");
//        LOGGER.info("group: {}", retrievedGroup.toString());

//        User root = manager.createUser("root", User.generatePassword());
//        root.assignGroup(retrievedGroup);
//        root.flush();

//        User admin = manager.createUser("admin", "admin123");
//        admin.assignGroup(adminGroup);
//        admin.flush();

//        User retrievedUser = manager.retrieveUser("root");
//        retrievedUser.assignGroup(retrievedGroup);
//        retrievedUser.update();
//
//        LOGGER.info("user: {}", retrievedUser.toString());

public GroupRepositoryImpl(Connection connection) {
this.connection = connection;
}