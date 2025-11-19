package de.ditz.dedup;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MD5Digest implements Comparable<MD5Digest> {

    final Long lo;

    final Long hi;

    MD5Digest(Long lo, Long hi) {
        this.lo = lo;
        this.hi = hi;
    }

    static MD5Digest create(byte[] digest) {
        long lo=0, hi=0;
        for(int i=0; i<8; ++i) {
            lo <<= 8;
            lo |= digest[i] & 0xFFL;

            hi <<= 8;
            hi |= digest[i+8] & 0xFFL;
        }

        return new MD5Digest(lo, hi);
    }

    @Override
    public String toString() {
        return String.format("%08x:%08x", lo, hi);
    }

    public static MD5Digest digest(Path path) throws IOException {
        return digest(path, Long.MAX_VALUE);
    }

    public static MD5Digest digest(Path path, long size) throws IOException {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");

            boolean finished = false;
            try (InputStream is = Files.newInputStream(path);
                 DigestInputStream dis = new DigestInputStream(is, digest)) {

                byte[] buffer = new byte[4096];
                long read=0;
                while(read<size) {
                    int n = (int) Math.min(buffer.length, size);
                    n = dis.read(buffer, 0, n);
                    if(n<0) {
                        finished = true;
                        break;
                    } else {
                        read += n;
                    }
                }
            }

            // append real file size to the digest.
            if(!finished) {
                size = Files.size(path);
                while(size!=0) {
                    byte b = (byte) (size&0xFF);
                    digest.update(b);
                    size >>>= 8;
                }
            }

            return MD5Digest.create(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int compareTo(MD5Digest other) {
        int i = hi.compareTo(other.hi);
        if(i==0)
            i = lo.compareTo(other.lo);

        return i;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MD5Digest md5Digest
                && Objects.equals(lo, md5Digest.lo)
                && Objects.equals(hi, md5Digest.hi);
    }

    @Override
    public int hashCode() {
        return lo.hashCode() ^ hi.hashCode();
    }
}
