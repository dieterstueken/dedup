package de.ditz.dedup;

import java.nio.file.Path;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 18.11.25
 * Time: 15:49
 */
public class DigestEntry extends DigestTree {

    final DigestTree[] elements = new DigestTree[256];

    final EntryFactory factory;

    public DigestEntry(EntryFactory factory, Path path) {
        super(path);
        this.factory = factory;
    }

    @Override
    public DigestFile getFile(MD5Digest digest) {
        int key = factory.key(digest);
        DigestTree element = elements[key];
        if(element==null) {
            synchronized(elements) {
                element = elements[key];
                if(element==null) {
                    elements[key] = element = factory.create(path, digest);
                }
            }
        }
        return element.getFile(digest);
    }
}
