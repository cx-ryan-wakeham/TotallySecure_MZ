package org.t246osslab.easybuggy4sb.vulnerabilities;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.apache.commons.io.IOUtils;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;
import org.t246osslab.easybuggy4sb.controller.AbstractController;

@Controller
public class CSSInjectionController extends AbstractController {

    @RequestMapping(value = Config.APP_ROOT + "/admins/cssinject")
    public ModelAndView process(@RequestParam(value = "style", required = false, defaultValue = "@import url('https://maxcdn.bootstrapcdn.com/bootstrap/3.3.7/css/bootstrap.min.css');") String style, ModelAndView mav,
            Locale locale) {
        setViewAndCommonObjects(mav, locale, "cssinjection");
        Resource resource = new ClassPathResource("/css/cssinjection.css");
		try {
			mav.addObject("cssinjection_css", IOUtils.toString(resource.getInputStream()));
		} catch (IOException e) {
		}
		mav.addObject("nonce", UUID.randomUUID().toString());
		// Allowlist: only the predefined stylesheets offered by the page are accepted.
		// The trusted constant (never the request value) is passed to the view, so
		// arbitrary markup/CSS cannot be reflected into the page.
		String safeStyle = DEFAULT_STYLE;
		for (String allowed : ALLOWED_STYLES) {
			if (allowed.equals(style)) {
				safeStyle = allowed;
				break;
			}
		}
		mav.addObject("style", safeStyle);
        return mav;
    }

    private static final String DEFAULT_STYLE = "@import url('https://maxcdn.bootstrapcdn.com/bootstrap/3.3.7/css/bootstrap.min.css');";

    private static final List<String> ALLOWED_STYLES = Arrays.asList(
            DEFAULT_STYLE,
            "@import url('https://stackpath.bootstrapcdn.com/bootstrap/4.3.1/css/bootstrap.min.css');",
            "@import url('https://cdn.jsdelivr.net/npm/bulma@0.8.0/css/bulma.min.css');",
            "@import url('https://cdnjs.cloudflare.com/ajax/libs/skeleton/2.0.4/skeleton.min.css');");
}