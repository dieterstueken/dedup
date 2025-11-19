package de.ditz.dedup;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Objects;

public class Digester {

    final DigestTree digestTree;

    int created = 0;
    int linked = 0;

    public Digester(DigestTree digestTree) {
        this.digestTree = digestTree;
    }

    private static Digester open(String digestRoot) throws IOException {
        return new Digester(DigestTree.root(digestRoot));
    }

    boolean digest(Path path) throws IOException {
        BasicFileAttributes attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);

        if(attrs.isSymbolicLink()) {
            return false;
        }

        if(attrs.isDirectory()) {
            FileTime fileTime = attrs.lastModifiedTime();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
                boolean modified = false;
                for (Path entry: stream) {
                    if(digest(entry))
                        modified = true;
                }
                if(modified)
                    Files.setLastModifiedTime(path, fileTime);
            }

            return false;
        }

        if(attrs.isRegularFile()) {
            return digestFile(path, attrs);
        }

        return false;
    }

    boolean digestFile(Path path, BasicFileAttributes attrs) throws IOException {
        MD5Digest digest = MD5Digest.digest(path);

        DigestFile file = digestTree.getFile(digest);
        Object ino = file.fileKey();

        if(ino==null) {
            Files.createLink(file.path, path);
            ++created;
        } else if(!Objects.equals(ino, attrs.fileKey())) {
            Files.delete(path);
            Files.createLink(path, file.path);
            ++linked;
            return true;
        }

        return false;
    }

    public static void main(String[] args) throws IOException {
        if(args.length > 1) {
            Digester digester = Digester.open(args[0]);
            for(int i=1;i<args.length;i++) {
                digester.digest(Paths.get(args[i]));
            }

            System.out.format("%,d created, %,d linked\n", digester.created, digester.linked);
        }
    }
}
