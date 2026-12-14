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

import java.net.URL;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Cache of the ATR JWT shared by ATR clients.
 */
public interface JwtCache {

    /**
     * @return the cached JWT, or empty if none
     */
    Optional<Jwt> get();

    /**
     * @param jwt the JWT to cache, or {@code null} to clear the cache
     */
    void set(Jwt jwt);

    /**
     * Create a cache kept in memory for one Maven session and, when a file is given, also stored in the file
     * to reuse the JWT across Maven runs.
     *
     * @param file the cache file, or {@code null} to keep the JWT only in memory
     * @param baseUrl the base URL of the ATR server, a JWT for another server in the file is ignored
     * @param asfuid the ASF user ID, a JWT for another user in the file is ignored
     * @return the JWT cache
     */
    static JwtCache create(Path file, URL baseUrl, String asfuid) {
        return file != null ? new FileJwtCache(file, baseUrl, asfuid) : new MemoryJwtCache();
    }
}
