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
package org.omnifaces.cdi.push;

import static jakarta.websocket.CloseReason.CloseCodes.GOING_AWAY;
import static jakarta.websocket.CloseReason.CloseCodes.VIOLATED_POLICY;
import static java.util.logging.Level.FINE;
import static java.util.logging.Level.SEVERE;
import static org.omnifaces.cdi.PushContext.SOCKET_URI_PREFIX;
import static org.omnifaces.cdi.push.SocketChannelManager.isApplicationScopedChannelId;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.CloseReason.CloseCodes;
import jakarta.websocket.Endpoint;
import jakarta.websocket.EndpointConfig;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.Session;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpointConfig;

import org.omnifaces.cdi.Push;

/**
 * <p>
 * This web socket endpoint handles connections opened by <code>&lt;o:socket&gt;</code>. It is automatically registered during application startup when
 * <code>&#64;</code>{@link Push} or <code>&#64;</code>{@link Push}<code>(type=SOCKET)</code> qualified injection points are detected by {@link PushExtension}.
 *
 * @author Bauke Scholtz
 * @see Socket
 * @since 2.3
 */
public class SocketEndpoint extends Endpoint {

    // Constants ------------------------------------------------------------------------------------------------------

    /** The URI path parameter name of the web socket channel. */
    static final String PARAM_CHANNEL = "channel";

    /** The context-relative URI template where the web socket endpoint should listen on. */
    public static final String URI_TEMPLATE = SOCKET_URI_PREFIX + "/{" + PARAM_CHANNEL + "}";

    private static final Logger logger = Logger.getLogger(SocketEndpoint.class.getName());
    private static final CloseReason REASON_UNKNOWN_CHANNEL = new CloseReason(VIOLATED_POLICY, "Unknown channel");
    private static final String ERROR_EXCEPTION = "SocketEndpoint: An exception occurred during processing web socket request.";

    // Actions --------------------------------------------------------------------------------------------------------

    /**
     * Add given web socket session to the {@link SocketSessionManager}. If web socket session is not accepted (i.e. the channel identifier is unknown), then
     * immediately close with reason VIOLATED_POLICY (close code 1008). The context class loader is remembered for {@link #onClose(Session, CloseReason)}, which
     * may be invoked without one.
     *
     * @param session The opened web socket session.
     * @param config The endpoint configuration.
     */
    @Override
    public void onOpen(Session session, EndpointConfig config) {
        session.getUserProperties().put(ClassLoader.class.getName(), Thread.currentThread().getContextClassLoader());

        if (SocketSessionManager.getInstance().add(session)) { // @Inject in Endpoint doesn't work in Tomcat+Weld/OWB.
            session.setMaxIdleTimeout(getIdleTimeout(config));
        }
        else {
            try {
                session.close(REASON_UNKNOWN_CHANNEL);
            }
            catch (IOException e) {
                onError(session, e);
            }
        }
    }

    /**
     * Delegate exception to onClose. If the web socket session is already closed, then log it as FINE.
     *
     * @param session The errored web socket session.
     * @param throwable The cause.
     */
    @Override
    public void onError(Session session, Throwable throwable) {
        if (session.isOpen()) {
            session.getUserProperties().put(Throwable.class.getName(), throwable);
        }
        else {
            logger.log(FINE, ERROR_EXCEPTION, throwable);
        }
    }

    /**
     * Remove given web socket session from the {@link SocketSessionManager}. If there is any exception from onError which was not caused by
     * {@link CloseCodes#GOING_AWAY} (i.e. "connection reset by peer"), then log it as {@link Level#SEVERE}, else as {@link Level#FINE}. Before OmniFaces 4.6,
     * the {@link CloseCodes#GOING_AWAY} was not logged at all. The container may invoke this from a thread without the context of the web application. The
     * context class loader of {@link #onOpen(Session, EndpointConfig)} is therefore active during the removal. This makes CDI available to observers of the
     * closed event.
     *
     * @param session The closed web socket session.
     * @param reason The close reason.
     */
    @Override
    public void onClose(Session session, CloseReason reason) {
        var currentThread = Thread.currentThread();
        var originalClassLoader = currentThread.getContextClassLoader();
        currentThread.setContextClassLoader((ClassLoader) session.getUserProperties().get(ClassLoader.class.getName()));

        try {
            SocketSessionManager.getInstance().remove(session, reason); // @Inject in Endpoint doesn't work in Tomcat+Weld/OWB.
        }
        finally {
            currentThread.setContextClassLoader(originalClassLoader);
        }

        var throwable = (Throwable) session.getUserProperties().remove(Throwable.class.getName());

        if (throwable != null) {
            logger.log(reason.getCloseCode() == GOING_AWAY ? FINE : SEVERE, ERROR_EXCEPTION, throwable);
        }
    }

    private static long getIdleTimeout(EndpointConfig config) {
        var idleTimeout = config.getUserProperties().get(Socket.PARAM_SOCKET_ENDPOINT_IDLE_TIMEOUT);
        return idleTimeout instanceof Long value ? value : 0;
    }

    /**
     * This handshake configurator enforces that a session or view scoped channel can only be connected to by the HTTP session which registered it. Application
     * scoped channels are by design not bound to any HTTP session.
     *
     * @author Bauke Scholtz
     * @see SocketChannelManager
     */
    public static class Configurator extends ServerEndpointConfig.Configurator {

        private static final String ERROR_UNAUTHORIZED_CHANNEL = "o:socket channel is not registered in the current HTTP session and therefore the handshake is refused.";

        @Override
        public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
            var channelId = getChannelId(request);

            if (!isApplicationScopedChannelId(channelId) && !isChannelIdRegisteredInSession(request, channelId)) {
                throw new IllegalStateException(ERROR_UNAUTHORIZED_CHANNEL);
            }
        }

        private static String getChannelId(HandshakeRequest request) {
            var path = request.getRequestURI().getPath();
            var channel = path.substring(path.lastIndexOf('/') + 1);
            return channel + "?" + request.getQueryString();
        }

        private static boolean isChannelIdRegisteredInSession(HandshakeRequest request, String channelId) {
            return request.getHttpSession() instanceof HttpSession httpSession
                ? PushChannelManager.isChannelIdRegisteredInSession(httpSession, channelId)
                : PushChannelManager.isChannelIdRegisteredInSession(getCookieValues(request), channelId);
        }

        private static Collection<String> getCookieValues(HandshakeRequest request) {
            Collection<String> cookieValues = new ArrayList<>(1);

            for (var header : request.getHeaders().entrySet()) {
                if (!"cookie".equalsIgnoreCase(header.getKey())) {
                    continue;
                }

                for (var cookies : header.getValue()) {
                    for (var cookie : cookies.split(";")) {
                        var separator = cookie.indexOf('=');

                        if (separator > -1) {
                            cookieValues.add(cookie.substring(separator + 1).trim());
                        }
                    }
                }
            }

            return cookieValues;
        }

    }

}
