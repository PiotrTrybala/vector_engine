package pl.piotrtrybala.database.engine.security.permissions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PermissionTree {

    private static final String PERMISSIONS_GROUP_ALL = "*";

    public static class Node {

        private final String segment;
        private final boolean group;
        private boolean allowed;
        private final Map<String, Node> children = new HashMap<>();

        public Node(String segment, boolean allowed) {
            this.segment = segment;
            this.group = PERMISSIONS_GROUP_ALL.equals(segment);
            this.allowed = allowed;
        }

        public String getSegment() {
            return segment;
        }

        public boolean isGroup() {
            return group;
        }

        public boolean isAllowed() {
            return allowed;
        }

        public Map<String, Node> getChildren() {
            return children;
        }
    }

    private final Node root;

    public PermissionTree() {
        this.root = new Node(PERMISSIONS_GROUP_ALL, false);
    }

    public static PermissionTree parse(String permissions) {
        PermissionTree tree = new PermissionTree();
        if (permissions == null || permissions.isBlank()) {
            return tree;
        }

        String[] parts = permissions.split(",");
        for (String raw : parts) {
            String permission = raw.trim();
            if (!permission.isEmpty()) {
                tree.add(permission);
            }
        }
        return tree;
    }

    public void add(String permission) {
        String[] segments = this.splitPermission(permission);
        Node current = root;

        for (String segment : segments) {
            current = current.children.computeIfAbsent(segment, s -> new Node(s, false));
        }
        current.allowed = true;
    }

    public void remove(String permission) {
        String[] segments = splitPermission(permission);
        removeRecursive(root, segments, 0);
    }

    private boolean removeRecursive(Node current, String[] segments, int index) {
        if (index == segments.length) {
            current.allowed = false;
            return current != root && current.children.isEmpty();
        }

        String segment = segments[index];
        Node child = current.children.get(segment);
        if (child == null) {
            return false;
        }

        boolean shouldDeleteChild = removeRecursive(child, segments, index + 1);
        if (shouldDeleteChild) {
            current.children.remove(segment);
        }

        return current != root && !current.allowed && current.children.isEmpty();
    }

    public boolean has(String permission) {
        if (permission == null || permission.isBlank()) {
            return false;
        }
        String[] segments = splitPermission(permission);
        return matches(root, segments, 0);
    }

    public boolean matches(Node current, String[] segments, int index) {

        Node all = current.children.get(PERMISSIONS_GROUP_ALL); // root permissions ("*")
        if (all != null && all.group && all.allowed) {
            return true;
        }

        if (index == segments.length) {
            return current.allowed;
        }

        String segment = segments[index];
        Node next = current.children.get(segment);
        if (next == null){
            return false;
        }

        if (next.group && next.allowed) {
            return true;
        }

        return matches(next, segments, index + 1);
    }

    public boolean hasAll(List<String> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return true;
        }
        for (String permission : permissions) {
            if (!this.has(permission)) {
                return false;
            }
        }
        return true;
    }

    public Node getRoot() {
        return root;
    }

    private String[] splitPermission(String permission) {
        if (permission == null || permission.isBlank()) {
            throw new IllegalArgumentException("Permission cannot be null or blank");
        }
        String[] parts = permission.trim().split("\\.");
        for (String part : parts) {
            if (part.isEmpty()) {
                throw new IllegalArgumentException("Invalid permission format: " + permission);
            }
        }
        return parts;
    }

    private String serialize() {
        List<String> permissions = new ArrayList<>();
        this.collectAllowed(root, new ArrayList<>(), permissions);
        return String.join(",", permissions);
    }

    private void collectAllowed(Node current, List<String> path, List<String> result) {
        if (current != root) {
            path.add(current.getSegment());
        }

        if (current.isAllowed() && !path.isEmpty()) {
            result.add(String.join(".", path));
        }

        for (Node child : current.getChildren().values()) {
            collectAllowed(child, path, result);
        }

        if (current != root) {
            path.removeLast();
        }
    }

    @Override
    public String toString() {
        return serialize();
    }
}
