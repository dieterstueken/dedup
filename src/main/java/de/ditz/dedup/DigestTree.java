package de.ditz.dedup;

import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 18.11.25
 * Time: 16:04
 */
abstract public class DigestTree extends PathElement {

    public DigestTree(Path path) {
        super(path);
    }

    abstract public DigestFile getFile(MD5Digest digest);

    public static DigestTree root(String root) throws NotDirectoryException {
        return root(Paths.get(root));
    }

    public static DigestTree root(Path root) throws NotDirectoryException {

        //Files.createDirectories(digestRoot);
        if(!Files.isDirectory(root)) {
            throw new NotDirectoryException(root.toString());
        }

        EntryFactory factory = EntryFactory.create(4);
        return new DigestEntry(factory, root);
    }
}
