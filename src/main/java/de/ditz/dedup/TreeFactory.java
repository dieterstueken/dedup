package de.ditz.dedup;

import java.nio.file.Path;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 19.11.25
 * Time: 11:02
 */
public interface TreeFactory {
    DigestTree create(Path path);
}
