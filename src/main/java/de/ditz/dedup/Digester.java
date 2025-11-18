package de.ditz.dedup;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.Objects;

public class Digester {

    final Path digestRoot;

    public Digester(Path digestRoot) {
        this.digestRoot = digestRoot;
    }

    private static Digester open(Path digestRoot) throws IOException {
        Files.createDirectories(digestRoot);
        if(!Files.isDirectory(digestRoot)) {
            throw new NotDirectoryException(digestRoot.toString());
        }
        return new Digester(digestRoot);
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
        MD5Digest hash = MD5Digest.digest(path);
        Path digestDir = hash.resolve(digestRoot, 4);
        Files.createDirectories(digestDir);

        Path digestFile = digestDir.resolve(hash.toString(4));
        if(Files.isRegularFile(digestFile)) {
            Object inode = Files.readAttributes(digestFile, BasicFileAttributes.class).fileKey();
            if(!Objects.equals(inode, attrs.fileKey())) {
                Files.delete(path);
                Files.createLink(path, digestFile);
                return true;
            }
        }
        
        return false;
    }

    public static void main(String[] args) throws IOException {
        if(args.length > 1) {
            Path digestRoot = Paths.get(args[0]);
            Digester digester = Digester.open(digestRoot);
            for(int i=1;i<args.length;i++) {
                digester.digest(Paths.get(args[i]));
            }
        }
    }
}
