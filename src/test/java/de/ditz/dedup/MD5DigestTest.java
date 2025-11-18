package de.ditz.dedup;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MD5DigestTest {

    static final long SIZE = 5*1024;

    Path tmpDir;

    Path testfile;

    @BeforeEach
    void setUp(@TempDir Path tmpDir) throws IOException {
        this.tmpDir = tmpDir;
        this.testfile = tmpDir.resolve("testfile");
        try(RandomAccessFile raf = new RandomAccessFile(testfile.toFile(), "rw")) {
             raf.seek(SIZE-1);
             raf.write((byte)0);
        }
    }

    @Test
    void testDigests() throws IOException {
        assertEquals("32ca18808933aa12e979375d07048a11", test(Long.MAX_VALUE));
        assertEquals("32ca18808933aa12e979375d07048a11", test(SIZE+1));
        assertEquals("f94747257ff4080b40d1cb2e97c32e23", test(SIZE));
        assertEquals("f94747257ff4080b40d1cb2e97c32e23", test(SIZE-1));
        assertEquals("462e3fcbeafd47e63eb6eba519c1defc", test(4096));
        assertEquals("e13768eb8c0f2cde48ec548236cf9187", test(0));
        assertEquals("e13768eb8c0f2cde48ec548236cf9187", test(-1));

        System.out.println(MD5Digest.digest(testfile).resolve(tmpDir, 4));
    }

    String test(long size) throws IOException {
        return MD5Digest.digest(testfile, size).toString();
    }

    @AfterEach
    void tearDown() {
    }
}