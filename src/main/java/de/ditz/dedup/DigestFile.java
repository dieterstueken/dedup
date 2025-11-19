package de.ditz.dedup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Objects;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 18.11.25
 * Time: 16:19
 */
public class DigestFile extends PathElement {

    final MD5Digest digest;

    BasicFileAttributes attrs;

    public DigestFile(Path path, MD5Digest digest) {
        super(path);
        this.digest = digest;
        if(Files.exists(path)) {
            try {
                this.attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    public DigestResult sync(Path other, BasicFileAttributes ottrs) throws IOException {
        if(attrs==null) {
            return create(other, ottrs);
        } else
            return link(other, ottrs);
    }

    private synchronized DigestResult create(Path other, BasicFileAttributes ottrs) throws IOException {
        // double check
        if(attrs!=null) {
            return link(other, ottrs);
        }

        Files.createLink(path, other);
        this.attrs = ottrs;

        return DigestResult.created;
    }

    private DigestResult link(Path other, BasicFileAttributes ottrs) throws IOException {
        Object ino = attrs.fileKey();
        if(Objects.equals(ino, ottrs.fileKey()))
            return DigestResult.equals;

        Files.delete(other);
        Files.createLink(other, path);
        return DigestResult.replaced;
    }
}
