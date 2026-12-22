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

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;

import org.omnifaces.cdi.PushContext;
import org.omnifaces.test.push.PushTestUtil;

/**
 * Test helper to perform the web socket handshake as a raw HTTP upgrade, so that the connecting HTTP session (i.e. the presence or absence of the
 * <code>JSESSIONID</code> cookie) and the connection lifecycle are fully controllable, which a browser driven test cannot do.
 */
final class SocketTestUtil {

    static final int SWITCHING_PROTOCOLS = 101;
    private static final int CLOSE_TIMEOUT = 2000;
    private static final String WEBSOCKET_HANDSHAKE_KEY = "dGhlIHNhbXBsZSBub25jZQ=="; // Arbitrary; the server does not validate its value.

    private SocketTestUtil() {
        throw new AssertionError();
    }

    /**
     * Opens a socket to the web socket endpoint of the given channel ID, sends the upgrade handshake request, optionally presenting the given session cookie,
     * and returns the still-open socket. The caller is responsible for closing it.
     */
    static Socket sendHandshake(URL baseURL, String channelId, String sessionCookie) throws IOException {
        return PushTestUtil.sendRequest(
            baseURL, PushContext.SOCKET_URI_PREFIX, channelId, sessionCookie,
            "Upgrade: websocket", "Connection: Upgrade", "Sec-WebSocket-Key: " + WEBSOCKET_HANDSHAKE_KEY, "Sec-WebSocket-Version: 13"
        );
    }

    /**
     * Opens a web socket connection to the given channel ID and verifies that the handshake is accepted. The caller is responsible for closing it.
     */
    static Socket openWebSocket(URL baseURL, String channelId, String sessionCookie) throws IOException {
        Socket socket = sendHandshake(baseURL, channelId, sessionCookie);
        assertEquals(SWITCHING_PROTOCOLS, PushTestUtil.readStatusCode(socket.getInputStream()), "Handshake accepted");
        return socket;
    }

    static boolean isClosedByServer(Socket socket) throws IOException {
        socket.setSoTimeout(CLOSE_TIMEOUT);

        try {
            socket.getInputStream().read(); // A web socket close frame byte, or -1 on EOF; either way the server is closing.
            return true;
        }
        catch (SocketTimeoutException openConnection) {
            return false; // No data within the timeout, so the connection is being held open.
        }
        catch (SocketException closedConnection) {
            return true; // A connection reset also indicates the server closed it.
        }
    }

}
