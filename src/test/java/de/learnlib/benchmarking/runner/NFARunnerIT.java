package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointNFA;
import de.learnlib.benchmarking.learner.NFALearnerIT;
import de.learnlib.cli.option.EQOracle;
import de.learnlib.cli.option.Learner;
import de.learnlib.cli.option.Type;
import net.automatalib.serialization.json.model.NFASpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class NFARunnerIT extends AbstractRunnerIT<NFASpecification> {

    @Factory(dataProvider = "configs")
    public NFARunnerIT(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidNFALearner, Util::isValidNFAOracle);
    }

    @Override
    protected Type getType() {
        return Type.NFA;
    }

    @Override
    protected String getModel() {
        return NFALearnerIT.MODEL;
    }

    @Override
    protected HypothesisEndpoint<NFASpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointNFA.class);
    }

}
