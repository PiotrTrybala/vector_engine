package pl.piotrtrybala.database.recovery;

import pl.piotrtrybala.database.command.Command;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Date;

public class Entry {

//    private final int id;
//    private final Date createdAt;
//    private final Command command;
//
//    public Entry(int id, Date createdAt, Command command) {
//        this.id = id;
//        this.createdAt = createdAt;
//        this.command = command;
//    }
//
//    public int getId() {
//        return id;
//    }
//
//    public Date getCreatedAt() {
//        return createdAt;
//    }
//
//    public Command getCommand() {
//        return command;
//    }
//
//    public byte[] toBytes() throws IOException {
//        ByteArrayOutputStream output = new ByteArrayOutputStream();
//
//        try (DataOutputStream out = new DataOutputStream(output)) {
//            out.write(this.id);
//            out.write(Math.toIntExact(this.createdAt.getTime()));
//
//        } catch (IOException e) {
//            throw new IOException(e);
//        }
//
//        return output.toByteArray();
//    }
}
