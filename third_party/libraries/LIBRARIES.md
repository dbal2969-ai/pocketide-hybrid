# Libraries compiled into the app

Every library on the app's runtime classpath (`./gradlew :app:dependencies --configuration debugRuntimeClasspath`, 1.5.231),
grouped by licence. They come in through Firebase (AI Logic, App Check, Remote Config, Authentication, Firestore, Crashlytics,
Performance Monitoring), kotlinx and JSch. The Apache License 2.0 text is in `LICENSES/Apache-2.0.txt`; the other texts follow the list.

## Apache-2.0

`androidx.activity:activity`, `androidx.annotation:annotation`, `androidx.annotation:annotation-experimental`, `androidx.annotation:annotation-jvm`, `androidx.appcompat:appcompat`, `androidx.appcompat:appcompat-resources`, `androidx.arch.core:core-common`, `androidx.arch.core:core-runtime`, `androidx.browser:browser`, `androidx.collection:collection`, `androidx.concurrent:concurrent-futures`, `androidx.concurrent:concurrent-futures-ktx`, `androidx.core:core`, `androidx.core:core-ktx`, `androidx.credentials:credentials`, `androidx.credentials:credentials-play-services-auth`, `androidx.cursoradapter:cursoradapter`, `androidx.customview:customview`, `androidx.datastore:datastore`, `androidx.datastore:datastore-android`, `androidx.datastore:datastore-core`, `androidx.datastore:datastore-core-android`, `androidx.datastore:datastore-core-okio`, `androidx.datastore:datastore-core-okio-jvm`, `androidx.datastore:datastore-preferences`, `androidx.datastore:datastore-preferences-android`, `androidx.datastore:datastore-preferences-core`, `androidx.datastore:datastore-preferences-core-android`, `androidx.datastore:datastore-preferences-external-protobuf`, `androidx.datastore:datastore-preferences-proto`, `androidx.drawerlayout:drawerlayout`, `androidx.emoji2:emoji2`, `androidx.emoji2:emoji2-views-helper`, `androidx.fragment:fragment`, `androidx.interpolator:interpolator`, `androidx.lifecycle:lifecycle-common`, `androidx.lifecycle:lifecycle-livedata`, `androidx.lifecycle:lifecycle-livedata-core`, `androidx.lifecycle:lifecycle-process`, `androidx.lifecycle:lifecycle-runtime`, `androidx.lifecycle:lifecycle-viewmodel`, `androidx.lifecycle:lifecycle-viewmodel-savedstate`, `androidx.loader:loader`, `androidx.localbroadcastmanager:localbroadcastmanager`, `androidx.profileinstaller:profileinstaller`, `androidx.resourceinspection:resourceinspection-annotation`, `androidx.savedstate:savedstate`, `androidx.startup:startup-runtime`, `androidx.tracing:tracing`, `androidx.vectordrawable:vectordrawable`, `androidx.vectordrawable:vectordrawable-animated`, `androidx.versionedparcelable:versionedparcelable`, `androidx.viewpager:viewpager`, `com.google.android.datatransport:transport-api`, `com.google.android.datatransport:transport-backend-cct`, `com.google.android.datatransport:transport-runtime`, `com.google.android:annotations`, `com.google.code.findbugs:jsr305`, `com.google.code.gson:gson`, `com.google.dagger:dagger`, `com.google.errorprone:error_prone_annotations`, `com.google.firebase:firebase-abt`, `com.google.firebase:firebase-ai`, `com.google.firebase:firebase-ai-ondevice`, `com.google.firebase:firebase-ai-ondevice-interop`, `com.google.firebase:firebase-annotations`, `com.google.firebase:firebase-appcheck`, `com.google.firebase:firebase-appcheck-debug`, `com.google.firebase:firebase-appcheck-interop`, `com.google.firebase:firebase-appcheck-playintegrity`, `com.google.firebase:firebase-auth`, `com.google.firebase:firebase-auth-interop`, `com.google.firebase:firebase-common`, `com.google.firebase:firebase-components`, `com.google.firebase:firebase-config`, `com.google.firebase:firebase-config-interop`, `com.google.firebase:firebase-crashlytics`, `com.google.firebase:firebase-database-collection`, `com.google.firebase:firebase-datatransport`, `com.google.firebase:firebase-encoders`, `com.google.firebase:firebase-encoders-json`, `com.google.firebase:firebase-encoders-proto`, `com.google.firebase:firebase-firestore`, `com.google.firebase:firebase-installations`, `com.google.firebase:firebase-installations-interop`, `com.google.firebase:firebase-measurement-connector`, `com.google.firebase:firebase-perf`, `com.google.firebase:firebase-sessions`, `com.google.firebase:protolite-well-known-types`, `com.google.guava:failureaccess`, `com.google.guava:guava`, `com.google.guava:listenablefuture`, `com.google.j2objc:j2objc-annotations`, `com.squareup.okhttp3:okhttp`, `com.squareup.okhttp3:okhttp-sse`, `com.squareup.okio:okio`, `com.squareup.okio:okio-jvm`, `io.grpc:grpc-android`, `io.grpc:grpc-api`, `io.grpc:grpc-context`, `io.grpc:grpc-core`, `io.grpc:grpc-okhttp`, `io.grpc:grpc-protobuf-lite`, `io.grpc:grpc-stub`, `io.grpc:grpc-util`, `io.ktor:ktor-client-content-negotiation`, `io.ktor:ktor-client-content-negotiation-jvm`, `io.ktor:ktor-client-core`, `io.ktor:ktor-client-core-jvm`, `io.ktor:ktor-client-logging`, `io.ktor:ktor-client-logging-jvm`, `io.ktor:ktor-client-okhttp`, `io.ktor:ktor-client-okhttp-jvm`, `io.ktor:ktor-client-websockets`, `io.ktor:ktor-client-websockets-jvm`, `io.ktor:ktor-events`, `io.ktor:ktor-events-jvm`, `io.ktor:ktor-http`, `io.ktor:ktor-http-cio`, `io.ktor:ktor-http-cio-jvm`, `io.ktor:ktor-http-jvm`, `io.ktor:ktor-io`, `io.ktor:ktor-io-jvm`, `io.ktor:ktor-network`, `io.ktor:ktor-network-jvm`, `io.ktor:ktor-serialization`, `io.ktor:ktor-serialization-jvm`, `io.ktor:ktor-serialization-kotlinx`, `io.ktor:ktor-serialization-kotlinx-json`, `io.ktor:ktor-serialization-kotlinx-json-jvm`, `io.ktor:ktor-serialization-kotlinx-jvm`, `io.ktor:ktor-sse`, `io.ktor:ktor-sse-jvm`, `io.ktor:ktor-utils`, `io.ktor:ktor-utils-jvm`, `io.ktor:ktor-websocket-serialization`, `io.ktor:ktor-websocket-serialization-jvm`, `io.ktor:ktor-websockets`, `io.ktor:ktor-websockets-jvm`, `io.perfmark:perfmark-api`, `jakarta.inject:jakarta.inject-api`, `javax.inject:javax.inject`, `org.jetbrains.kotlin:kotlin-android-extensions-runtime`, `org.jetbrains.kotlin:kotlin-parcelize-runtime`, `org.jetbrains.kotlin:kotlin-stdlib`, `org.jetbrains.kotlin:kotlin-stdlib-jdk7`, `org.jetbrains.kotlin:kotlin-stdlib-jdk8`, `org.jetbrains.kotlinx:kotlinx-coroutines-android`, `org.jetbrains.kotlinx:kotlinx-coroutines-bom`, `org.jetbrains.kotlinx:kotlinx-coroutines-core`, `org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm`, `org.jetbrains.kotlinx:kotlinx-coroutines-guava`, `org.jetbrains.kotlinx:kotlinx-coroutines-play-services`, `org.jetbrains.kotlinx:kotlinx-coroutines-reactive`, `org.jetbrains.kotlinx:kotlinx-coroutines-slf4j`, `org.jetbrains.kotlinx:kotlinx-io-bytestring`, `org.jetbrains.kotlinx:kotlinx-io-bytestring-jvm`, `org.jetbrains.kotlinx:kotlinx-io-core`, `org.jetbrains.kotlinx:kotlinx-io-core-jvm`, `org.jetbrains.kotlinx:kotlinx-serialization-bom`, `org.jetbrains.kotlinx:kotlinx-serialization-core`, `org.jetbrains.kotlinx:kotlinx-serialization-core-jvm`, `org.jetbrains.kotlinx:kotlinx-serialization-json`, `org.jetbrains.kotlinx:kotlinx-serialization-json-io`, `org.jetbrains.kotlinx:kotlinx-serialization-json-io-jvm`, `org.jetbrains.kotlinx:kotlinx-serialization-json-jvm`, `org.jetbrains:annotations`, `org.jspecify:jspecify`

## Google Play services: Android Software Development Kit License (not open source)

`com.google.android.gms:play-services-auth`, `com.google.android.gms:play-services-auth-api-phone`, `com.google.android.gms:play-services-auth-base`, `com.google.android.gms:play-services-base`, `com.google.android.gms:play-services-basement`, `com.google.android.gms:play-services-fido`, `com.google.android.gms:play-services-tasks`

## ML Kit terms of service (not open source); its own third-party notices are in the APK under META-INF/third_party_licenses

`com.google.mlkit:common`, `com.google.mlkit:genai-common`, `com.google.mlkit:genai-prompt`, `com.google.mlkit:genai-schema`

## MIT (text below)

`org.codehaus.mojo:animal-sniffer-annotations`, `org.slf4j:slf4j-api`, `org.slf4j:slf4j-nop`

## BSD-3-Clause (text below)

`com.google.protobuf:protobuf-javalite`, `com.google.re2j:re2j`

## Google Play SDK terms (not open source)

`com.google.android.play:core-common`, `com.google.android.play:integrity`

## Google terms (not open source)

`com.google.android.libraries.identity.googleid:googleid`, `com.google.android.recaptcha:recaptcha`

## BSD-3-Clause (third_party/jsch/)

`com.github.mwiede:jsch`

## MIT-0 (text below)

`org.reactivestreams:reactive-streams`

## Licence text: Protocol Buffers (com.google.protobuf:protobuf-javalite)

```
Copyright 2008 Google Inc.  All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

    * Redistributions of source code must retain the above copyright
notice, this list of conditions and the following disclaimer.
    * Redistributions in binary form must reproduce the above
copyright notice, this list of conditions and the following disclaimer
in the documentation and/or other materials provided with the
distribution.
    * Neither the name of Google Inc. nor the names of its
contributors may be used to endorse or promote products derived from
this software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

Code generated by the Protocol Buffer compiler is owned by the owner
of the input file used when generating it.  This code is not
standalone and requires a support library to be linked with it.  This
support library is itself covered by the above license.
```

## Licence text: RE2/J (com.google.re2j:re2j)

```
This is a work derived from Russ Cox's RE2 in Go, whose license
http://golang.org/LICENSE is as follows:

Copyright (c) 2009 The Go Authors. All rights reserved.

Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are
met:

   * Redistributions of source code must retain the above copyright
     notice, this list of conditions and the following disclaimer.

   * Redistributions in binary form must reproduce the above copyright
     notice, this list of conditions and the following disclaimer in
     the documentation and/or other materials provided with the
     distribution.

   * Neither the name of Google Inc. nor the names of its contributors
     may be used to endorse or promote products derived from this
     software without specific prior written permission.

THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
"AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
(INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
```

## Licence text: SLF4J (org.slf4j)

```
Copyright (c) 2004-2022 QOS.ch Sarl (Switzerland)
All rights reserved.

Permission is hereby granted, free  of charge, to any person obtaining
a  copy  of this  software  and  associated  documentation files  (the
"Software"), to  deal in  the Software without  restriction, including
without limitation  the rights to  use, copy, modify,  merge, publish,
distribute,  sublicense, and/or sell  copies of  the Software,  and to
permit persons to whom the Software  is furnished to do so, subject to
the following conditions:

The  above  copyright  notice  and  this permission  notice  shall  be
included in all copies or substantial portions of the Software.

THE  SOFTWARE IS  PROVIDED  "AS  IS", WITHOUT  WARRANTY  OF ANY  KIND,
EXPRESS OR  IMPLIED, INCLUDING  BUT NOT LIMITED  TO THE  WARRANTIES OF
MERCHANTABILITY,    FITNESS    FOR    A   PARTICULAR    PURPOSE    AND
NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE
LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
OF CONTRACT, TORT OR OTHERWISE,  ARISING FROM, OUT OF OR IN CONNECTION
WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
```

## Licence text: Reactive Streams (org.reactivestreams)

```
MIT No Attribution

Copyright 2014 Reactive Streams

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
```

## Licence text: Animal Sniffer annotations (org.codehaus.mojo)

```

```
