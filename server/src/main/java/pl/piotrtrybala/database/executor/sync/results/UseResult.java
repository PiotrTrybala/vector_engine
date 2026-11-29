package pl.piotrtrybala.database.executor.sync.results;

import pl.piotrtrybala.database.command.types.UseCommand;
import pl.piotrtrybala.database.executor.Result;

public class UseResult implements Result {

    private final UseCommand query;

    public UseResult(UseCommand query) {
        this.query = query;
    }

    @Override
    public char[] getResult() {

//        if (this.sessionStorage.has(null)) {
//            return "User is not authenticated".toCharArray();
//
//        }
//
//        // add authorization check
//
//        Session session = this.sessionStorage.retrieve(null);
//
//        User user = session.getUser();
//        String collectionName = query.getCollectionName();
//
//        Collection collection = null;
//
//        try {
//            Optional<Collection> c = MetadataStorage.getInstance().getCollectionRepository().findById(
//                    user.getId(),
//                    collectionName
//            );
//
//            if (c.isPresent()) {
//                collection = c.get();
//            }
//        } catch(RepositoryException e) {
//            return "This collection could not be found".toCharArray();
//        }
//
//        session.setCurrentCollection(collection);
//        String message = "OK";
//        return message.toCharArray();
        return "OK".toCharArray();
    }
}
