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

import java.nio.file.Path;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Client interface for interacting with the ATR (Apache Test Release) API.
 *
 * @author Maven Team
 */
public interface AtrClient {

    /**
     * Get project information from ATR.
     *
     * @param project the project id
     * @return the project information, or null if the project does not exist
     * @throws AtrClientException if the check fails
     */
    ProjectInfo getProject(String project) throws AtrClientException;

    /**
     * Check if a version exists in ATR and get its release information.
     *
     * @param project the project id
     * @param version the version
     * @return the release information, or null if the version does not exist
     * @throws AtrClientException if the check fails
     */
    ReleaseInfo getRelease(String project, String version) throws AtrClientException;

    /**
     * Create a new release in ATR.
     *
     * @param project the project id
     * @param version the version
     * @return the release information of the newly created release
     * @throws AtrClientException if the release creation fails
     */
    ReleaseInfo createRelease(String project, String version) throws AtrClientException;

    /**
     * Check if the client is authenticated with a GitHub OIDC token.
     * <p>
     * In this case the source commit is given when the client is created and is recorded by ATR
     * with uploaded files, {@link #recordSourceCommit(String, String, String)} is not allowed.
     *
     * @return true if the client is authenticated with a GitHub OIDC token
     */
    boolean isGitHubOidc();

    /**
     * Record the source commit the release was built from.
     *
     * @param project the project id
     * @param version the version
     * @param commit the source commit (full Git commit hash)
     * @return the release information
     * @throws AtrClientException if recording the source commit fails
     */
    ReleaseInfo recordSourceCommit(String project, String version, String commit) throws AtrClientException;

    /**
     * Upload a file to ATR.
     *
     * @param project the project id
     * @param version the version
     * @param path the relative path within the release (e.g., "artifactId-version-source-release.zip")
     * @param file the file to upload
     * @return the revision number, "quarantined" if the archive validation is in progress
     * @throws AtrClientException if the upload fails
     */
    String uploadFile(String project, String version, String path, Path file) throws AtrClientException;

    // DTO classes for API requests/responses

    class JwtCreateRequest {
        @JsonProperty("asfuid")
        private String asfuid;

        @JsonProperty("pat")
        private String pat;

        JwtCreateRequest(String asfuid, String pat) {
            this.asfuid = asfuid;
            this.pat = pat;
        }

        public String getAsfuid() {
            return asfuid;
        }

        public String getPat() {
            return pat;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class JwtCreateResponse {
        @JsonProperty("jwt")
        private String jwt;

        @JsonProperty("expires")
        private Long expires;

        public String getJwt() {
            return jwt;
        }

        /**
         * @return the expiry time in epoch seconds, or {@code null} if not returned by ATR
         */
        public Long getExpires() {
            return expires;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    class PublisherJwtCreateRequest {
        @JsonProperty("publisher")
        private final String publisher;

        @JsonProperty("jwt")
        private final String jwt;

        @JsonProperty("project")
        private final String project;

        @JsonProperty("source_commit")
        private final String sourceCommit;

        PublisherJwtCreateRequest(String publisher, String jwt, String project, String sourceCommit) {
            this.publisher = publisher;
            this.jwt = jwt;
            this.project = project;
            this.sourceCommit = sourceCommit;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class PublisherJwtCreateResponse {
        @JsonProperty("jwt")
        private String jwt;

        @JsonProperty("expires")
        private long expires;

        public String getJwt() {
            return jwt;
        }

        public long getExpires() {
            return expires;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class GitHubOidcTokenResponse {
        @JsonProperty("value")
        private String value;

        public String getValue() {
            return value;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class ReleaseStoreResponse {
        @JsonProperty("endpoint")
        private String endpoint;

        @JsonProperty("quarantined")
        private boolean quarantined;

        @JsonProperty("revision")
        private Revision revision;

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public boolean isQuarantined() {
            return quarantined;
        }

        public void setQuarantined(boolean quarantined) {
            this.quarantined = quarantined;
        }

        public Revision getRevision() {
            return revision;
        }

        public void setRevision(Revision revision) {
            this.revision = revision;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class Revision {
        @JsonProperty("number")
        private String number;

        @JsonProperty("asfuid")
        private String asfuid;

        @JsonProperty("phase")
        private String phase;

        @JsonProperty("release_name")
        private String releaseName;

        public String getNumber() {
            return number;
        }

        public void setNumber(String number) {
            this.number = number;
        }

        public String getAsfuid() {
            return asfuid;
        }

        public void setAsfuid(String asfuid) {
            this.asfuid = asfuid;
        }

        public String getPhase() {
            return phase;
        }

        public void setPhase(String phase) {
            this.phase = phase;
        }

        public String getReleaseName() {
            return releaseName;
        }

        public void setReleaseName(String releaseName) {
            this.releaseName = releaseName;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class ProjectResponse {
        @JsonProperty("endpoint")
        private String endpoint;

        @JsonProperty("project")
        private ProjectInfo project;

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public ProjectInfo getProject() {
            return project;
        }

        public void setProject(ProjectInfo project) {
            this.project = project;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class ProjectInfo {
        @JsonProperty("key")
        private String key;

        @JsonProperty("name")
        private String name;

        @JsonProperty("status")
        private String status;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class ReleaseResponse {
        @JsonProperty("endpoint")
        private String endpoint;

        @JsonProperty("release")
        private ReleaseInfo release;

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public ReleaseInfo getRelease() {
            return release;
        }

        public void setRelease(ReleaseInfo release) {
            this.release = release;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class ReleaseInfo {
        // Phase constants
        public static final String PHASE_RELEASE_CANDIDATE_DRAFT = "release_candidate_draft";
        public static final String PHASE_RELEASE_CANDIDATE = "release_candidate";
        public static final String PHASE_RELEASE_PREVIEW = "release_preview";
        public static final String PHASE_RELEASE = "release";

        @JsonProperty("name")
        private String name;

        @JsonProperty("phase")
        private String phase;

        @JsonProperty("project_name")
        private String projectName;

        @JsonProperty("version")
        private String version;

        @JsonProperty("created")
        private String created;

        @JsonProperty("latest_revision_number")
        private String latestRevisionNumber;

        @JsonProperty("vote_started")
        private String voteStarted;

        @JsonProperty("vote_resolved")
        private String voteResolved;

        @JsonProperty("released")
        private String released;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPhase() {
            return phase;
        }

        public void setPhase(String phase) {
            this.phase = phase;
        }

        public String getProjectName() {
            return projectName;
        }

        public void setProjectName(String projectName) {
            this.projectName = projectName;
        }

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getCreated() {
            return created;
        }

        public void setCreated(String created) {
            this.created = created;
        }

        public String getLatestRevisionNumber() {
            return latestRevisionNumber;
        }

        public void setLatestRevisionNumber(String latestRevisionNumber) {
            this.latestRevisionNumber = latestRevisionNumber;
        }

        public String getVoteStarted() {
            return voteStarted;
        }

        public void setVoteStarted(String voteStarted) {
            this.voteStarted = voteStarted;
        }

        public String getVoteResolved() {
            return voteResolved;
        }

        public void setVoteResolved(String voteResolved) {
            this.voteResolved = voteResolved;
        }

        public String getReleased() {
            return released;
        }

        public void setReleased(String released) {
            this.released = released;
        }

        /**
         * Check if the release is being composed (not yet in vote).
         *
         * @return true if the release is being composed
         */
        public boolean isComposing() {
            return PHASE_RELEASE_CANDIDATE_DRAFT.equals(phase);
        }

        /**
         * Check if the release has been finalized and released.
         *
         * @return true if the release is in the release phase
         */
        public boolean isReleased() {
            return PHASE_RELEASE.equals(phase);
        }

        /**
         * Get a human-readable description of the phase.
         *
         * @return phase description
         */
        public String getPhaseDescription() {
            if (phase == null) {
                return "Unknown";
            }
            switch (phase) {
                case PHASE_RELEASE_CANDIDATE_DRAFT:
                    return "Release Candidate (Draft - Being Composed)";
                case PHASE_RELEASE_CANDIDATE:
                    return "Release Candidate (In Voting)";
                case PHASE_RELEASE_PREVIEW:
                    return "Release Preview";
                case PHASE_RELEASE:
                    return "Released";
                default:
                    return phase;
            }
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    class ReleaseCreateRequest {
        private final String project;
        private final String version;

        public ReleaseCreateRequest(String project, String version) {
            this.project = project;
            this.version = version;
        }

        public String getProject() {
            return project;
        }

        public String getVersion() {
            return version;
        }
    }

    class ReleaseCommitRequest {
        private final String project;
        private final String version;
        private final String commit;

        public ReleaseCommitRequest(String project, String version, String commit) {
            this.project = project;
            this.version = version;
            this.commit = commit;
        }

        public String getProject() {
            return project;
        }

        public String getVersion() {
            return version;
        }

        public String getCommit() {
            return commit;
        }
    }
}
