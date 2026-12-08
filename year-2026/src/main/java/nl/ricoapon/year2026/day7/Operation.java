package nl.ricoapon.year2026.day7;

import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Variable;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public interface Operation {
    List<String> getMentionedNodes();

    void addEquation(ExpressionsBasedModel model, Map<String, Variable> variables);

    Pattern AT = Pattern.compile("(.*) is at (\\d+),(\\d+)");
    Pattern FROM = Pattern.compile("(.*) is (\\+?-?\\d+),(\\+?-?\\d+) from (.*)");
    Pattern BETWEEN = Pattern.compile("(.*) is between (.*) and (.*)");

    static Operation of(String line) {
        Matcher at = AT.matcher(line);
        if (at.find()) {
            return new At(at.group(1), Integer.parseInt(at.group(2)), Integer.parseInt(at.group(3)));
        }

        Matcher from = FROM.matcher(line);
        if (from.find()) {
            return new From(from.group(1), Integer.parseInt(from.group(2)), Integer.parseInt(from.group(3)), from.group(4));
        }

        Matcher between = BETWEEN.matcher(line);
        if (between.find()) {
            return new Between(between.group(1), between.group(2), between.group(3));
        }

        throw new RuntimeException("Line should always match one of the three");
    }

    record At(String node, int x, int y) implements Operation {
        @Override
        public List<String> getMentionedNodes() {
            return List.of(node);
        }

        @Override
        public void addEquation(ExpressionsBasedModel model, Map<String, Variable> variables) {
            // "1 * node_x = x".
            model.newConstraint(this + "_x")
                    .add(variables.get(node + "_x"), 1)
                    .level(x);

            model.newConstraint(this + "_y")
                    .add(variables.get(node + "_y"), 1)
                    .level(y);
        }
    }

    record From(String node, int x, int y, String from) implements Operation {
        @Override
        public List<String> getMentionedNodes() {
            return List.of(node, from);
        }

        @Override
        public void addEquation(ExpressionsBasedModel model, Map<String, Variable> variables) {
            // "1 * from_x + x = node_x", which we need to rewrite to "1 * node_x + (-1) * from_x = x"
            model.newConstraint(this + "_x")
                    .add(variables.get(node + "_x"), 1)
                    .add(variables.get(from + "_x"), -1)
                    .level(x);

            model.newConstraint(this + "_y")
                    .add(variables.get(node + "_y"), 1)
                    .add(variables.get(from + "_y"), -1)
                    .level(y);
        }
    }

    record Between(String node, String a, String b) implements Operation {
        @Override
        public List<String> getMentionedNodes() {
            return List.of(node, a, b);
        }

        @Override
        public void addEquation(ExpressionsBasedModel model, Map<String, Variable> variables) {
            // "node_x = (a_x + b_x) / 2", which we need to rewrite to "1 * node_x - 0.5 * a_x - 0.5 * b_x = 0"
            model.newConstraint(this + "_x")
                    .add(variables.get(node + "_x"), 1)
                    .add(variables.get(a + "_x"), -0.5)
                    .add(variables.get(b + "_x"), -0.5)
                    .level(0);

            model.newConstraint(this + "_y")
                    .add(variables.get(node + "_y"), 1)
                    .add(variables.get(a + "_y"), -0.5)
                    .add(variables.get(b + "_y"), -0.5)
                    .level(0);
        }
    }
}
