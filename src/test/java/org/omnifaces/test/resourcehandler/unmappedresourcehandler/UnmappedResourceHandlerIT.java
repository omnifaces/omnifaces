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
package org.omnifaces.test.resourcehandler.unmappedresourcehandler;

import static javax.servlet.http.HttpServletResponse.SC_NOT_FOUND;
import static javax.servlet.http.HttpServletResponse.SC_OK;
import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import org.jboss.arquillian.container.test.api.Deployment;
import org.jboss.shrinkwrap.api.spec.WebArchive;
import org.junit.Test;
import org.omnifaces.test.OmniFacesIT;

public class UnmappedResourceHandlerIT extends OmniFacesIT {

	@Deployment(testable=false)
	public static WebArchive createDeployment() {
		return buildWebArchive(UnmappedResourceHandlerIT.class)
			.withFacesConfig(FacesConfig.withUnmappedResourceHandler)
			.withWebXml(WebXml.withUnmappedResourceHandler)
			.createDeployment();
	}

	@Test
	public void serveResource() throws IOException {
		assertEquals(SC_OK, getResponseCode("javax.faces.resource/some.css?ln=mylib"));
	}

	/**
	 * The .xhtml extension is in the default value of javax.faces.RESOURCE_EXCLUDES, so a composite component must not
	 * be served as a resource.
	 */
	@Test
	public void doNotServeExcludedResource() throws IOException {
		assertEquals(SC_NOT_FOUND, getResponseCode("javax.faces.resource/mycomponent.xhtml?ln=mylib"));
	}

	private int getResponseCode(String path) throws IOException {
		HttpURLConnection connection = (HttpURLConnection) new URL(baseURL, path).openConnection();

		try {
			return connection.getResponseCode();
		}
		finally {
			connection.disconnect();
		}
	}

}
