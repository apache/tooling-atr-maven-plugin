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

import javax.inject.Named;
import javax.inject.Singleton;

import java.net.URL;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Factory for creating ATR clients.
 */
@Named
@Singleton
public class AtrClientFactoryImpl implements AtrClientFactory {

    @Override
    public int priority() {
        return -10;
    }

    @Override
    public AtrClient createAtrClient(URL baseUrl, String username, String pat, AtomicReference<Jwt> jwtCache) {
        return new AtrClientImpl(baseUrl, username, pat, jwtCache);
    }

    @Override
    public AtrClient createAtrClient(URL baseUrl, GitHubOidc gitHubOidc, String project, String sourceCommit) {
        return new AtrClientImpl(baseUrl, gitHubOidc, project, sourceCommit);
    }
}
