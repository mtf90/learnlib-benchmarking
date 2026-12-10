package de.learnlib.benchmarking.runner;

import de.learnlib.benchmarking.ServerLifecycleListener;
import de.learnlib.benchmarking.Util;
import de.learnlib.benchmarking.api.HypothesisEndpoint;
import de.learnlib.benchmarking.api.HypothesisEndpointMealy;
import de.learnlib.benchmarking.learner.MealyLearnerIT;
import de.learnlib.cli.option.EQOracle;
import de.learnlib.cli.option.Learner;
import de.learnlib.cli.option.Type;
import net.automatalib.serialization.json.model.MealySpecification;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;

public class MealyRunnerIT extends AbstractRunnerIT<MealySpecification> {

    @Factory(dataProvider = "configs")
    public MealyRunnerIT(Learner learner, EQOracle oracle) {
        super(learner, oracle);
    }

    @DataProvider(name = "configs")
    public static Object[][] configs() {
        return buildConfig(Util::isValidMealyLearner, Util::isValidMealyOracle);
    }

    @Override
    protected Type getType() {
        return Type.MEALY;
    }

    @Override
    protected String getModel() {
        return MealyLearnerIT.MODEL;
    }

    @Override
    protected HypothesisEndpoint<MealySpecification> getHypothesisEndpoint() {
        return ServerLifecycleListener.getClient().create(HypothesisEndpointMealy.class);
    }

}
