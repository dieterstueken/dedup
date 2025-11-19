package de.ditz.dedup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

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
    }

    public Object fileKey() {
        if(attrs==null) {
            if(Files.exists(path)) {
                try {
                    this.attrs = Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            }
        }

        return attrs==null ? null : attrs.fileKey();
    }
}
