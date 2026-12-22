/*
 * Copyright OmniFaces
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 */
package org.omnifaces.test.push.socket;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Socket;
import java.net.SocketTimeoutException;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.jupiter.api.Test;
import org.omnifaces.cdi.push.SocketEvent.Closed;
import org.omnifaces.test.OmniFacesIT;
import org.omnifaces.test.push.PushTestUtil;

/**
 * Verifies that the {@link Closed} event is fired when the client drops the connection without sending a web socket close frame. The container may then invoke
 * the endpoint from a thread which has no context of the web application. The event is observed by {@link SocketITObserver}, which reports it to the
 * application scoped channel.
 */
public class SocketAbortedConnectionIT extends OmniFacesIT {

    private static final int MESSAGE_TIMEOUT = 5000;

    @Deployment(testable = false)
    public static WebArchive createDeployment() {
        return buildWebArchive(SocketAbortedConnectionIT.class)
            .withWebXml(WebXml.withSocket)
            .createDeployment();
    }

    @Test
    public void test() throws Exception {
        HttpURLConnection connection = PushTestUtil.openPage(baseURL, "SocketAbortedConnectionIT.xhtml");
        String sessionCookie = PushTestUtil.getSessionCookie(connection);
        String page = PushTestUtil.getResponseBody(connection);

        try (Socket observing = SocketTestUtil.openWebSocket(baseURL, PushTestUtil.getChannelId(page, "applicationScopedServerEvent"), sessionCookie)) {
            assertTrue(receives(observing, "opened:applicationScopedServerEvent"), "Observing connection is registered");

            Socket aborted = SocketTestUtil.openWebSocket(baseURL, PushTestUtil.getChannelId(page, "sessionScoped"), sessionCookie);

            try {
                assertTrue(receives(observing, "opened:sessionScoped"), "Opened event is fired");
            }
            finally {
                abort(aborted);
            }

            assertTrue(receives(observing, "closed:sessionScoped"), "Closed event is fired");
        }
    }

    private static void abort(Socket socket) throws IOException {
        socket.setSoLinger(true, 0); // Lets close() send a TCP reset.
        socket.close();
    }

    private static boolean receives(Socket socket, String message) throws IOException {
        socket.setSoTimeout(MESSAGE_TIMEOUT);
        InputStream input = socket.getInputStream();
        StringBuilder received = new StringBuilder();

        try {
            for (int b; (b = input.read()) != -1;) {
                received.append((char) b); // Server frames are unmasked, so an ASCII message is readable as is.

                if (received.indexOf(message) != -1) {
                    return true;
                }
            }
        }
        catch (SocketTimeoutException ignore) {
            // The message was not received in time.
        }

        return false;
    }

}
