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

public class MD5Digest {

    static final List<String> hex;

    static {
        String digits = "0123456789abcdef";
        StringBuilder sb = new StringBuilder(2);
        List<String> tmp = new ArrayList<>(256);
        for(int i=0; i<256; ++i) {
            sb.append(digits.charAt((i >> 4) & 0xf));
            sb.append(digits.charAt(i& 0xf));
            tmp.add(sb.toString());
            sb.setLength(0);
        }
        hex = List.copyOf(tmp);
    }

    final byte[] digest;

    MD5Digest(byte[] digest) {
        this.digest = digest;
    }

    public String hex(int i) {
        return hex.get(digest[i] & 0xff);
    }

    @Override
    public String toString() {
        return toString(0);
    }

    public String toString(int i) {
        StringBuilder sb = new StringBuilder(2*digest.length);
        while(i<digest.length) {
            byte b=digest[i++];
            sb.append(hex.get(b&0xff));
        }
        return sb.toString();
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
                    size >>= 8;
                }
            }

            return new MD5Digest(digest.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public Path resolve(int i) {
        return resolve(null, i);
    }

    public Path resolve(Path path, int i) {
        for(int k=0; k<i; ++k) {
            String hex = hex(k);
            path = path==null ? Path.of(hex) : path.resolve(hex);
        }

        return path;
    }
}
