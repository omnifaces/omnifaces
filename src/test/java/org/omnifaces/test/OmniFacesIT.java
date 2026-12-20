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
package org.omnifaces.test;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.time.Duration.ofSeconds;
import static java.util.Optional.empty;
import static java.util.stream.Collectors.joining;
import static org.jboss.shrinkwrap.api.ShrinkWrap.create;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.omnifaces.test.OmniFacesIT.FacesConfig.withMessageBundle;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.regex.Pattern;

import org.apache.http.client.utils.URIBuilder;
import org.jboss.arquillian.junit5.ArquillianExtension;
import org.jboss.arquillian.test.api.ArquillianResource;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.jboss.shrinkwrap.resolver.api.maven.Maven;
import org.jboss.shrinkwrap.resolver.api.maven.repository.MavenRemoteRepositories;
import org.jboss.shrinkwrap.resolver.api.maven.repository.MavenUpdatePolicy;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.devtools.v154.log.Log;
import org.openqa.selenium.devtools.v154.network.Network;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

@ExtendWith(ArquillianExtension.class)
@TestInstance(Lifecycle.PER_CLASS)
public abstract class OmniFacesIT {

    private static final Pattern UNLOAD_INIT = Pattern.compile("Unload\\.init\\('([^']+)'");
    private static final int CONNECTION_TIMEOUT_IN_MILLIS = 60000;

    protected WebDriver browser;
    protected Map<String, String> networkResponses = new LinkedHashMap<>();
    protected List<String> consoleErrors = new ArrayList<>();

    @ArquillianResource
    protected URL baseURL;

    @BeforeAll
    public void setup() {
        var arquillianBrowser = System.getProperty("arquillian.browser");

        switch (arquillianBrowser) {
            case "chrome":
                WebDriverManager.chromedriver().setup();
                var chrome = new ChromeDriver(new ChromeOptions().addArguments("--no-sandbox", "--headless"));
                chrome.setLogLevel(Level.INFO);

                var devTools = chrome.getDevTools();
                devTools.createSession();
                devTools.send(Network.enable(empty(), empty(), empty(), empty(), empty()));
                devTools.addListener(Network.responseReceived(), event -> {
                    String body;

                    try {
                        body = devTools.send(Network.getResponseBody(event.getRequestId())).getBody();
                    }
                    catch (Exception e) {
                        body = e.toString();
                    }

                    networkResponses.put(stripHostAndJsessionid(event.getResponse().getUrl()), body);
                });
                devTools.send(Log.enable());
                devTools.addListener(Log.entryAdded(), entry -> {
                    if ("error".equalsIgnoreCase(entry.getLevel().toString())) {
                        consoleErrors.add(entry.getText());
                    }
                });

                browser = chrome;
                break;
            default:
                throw new UnsupportedOperationException("arquillian.browser='" + arquillianBrowser + "' is not yet supported");
        }

        PageFactory.initElements(browser, this);
    }

    @BeforeEach
    public void init() {
        open(getClass().getSimpleName() + ".xhtml");
    }

    @AfterAll
    public void teardown() {
        browser.quit();
    }

    protected void refresh() {
        init();
    }

    protected void open(String pageName) {
        networkResponses.clear();
        consoleErrors.clear();
        browser.get(baseURL + pageName);
    }

    protected String openNewTab(WebElement elementWhichOpensNewTab) {
        var oldTabs = browser.getWindowHandles();
        elementWhichOpensNewTab.click();
        Set<String> newTabs = new HashSet<>(browser.getWindowHandles());
        newTabs.removeAll(oldTabs); // Just to be sure; it's nowhere in Selenium API specified whether tabs are ordered.
        var newTab = newTabs.iterator().next();
        browser.switchTo().window(newTab);
        waitUntil(() -> executeScript("return document.readyState=='complete'"));
        return newTab;
    }

    protected void openWithQueryString(String queryString) {
        open(getClass().getSimpleName() + ".xhtml?" + queryString);
    }

    protected void openWithHashString(String hashString) {
        open(getClass().getSimpleName() + ".xhtml?" + System.currentTimeMillis() + "#" + hashString); // Query string trick is necessary because Selenium driver may not forcibly reload page.
    }

    protected void closeCurrentTabAndSwitchTo(String tabToSwitch) {
        open(null); // This trick gives @ViewScoped unload opportunity to hit server.
        browser.close();
        browser.switchTo().window(tabToSwitch);
    }

    /**
     * Work around because Selenium WebDriver API doesn't support triggering JS events.
     */
    protected void triggerOnchange(WebElement input, String messagesId) {
        clearTextContent(messagesId);
        guardAjax(() -> executeScript("document.getElementById('" + input.getAttribute("id") + "').onchange();"));
        waitUntilTextContent(messagesId);
    }

    protected void guardHttp(Runnable action) {
        networkResponses.clear();
        consoleErrors.clear();
        executeScript("window.$http=true");
        action.run();
        waitUntil(() -> executeScript("return !window.$http && document.readyState=='complete'"));
    }

    protected void guardAjax(Runnable action) {
        networkResponses.clear();
        consoleErrors.clear();
        var uuid = UUID.randomUUID().toString();
        executeScript("window.$ajax=true;(window.jsf?jsf:faces).ajax.addOnEvent(data=>{if(data.status=='complete')window.$ajax='" + uuid + "'})");
        action.run();
        waitUntil(() -> executeScript("return window.$ajax=='" + uuid + "' || (!window.$ajax && document.readyState=='complete')")); // window.$ajax will be falsey when ajax redirect has occurred.
    }

    protected void guardPrimeFacesAjax(Runnable action) {
        networkResponses.clear();
        consoleErrors.clear();
        action.run();
        waitUntil(() -> executeScript("return !!window.PrimeFaces && PrimeFaces.ajax.Queue.isEmpty()"));
    }

    /**
     * Work around because Selenium WebDriver API doesn't recognize iframe based ajax upload in guard.
     */
    protected void guardAjaxUpload(Runnable action, WebElement messages) {
        clearTextContent(messages);
        guardAjax(action);
        waitUntilTextContent(messages);
    }

    protected String getResponseBody() {
        return networkResponses.entrySet().stream().filter(entry -> browser.getCurrentUrl().endsWith(entry.getKey())).map(Entry::getValue).findFirst().orElseThrow();
    }

    private void waitUntil(Supplier<Boolean> predicate) {
        new WebDriverWait(browser, ofSeconds(3)).until($ -> predicate.get());
    }

    protected void waitUntilTextContent(String elementId) {
        waitUntil(() -> {
            try {
                return !browser.findElement(By.id(elementId)).getText().isBlank();
            }
            catch (StaleElementReferenceException ignore) {
                return false; // Will retry next.
            }
        });
    }

    protected void waitUntilTextContent(WebElement element) {
        waitUntil(() -> !element.getText().isBlank());
    }

    protected void waitUntilTextContains(WebElement element, String expectedString) {
        waitUntil(() -> element.getText().contains(expectedString));
    }

    @SuppressWarnings("unchecked")
    protected <T> T executeScript(String script) {
        return (T) ((JavascriptExecutor) browser).executeScript(script);
    }

    protected void clearTextContent(WebElement messages) {
        clearTextContent(messages.getAttribute("id"));
    }

    protected void clearTextContent(String messagesId) {
        executeScript("document.getElementById('" + messagesId + "').innerHTML='';");
    }

    /**
     * Returns the cookies of the browser in the format of a <code>Cookie</code> request header.
     */
    protected String getCookies() {
        return browser.manage().getCookies().stream().map(cookie -> cookie.getName() + "=" + cookie.getValue()).collect(joining("; "));
    }

    /**
     * Returns the OmniFaces view scope ID of the current page, as rendered by the unload script.
     */
    protected String getViewScopeId() {
        var unloadInit = UNLOAD_INIT.matcher(browser.getPageSource());
        assertTrue(unloadInit.find(), "unload script is rendered");
        return unloadInit.group(1);
    }

    /**
     * Opens a connection to the given path, which is resolved against the base URL, and which presents the given
     * <code>Cookie</code> request header if not <code>null</code>. Every connection gets its own socket.
     */
    protected HttpURLConnection openConnection(String path, String cookies) throws IOException {
        var connection = (HttpURLConnection) new URL(baseURL, path).openConnection();
        connection.setConnectTimeout(CONNECTION_TIMEOUT_IN_MILLIS);
        connection.setReadTimeout(CONNECTION_TIMEOUT_IN_MILLIS);
        connection.setRequestProperty("Connection", "close");

        if (cookies != null) {
            connection.setRequestProperty("Cookie", cookies);
        }

        return connection;
    }

    /**
     * Posts the given URL encoded form data to the given path. See {@link #openConnection(String, String)}.
     */
    protected HttpURLConnection post(String path, String body, String cookies) throws IOException {
        var connection = openConnection(path, cookies);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        connection.setDoOutput(true);

        try (var output = connection.getOutputStream()) {
            output.write(body.getBytes(UTF_8));
        }

        return connection;
    }

    protected static String readResponseBody(HttpURLConnection connection) throws IOException {
        try (var reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), UTF_8))) {
            return reader.lines().collect(joining("\n"));
        }
    }

    protected static String stripJsessionid(String url) {
        return url.split(";jsessionid=", 2)[0];
    }

    protected static String stripHostAndJsessionid(String url) {
        try {
            var builder = new URIBuilder(url);
            builder.setScheme(null);
            builder.setHost(null);
            return stripJsessionid(builder.toString());
        }
        catch (URISyntaxException e) {
            throw new UnsupportedOperationException(e);
        }
    }

    protected static boolean isFaces4Used() {
        return System.getProperty("profile.id").endsWith("4");
    }

    protected static boolean isLibertyUsed() {
        return System.getProperty("profile.id").startsWith("liberty-");
    }

    protected static <T extends OmniFacesIT> WebArchive createWebArchive(Class<T> testClass) {
        return buildWebArchive(testClass).createDeployment();
    }

    protected static <T extends OmniFacesIT> ArchiveBuilder buildWebArchive(Class<T> testClass) {
        return new ArchiveBuilder(testClass);
    }

    protected static class ArchiveBuilder {

        private WebArchive archive;
        private boolean facesConfigSet;
        private boolean webXmlSet;
        private boolean primeFacesSet;

        private <T extends OmniFacesIT> ArchiveBuilder(Class<T> testClass) {
            var packageName = testClass.getPackage().getName();
            var className = testClass.getSimpleName();
            var warName = className + ".war";

            archive = create(WebArchive.class, warName)
                .addPackage(packageName)
                .deleteClass(testClass)
                .addAsWebInfResource("WEB-INF/beans.xml", "beans.xml")
                .addAsLibrary(new File(System.getProperty("omnifaces.jar")));

            var warLibraries = System.getProperty("war.libraries");

            if (warLibraries != null) {
                // Mojarra 4 is published as SNAPSHOT in Central Portal snapshots. This cannot be declared as a repository in pom.xml as the ShrinkWrap
                // resolver does not read those, it only reads the Maven settings.xml. The update policy must be explicitly set to always, else the daily
                // default would keep serving a stale SNAPSHOT from the local repository, which in CI is restored from cache.
                var resolver = warLibraries.contains("-SNAPSHOT")
                    ? Maven.configureResolver()
                        .withRemoteRepo(
                            MavenRemoteRepositories
                                .createRemoteRepository("central-portal-snapshots", "https://central.sonatype.com/repository/maven-snapshots", "default")
                                .setUpdatePolicy(MavenUpdatePolicy.UPDATE_POLICY_ALWAYS)
                        )
                    : Maven.resolver();
                archive.addAsLibraries(resolver.resolve(warLibraries.split("\\s*,\\s*")).withTransitivity().asFile());
            }

            addWebResources(new File(testClass.getClassLoader().getResource(packageName).getFile()), "");
        }

        private void addWebResources(File root, String directory) {
            for (File file : root.listFiles()) {
                var path = directory + "/" + file.getName();

                if (file.isFile()) {
                    archive.addAsWebResource(file, path);
                }
                else if (file.isDirectory()) {
                    addWebResources(file, path);
                }
            }
        }

        public ArchiveBuilder withFacesConfig(FacesConfig facesConfig) {
            if (facesConfigSet) {
                throw new IllegalStateException("There can be only one faces-config.xml");
            }

            archive.addAsWebInfResource("WEB-INF/faces-config.xml/" + facesConfig.name() + ".xml", "faces-config.xml");

            if (facesConfig == withMessageBundle) {
                archive.addAsResource("messages.properties");
            }

            facesConfigSet = true;
            return this;
        }

        public ArchiveBuilder withWebXml(WebXml webXml) {
            if (webXmlSet) {
                throw new IllegalStateException("There can be only one web.xml");
            }

            archive.setWebXML("WEB-INF/web.xml/" + webXml.name() + ".xml");

            switch (webXml) {
                case withDevelopmentStage:
                case withErrorPage:
                    if (!archive.contains("WEB-INF/500.xhtml")) { // The test may have its own.
                        archive.addAsWebInfResource("WEB-INF/500.xhtml");
                    }
                    break;
                case withFacesViews:
                case withFacesViewsLowercasedRequestURI:
                case withMultiViews:
                    archive.addAsWebInfResource("WEB-INF/404.xhtml");
                    break;
                default:
                    break;
            }

            webXmlSet = true;
            return this;
        }

        public ArchiveBuilder withPrimeFaces() {
            if (primeFacesSet) {
                throw new IllegalStateException("There can be only one PrimeFaces library");
            }

            var maven = Maven.resolver();
            archive.addAsLibraries(maven.resolve("org.primefaces:primefaces:jar:jakarta:" + System.getProperty("primefaces.version")).withTransitivity().asFile());
            primeFacesSet = true;
            return this;
        }

        public WebArchive createDeployment() {
            if (!facesConfigSet) {
                withFacesConfig(FacesConfig.basic);
            }

            if (!webXmlSet) {
                withWebXml(WebXml.basic);
            }

            return archive;
        }
    }

    public enum FacesConfig {
        basic,
        withFullAjaxExceptionHandler,
        withCombinedResourceHandler,
        withMessageBundle,
        withCDNResourceHandler,
        withVersionedResourceHandler,
        withViewExpiredExceptionHandler,
        withViewResourceHandler,
        withSupportedLocales,
        withUnmappedResourceHandler;
    }

    public enum WebXml {
        basic,
        distributable,
        withDevelopmentStage,
        withErrorPage,
        withFacesViews,
        withFacesViewsLowercasedRequestURI,
        withMultiViews,
        withThreeViewsInSession,
        withThreeActiveViewScopes,
        withSocket,
        withSocketMaxSessions,
        withClientStateSaving,
        withCDNResources,
        withInterpretEmptyStringSubmittedValuesAsNull,
        withVersionedResourceHandler,
        withViewResources,
        withTaglib,
        withCspNonce,
        withUnmappedResourceHandler;
    }

}