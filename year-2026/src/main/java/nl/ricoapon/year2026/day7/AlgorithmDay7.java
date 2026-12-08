package nl.ricoapon.year2026.day7;

import nl.ricoapon.framework.Algorithm;
import org.ojalgo.optimisation.ExpressionsBasedModel;
import org.ojalgo.optimisation.Variable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AlgorithmDay7 implements Algorithm {
    @Override
    public Object part1(String input) {
        return solveFor("SHOVEL", of(input));
    }

    @Override
    public Object part2(String input) {
        return solveFor("X", of(input));
    }

    private String solveFor(String solveForNode, Set<Operation> operations) {
        ExpressionsBasedModel model = new ExpressionsBasedModel();

        // Variables need to be declared, so we store them in this map.
        Map<String, Variable> variables = new HashMap<>();
        for (String node : operations.stream()
                .flatMap(operation -> operation.getMentionedNodes().stream())
                .distinct().toList()) {
            // If we use integer variables, some variables won't have a solution and will make the solver return
            // INFEASIBLE. To prevent this, we use real variables.
            variables.put(node + "_x", model.newRealVariable(node + "_x"));
            variables.put(node + "_y", model.newRealVariable(node + "_y"));
        }

        for (Operation operation : operations) {
            operation.addEquation(model, variables);
        }

        var result = model.minimise();
        if (!result.isFeasible()) {
            throw new IllegalStateException("Solver returned " + result.getState());
        }

        var x = variables.get(solveForNode + "_x").getValue().stripTrailingZeros();
        var y = variables.get(solveForNode + "_y").getValue().stripTrailingZeros();
        return x.toPlainString() + "," + y.toPlainString();
    }

    private Set<Operation> of(String input) {
        return Stream.of(input.split("\\r?\\n")).map(Operation::of).collect(Collectors.toSet());
    }
}
