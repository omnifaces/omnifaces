///
/// Copyright OmniFaces
///
/// Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
/// the License. You may obtain a copy of the License at
///
///     https://www.apache.org/licenses/LICENSE-2.0
///
/// Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
/// an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
/// specific language governing permissions and limitations under the License.
///

import { EVENT, VIEW_STATE_PARAM } from "./OmniFaces";
import { Util } from "./Util";

/**
 * Fire "unload" event to server side via keepalive fetch or beacon when the window is being unloaded as result of a
 * non-submit event, so that e.g. any view scoped beans will immediately be destroyed when enduser refreshes page, or
 * navigates away, or closes browser.
 *
 * @author Bauke Scholtz
 * @see org.omnifaces.cdi.ViewScopeManager
 * @since 2.2
 */
export namespace Unload {

    // Private static fields ------------------------------------------------------------------------------------------

    const EVENT_HEADER = "OmniFaces-Event";
    const VIEW_SCOPE_HEADER = "OmniFaces-View-Scope";
    const VIEW_STATE_HEADER = "OmniFaces-View-State";
    // A server side view state ID is far below; a client side view state may exceed the header size limit of the server.
    const MAX_VIEW_STATE_HEADER_LENGTH = 1024;

    let id: string;
    let disabled: boolean;
    let sent: boolean;

    // Public static functions ----------------------------------------------------------------------------------------

    /**
     * Initialize the unload event listener on the current document. This will check if the current document has a Faces
     * form with a view state element. If so, then register the <code>beforeunload</code> and <code>pagehide</code> events
     * to send a request with the OmniFaces view scope ID and the Faces view state value as parameters. Also register the
     * all Faces <code>submit</code> events to disable the unload event listener.
     * <p>
     * The beacon goes out on <code>beforeunload</code>, which fires before the browser issues the request of the page
     * being navigated to, so that the unload never competes with that request. Only when the document holds a leave
     * confirmation, recognizable by another listener having called <code>preventDefault()</code> on the event or having
     * set its <code>returnValue</code>, is the
     * beacon held back until <code>pagehide</code>, which fires only once the navigation is actually committed and thus
     * keeps the view scoped beans alive for an enduser who cancels. The listeners are therefore registered on load,
     * after the application's own.
     * <p>
     * The URL carries the event in its query string as well, so that a servlet filter can recognize the request without
     * parsing its body.
     * <p>
     * When the view state is not longer than <code>MAX_VIEW_STATE_HEADER_LENGTH</code>, then the request is sent via
     * keepalive fetch when the browser supports it. The keepalive fetch then carries the same parameters in request
     * headers as well. The server receives the headers even when the browser aborts the request while its body is still in
     * transit.
     * @param viewScopeId The OmniFaces view scope ID.
     */
    export function init(viewScopeId: string) {
        if (id == null) {
            if (!Util.getFacesForm()) {
                return;
            }

            const send = function() {
                if (sent) {
                    return;
                }

                try {
                    const form = Util.getFacesForm();

                    if (!form) {
                        return;
                    }

                    const url = form.action + (form.action.indexOf("?") < 0 ? "?" : "&") + EVENT + "=unload";
                    const viewState = form[VIEW_STATE_PARAM].value;
                    const query = EVENT + "=unload&id=" + id + "&" + VIEW_STATE_PARAM + "=" + encodeURIComponent(viewState);
                    const contentType = "application/x-www-form-urlencoded";
                    const sendBeacon = () => navigator.sendBeacon(url, new Blob([query], {type: contentType}));
                    sent = true;

                    if (viewState.length <= MAX_VIEW_STATE_HEADER_LENGTH && window.Request && "keepalive" in Request.prototype) {
                        const headers = {
                            "Content-Type": contentType,
                            [EVENT_HEADER]: "unload",
                            [VIEW_SCOPE_HEADER]: id,
                            [VIEW_STATE_HEADER]: viewState
                        };
                        fetch(url, {method: "POST", keepalive: true, credentials: "same-origin", headers, body: query}).catch(sendBeacon);
                    }
                    else {
                        sendBeacon();
                    }
                }
                catch (e) {
                    // Fail silently. You never know.
                }
            };

            Util.addOnloadListener(function() {
                Util.addEventListener(window, "beforeunload", function(event: BeforeUnloadEvent) {
                    if (!disabled && !event.defaultPrevented && !event.returnValue) {
                        send();
                    }
                });

                Util.addEventListener(window, "pagehide", function() {
                    if (disabled) {
                        reenable(); // Just in case some custom JS explicitly triggered submit event while staying in same DOM.
                        return;
                    }

                    send(); // Just in case current browser doesn't support beforeunload.
                });
            });

            Util.addSubmitListener(function() {
                disable(); // Disable unload event on any submit event.
            });
        }

        id = viewScopeId;
        disabled = false;
        sent = false;
    }

    /**
     * Disable the unload event listener on the current document.
     * It will automatically be re-enabled when the DOM has not changed during the unload event.
     */
    export function disable() {
        disabled = true;
    }

    /**
     * Re-enable the unload event listener on the current document.
     */
    export function reenable() {
        disabled = false;
    }

}
