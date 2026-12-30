package org.t246osslab.easybuggy4sb.vulnerabilities;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;
import org.t246osslab.easybuggy4sb.controller.AbstractController;

import java.util.Locale;

@Controller
public class OGNLExpressionInjectionReflectionController extends AbstractController {

    @RequestMapping(value = Config.APP_ROOT + "/ognleijc-reflection")
    public ModelAndView process(@RequestParam(value = "expression", required = false) String expression,
            ModelAndView mav, Locale locale) {
        setViewAndCommonObjects(mav, locale, "commandinjection-reflection");
        Object result = null;
        String errMessage = "";
        // Restricted context: no type references, constructors, bean references or method calls,
        // so an expression can only perform simple operations (e.g. arithmetic) on literals.
        EvaluationContext ctx = SimpleEvaluationContext.forReadOnlyDataBinding().build();
        if (!StringUtils.isBlank(expression)) {
            try {
                Expression expr = new SpelExpressionParser().parseExpression(expression);
                result = expr.getValue(ctx);
            } catch (Exception e) {
                log.debug("Exception occurs: ", e);
            } catch (Error e) {
                log.debug("Error occurs: ", e);
            }
        }
        if (expression != null) {
            mav.addObject("expression", expression);
            if (result == null) {
                mav.addObject("errmsg",
                        msg.getMessage("msg.invalid.expression", new String[] { errMessage }, null, locale));
            }
        }
        if (result != null && NumberUtils.isNumber(result.toString())) {
            mav.addObject("result", result);
        }
        return mav;
    }
}
