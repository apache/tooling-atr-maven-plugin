/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.tooling.atr.client;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class FileJwtCacheTest {

    private static final URL URL1 = url("https://releases.apache.org/");

    private static final URL URL2 = url("https://test.apache.org/");

    @TempDir
    Path tempDir;

    private static URL url(String url) {
        try {
            return new URL(url);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static long inMinutes(int minutes) {
        return Instant.now().getEpochSecond() + minutes * 60L;
    }

    @Test
    void jwtShouldBeReadByNextRun() {
        Path file = tempDir.resolve("jwt.json");
        long expires = inMinutes(30);

        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", expires));

        Jwt jwt = new FileJwtCache(file, URL1, "user").get().get();
        assertEquals("jwt1", jwt.getToken());
        assertEquals(expires, jwt.getExpires());
    }

    @Test
    void missingFileShouldGiveNoJwt() {
        assertFalse(new FileJwtCache(tempDir.resolve("jwt.json"), URL1, "user")
                .get()
                .isPresent());
    }

    @Test
    void missingDirectoryShouldBeCreated() {
        Path file = tempDir.resolve("dir").resolve("jwt.json");

        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));

        assertEquals("jwt1", new FileJwtCache(file, URL1, "user").get().get().getToken());
    }

    @Test
    void jwtForOtherServerShouldBeIgnored() {
        Path file = tempDir.resolve("jwt.json");

        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));

        assertFalse(new FileJwtCache(file, URL2, "user").get().isPresent());
    }

    @Test
    void jwtForOtherUserShouldBeIgnored() {
        Path file = tempDir.resolve("jwt.json");

        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));

        assertFalse(new FileJwtCache(file, URL1, "other").get().isPresent());
    }

    @Test
    void jwtForOtherServerShouldBeReplaced() {
        Path file = tempDir.resolve("jwt.json");

        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));
        new FileJwtCache(file, URL2, "user").set(new Jwt("jwt2", inMinutes(30)));

        assertFalse(new FileJwtCache(file, URL1, "user").get().isPresent());
        assertEquals("jwt2", new FileJwtCache(file, URL2, "user").get().get().getToken());
    }

    @Test
    void clearedCacheShouldNotBeReadFromFileAgain() {
        Path file = tempDir.resolve("jwt.json");
        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));

        FileJwtCache cache = new FileJwtCache(file, URL1, "user");
        assertEquals("jwt1", cache.get().get().getToken());
        cache.set(null);

        assertFalse(cache.get().isPresent());
    }

    @Test
    void brokenFileShouldBeIgnoredAndReplaced() throws IOException {
        Path file = tempDir.resolve("jwt.json");
        Files.write(file, "not json".getBytes(StandardCharsets.UTF_8));
        restrictToOwner(file);

        FileJwtCache cache = new FileJwtCache(file, URL1, "user");
        assertFalse(cache.get().isPresent());
        cache.set(new Jwt("jwt1", inMinutes(30)));

        assertEquals("jwt1", new FileJwtCache(file, URL1, "user").get().get().getToken());
    }

    @Test
    void fileShouldBeAccessibleOnlyByOwner() throws IOException {
        assumePosix();
        Path file = tempDir.resolve("jwt.json");

        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));

        assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
    }

    @Test
    void fileAccessibleByOthersShouldBeIgnored() throws IOException {
        assumePosix();
        Path file = tempDir.resolve("jwt.json");
        new FileJwtCache(file, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));
        Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-r--r--"));

        assertFalse(new FileJwtCache(file, URL1, "user").get().isPresent());
    }

    @Test
    void symbolicLinkShouldBeIgnored() throws IOException {
        assumePosix();
        Path target = tempDir.resolve("target.json");
        new FileJwtCache(target, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));
        Path link = Files.createSymbolicLink(tempDir.resolve("jwt.json"), target);

        assertFalse(new FileJwtCache(link, URL1, "user").get().isPresent());
    }

    @Test
    void symbolicLinkShouldBeReplacedNotFollowed() throws IOException {
        assumePosix();
        Path target = tempDir.resolve("target.json");
        Files.write(target, "{}".getBytes(StandardCharsets.UTF_8));
        Path link = Files.createSymbolicLink(tempDir.resolve("jwt.json"), target);

        new FileJwtCache(link, URL1, "user").set(new Jwt("jwt1", inMinutes(30)));

        assertFalse(Files.isSymbolicLink(link));
        assertEquals("{}", new String(Files.readAllBytes(target), StandardCharsets.UTF_8));
        assertTrue(Files.isRegularFile(link));
    }

    private static void assumePosix() {
        assumeTrue(FileSystems.getDefault().supportedFileAttributeViews().contains("posix"));
    }

    private static void restrictToOwner(Path file) throws IOException {
        if (FileSystems.getDefault().supportedFileAttributeViews().contains("posix")) {
            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("rw-------"));
        }
    }
}
