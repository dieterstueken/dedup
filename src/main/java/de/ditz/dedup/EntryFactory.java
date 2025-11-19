package de.ditz.dedup;

import java.nio.file.Path;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 19.11.25
 * Time: 11:01
 */
public class EntryFactory implements TreeFactory {

    final int index;
    final TreeFactory factory;

    EntryFactory(int index, TreeFactory factory) {
        this.index = index;
        this.factory = factory;
    }

    int key(MD5Digest digest) {
        long key = digest.hi >> (8 * index);
        return (int) (key & 0xffL);
    }

    public DigestTree create(Path path, MD5Digest digest) {
        String name = String.format("%02x", key(digest));
        return factory.create(path.resolve(name));
    }

    @Override
    public DigestTree create(Path path) {
        return new DigestEntry(this, path);
    }

    public static EntryFactory create(int index) {

        EntryFactory factory = new EntryFactory(index, DigestDirectory::create);
        while(index<7) {
            factory = new EntryFactory(++index, factory);
        }

        return factory;
    }
}
