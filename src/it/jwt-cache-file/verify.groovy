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

def buildLog = new File(basedir, 'build.log')
assert buildLog.exists()

// first run creates the JWT and stores it in the file
assert buildLog.text.count('[INFO] [Mock ATR client] creating new JWT for username: dummy-asfuid') == 1 :
        'Expected message not found in build log'

// second run uses the JWT from the file
assert buildLog.text.count('[INFO] [Mock ATR client] using cached JWT: mock-jwt-dummy-asfuid') == 1 :
        'Expected message not found in build log'

def cacheFile = new File(basedir, 'target/jwt-cache.json')
assert cacheFile.exists()
assert cacheFile.text.contains('mock-jwt-dummy-asfuid')

return true
