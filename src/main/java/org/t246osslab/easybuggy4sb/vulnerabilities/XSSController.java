package org.t246osslab.easybuggy4sb.vulnerabilities;

import java.util.Locale;

import org.apache.commons.lang3.StringUtils;
import org.owasp.esapi.ESAPI;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;
import org.t246osslab.easybuggy4sb.controller.AbstractController;
import springfox.documentation.annotations.ApiIgnore;

@Controller
public class XSSController extends AbstractController {

    @ApiIgnore
    @RequestMapping(value = Config.APP_ROOT + "/xss")
    public ModelAndView process(@RequestParam(value = "string", required = false) String string, ModelAndView mav,
            Locale locale) {
        mav.setViewName(Config.TEMPLATE_PREFIX + "xss");
        mav.addObject("title", msg.getMessage("title.xss.page", null, locale));
        if (!StringUtils.isBlank(string)) {
            // Reverse the given string
            String reversedName = StringUtils.reverse(string);
            // The view renders "msg" unescaped (th:utext), so HTML-encode the user-supplied values
            mav.addObject("msg", ESAPI.encoder().encodeForHTML(string) + ":"
                    + msg.getMessage("label.reversed.string", null, locale) + " : "
                    + ESAPI.encoder().encodeForHTML(reversedName));
        } else {
            mav.addObject("msg", msg.getMessage("msg.enter.string", null, locale));
        }
        return mav;
    }
}
