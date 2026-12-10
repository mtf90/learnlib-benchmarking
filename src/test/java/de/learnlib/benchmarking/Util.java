package de.learnlib.benchmarking;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.Consumer;

import de.learnlib.cli.factory.EQOFactory;
import de.learnlib.cli.factory.EQOFactory.EQOCreator;
import de.learnlib.cli.factory.LearnerFactory;
import de.learnlib.cli.option.EQOracle;
import de.learnlib.cli.option.Learner;
import de.learnlib.cli.option.Options;
import de.learnlib.cli.option.Type;
import de.learnlib.oracle.MembershipOracle;
import net.automatalib.automaton.fsa.DFA;
import net.automatalib.automaton.fsa.NFA;
import net.automatalib.automaton.procedural.SBA;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.automaton.transducer.MealyMachine;
import net.automatalib.automaton.vpa.OneSEVPA;
import net.automatalib.word.Word;
import org.testng.annotations.DataProvider;

public class Util {

    @DataProvider(name = "validDFALearners")
    public static Object[] validDFALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidDFALearner).toArray();
    }

    @DataProvider(name = "validNFALearners")
    public static Object[] validNFALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidNFALearner).toArray();
    }

    @DataProvider(name = "validMealyLearners")
    public static Object[] validMealyLearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidMealyLearner).toArray();
    }

    @DataProvider(name = "validSBALearners")
    public static Object[] validSBALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidSBALearner).toArray();
    }

    @DataProvider(name = "validSPALearners")
    public static Object[] validSPALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidSPALearner).toArray();
    }

    @DataProvider(name = "validSPMMLearners")
    public static Object[] validSPMMLearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidSPMMLearner).toArray();
    }

    @DataProvider(name = "validVPALearners")
    public static Object[] validVPALearners() {
        return Arrays.stream(Learner.values()).filter(Util::isValidVPALearner).toArray();
    }

    public static boolean isValidDFALearner(Learner learner) {
        return isValidLearner(learner, Type.DFA, LearnerFactory::getDFALearner);
    }

    public static boolean isValidNFALearner(Learner learner) {
        return isValidLearner(learner, Type.NFA, LearnerFactory::getNFALearner);
    }

    public static boolean isValidMealyLearner(Learner learner) {
        return isValidLearner(learner, Type.MEALY, LearnerFactory::getMealyLearner);
    }

    public static boolean isValidSBALearner(Learner learner) {
        return isValidLearner(learner, Type.SBA, LearnerFactory::getSBALearner);
    }

    public static boolean isValidSPALearner(Learner learner) {
        return isValidLearner(learner, Type.SPA, LearnerFactory::getSPALearner);
    }

    public static boolean isValidSPMMLearner(Learner learner) {
        return isValidLearner(learner, Type.SPMM, LearnerFactory::getSPMMLearner);
    }

    public static boolean isValidVPALearner(Learner learner) {
        return isValidLearner(learner, Type.VPA, LearnerFactory::getVPALearner);
    }

    private static boolean isValidLearner(Learner learner, Type type, Consumer<Options> factory) {
        var options = new Options();
        options.learner = learner;
        options.type = type;

        // let the factory decide
        try {
            factory.accept(options);
        } catch (IllegalArgumentException e) {
            return false;
        }
        return true;
    }

    public static boolean isValidDFAOracle(EQOracle oracle) {
        final EQOCreator<DFA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getRegularAcceptorOracles;
        return isValidOracle(oracle, Type.DFA, factory);
    }

    public static boolean isValidNFAOracle(EQOracle oracle) {
        final EQOCreator<NFA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getNFAOracles;
        return isValidOracle(oracle, Type.NFA, factory);
    }

    public static boolean isValidMealyOracle(EQOracle oracle) {
        final EQOCreator<MealyMachine<?, String, ?, String>, String, Word<String>, MembershipOracle<String, Word<String>>>
                factory = EQOFactory::getRegularOutputOracles;
        return isValidOracle(oracle, Type.MEALY, factory);
    }

    public static boolean isValidSBAOracle(EQOracle oracle) {
        final EQOCreator<SBA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getSBAOracles;
        return isValidOracle(oracle, Type.SBA, factory);
    }

    public static boolean isValidSPAOracle(EQOracle oracle) {
        final EQOCreator<SPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getSPAOracles;
        return isValidOracle(oracle, Type.SPA, factory);
    }

    public static boolean isValidSPMMOracle(EQOracle oracle) {
        final EQOCreator<SPMM<?, String, ?, String>, String, Word<String>, MembershipOracle<String, Word<String>>>
                factory = EQOFactory::getSPMMOracles;
        return isValidOracle(oracle, Type.SPMM, factory);
    }

    public static boolean isValidVPAOracle(EQOracle oracle) {
        final EQOCreator<OneSEVPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> factory =
                EQOFactory::getVPAOracles;
        return isValidOracle(oracle, Type.VPA, factory);
    }

    private static boolean isValidOracle(EQOracle oracle, Type type, EQOCreator<?, ?, ?, ?> factory) {
        var options = new Options();
        options.eqos = Collections.singletonList(oracle);
        options.type = type;
        options.sul = Collections.emptyList();

        // let the factory decide
        try {
            factory.create(options, null, null);
        } catch (IllegalArgumentException e) {
            return false;
        }
        return true;
    }
}
