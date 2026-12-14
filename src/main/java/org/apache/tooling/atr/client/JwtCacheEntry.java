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

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Content of the JWT cache file: the JWT with the ATR server and the user it was created for.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
class JwtCacheEntry {

    @JsonProperty("baseUrl")
    private String baseUrl;

    @JsonProperty("asfuid")
    private String asfuid;

    @JsonProperty("jwt")
    private Jwt jwt;

    /**
     * Used by Jackson to read the cache file.
     */
    private JwtCacheEntry() {}

    /**
     * @param baseUrl the base URL of the ATR server the JWT was created by
     * @param asfuid the ASF user ID the JWT was created for
     * @param jwt the JWT
     */
    JwtCacheEntry(String baseUrl, String asfuid, Jwt jwt) {
        this.baseUrl = baseUrl;
        this.asfuid = asfuid;
        this.jwt = jwt;
    }

    String getBaseUrl() {
        return baseUrl;
    }

    String getAsfuid() {
        return asfuid;
    }

    Jwt getJwt() {
        return jwt;
    }
}
