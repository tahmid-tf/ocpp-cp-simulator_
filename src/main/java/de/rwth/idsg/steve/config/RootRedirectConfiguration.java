/*
 * SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
 * Copyright (C) 2013-2026 SteVe Community Team
 * All Rights Reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.rwth.idsg.steve.config;

import org.eclipse.jetty.server.Handler;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.util.Callback;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jetty.ConfigurableJettyWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Forwards http://host:port/ to the dashboard. The application itself only gets requests below its context path, so this
 * has to happen in the web server. All other addresses, including those of the stations, are not touched.
 */
@Configuration
public class RootRedirectConfiguration {

    @Bean
    public WebServerFactoryCustomizer<ConfigurableJettyWebServerFactory> rootRedirect(
            @Value("${server.servlet.context-path:}") String contextPath) {
        String target = contextPath + "/manager/dashboard";
        return factory -> factory.addServerCustomizers(server -> server.setHandler(new RootRedirect(server.getHandler(), target)));
    }

    private static class RootRedirect extends Handler.Wrapper {

        private final String target;

        RootRedirect(Handler handler, String target) {
            super(handler);
            this.target = target;
        }

        @Override
        public boolean handle(Request request, Response response, Callback callback) throws Exception {
            if (!"/".equals(Request.getPathInContext(request))) {
                return super.handle(request, response, callback);
            }
            Response.sendRedirect(request, response, callback, target);
            return true;
        }
    }
}
