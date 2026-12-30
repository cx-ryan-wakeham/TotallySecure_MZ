package org.t246osslab.easybuggy4sb.vulnerabilities;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.t246osslab.easybuggy4sb.Config;
import org.t246osslab.easybuggy4sb.controller.AbstractController;

@Controller
public class OGNLExpressionInjectionController extends AbstractController {

    @RequestMapping(value = Config.APP_ROOT + "/ognleijc")
    public ModelAndView process(@RequestParam(value = "expression", required = false) String expression,
            ModelAndView mav, Locale locale) {
        setViewAndCommonObjects(mav, locale, "commandinjection");
        Object value = null;
        String errMessage = "";
        if (!StringUtils.isBlank(expression)) {
            try {
                // The expression is never handed to an expression language engine (e.g. OGNL).
                // It is evaluated by a closed-grammar arithmetic evaluator that only understands
                // numbers, operators, parentheses and an allowlist of java.lang.Math functions.
                value = ArithmeticEvaluator.evaluate(expression);
            } catch (IllegalArgumentException e) {
                errMessage = e.getMessage();
                log.debug("Invalid expression: ", e);
            } catch (ArithmeticException e) {
                errMessage = e.getMessage();
                log.debug("ArithmeticException occurs: ", e);
            } catch (Exception e) {
                log.debug("Exception occurs: ", e);
            }
        }
        if (expression != null) {
            mav.addObject("expression", expression);
            if (value == null) {
                mav.addObject("errmsg",
                        msg.getMessage("msg.invalid.expression", new String[] { errMessage }, null, locale));
            }
        }
        if (value != null && NumberUtils.isNumber(value.toString())) {
            mav.addObject("value", value);
        }
        return mav;
    }

    /**
     * Minimal recursive-descent evaluator for arithmetic expressions. Grammar:
     *
     * <pre>
     * expr    := term (('+' | '-') term)*
     * term    := unary (('*' | '/' | '%') unary)*
     * unary   := ('+' | '-') unary | primary
     * primary := NUMBER | '(' expr ')' | ['Math.'] IDENT ['(' [expr (',' expr)*] ')']
     * </pre>
     *
     * Only an allowlist of side-effect free math functions and constants is supported.
     */
    static final class ArithmeticEvaluator {

        private static final int MAX_LENGTH = 300;
        private static final int MAX_DEPTH = 50;

        private final String src;
        private int pos = 0;
        private int depth = 0;

        private ArithmeticEvaluator(String src) {
            this.src = src;
        }

        static Double evaluate(String expression) {
            if (expression == null || expression.length() > MAX_LENGTH) {
                throw new IllegalArgumentException("expression is too long");
            }
            ArithmeticEvaluator ev = new ArithmeticEvaluator(expression);
            double result = ev.parseExpr();
            ev.skipSpaces();
            if (ev.pos < ev.src.length()) {
                throw new IllegalArgumentException("unexpected character at position " + ev.pos);
            }
            return Double.valueOf(result);
        }

        private void skipSpaces() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }

        private boolean accept(char c) {
            skipSpaces();
            if (pos < src.length() && src.charAt(pos) == c) {
                pos++;
                return true;
            }
            return false;
        }

        private double parseExpr() {
            if (++depth > MAX_DEPTH) {
                throw new IllegalArgumentException("expression is too deeply nested");
            }
            double v = parseTerm();
            while (true) {
                if (accept('+')) {
                    v += parseTerm();
                } else if (accept('-')) {
                    v -= parseTerm();
                } else {
                    break;
                }
            }
            depth--;
            return v;
        }

        private double parseTerm() {
            double v = parseUnary();
            while (true) {
                if (accept('*')) {
                    v *= parseUnary();
                } else if (accept('/')) {
                    v /= parseUnary();
                } else if (accept('%')) {
                    v %= parseUnary();
                } else {
                    break;
                }
            }
            return v;
        }

        private double parseUnary() {
            if (accept('-')) {
                return -parseUnaryNested();
            }
            if (accept('+')) {
                return parseUnaryNested();
            }
            return parsePrimary();
        }

        private double parseUnaryNested() {
            if (++depth > MAX_DEPTH) {
                throw new IllegalArgumentException("expression is too deeply nested");
            }
            double v = parseUnary();
            depth--;
            return v;
        }

        private double parsePrimary() {
            skipSpaces();
            if (pos >= src.length()) {
                throw new IllegalArgumentException("unexpected end of expression");
            }
            char c = src.charAt(pos);
            if (c == '(') {
                pos++;
                double v = parseExpr();
                if (!accept(')')) {
                    throw new IllegalArgumentException("')' is expected at position " + pos);
                }
                return v;
            }
            if ((c >= '0' && c <= '9') || c == '.') {
                return parseNumber();
            }
            if (Character.isLetter(c)) {
                return parseIdentifier();
            }
            throw new IllegalArgumentException("unexpected character at position " + pos);
        }

        private double parseNumber() {
            int start = pos;
            while (pos < src.length() && ((src.charAt(pos) >= '0' && src.charAt(pos) <= '9') || src.charAt(pos) == '.')) {
                pos++;
            }
            try {
                return Double.parseDouble(src.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("invalid number at position " + start);
            }
        }

        private String readName() {
            int start = pos;
            while (pos < src.length() && (Character.isLetterOrDigit(src.charAt(pos)) || src.charAt(pos) == '_')) {
                pos++;
            }
            return src.substring(start, pos);
        }

        private double parseIdentifier() {
            String name = readName();
            if ("Math".equals(name) && pos < src.length() && src.charAt(pos) == '.') {
                pos++;
                name = readName();
            }
            if (!accept('(')) {
                if ("PI".equals(name)) {
                    return Math.PI;
                }
                if ("E".equals(name)) {
                    return Math.E;
                }
                throw new IllegalArgumentException("unknown identifier: " + name);
            }
            List<Double> args = new ArrayList<Double>();
            if (!accept(')')) {
                do {
                    args.add(Double.valueOf(parseExpr()));
                } while (accept(','));
                if (!accept(')')) {
                    throw new IllegalArgumentException("')' is expected at position " + pos);
                }
            }
            return callFunction(name, args);
        }

        private double callFunction(String name, List<Double> args) {
            int n = args.size();
            double a = n > 0 ? args.get(0).doubleValue() : 0;
            double b = n > 1 ? args.get(1).doubleValue() : 0;
            if (n == 1) {
                switch (name) {
                case "abs":
                    return Math.abs(a);
                case "sqrt":
                    return Math.sqrt(a);
                case "cbrt":
                    return Math.cbrt(a);
                case "sin":
                    return Math.sin(a);
                case "cos":
                    return Math.cos(a);
                case "tan":
                    return Math.tan(a);
                case "asin":
                    return Math.asin(a);
                case "acos":
                    return Math.acos(a);
                case "atan":
                    return Math.atan(a);
                case "exp":
                    return Math.exp(a);
                case "log":
                    return Math.log(a);
                case "log10":
                    return Math.log10(a);
                case "floor":
                    return Math.floor(a);
                case "ceil":
                    return Math.ceil(a);
                case "round":
                    return Math.round(a);
                case "toRadians":
                    return Math.toRadians(a);
                case "toDegrees":
                    return Math.toDegrees(a);
                default:
                    break;
                }
            } else if (n == 2) {
                switch (name) {
                case "pow":
                    return Math.pow(a, b);
                case "max":
                    return Math.max(a, b);
                case "min":
                    return Math.min(a, b);
                case "atan2":
                    return Math.atan2(a, b);
                case "hypot":
                    return Math.hypot(a, b);
                default:
                    break;
                }
            }
            throw new IllegalArgumentException("unsupported function: " + name + "/" + n);
        }
    }
}
