package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointDFA;
import de.learnlib.benchmarking.learner.DFALearnerIT;
import de.learnlib.cli.option.EQOracle;
import de.learnlib.cli.option.Learner;
import de.learnlib.cli.option.Type;
import net.automatalib.serialization.json.model.DFASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class DFARunnerIT extends AbstractRunnerIT<DFASpecification> {

    @Factory(dataProvider = "configs")
    public DFARunnerIT(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidDFALearner, Util::isValidDFAOracle);
    }

    @Override
    protected Type getType() {
        return Type.DFA;
    }

    @Override
    protected String getModel() {
        return DFALearnerIT.MODEL;
    }

    @Override
    protected HypothesisEndpoint<DFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointDFA.class);
    }

}
