package de.ditz.dedup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 18.11.25
 * Time: 16:21
 */
public class DigestDirectory extends DigestTree {

    final List<DigestFile> files = new ArrayList<>();

    private DigestDirectory(Path path) {
        super(path);
    }

    public static DigestDirectory create(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new DigestDirectory(path);
    }

    @Override
    public DigestFile getFile(MD5Digest digest) {
        int i = files.size();
        DigestFile file = find(digest, 0);

        if(file==null) {
            synchronized (files) {
                file = find(digest, i);
                if(file==null) {
                    file = newFile(digest);
                    files.add(file);
                }
            }
        }

        return file;
    }

    DigestFile find(MD5Digest digest, int i) {
        while (i < files.size()) {
            DigestFile file = files.get(i++);
            if (file.digest.equals(digest))
                return file;
        }

        return null;
    }

    private DigestFile newFile(MD5Digest digest) {
        String name = String.format("%8x%016x", digest.hi, digest.lo);
        Path filePath = this.path.resolve(name);
        return new DigestFile(filePath, digest);
    }
}
