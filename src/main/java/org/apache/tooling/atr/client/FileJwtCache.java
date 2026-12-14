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
import java.net.URL;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JWT cache kept in memory and stored in a file, to reuse the JWT across Maven runs.
 * <p>
 * The file holds one JWT with the ATR server and the user it was created for,
 * a JWT for another server or user is ignored.
 * The file is readable only by its owner, a file with other owner or permissions is ignored.
 * Errors with the file are logged and ignored, a new JWT is created then.
 */
final class FileJwtCache implements JwtCache {

    private static final Set<PosixFilePermission> OWNER_ONLY =
            EnumSet.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE);

    private final Logger logger = LoggerFactory.getLogger(FileJwtCache.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final Path file;

    private final String baseUrl;

    private final String asfuid;

    private Jwt jwt;

    private boolean loaded;

    /**
     * @param file the cache file
     * @param baseUrl the base URL of the ATR server
     * @param asfuid the ASF user ID
     */
    FileJwtCache(Path file, URL baseUrl, String asfuid) {
        this.file = file;
        this.baseUrl = baseUrl.toString();
        this.asfuid = asfuid;
    }

    @Override
    public synchronized Optional<Jwt> get() {
        if (!loaded) {
            loaded = true;
            jwt = read();
        }
        return Optional.ofNullable(jwt);
    }

    @Override
    public synchronized void set(Jwt jwt) {
        // a cleared cache must not be loaded from the file again
        loaded = true;
        this.jwt = jwt;
        if (jwt != null) {
            write(jwt);
        }
    }

    private Jwt read() {
        try {
            if (!isUsable()) {
                return null;
            }
            JwtCacheEntry entry = objectMapper.readValue(file.toFile(), JwtCacheEntry.class);
            if (!isMatching(entry)) {
                return null;
            }
            logger.debug("Using JWT from cache file {}", file);
            return entry.getJwt();
        } catch (IOException | RuntimeException e) {
            logger.warn("Failed to read JWT cache file {}: {}", file, e.getMessage());
            return null;
        }
    }

    /**
     * Check the JWT from the file is for the ATR server and the user of this cache.
     */
    private boolean isMatching(JwtCacheEntry entry) {
        if (entry == null || entry.getJwt() == null || entry.getJwt().getToken() == null) {
            logger.warn("JWT cache file {} does not contain a JWT, ignored", file);
            return false;
        }
        if (!baseUrl.equals(entry.getBaseUrl())) {
            logger.warn("JWT cache file {} is for ATR server {}, not {}, ignored", file, entry.getBaseUrl(), baseUrl);
            return false;
        }
        if (!Objects.equals(asfuid, entry.getAsfuid())) {
            logger.warn("JWT cache file {} is for user {}, not {}, ignored", file, entry.getAsfuid(), asfuid);
            return false;
        }
        return true;
    }

    private void write(Jwt jwt) {
        try {
            Path dir = file.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            // a temporary file is created with owner only permissions on POSIX file systems
            Path tmp = Files.createTempFile(dir, file.getFileName().toString(), ".tmp");
            try {
                objectMapper.writeValue(tmp.toFile(), new JwtCacheEntry(baseUrl, asfuid, jwt));
                move(tmp);
            } finally {
                Files.deleteIfExists(tmp);
            }
            logger.debug("JWT stored in cache file {}", file);
        } catch (IOException | RuntimeException e) {
            logger.warn("Failed to write JWT cache file {}: {}", file, e.getMessage());
        }
    }

    private void move(Path tmp) throws IOException {
        try {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * Check the file exists, is a regular file, and on POSIX file systems
     * is owned by the current user and not accessible by others.
     */
    private boolean isUsable() throws IOException {
        if (!Files.exists(file, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
            logger.warn("JWT cache file {} is not a regular file, ignored", file);
            return false;
        }
        PosixFileAttributeView view =
                Files.getFileAttributeView(file, PosixFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        if (view == null) {
            // not a POSIX file system, e.g. Windows, where the temporary directory belongs to the user
            return true;
        }
        PosixFileAttributes attributes = view.readAttributes();
        String user = System.getProperty("user.name");
        if (!attributes.owner().getName().equals(user)) {
            logger.warn("JWT cache file {} is owned by {}, not by {}, ignored", file, attributes.owner(), user);
            return false;
        }
        if (!OWNER_ONLY.containsAll(attributes.permissions())) {
            logger.warn("JWT cache file {} is accessible by other users, ignored", file);
            return false;
        }
        return true;
    }
}
